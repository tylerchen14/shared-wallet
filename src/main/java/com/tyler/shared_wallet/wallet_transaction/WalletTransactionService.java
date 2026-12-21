package com.tyler.shared_wallet.wallet_transaction;

import com.tyler.shared_wallet.wallet.Wallet;
import com.tyler.shared_wallet.wallet.WalletBalanceService;
import com.tyler.shared_wallet.wallet.WalletLowBalanceService;
import com.tyler.shared_wallet.wallet.WalletRepo;
import com.tyler.shared_wallet.wallet_transaction.dto.WalletTransactionRequest;
import com.tyler.shared_wallet.wallet_transaction.dto.WalletTransactionResponse;
import com.tyler.shared_wallet.wallet_transaction.enums.WalletTransactionEnums.TransactionType;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WalletTransactionService {

  private final WalletTransactionRepo repo;
  private final WalletTransactionMapper mapper;

  private final WalletRepo wallet_repo;

  private final WalletBalanceService balance_service;
  private final WalletLowBalanceService check_low_balance_service;

  public WalletTransactionService(
      WalletTransactionRepo repo,
      WalletTransactionMapper mapper,
      WalletRepo wallet_repo,
      WalletBalanceService balance_service,
      WalletLowBalanceService check_low_balance_service) {
    this.repo = repo;
    this.mapper = mapper;
    this.wallet_repo = wallet_repo;
    this.balance_service = balance_service;
    this.check_low_balance_service = check_low_balance_service;
  }

  @Transactional(readOnly = true)
  public List<WalletTransactionResponse> search(WalletTransactionRequest.SEARCH data) {

    Specification<WalletTransaction> spec =
        (root, query, cb) -> {
          List<Predicate> conditions = new ArrayList<>();

          if (data.id() != null && !data.id().isBlank()) {
            conditions.add(cb.equal(root.get("id"), data.id()));
          }

          if (data.type() != null) {
            conditions.add(cb.equal(root.get("type"), data.type()));
          }

          if (data.name() != null && !data.name().isBlank()) {
            conditions.add(cb.equal(root.get("name"), data.name()));
          }

          if (!Boolean.TRUE.equals(data.includeReversed())) {
            conditions.add(cb.isNull(root.get("reversalOf")));

            var reversalQuery = query.subquery(Integer.class);
            var reversal = reversalQuery.from(WalletTransaction.class);

            reversalQuery
                .select(cb.literal(1))
                .where(cb.equal(reversal.get("reversalOf").get("id"), root.get("id")));

            conditions.add(cb.not(cb.exists(reversalQuery)));
          }

          return cb.and(conditions.toArray(Predicate[]::new));
        };
    return repo.findAll(spec).stream().map(mapper::toResponse).toList();
  }

  @Transactional
  public List<WalletTransactionResponse> batch_create(WalletTransactionRequest.CREATE data) {

    List<String> walletIds =
        data.transaction().stream().map(item -> item.wallet_id()).distinct().sorted().toList();

    Map<String, Wallet> wallets = new HashMap<>();
    Map<String, Long> previousBalances = new HashMap<>();

    for (String walletId : walletIds) {
      wallets.put(walletId, lockWallet(walletId));

      previousBalances.put(walletId, balance_service.calculateBalance(walletId));
    }

    List<WalletTransaction> transactions = new ArrayList<>();

    for (var item : data.transaction()) {
      Wallet wallet = wallets.get(item.wallet_id());

      transactions.add(
          new WalletTransaction(item.type(), item.name(), item.amount(), wallet, null));
    }

    List<WalletTransaction> savedTransactions = repo.saveAllAndFlush(transactions);

    for (String walletId : walletIds) {
      check_low_balance_service.checkAndPublish(
          wallets.get(walletId), previousBalances.get(walletId));
    }

    return savedTransactions.stream().map(mapper::toResponse).toList();
  }

  @Transactional
  public WalletTransactionResponse reverse(String transactionId) {

    Wallet wallet = lockWalletByTransactionId(transactionId);

    WalletTransaction original =
        repo.findById(transactionId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到此交易"));

    if (original.getReversalOf() != null) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "沖銷交易不可再次沖銷");
    }

    if (repo.existsByReversalOf_Id(transactionId)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "此交易已被沖銷");
    }

    long previousBalance = balance_service.calculateBalance(wallet.getId());

    TransactionType reverseType =
        switch (original.getType()) {
          case TOP_UP -> TransactionType.EXPENSE;
          case EXPENSE -> TransactionType.TOP_UP;
        };

    WalletTransaction reversal =
        new WalletTransaction(
            reverseType, original.getName(), original.getAmount(), wallet, original);

    WalletTransaction savedReversal = repo.saveAndFlush(reversal);

    check_low_balance_service.checkAndPublish(wallet, previousBalance);

    return mapper.toResponse(savedReversal);
  }

  @Transactional
  public WalletTransactionResponse update(
      String transactionId, WalletTransactionRequest.UPDATE data) {

    lockWalletByTransactionId(transactionId);

    WalletTransaction transaction =
        repo.findById(transactionId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到交易項目"));

    if (transaction.getReversalOf() != null || repo.existsByReversalOf_Id(transactionId)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "已沖銷的原交易與沖銷交易都不可修改");
    }

    mapper.update(transaction, data);

    return mapper.toResponse(transaction);
  }

  private Wallet lockWallet(String walletId) {
    Wallet wallet =
        wallet_repo
            .findByIdForUpdate(walletId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到錢包"));

    if (wallet.getArchivedAt() != null) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "錢包已封存，無法修改");
    }

    return wallet;
  }

  private Wallet lockWalletByTransactionId(String transactionId) {
    String walletId =
        repo.findWalletIdByTransactionId(transactionId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到交易項目"));

    return lockWallet(walletId);
  }
}

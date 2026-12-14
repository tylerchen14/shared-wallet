package com.tyler.shared_wallet.wallet;

import com.tyler.shared_wallet.wallet.dto.WalletRequest;
import com.tyler.shared_wallet.wallet.dto.WalletResponse;
import com.tyler.shared_wallet.wallet.dto.WalletSearchResponse;
import com.tyler.shared_wallet.wallet_transaction.WalletTransactionService;
import com.tyler.shared_wallet.wallet_transaction.dto.WalletTransactionRequest;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WalletService {

  private final WalletRepo repo;
  private final WalletMapper mapper;
  private final WalletTransactionService transaction_service;

  public WalletService(
      WalletRepo repo, WalletMapper mapper, WalletTransactionService transaction_service) {
    this.repo = repo;
    this.mapper = mapper;
    this.transaction_service = transaction_service;
  }

  public List<WalletSearchResponse> search(WalletRequest.SEARCH data) {

    Specification<Wallet> spec =
        (root, query, cb) -> {
          List<Predicate> conditions = new ArrayList<>();

          if (data.id() != null && !data.id().isBlank()) {
            conditions.add(cb.equal(root.get("id"), data.id()));
          }

          if (data.name() != null && !data.name().isBlank()) {
            conditions.add(cb.like(root.get("name"), "%" + data.name() + "%"));
          }

          return cb.and(conditions.toArray(Predicate[]::new));
        };

    return repo.findAll(spec).stream()
        .map(mapper::toResponse)
        .map(wallet -> {
          var reversedIds =
              wallet.transactions().stream()
                  .map(WalletResponse.TransactionItem::reversalOfId)
                  .filter(Objects::nonNull)
                  .collect(Collectors.toSet());

          var activeTransactions =
              wallet.transactions().stream()
                  .filter(transaction -> transaction.reversalOfId() == null)
                  .filter(transaction -> !reversedIds.contains(transaction.id()))
                  .toList();

          long balance =
              activeTransactions.stream()
                  .mapToLong(transaction ->
                      switch (transaction.type()) {
                        case TOP_UP -> transaction.amount().longValue();
                        case EXPENSE -> -transaction.amount().longValue();
                      })
                  .sum();

          return new WalletSearchResponse(wallet.id(), wallet.name(), balance, activeTransactions);
        })
        .toList();
  }

  @Transactional
  public WalletResponse create_batch(WalletRequest.CREATE data) {

    Wallet wallet = repo.save(new Wallet(data.name()));

    if (data.transactions() == null || data.transactions().isEmpty()) {
      return new WalletResponse(wallet.getId(), wallet.getName(), List.of());
    }

    List<WalletTransactionRequest.CREATE.TransactionItem> items = new ArrayList<>();

    for (var item : data.transactions()) {

      items.add(
          new WalletTransactionRequest.CREATE.TransactionItem(
              item.type(), item.name(), item.amount(), wallet.getId()));
    }

    var transactionRequest = new WalletTransactionRequest.CREATE(items);
    var transaction_result = transaction_service.batch_create(transactionRequest);

    return mapper.toResponse(wallet, transaction_result);
  }

  @Transactional
  public WalletResponse create_transactions(
      List<WalletRequest.CREATE_TRANSACTION> data, String walletId) {

    Wallet wallet =
        repo.findById(walletId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到此錢包"));

    List<WalletTransactionRequest.CREATE.TransactionItem> items = new ArrayList<>();

    for (var item : data) {
      items.add(
          new WalletTransactionRequest.CREATE.TransactionItem(
              item.type(), item.name(), item.amount(), wallet.getId()));
    }

    var transactionRequst = new WalletTransactionRequest.CREATE(items);
    var createdTransactions = transaction_service.batch_create(transactionRequst);

    return mapper.toResponse(wallet, createdTransactions);
  }
}

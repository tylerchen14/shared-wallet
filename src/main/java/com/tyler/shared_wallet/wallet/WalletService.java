package com.tyler.shared_wallet.wallet;

import com.tyler.shared_wallet.user.User;
import com.tyler.shared_wallet.user.UserRepo;
import com.tyler.shared_wallet.wallet.dto.WalletRequest;
import com.tyler.shared_wallet.wallet.dto.WalletResponse;
import com.tyler.shared_wallet.wallet.dto.WalletSearchResponse;
import com.tyler.shared_wallet.wallet.member.WalletMember;
import com.tyler.shared_wallet.wallet.member.WalletMemberRepo;
import com.tyler.shared_wallet.wallet.member.enums.WalletMemberEnums.MemberRole;
import com.tyler.shared_wallet.wallet_transaction.WalletTransactionService;
import com.tyler.shared_wallet.wallet_transaction.dto.WalletTransactionRequest;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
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
  private final UserRepo user_repo;
  private final WalletMemberRepo member_repo;
  private final WalletBalanceService balance_service;
  private final WalletLowBalanceService check_low_balance_service;

  public WalletService(
      WalletRepo repo,
      WalletMapper mapper,
      WalletTransactionService transaction_service,
      UserRepo user_repo,
      WalletMemberRepo member_repo,
      WalletBalanceService balance_service,
      WalletLowBalanceService check_low_balance_service) {
    this.repo = repo;
    this.mapper = mapper;
    this.transaction_service = transaction_service;
    this.user_repo = user_repo;
    this.member_repo = member_repo;
    this.balance_service = balance_service;
    this.check_low_balance_service = check_low_balance_service;
  }

  public List<WalletSearchResponse> search(String userId, WalletRequest.SEARCH data) {

    Specification<Wallet> spec =
        (root, query, cb) -> {
          List<Predicate> conditions = new ArrayList<>();

          if (data.id() != null && !data.id().isBlank()) {
            conditions.add(cb.equal(root.get("id"), data.id()));
          }

          if (data.name() != null && !data.name().isBlank()) {
            conditions.add(cb.like(root.get("name"), "%" + data.name() + "%"));
          }

          conditions.add(cb.isNull(root.get("archivedAt")));

          if (userId != null) {
            var membership = query.subquery(Integer.class);
            var member = membership.from(WalletMember.class);

            membership
                .select(cb.literal(1))
                .where(
                    cb.equal(member.get("wallet"), root),
                    cb.equal(member.get("user").get("id"), userId));

            conditions.add(cb.exists(membership));
          }

          return cb.and(conditions.toArray(Predicate[]::new));
        };

    return repo.findAll(spec).stream()
        .map(wallet -> {
          long balance = balance_service.calculateBalance(wallet.getId());

          WalletResponse res = mapper.toResponse(wallet);

          var reversedIds =
              res.transactions().stream()
                  .map(WalletResponse.TransactionItem::reversalOfId)
                  .filter(Objects::nonNull)
                  .collect(Collectors.toSet());

          var activeTransactions =
              res.transactions().stream()
                  .filter(transaction -> transaction.reversalOfId() == null)
                  .filter(transaction -> !reversedIds.contains(transaction.id()))
                  .toList();

          return new WalletSearchResponse(
              res.id(),
              res.name(),
              res.lowBalanceThreshold(),
              balance,
              activeTransactions,
              findMemberItems(res.id()));
        })
        .toList();
  }

  @Transactional
  public WalletResponse create_batch(String userId, WalletRequest.CREATE data) {

    User owner =
        user_repo
            .findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到用戶"));

    Wallet wallet = repo.save(new Wallet(data.name(), data.lowBalanceThreshold()));

    member_repo.save(new WalletMember(wallet, owner, MemberRole.OWNER));

    if (data.memberIds() != null && !data.memberIds().isEmpty()) {
      add_members(userId, wallet.getId(), new WalletRequest.ADD_MEMBERS(data.memberIds()));
    }

    List<WalletResponse.MemberItem> members =
        member_repo.findAllByWallet_Id(wallet.getId()).stream()
            .map(member ->
                new WalletResponse.MemberItem(
                    member.getUser().getId(), member.getUser().getName(), member.getRole()))
            .toList();

    if (data.transactions() == null || data.transactions().isEmpty()) {
      return new WalletResponse(
          wallet.getId(), wallet.getName(), wallet.getLowBalanceThreshold(), List.of(), members);
    }

    List<WalletTransactionRequest.CREATE.TransactionItem> items = new ArrayList<>();

    for (var item : data.transactions()) {

      items.add(
          new WalletTransactionRequest.CREATE.TransactionItem(
              item.type(), item.name(), item.amount(), wallet.getId()));
    }

    var transactionRequest = new WalletTransactionRequest.CREATE(items);
    var transaction_result = transaction_service.batch_create(transactionRequest);

    check_low_balance_service.checkInitialBalanceAndPublish(wallet);

    WalletResponse response = mapper.toResponse(wallet, transaction_result);

    return new WalletResponse(
        response.id(),
        response.name(),
        response.lowBalanceThreshold(),
        response.transactions(),
        members);
  }

  @Transactional
  public WalletResponse create_transactions(
      String userId, List<WalletRequest.CREATE_TRANSACTION> data, String walletId) {

    Wallet wallet =
        repo.findByIdForUpdate(walletId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到此錢包"));

    if (!member_repo.existsByWallet_IdAndUser_Id(walletId, userId)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有錢包成員可以新增交易");
    }

    if (wallet.getArchivedAt() != null) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "錢包已封存，無法修改");
    }

    List<WalletTransactionRequest.CREATE.TransactionItem> items = new ArrayList<>();

    for (var item : data) {
      items.add(
          new WalletTransactionRequest.CREATE.TransactionItem(
              item.type(), item.name(), item.amount(), wallet.getId()));
    }

    var transactionRequst = new WalletTransactionRequest.CREATE(items);
    var createdTransactions = transaction_service.batch_create(transactionRequst);

    WalletResponse response = mapper.toResponse(wallet, createdTransactions);

    return new WalletResponse(
        response.id(),
        response.name(),
        response.lowBalanceThreshold(),
        response.transactions(),
        findMemberItems(walletId));
  }

  @Transactional
  public WalletResponse add_members(
      String ownerId, String walletId, WalletRequest.ADD_MEMBERS data) {

    Wallet wallet =
        repo.findByIdForUpdate(walletId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到此錢包"));

    if (!member_repo.existsByWallet_IdAndUser_IdAndRole(walletId, ownerId, MemberRole.OWNER)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有錢包擁有者可以新增成員");
    }
    if (wallet.getArchivedAt() != null) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "錢包已封存，無法修改");
    }

    Set<String> userIds = new LinkedHashSet<>(data.userIds());

    List<WalletMember> members = new ArrayList<>();

    for (String userId : userIds) {

      User user =
          user_repo
              .findById(userId)
              .orElseThrow(
                  () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到用戶：" + userId));

      if (member_repo.existsByWallet_IdAndUser_Id(walletId, userId)) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "使用者已是錢包成員");
      }

      members.add(new WalletMember(wallet, user, MemberRole.MEMBER));
    }

    member_repo.saveAll(members);

    WalletResponse response = mapper.toResponse(wallet);
    return new WalletResponse(
        response.id(),
        response.name(),
        response.lowBalanceThreshold(),
        response.transactions(),
        findMemberItems(walletId));
  }

  private List<WalletResponse.MemberItem> findMemberItems(String walletId) {
    return member_repo.findAllByWallet_Id(walletId).stream()
        .map(member ->
            new WalletResponse.MemberItem(
                member.getUser().getId(), member.getUser().getName(), member.getRole()))
        .toList();
  }

  @Transactional
  public void delete(String userId, String walletId) {
    Wallet wallet =
        repo.findByIdForUpdate(walletId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到此錢包"));

    if (!member_repo.existsByWallet_IdAndUser_IdAndRole(walletId, userId, MemberRole.OWNER)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有錢包擁有者可以封存錢包");
    }

    if (wallet.getArchivedAt() != null) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "錢包已封存，無法修改");
    }

    wallet.archive();
  }

  @Transactional
  public WalletResponse update_balance_threshold(
      String userId, String walletId, WalletRequest.UPDATE_THRESHOLD data) {

    Wallet wallet =
        repo.findByIdForUpdate(walletId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到此錢包"));

    WalletMember member =
        member_repo
            .findByWallet_IdAndUser_Id(walletId, userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "無權操作此錢包"));

    if (wallet.getArchivedAt() != null) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "錢包已封存，無法修改");
    }

    if (member.getRole() != MemberRole.OWNER) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "僅錢包擁有者可以修改提醒門檻");
    }

    Integer previousThreshold = wallet.getLowBalanceThreshold();

    wallet.setLowBalanceThreshold(data.lowBalanceThreshold());

    check_low_balance_service.checkThresholdChangeAndPublish(wallet, previousThreshold);

    WalletResponse response = mapper.toResponse(wallet);

    return new WalletResponse(
        response.id(),
        response.name(),
        response.lowBalanceThreshold(),
        response.transactions(),
        findMemberItems(walletId));
  }
}

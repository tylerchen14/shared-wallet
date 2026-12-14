package com.tyler.shared_wallet.wallet_transaction;

import com.tyler.shared_wallet.base.BaseEntity;
import com.tyler.shared_wallet.wallet.Wallet;
import com.tyler.shared_wallet.wallet_transaction.enums.WalletTransactionEnums.TransactionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "wallet_transaction")
public class WalletTransaction extends BaseEntity {

  @Id
  @Column(nullable = false, updatable = false)
  private String id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private TransactionType type;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private Integer amount = 0;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "wallet_id", nullable = false)
  private Wallet wallet;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "reversal_of_id", unique = true)
  private WalletTransaction reversalOf;

  protected WalletTransaction() {}

  public WalletTransaction(
      TransactionType type,
      String name,
      Integer amount,
      Wallet wallet,
      WalletTransaction reversalOf) {

    if (amount == null || amount <= 0) {
      throw new IllegalArgumentException("交易金額必須大於或等於 0");
    }

    this.id = "trans_" + UUID.randomUUID();
    this.type = type;
    this.name = name;
    this.amount = amount;
    this.wallet = wallet;
    this.reversalOf = reversalOf;
  }

  public String getId() {
    return id;
  }

  public TransactionType getType() {
    return type;
  }

  public String getName() {
    return name;
  }

  public Integer getAmount() {
    return amount;
  }

  public Wallet getWallet() {
    return wallet;
  }

  public WalletTransaction getReversalOf() {
    return reversalOf;
  }

  public String getReversalOfId() {
    return reversalOf == null ? null : reversalOf.getId();
  }
}

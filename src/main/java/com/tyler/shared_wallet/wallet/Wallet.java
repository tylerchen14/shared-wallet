package com.tyler.shared_wallet.wallet;

import com.tyler.shared_wallet.base.BaseEntity;
import com.tyler.shared_wallet.wallet_transaction.WalletTransaction;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "wallet")
public class Wallet extends BaseEntity {

  @Id
  @Column(nullable = false, updatable = false)
  private String id;

  @Column(nullable = false)
  private String name;

  @OneToMany(mappedBy = "wallet")
  private List<WalletTransaction> transactions = new ArrayList<>();

  private Instant archivedAt;

  private Integer lowBalanceThreshold;

  protected Wallet() {}

  public Wallet(String name, Integer lowBalanceThreshold) {
    this.id = "wallet_" + UUID.randomUUID();
    this.name = name;
    this.lowBalanceThreshold = lowBalanceThreshold;
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public Instant getArchivedAt() {
    return archivedAt;
  }

  public void archive() {
    if (archivedAt == null) {
      archivedAt = Instant.now();
    }
  }

  public List<WalletTransaction> getTransactions() {
    return transactions;
  }

  public Integer getLowBalanceThreshold() {
    return lowBalanceThreshold;
  }

  public void setLowBalanceThreshold(Integer lowBalanceThreshold) {
    this.lowBalanceThreshold = lowBalanceThreshold;
  }
}

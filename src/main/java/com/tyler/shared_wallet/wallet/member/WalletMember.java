package com.tyler.shared_wallet.wallet.member;

import com.tyler.shared_wallet.user.User;
import com.tyler.shared_wallet.wallet.Wallet;
import com.tyler.shared_wallet.wallet.member.enums.WalletMemberEnums.MemberRole;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(
    name = "wallet_members",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uq_wallet_members_wallet_user",
            columnNames = {"wallet_id", "user_id"}))
public class WalletMember {

  @Id
  @Column(nullable = false, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "wallet_id", nullable = false)
  private Wallet wallet;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private MemberRole role;

  protected WalletMember() {}

  public WalletMember(Wallet wallet, User user, MemberRole role) {
    this.id = "wm_" + UUID.randomUUID();
    this.wallet = wallet;
    this.user = user;
    this.role = role;
  }

  public String getId() {
    return id;
  }

  public Wallet getWallet() {
    return wallet;
  }

  public User getUser() {
    return user;
  }

  public MemberRole getRole() {
    return role;
  }
}

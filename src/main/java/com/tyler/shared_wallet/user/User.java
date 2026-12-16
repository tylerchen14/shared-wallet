package com.tyler.shared_wallet.user;

import com.tyler.shared_wallet.base.BaseEntity;
import com.tyler.shared_wallet.user.enums.UserEnums.UserRole;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User extends BaseEntity {

  @Id
  @Column(nullable = false, updatable = false)
  private String id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false, unique = true)
  private String account;

  @Column(name = "password_hash", nullable = false)
  private String passwordHash;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private UserRole role = UserRole.USER;

  @Column(name = "last_login")
  private Instant lastLogin;

  protected User() {}

  public User(String name, String account, String passwordHash, UserRole role) {
    this.id = "user_" + UUID.randomUUID();
    this.name = name;
    this.account = account;
    this.passwordHash = passwordHash;
    this.role = role;
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getAccount() {
    return account;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public UserRole getRole() {
    return role;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setPasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
  }

  public void setRole(UserRole role) {
    this.role = role;
  }
}

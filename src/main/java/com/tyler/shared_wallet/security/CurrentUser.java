package com.tyler.shared_wallet.security;

import com.tyler.shared_wallet.user.User;
import org.springframework.security.core.authority.AuthorityUtils;

public class CurrentUser extends org.springframework.security.core.userdetails.User {

  private final String id;

  public CurrentUser(User user) {
    super(
        user.getAccount(),
        user.getPasswordHash(),
        AuthorityUtils.createAuthorityList("ROLE_" + user.getRole().name()));

    this.id = user.getId();
  }

  public String getId() {
    return id;
  }
}

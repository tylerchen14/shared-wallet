package com.tyler.shared_wallet.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserRepo extends JpaSpecificationExecutor<User>, JpaRepository<User, String> {

  public boolean existsByAccount(String account);

  Optional<User> findByAccount(String account);
}

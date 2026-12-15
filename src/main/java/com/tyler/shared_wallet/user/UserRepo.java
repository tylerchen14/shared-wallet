package com.tyler.shared_wallet.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.tyler.shared_wallet.user.User;

public interface UserRepo extends JpaSpecificationExecutor<User>, JpaRepository<User, String> {
    
    public boolean existsByAccount(String account);
}

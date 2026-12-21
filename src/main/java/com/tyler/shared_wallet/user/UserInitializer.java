package com.tyler.shared_wallet.user;

import com.tyler.shared_wallet.user.dto.UserRequest;
import com.tyler.shared_wallet.user.enums.UserEnums.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class UserInitializer implements ApplicationRunner {

  private static final Logger log = LoggerFactory.getLogger(UserInitializer.class);

  private final UserRepo repo;
  private final UserService service;

  public UserInitializer(UserRepo repo, UserService service) {
    this.repo = repo;
    this.service = service;
  }

  @Override
  public void run(ApplicationArguments args) {

    if (repo.existsByAccount("admin")) {
      return;
    }

    service.create(new UserRequest.CREATE("管理員", "admin", "admin"), UserRole.ADMIN);

    log.info("Default user initialized");
  }
}

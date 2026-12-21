package com.tyler.shared_wallet.user;

import com.tyler.shared_wallet.user.dto.UserRequest;
import com.tyler.shared_wallet.user.dto.UserResponse;
import com.tyler.shared_wallet.user.enums.UserEnums.UserRole;
import jakarta.persistence.criteria.Predicate;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

  private final UserRepo repo;
  private final UserMapper mapper;
  private final PasswordEncoder encoder;

  public UserService(UserRepo repo, UserMapper mapper, PasswordEncoder encoder) {
    this.repo = repo;
    this.mapper = mapper;
    this.encoder = encoder;
  }

  @Transactional(readOnly = true)
  public List<UserResponse> search(UserRequest.SEARCH data) {
    Specification<User> spec =
        (root, query, cb) -> {
          List<Predicate> conditions = new ArrayList<>();

          if (data.id() != null && !data.id().isBlank()) {
            conditions.add(cb.equal(root.get("id"), data.id()));
          }

          if (data.name() != null && !data.name().isBlank()) {
            conditions.add(cb.like(root.get("name"), "%" + data.name() + "%"));
          }

          if (data.account() != null && !data.account().isBlank()) {
            conditions.add(cb.equal(root.get("account"), data.account()));
          }

          if (data.role() != null && !data.role().isBlank()) {
            conditions.add(cb.equal(root.get("role"), data.role()));
          }

          return cb.and(conditions.toArray(Predicate[]::new));
        };

    return repo.findAll(spec).stream().map(mapper::toResponse).toList();
  }

  @Transactional
  public UserResponse create(UserRequest.CREATE data) {
    return create(data, UserRole.USER);
  }

  @Transactional
  public UserResponse create(UserRequest.CREATE data, UserRole role) {

    if (repo.existsByAccount(data.account())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "此帳號已被使用");
    }

    String passwordHash = encoder.encode(data.password());

    User user = new User(data.name(), data.account(), passwordHash, role);

    return mapper.toResponse(repo.save(user));
  }

  @Transactional
  public UserResponse update(String userId, UserRequest.UPDATE data) {

    User user =
        repo.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到此用戶"));

    if (data.name() != null && data.name().isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "名稱不可空白");
    }

    String password = data.password();

    if (password != null) {
      if (password.isBlank() || password.getBytes(StandardCharsets.UTF_8).length > 72) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "密碼不可空白或超過 72 bytes");
      }

      user.setPasswordHash(encoder.encode(password));
    }

    mapper.update(user, data);
    return mapper.toResponse(user);
  }

  @Transactional
  public void delete(String userId) {

    User user =
        repo.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到此用戶"));

    repo.delete(user);
  }
}

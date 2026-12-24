package com.tyler.shared_wallet.wallet;

import com.tyler.shared_wallet.security.CurrentUser;
import com.tyler.shared_wallet.wallet.dto.WalletRequest;
import com.tyler.shared_wallet.wallet.dto.WalletResponse;
import com.tyler.shared_wallet.wallet.dto.WalletSearchResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

  private final WalletService service;

  public WalletController(WalletService service) {
    this.service = service;
  }

  @GetMapping
  public List<WalletSearchResponse> search(
      @ParameterObject @ModelAttribute WalletRequest.SEARCH data) {
    return service.search(null, data);
  }

  @GetMapping("/me")
  public List<WalletSearchResponse> search(@AuthenticationPrincipal CurrentUser currentUser) {

    return service.search(currentUser.getId(), new WalletRequest.SEARCH(null, null));
  }

  @PostMapping
  public WalletResponse create(
      @AuthenticationPrincipal CurrentUser currentUser,
      @Valid @RequestBody WalletRequest.CREATE data) {

    return service.create_batch(currentUser.getId(), data);
  }

  @PostMapping("/{walletId}/members")
  public WalletResponse add_members(
      @AuthenticationPrincipal CurrentUser currentUser,
      @PathVariable("walletId") String walletId,
      @Valid @RequestBody WalletRequest.ADD_MEMBERS data) {
    return service.add_members(currentUser.getId(), walletId, data);
  }

  @PostMapping("/{walletId}/transactions")
  public WalletResponse create_transactions(
      @AuthenticationPrincipal CurrentUser currentUser,
      @RequestBody @NotEmpty List<WalletRequest.@Valid CREATE_TRANSACTION> data,
      @PathVariable("walletId") String walletId) {
    return service.create_transactions(currentUser.getId(), data, walletId);
  }

  @DeleteMapping("/{walletId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void create_transactions(
      @AuthenticationPrincipal CurrentUser currentUser, @PathVariable("walletId") String walletId) {

    service.delete(currentUser.getId(), walletId);
  }

  @PatchMapping("/{walletId}/low-balance-threshold")
  public WalletResponse update_balance_threshold(
      @AuthenticationPrincipal CurrentUser currentUser,
      @PathVariable("walletId") String walletId,
      @Valid @RequestBody WalletRequest.UPDATE_THRESHOLD data) {

    return service.update_balance_threshold(currentUser.getId(), walletId, data);
  }
}

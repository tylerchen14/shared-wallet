package com.tyler.shared_wallet.wallet;

import com.tyler.shared_wallet.wallet.dto.WalletRequest;
import com.tyler.shared_wallet.wallet.dto.WalletResponse;
import com.tyler.shared_wallet.wallet.dto.WalletSearchResponse;

import jakarta.validation.Valid;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

  private final WalletService service;

  public WalletController(WalletService service) {
    this.service = service;
  }

  @GetMapping
  public List<WalletSearchResponse> search(@ParameterObject @ModelAttribute WalletRequest.SEARCH data) {
    return service.search(data);
  }

  @PostMapping
  public WalletResponse create(@Valid @RequestBody WalletRequest.CREATE data) {

    return service.create_batch(data);
  }

  @PostMapping("/{walletId}/transactions")
  public WalletResponse create_transactions(
      @Valid @RequestBody List<WalletRequest.CREATE_TRANSACTION> data,
      @PathVariable("walletId") String walletId) {
    return service.create_transactions(data, walletId);
  }
}

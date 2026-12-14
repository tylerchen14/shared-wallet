package com.tyler.shared_wallet.wallet_transaction;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tyler.shared_wallet.wallet_transaction.dto.WalletTransactionRequest;
import com.tyler.shared_wallet.wallet_transaction.dto.WalletTransactionResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transactions")
public class WalletTransactionController {

  private final WalletTransactionService service;

  public WalletTransactionController(WalletTransactionService service) {
    this.service = service;
  }

  @GetMapping
  public List<WalletTransactionResponse> search(
      @ParameterObject @ModelAttribute WalletTransactionRequest.SEARCH data) {
    return service.search(data);
  }

  @PostMapping("/{transactionId}/reversals")
  public WalletTransactionResponse reverse(@PathVariable("transactionId") String transactionId) {
    return service.reverse(transactionId);
  }

  @PatchMapping("/{transactionId}")
  public WalletTransactionResponse update(
      @PathVariable("transactionId") String transactionId,
      @Valid @RequestBody WalletTransactionRequest.UPDATE data) {
    return service.update(transactionId, data);
  }
}

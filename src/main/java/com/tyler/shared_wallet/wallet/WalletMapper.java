package com.tyler.shared_wallet.wallet;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.tyler.shared_wallet.wallet.dto.WalletResponse;
import com.tyler.shared_wallet.wallet_transaction.WalletTransactionMapper;
import com.tyler.shared_wallet.wallet_transaction.dto.WalletTransactionResponse;

@Mapper(componentModel = "spring", uses = WalletTransactionMapper.class)
public interface WalletMapper {

  WalletResponse toResponse(Wallet wallet);

  @Mapping(target = "transactions", source = "transactions")
  WalletResponse toResponse(Wallet wallet, List<WalletTransactionResponse> transactions);
}

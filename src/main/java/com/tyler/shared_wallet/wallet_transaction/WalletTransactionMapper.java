package com.tyler.shared_wallet.wallet_transaction;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.tyler.shared_wallet.wallet_transaction.dto.WalletTransactionRequest;
import com.tyler.shared_wallet.wallet_transaction.dto.WalletTransactionResponse;

@Mapper(componentModel = "spring")
public interface WalletTransactionMapper {

  @Mapping(target = "reversalOfId", source = "reversalOf.id")
  WalletTransactionResponse toResponse(WalletTransaction transaction);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  void update(@MappingTarget WalletTransaction transaction, WalletTransactionRequest.UPDATE data);
}

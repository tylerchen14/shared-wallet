package com.tyler.shared_wallet.wallet.member;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.tyler.shared_wallet.wallet.member.enums.WalletMemberEnums.MemberRole;

public interface WalletMemberRepo
    extends JpaSpecificationExecutor<WalletMember>, JpaRepository<WalletMember, String> {

  boolean existsByWallet_IdAndUser_IdAndRole(String walletId, String userId, MemberRole role);

  boolean existsByWallet_IdAndUser_Id(String walletId, String userId);

  List<WalletMember> findAllByWallet_Id(String walletId);
}

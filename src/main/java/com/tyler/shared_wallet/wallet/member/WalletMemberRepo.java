package com.tyler.shared_wallet.wallet.member;

import com.tyler.shared_wallet.wallet.member.enums.WalletMemberEnums.MemberRole;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WalletMemberRepo
    extends JpaSpecificationExecutor<WalletMember>, JpaRepository<WalletMember, String> {

  boolean existsByWallet_IdAndUser_IdAndRole(String walletId, String userId, MemberRole role);

  boolean existsByWallet_IdAndUser_Id(String walletId, String userId);

  Optional<WalletMember> findByWallet_IdAndUser_Id(String walletId, String userId);

  List<WalletMember> findAllByWallet_Id(String walletId);

}

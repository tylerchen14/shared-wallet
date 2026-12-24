package com.tyler.shared_wallet.outbox;

import com.tyler.shared_wallet.outbox.enums.OutboxEnums.OutboxStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxRepo extends JpaRepository<OutboxEvent, String> {

  List<OutboxEvent> findTop100ByStatusOrderByCreatedAtAsc(OutboxStatus status);
}

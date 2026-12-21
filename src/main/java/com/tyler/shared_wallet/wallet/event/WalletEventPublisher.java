package com.tyler.shared_wallet.wallet.event;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class WalletEventPublisher {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(WalletLowBalanceEvent event){
        System.out.println(event);
    }
    
}

package com.fikerjadid.example.exception_handling.tms.listener;

import com.fikerjadid.example.exception_handling.tms.event.TerminalRegisteredEvent;
import com.fikerjadid.example.exception_handling.tms.service.TmsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
@RequiredArgsConstructor
public class TmsEventListener {

    private TmsService tmsService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_ROLLBACK)
    public void onTerminalRegisteredEvent(TerminalRegisteredEvent event) {
        tmsService.rollback(event.getTerminalId());
    }
}

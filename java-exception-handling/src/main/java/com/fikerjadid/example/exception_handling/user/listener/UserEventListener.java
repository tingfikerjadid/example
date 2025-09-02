package com.fikerjadid.example.exception_handling.user.listener;

import com.fikerjadid.example.exception_handling.user.event.UserCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
@Slf4j
public class UserEventListener {


    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onUserCreatedEvent(UserCreatedEvent event) {
        log.info("Sending notification:  User created with username: {}", event.getUsername());
        // Here you can add logic to send notification to notification service
    }
}

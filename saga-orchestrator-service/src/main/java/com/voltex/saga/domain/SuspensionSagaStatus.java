package com.voltex.saga.domain;

public enum SuspensionSagaStatus {
    STARTED,
    AWAITING_NOTIFICATION,     // First notify the user 'Hey your power is being cut' / 'Hey it is restored'
    NOTIFICATION_SENT,
    AWAITING_SUSPENSION,       // Send command to suspension-service
    SUSPENSION_COMPLETED,
    SUSPENSION_FAILED,
    COMPLETED,
    FAILED
}

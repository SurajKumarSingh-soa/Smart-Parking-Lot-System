package com.smartparking.enums;

/**
 * Represents the status of a parking ticket (i.e., a parking session).
 *
 * ACTIVE    → the vehicle is still parked; the session is ongoing
 * COMPLETED → the vehicle has exited and the fee has been paid
 */
public enum TransactionStatus {
    ACTIVE,
    COMPLETED
}

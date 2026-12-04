package com.declanhurneytransport.payment.entity;
public enum PaymentStatus {
    PENDING,
    AUTHORISED,
    CAPTURED,
    PROCESSING,
    COMPLETED,
    FAILED,
    CANCELLED,
    REFUNDED,
    PARTIALLY_REFUNDED
}
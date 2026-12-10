package com.aquashare.enums;

public enum BookingStatus {
    PENDING,
    ACCEPTED,
    DRIVER_ASSIGNED,
    DISPATCHED,
    IN_TRANSIT,
    ARRIVED,
    DELIVERED,
    REJECTED,
    CANCELLED,
    DELIVERY_FAILED;

    public boolean canTransitionTo(BookingStatus target) {
        return switch (this) {
            case PENDING -> target == ACCEPTED || target == REJECTED || target == CANCELLED;
            case ACCEPTED -> target == DRIVER_ASSIGNED || target == CANCELLED;
            case DRIVER_ASSIGNED -> target == DISPATCHED || target == CANCELLED;
            case DISPATCHED -> target == IN_TRANSIT || target == DELIVERY_FAILED;
            case IN_TRANSIT -> target == ARRIVED || target == DELIVERY_FAILED;
            case ARRIVED -> target == DELIVERED || target == DELIVERY_FAILED;
            case DELIVERED, REJECTED, CANCELLED, DELIVERY_FAILED -> false;
        };
    }
}

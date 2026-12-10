package com.aquashare;

import com.aquashare.entity.Apartment;
import com.aquashare.entity.SharedOrder;
import com.aquashare.entity.SharedOrderParticipant;
import com.aquashare.enums.BookingStatus;
import com.aquashare.service.SharedOrderService;
import com.aquashare.util.GeoUtils;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SharedOrderAndGeoUnitTest {

    @Test
    void haversineCalculatesHyderabadDistanceAccurately() {
        // Jubilee Hills to Gachibowli ~6.2 km
        double km = GeoUtils.haversineKm(17.4326, 78.4071, 17.4401, 78.3489);
        assertTrue(km > 5.0 && km < 8.0, "Expected ~6.2 km, got " + km);
    }

    @Test
    void bookingStatusLifecycleEnforcesValidTransitions() {
        assertTrue(BookingStatus.PENDING.canTransitionTo(BookingStatus.ACCEPTED));
        assertTrue(BookingStatus.ACCEPTED.canTransitionTo(BookingStatus.DRIVER_ASSIGNED));
        assertTrue(BookingStatus.ARRIVED.canTransitionTo(BookingStatus.DELIVERED));

        assertFalse(BookingStatus.PENDING.canTransitionTo(BookingStatus.DELIVERED));
        assertFalse(BookingStatus.DELIVERED.canTransitionTo(BookingStatus.CANCELLED));
        assertFalse(BookingStatus.CANCELLED.canTransitionTo(BookingStatus.ACCEPTED));
    }

    @Test
    void sharedOrderDistributesCostProportionallyAndReconcilesExactTotal() {
        SharedOrderService service = new SharedOrderService(
                null, null, null, null, null, null, null, null, null, null, null);

        SharedOrder order = new SharedOrder();
        order.setEstimatedTotalCost(new BigDecimal("2000.00"));

        Apartment a1 = new Apartment(); a1.setId(1L);
        Apartment a2 = new Apartment(); a2.setId(2L);
        Apartment a3 = new Apartment(); a3.setId(3L);

        SharedOrderParticipant p1 = new SharedOrderParticipant(); p1.setApartment(a1); p1.setRequestedLitres(3000);
        SharedOrderParticipant p2 = new SharedOrderParticipant(); p2.setApartment(a2); p2.setRequestedLitres(4000);
        SharedOrderParticipant p3 = new SharedOrderParticipant(); p3.setApartment(a3); p3.setRequestedLitres(3000);
        order.setParticipants(List.of(p1, p2, p3));

        service.recalculateCosts(order);

        assertEquals(10000, order.getTotalRequestedLitres());
        assertEquals(10000, order.getRecommendedCapacityLitres());
        assertEquals(new BigDecimal("600.00"), p1.getCalculatedCost());
        assertEquals(new BigDecimal("800.00"), p2.getCalculatedCost());
        assertEquals(new BigDecimal("600.00"), p3.getCalculatedCost());

        BigDecimal sum = p1.getCalculatedCost().add(p2.getCalculatedCost()).add(p3.getCalculatedCost());
        assertEquals(0, order.getEstimatedTotalCost().compareTo(sum));
    }
}

package com.aquashare.service;

import com.aquashare.dto.request.BookingRequests.UpdateDriverLocationRequest;
import com.aquashare.dto.response.BookingResponses.BookingDto;
import com.aquashare.dto.response.BookingResponses.DriverDto;
import com.aquashare.entity.Driver;
import com.aquashare.entity.TankerBooking;
import com.aquashare.exception.BadRequestException;
import com.aquashare.exception.ForbiddenException;
import com.aquashare.exception.ResourceNotFoundException;
import com.aquashare.repository.DriverRepository;
import com.aquashare.repository.TankerBookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class DriverService {

    private final DriverRepository driverRepository;
    private final TankerBookingRepository bookingRepository;
    private final AccessControlService accessControlService;
    private final TankerBookingService bookingService;
    private final SupplierService supplierService;

    public DriverService(DriverRepository driverRepository,
                         TankerBookingRepository bookingRepository,
                         AccessControlService accessControlService,
                         TankerBookingService bookingService,
                         SupplierService supplierService) {
        this.driverRepository = driverRepository;
        this.bookingRepository = bookingRepository;
        this.accessControlService = accessControlService;
        this.bookingService = bookingService;
        this.supplierService = supplierService;
    }

    @Transactional(readOnly = true)
    public DriverDto getMyProfile() {
        return supplierService.toDriverDto(accessControlService.requireCurrentDriver());
    }

    @Transactional(readOnly = true)
    public List<BookingDto> getAssignedDeliveries() {
        Driver driver = accessControlService.requireCurrentDriver();
        return bookingRepository.findByDriverIdOrderByScheduledDeliveryTimeAsc(driver.getId())
                .stream()
                .map(bookingService::toDto)
                .toList();
    }

    @Transactional
    public DriverDto updateLocation(Long bookingId, UpdateDriverLocationRequest req) {
        Driver driver = accessControlService.requireCurrentDriver();
        TankerBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getDriver() == null || !booking.getDriver().getId().equals(driver.getId())) {
            throw new ForbiddenException("Cannot update location for an unassigned delivery");
        }
        String src = req.locationSource().trim().toUpperCase();
        if (!src.equals("GPS") && !src.equals("SIMULATED")) {
            throw new BadRequestException("locationSource must be GPS or SIMULATED");
        }

        driver.setCurrentLatitude(req.latitude());
        driver.setCurrentLongitude(req.longitude());
        driver.setLocationSource(src);
        driver.setLastLocationAt(Instant.now());
        return supplierService.toDriverDto(driverRepository.save(driver));
    }
}

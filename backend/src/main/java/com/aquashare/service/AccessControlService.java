package com.aquashare.service;

import com.aquashare.entity.Apartment;
import com.aquashare.entity.Driver;
import com.aquashare.entity.TankerSupplier;
import com.aquashare.enums.RoleName;
import com.aquashare.exception.ForbiddenException;
import com.aquashare.exception.ResourceNotFoundException;
import com.aquashare.repository.ApartmentRepository;
import com.aquashare.repository.ApartmentResidentRepository;
import com.aquashare.repository.DriverRepository;
import com.aquashare.repository.TankerSupplierRepository;
import com.aquashare.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccessControlService {

    private final SecurityUtils securityUtils;
    private final ApartmentRepository apartmentRepository;
    private final ApartmentResidentRepository residentRepository;
    private final TankerSupplierRepository supplierRepository;
    private final DriverRepository driverRepository;

    public AccessControlService(SecurityUtils securityUtils,
                                ApartmentRepository apartmentRepository,
                                ApartmentResidentRepository residentRepository,
                                TankerSupplierRepository supplierRepository,
                                DriverRepository driverRepository) {
        this.securityUtils = securityUtils;
        this.apartmentRepository = apartmentRepository;
        this.residentRepository = residentRepository;
        this.supplierRepository = supplierRepository;
        this.driverRepository = driverRepository;
    }

    @Transactional(readOnly = true)
    public Apartment requireApartmentManagerOrAdmin(Long apartmentId) {
        Apartment apt = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Apartment not found"));
        if (securityUtils.hasRole(RoleName.ADMIN.name())) {
            return apt;
        }
        Long currentUserId = securityUtils.getCurrentUserId();
        if (!apt.getManager().getId().equals(currentUserId)) {
            throw new ForbiddenException("Access denied: you do not manage this apartment");
        }
        return apt;
    }

    @Transactional(readOnly = true)
    public Apartment requireApartmentMemberOrAdmin(Long apartmentId) {
        Apartment apt = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Apartment not found"));
        if (securityUtils.hasRole(RoleName.ADMIN.name())) {
            return apt;
        }
        Long currentUserId = securityUtils.getCurrentUserId();
        if (apt.getManager().getId().equals(currentUserId)) {
            return apt;
        }
        boolean isResident = residentRepository.findByUserId(currentUserId)
                .map(r -> r.getApartment().getId().equals(apartmentId))
                .orElse(false);
        if (!isResident) {
            throw new ForbiddenException("Access denied: cross-apartment data access is forbidden");
        }
        return apt;
    }

    @Transactional(readOnly = true)
    public TankerSupplier requireCurrentSupplier() {
        Long currentUserId = securityUtils.getCurrentUserId();
        return supplierRepository.findByUserId(currentUserId)
                .orElseThrow(() -> new ForbiddenException("Tanker supplier profile not found for current user"));
    }

    @Transactional(readOnly = true)
    public Driver requireCurrentDriver() {
        Long currentUserId = securityUtils.getCurrentUserId();
        return driverRepository.findByUserId(currentUserId)
                .orElseThrow(() -> new ForbiddenException("Driver profile not found for current user"));
    }
}

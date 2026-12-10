package com.aquashare.entity;

import com.aquashare.enums.ApprovalStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tanker_suppliers")
public class TankerSupplier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "business_name", nullable = false, length = 150)
    private String businessName;

    @Column(name = "license_number", nullable = false, unique = true, length = 80)
    private String licenseNumber;

    @Column(name = "gst_number", length = 40)
    private String gstNumber;

    @Column(nullable = false, length = 300)
    private String address;

    @Column(name = "service_areas", nullable = false, length = 500)
    private String serviceAreas;

    @Column(nullable = false, precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "base_price_per_1000l", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePricePer1000l = new BigDecimal("400.00");

    @Column(name = "emergency_surcharge_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal emergencySurchargePct = new BigDecimal("20.00");

    @Column(name = "avg_delivery_minutes", nullable = false)
    private int avgDeliveryMinutes = 120;

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal rating = new BigDecimal("4.50");

    @Column(name = "total_ratings", nullable = false)
    private int totalRatings = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false, length = 30)
    private ApprovalStatus approvalStatus = ApprovalStatus.PENDING;

    @Column(nullable = false)
    private boolean available = true;

    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL)
    private List<Tanker> tankers = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }
    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    public String getGstNumber() { return gstNumber; }
    public void setGstNumber(String gstNumber) { this.gstNumber = gstNumber; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getServiceAreas() { return serviceAreas; }
    public void setServiceAreas(String serviceAreas) { this.serviceAreas = serviceAreas; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public BigDecimal getBasePricePer1000l() { return basePricePer1000l; }
    public void setBasePricePer1000l(BigDecimal basePricePer1000l) { this.basePricePer1000l = basePricePer1000l; }
    public BigDecimal getEmergencySurchargePct() { return emergencySurchargePct; }
    public void setEmergencySurchargePct(BigDecimal emergencySurchargePct) { this.emergencySurchargePct = emergencySurchargePct; }
    public int getAvgDeliveryMinutes() { return avgDeliveryMinutes; }
    public void setAvgDeliveryMinutes(int avgDeliveryMinutes) { this.avgDeliveryMinutes = avgDeliveryMinutes; }
    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal rating) { this.rating = rating; }
    public int getTotalRatings() { return totalRatings; }
    public void setTotalRatings(int totalRatings) { this.totalRatings = totalRatings; }
    public ApprovalStatus getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(ApprovalStatus approvalStatus) { this.approvalStatus = approvalStatus; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public List<Tanker> getTankers() { return tankers; }
    public void setTankers(List<Tanker> tankers) { this.tankers = tankers; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}

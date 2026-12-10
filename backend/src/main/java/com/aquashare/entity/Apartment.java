package com.aquashare.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "apartments")
public class Apartment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 300)
    private String address;

    @Column(nullable = false, length = 80)
    private String city = "Hyderabad";

    @Column(nullable = false, length = 15)
    private String pincode;

    @Column(nullable = false, precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "total_blocks", nullable = false)
    private int totalBlocks = 1;

    @Column(name = "total_flats", nullable = false)
    private int totalFlats = 1;

    @Column(name = "resident_count", nullable = false)
    private int residentCount = 1;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "manager_id", nullable = false)
    private User manager;

    @Column(name = "monthly_water_charge_per_flat", nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyWaterChargePerFlat = BigDecimal.ZERO;

    @OneToMany(mappedBy = "apartment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ApartmentBlock> blocks = new ArrayList<>();

    @OneToMany(mappedBy = "apartment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WaterTank> waterTanks = new ArrayList<>();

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
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public int getTotalBlocks() { return totalBlocks; }
    public void setTotalBlocks(int totalBlocks) { this.totalBlocks = totalBlocks; }
    public int getTotalFlats() { return totalFlats; }
    public void setTotalFlats(int totalFlats) { this.totalFlats = totalFlats; }
    public int getResidentCount() { return residentCount; }
    public void setResidentCount(int residentCount) { this.residentCount = residentCount; }
    public User getManager() { return manager; }
    public void setManager(User manager) { this.manager = manager; }
    public BigDecimal getMonthlyWaterChargePerFlat() { return monthlyWaterChargePerFlat; }
    public void setMonthlyWaterChargePerFlat(BigDecimal monthlyWaterChargePerFlat) { this.monthlyWaterChargePerFlat = monthlyWaterChargePerFlat; }
    public List<ApartmentBlock> getBlocks() { return blocks; }
    public void setBlocks(List<ApartmentBlock> blocks) { this.blocks = blocks; }
    public List<WaterTank> getWaterTanks() { return waterTanks; }
    public void setWaterTanks(List<WaterTank> waterTanks) { this.waterTanks = waterTanks; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}

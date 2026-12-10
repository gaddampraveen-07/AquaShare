package com.aquashare.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "apartment_blocks")
public class ApartmentBlock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;

    @Column(name = "block_name", nullable = false, length = 60)
    private String blockName;

    @Column(name = "total_floors", nullable = false)
    private int totalFloors = 1;

    @Column(name = "total_flats", nullable = false)
    private int totalFlats = 1;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Apartment getApartment() { return apartment; }
    public void setApartment(Apartment apartment) { this.apartment = apartment; }
    public String getBlockName() { return blockName; }
    public void setBlockName(String blockName) { this.blockName = blockName; }
    public int getTotalFloors() { return totalFloors; }
    public void setTotalFloors(int totalFloors) { this.totalFloors = totalFloors; }
    public int getTotalFlats() { return totalFlats; }
    public void setTotalFlats(int totalFlats) { this.totalFlats = totalFlats; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}

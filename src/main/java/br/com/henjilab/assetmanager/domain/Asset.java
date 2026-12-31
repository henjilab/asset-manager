package br.com.henjilab.assetmanager.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Getter
@Setter
@Entity
@EntityListeners(AuditingEntityListener.class)
public class Asset {
    @Id
    @GeneratedValue
    private Long id;
    @Column(unique = true, length = 6)
    private String assetTag;
    private String category;
    private String brand;
    private String model;
    private String location;
    private String owner;
    @Column(length = 1000)
    private String notes;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false, length = 100)
    private String createdBy;

    @LastModifiedBy
    @Column(name = "updated_by", length = 100)
    private String updatedBy;


    public Asset(String assetTag, String category, String brand, String model, String location, String owner, String notes) {
        this.assetTag = assetTag;
        this.category = category;
        this.brand = brand;
        this.model = model;
        this.location = location;
        this.owner = owner;
        this.notes = notes;
    }

    public Asset() {
    }
}

package br.com.henjilab.assetmanager;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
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

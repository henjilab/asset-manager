package br.com.henjilab.assetmanager;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Asset {
    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "assetTag is required")
    @Pattern(regexp = "\\d{6}", message = "assetTag must have exactly 6 digits")
    private String assetTag;

    @NotBlank(message = "category is required")
    private String category;

    @NotBlank(message = "brand is required")
    private String brand;

    @NotBlank(message = "model is required")
    private String model;

    @NotBlank(message = "location is required")
    private String location;

    @NotBlank(message = "owner is required")
    private String owner;

    public Asset(String assetTag, String category, String brand, String model, String location, String owner) {
        this.assetTag = assetTag;
        this.category = category;
        this.brand = brand;
        this.model = model;
        this.location = location;
        this.owner = owner;
    }

    public Asset() {
    }
}

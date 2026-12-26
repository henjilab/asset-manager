package br.com.henjilab.assetmanager.controller;

import br.com.henjilab.assetmanager.Asset;
import br.com.henjilab.assetmanager.exception.AssetNotFoundException;
import br.com.henjilab.assetmanager.repository.AssetRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/assets")
public class AssetController {
    private final AssetRepository repository;

    public AssetController(AssetRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public Asset create(@RequestBody @Valid Asset asset) {
        return repository.save(asset);
    }

    @GetMapping
    public List<Asset> list() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Asset findById(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new AssetNotFoundException(id));
    }

    @PatchMapping("/{id}")
    public Asset update(@PathVariable Long id, @RequestBody Asset data) {
        Asset currentAsset = repository.findById(id)
                .orElseThrow(() -> new AssetNotFoundException(id));
        if(data.getAssetTag() != null) {
            currentAsset.setAssetTag(data.getAssetTag());
        }
        if(data.getCategory() != null) {
            currentAsset.setCategory(data.getCategory());
        }
        if(data.getBrand() != null) {
            currentAsset.setBrand(data.getBrand());
        }
        if(data.getModel() != null) {
            currentAsset.setModel(data.getModel());
        }
        if(data.getLocation() != null) {
            currentAsset.setLocation(data.getLocation());
        }
        if(data.getOwner() != null) {
            currentAsset.setOwner(data.getOwner());
        }
        return repository.save(currentAsset);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repository.deleteById(id);
    }
}

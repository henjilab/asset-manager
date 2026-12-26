package br.com.henjilab.assetmanager.service;

import br.com.henjilab.assetmanager.Asset;
import br.com.henjilab.assetmanager.exception.AssetNotFoundException;
import br.com.henjilab.assetmanager.repository.AssetRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Service
public class AssetService {

    private final AssetRepository repository;

    public AssetService(AssetRepository repository) {
        this.repository = repository;
    }

    public Asset create(Asset asset) {
        return repository.save(asset);
    }

    public List<Asset> list() {
        return repository.findAll();
    }

    public Asset findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new AssetNotFoundException(id));
    }

    public Asset update(Long id, Asset data) {
        Asset currentAsset = findById(id);

        if (data.getAssetTag() != null) {
            currentAsset.setAssetTag(data.getAssetTag());
        }
        if (data.getCategory() != null) {
            currentAsset.setCategory(data.getCategory());
        }
        if (data.getBrand() != null) {
            currentAsset.setBrand(data.getBrand());
        }
        if (data.getModel() != null) {
            currentAsset.setModel(data.getModel());
        }
        if (data.getLocation() != null) {
            currentAsset.setLocation(data.getLocation());
        }
        if (data.getOwner() != null) {
            currentAsset.setOwner(data.getOwner());
        }
        return repository.save(currentAsset);
    }

    public void delete(Long id) {

        repository.deleteById(id);

    }
}

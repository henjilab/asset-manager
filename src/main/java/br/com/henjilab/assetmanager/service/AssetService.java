package br.com.henjilab.assetmanager.service;

import br.com.henjilab.assetmanager.Asset;
import br.com.henjilab.assetmanager.dto.AssetRequest;
import br.com.henjilab.assetmanager.dto.AssetResponse;
import br.com.henjilab.assetmanager.dto.AssetUpdateRequest;
import br.com.henjilab.assetmanager.exception.AssetNotFoundException;
import br.com.henjilab.assetmanager.repository.AssetRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssetService {

    private final AssetRepository repository;

    public AssetService(AssetRepository repository) {
        this.repository = repository;
    }

    public AssetResponse create(AssetRequest request) {
        Asset asset = new Asset(
                request.assetTag(),
                request.category(),
                request.brand(),
                request.model(),
                request.location(),
                request.owner()
        );
        return AssetResponse.from(repository.save(asset));
    }

    public List<AssetResponse> list() {
        return repository.findAll().stream()
                .map(AssetResponse::from)
                .toList();
    }

    public AssetResponse findById(Long id) {
        return AssetResponse.from(findAsset(id));
    }

    private Asset findAsset(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new AssetNotFoundException(id));
    }

    public AssetResponse update(Long id, AssetUpdateRequest request) {
        Asset currentAsset = findAsset(id);

        if (request.assetTag() != null) {
            currentAsset.setAssetTag(request.assetTag());
        }
        if (request.category() != null) {
            currentAsset.setCategory(request.category());
        }
        if (request.brand() != null) {
            currentAsset.setBrand(request.brand());
        }
        if (request.model() != null) {
            currentAsset.setModel(request.model());
        }
        if (request.location() != null) {
            currentAsset.setLocation(request.location());
        }
        if (request.owner() != null) {
            currentAsset.setOwner(request.owner());
        }
        return AssetResponse.from(repository.save(currentAsset));
    }

    public void delete(Long id) {

        repository.deleteById(id);

    }
}

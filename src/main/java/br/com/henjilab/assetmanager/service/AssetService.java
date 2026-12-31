package br.com.henjilab.assetmanager.service;

import br.com.henjilab.assetmanager.Asset;
import br.com.henjilab.assetmanager.config.RabbitMqConfig;
import br.com.henjilab.assetmanager.dto.AssetRequest;
import br.com.henjilab.assetmanager.dto.AssetResponse;
import br.com.henjilab.assetmanager.dto.AssetUpdateRequest;
import br.com.henjilab.assetmanager.exception.AssetNotFoundException;
import br.com.henjilab.assetmanager.messaging.AssetCreatedEvent;
import br.com.henjilab.assetmanager.repository.AssetRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AssetService {

    private final AssetRepository repository;
    private final RabbitTemplate rabbitTemplate;

    public AssetService(AssetRepository repository, RabbitTemplate rabbitTemplate) {
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public AssetResponse create(AssetRequest request) {
        Asset asset = new Asset(
                request.assetTag(),
                request.category(),
                request.brand(),
                request.model(),
                request.location(),
                request.owner(),
                request.notes()
        );
        Asset savedAsset = repository.save(asset);

        rabbitTemplate.convertAndSend(
                RabbitMqConfig.EXCHANGE,
                RabbitMqConfig.ROUTING_KEY,
                new AssetCreatedEvent(savedAsset.getId(), savedAsset.getAssetTag(), Instant.now())
        );

        return AssetResponse.from(savedAsset);
    }

    public Page<AssetResponse> list(String category, String location, Pageable pageable) {
        Specification<Asset> specification = Specification.unrestricted();

        if (category != null && !category.isBlank()) {
            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.equal(
                                    criteriaBuilder.lower(root.get("category")), category.toLowerCase())
            );
        }

        if (location != null && !location.isBlank()) {
            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.equal(
                                    criteriaBuilder.lower(root.get("location")),
                                    location.toLowerCase()
                            )
            );
        }

        return repository.findAll(specification, pageable)
                .map(AssetResponse::from);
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
        if (request.notes() != null) {
            currentAsset.setNotes(request.notes());
        }
        return AssetResponse.from(repository.save(currentAsset));
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}

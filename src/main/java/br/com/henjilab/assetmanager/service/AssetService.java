package br.com.henjilab.assetmanager.service;

import br.com.henjilab.assetmanager.config.RabbitMqConfig;
import br.com.henjilab.assetmanager.domain.Asset;
import br.com.henjilab.assetmanager.domain.AssetHistory;
import br.com.henjilab.assetmanager.dto.AssetHistoryResponse;
import br.com.henjilab.assetmanager.dto.AssetRequest;
import br.com.henjilab.assetmanager.dto.AssetResponse;
import br.com.henjilab.assetmanager.dto.AssetUpdateRequest;
import br.com.henjilab.assetmanager.exception.AssetNotFoundException;
import br.com.henjilab.assetmanager.messaging.AssetCreatedEvent;
import br.com.henjilab.assetmanager.repository.AssetHistoryRepository;
import br.com.henjilab.assetmanager.repository.AssetRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Service
@Transactional
public class AssetService {

    private final AssetRepository repository;
    private final RabbitTemplate rabbitTemplate;
    private final AssetHistoryRepository assetHistoryRepository;

    public AssetService(AssetRepository repository, RabbitTemplate rabbitTemplate, AssetHistoryRepository assetHistoryRepository) {
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
        this.assetHistoryRepository = assetHistoryRepository;
    }

    private String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        return authentication.getName();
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

        recordChange(savedAsset.getId(), "created", null, snapshot(savedAsset), currentUsername());

        rabbitTemplate.convertAndSend(
                RabbitMqConfig.EXCHANGE,
                RabbitMqConfig.ROUTING_KEY,
                new AssetCreatedEvent(savedAsset.getId(), savedAsset.getAssetTag(), Instant.now())
        );

        return AssetResponse.from(savedAsset);
    }

    @Transactional(readOnly = true)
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

    @Transactional(readOnly = true)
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
            recordChange(currentAsset.getId(), "assetTag", currentAsset.getAssetTag(), request.assetTag(), currentUsername());
            currentAsset.setAssetTag(request.assetTag());
        }
        if (request.category() != null) {
            recordChange(currentAsset.getId(), "category", currentAsset.getCategory(), request.category(), currentUsername());
            currentAsset.setCategory(request.category());
        }
        if (request.brand() != null) {
            recordChange(currentAsset.getId(), "brand", currentAsset.getBrand(), request.brand(), currentUsername());
            currentAsset.setBrand(request.brand());
        }
        if (request.model() != null) {
            recordChange(currentAsset.getId(), "model", currentAsset.getModel(), request.model(), currentUsername());
            currentAsset.setModel(request.model());
        }
        if (request.location() != null) {
            recordChange(currentAsset.getId(), "location", currentAsset.getLocation(), request.location(), currentUsername());
            currentAsset.setLocation(request.location());
        }
        if (request.owner() != null) {
            recordChange(currentAsset.getId(), "owner", currentAsset.getOwner(), request.owner(), currentUsername());
            currentAsset.setOwner(request.owner());
        }
        if (request.notes() != null) {
            recordChange(currentAsset.getId(), "notes", currentAsset.getNotes(), request.notes(), currentUsername());
            currentAsset.setNotes(request.notes());
        }
        return AssetResponse.from(repository.save(currentAsset));
    }

    public void delete(Long id) {
        Asset deletable = findAsset(id);
        recordChange(id, "deleted", snapshot(deletable), null, currentUsername());
        repository.delete(deletable);
    }

    private void recordChange(Long assetId, String fieldName, String oldValue, String newValue, String changedBy) {
        if (Objects.equals(oldValue, newValue)) {
            return;
        }
        assetHistoryRepository.save(new AssetHistory(
                null, assetId, fieldName, oldValue, newValue, changedBy, Instant.now()));
    }

    @Transactional(readOnly = true)
    public Page<AssetHistoryResponse> history(Long assetId, Pageable pageable) {
        Page<AssetHistory> history = assetHistoryRepository.findByAssetIdOrderByChangedAtDesc(assetId, pageable);

        if (history.getTotalElements() == 0 && !repository.existsById(assetId)) {
            throw new AssetNotFoundException(assetId);
        }

        return history.map(AssetHistoryResponse::from);
    }

    private String snapshot(Asset asset) {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("assetTag", asset.getAssetTag());
        fields.put("category", asset.getCategory());
        fields.put("brand", asset.getBrand());
        fields.put("model", asset.getModel());
        fields.put("location", asset.getLocation());
        fields.put("owner", asset.getOwner());
        fields.put("notes", asset.getNotes());

        return new ObjectMapper().writeValueAsString(fields);
    }
}

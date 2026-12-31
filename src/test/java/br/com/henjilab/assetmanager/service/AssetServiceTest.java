package br.com.henjilab.assetmanager.service;

import br.com.henjilab.assetmanager.config.RabbitMqConfig;
import br.com.henjilab.assetmanager.domain.Asset;
import br.com.henjilab.assetmanager.domain.AssetHistory;
import br.com.henjilab.assetmanager.dto.AssetRequest;
import br.com.henjilab.assetmanager.dto.AssetResponse;
import br.com.henjilab.assetmanager.dto.AssetUpdateRequest;
import br.com.henjilab.assetmanager.exception.AssetNotFoundException;
import br.com.henjilab.assetmanager.messaging.AssetCreatedEvent;
import br.com.henjilab.assetmanager.repository.AssetHistoryRepository;
import br.com.henjilab.assetmanager.repository.AssetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssetServiceTest {

    @Mock
    private AssetRepository repository;

    @Mock
    private AssetHistoryRepository assetHistoryRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private AssetService service;

    @Test
    void findByIdShouldThrowWhenAssetDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(AssetNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void createShouldReturnAssetResponseWithSavedData() {
        AssetRequest request = new AssetRequest("077990", "Notebook", "Dell", "Pro 16", "TI", "owner.user", "Screen has a small scratch");
        Asset saved = new Asset("077990", "Notebook", "Dell", "Pro 16", "TI", "owner.user", "Screen has a small scratch");

        when(repository.save(any(Asset.class))).thenReturn(saved);

        AssetResponse response = service.create(request);
        assertEquals("077990", response.assetTag());
        assertEquals("Notebook", response.category());
        assertEquals("owner.user", response.owner());

        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMqConfig.EXCHANGE),
                eq(RabbitMqConfig.ROUTING_KEY),
                any(AssetCreatedEvent.class)
        );
    }

    @Test
    void updateShouldChangeOnlyProvidedFields() {
        Asset existing = new Asset("077990", "Notebook", "Dell", "Pro 16", "TI", "owner.user", "Screen has a small scratch");
        AssetUpdateRequest request = new AssetUpdateRequest(null, null, null, null, "Financeiro", null, null);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Asset.class))).thenReturn(existing);

        AssetResponse response = service.update(1L, request);

        assertEquals("Financeiro", response.location());
        assertEquals("Notebook", response.category());
        assertEquals("owner.user", response.owner());
        verify(assetHistoryRepository).save(any(AssetHistory.class));
    }

    @Test
    void listShouldReturnPagedAssetsFromRepository() {
        Asset asset = new Asset("077990", "Notebook", "Dell", "Pro 16", "TI", "owner.user", "Screen has a small scratch");
        Page<Asset> page = new PageImpl<>(List.of(asset), PageRequest.of(0, 2), 7);

        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        Page<AssetResponse> response = service.list("Notebook", null, PageRequest.of(0, 2));

        assertEquals(1, response.getContent().size());
        assertEquals("077990", response.getContent().getFirst().assetTag());
        assertEquals(7, response.getTotalElements());
    }

}

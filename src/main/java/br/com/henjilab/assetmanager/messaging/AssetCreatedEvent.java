package br.com.henjilab.assetmanager.messaging;

import java.time.Instant;

public record AssetCreatedEvent(Long assetId, String assetTag, Instant occurredAt) {
}

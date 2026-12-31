package br.com.henjilab.assetmanager.dto;

import br.com.henjilab.assetmanager.domain.AssetHistory;

import java.time.Instant;

public record AssetHistoryResponse(
        Long id,
        Long assetId,
        String fieldName,
        String oldValue,
        String newValue,
        String changedBy,
        Instant changedAt
) {
    public static AssetHistoryResponse from(AssetHistory history) {
        return new AssetHistoryResponse(
                history.getId(),
                history.getAssetId(),
                history.getFieldName(),
                history.getOldValue(),
                history.getNewValue(),
                history.getChangedBy(),
                history.getChangedAt()
        );
    }
}

package br.com.henjilab.assetmanager.messaging;

import br.com.henjilab.assetmanager.config.RabbitMqConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;


@Component
public class AssetCreatedNotificationListener {
    private static final Logger log = LoggerFactory.getLogger(AssetCreatedNotificationListener.class);

    @RabbitListener(queues = RabbitMqConfig.QUEUE)
    public void onAssetCreated(AssetCreatedEvent event) {
        log.info("Asset created notification: id={}, assetTag={}, occurredAt={}",
                event.assetId(), event.assetTag(), event.occurredAt());
    }
}
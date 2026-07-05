package com.example.notification.kafka;

import com.example.notification.event.ShippingStatusEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NotificationEventConsumer {

    private static final String DELIVERED_STATUS = "DELIVERED";

    @KafkaListener(
            topics = "${app.kafka.topic.shipping-events}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeShippingStatusEvent(ShippingStatusEvent event) {
        if (DELIVERED_STATUS.equalsIgnoreCase(event.getShippingStatus())) {
            log.info("=================================");
            log.info("NOTIFICATION SERVICE");
            log.info("Congratulations");
            log.info("Your order has been delivered successfully.");
            log.info("Order ID : {}", event.getOrderId());
            log.info("=================================");
        }
    }
}

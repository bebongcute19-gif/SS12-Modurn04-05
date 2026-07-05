package com.example.order.kafka;

import com.example.order.entity.OrderStatus;
import com.example.order.event.ShippingStatusEvent;
import com.example.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ShippingEventConsumer {

    private static final String DELIVERED_STATUS = "DELIVERED";

    private final OrderService orderService;

    @KafkaListener(
            topics = "${app.kafka.topic.shipping-events}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "shippingKafkaListenerContainerFactory"
    )
    public void consumeShippingStatusEvent(ShippingStatusEvent event) {
        log.info("ORDER SERVICE");
        log.info("Shipping Event Received");

        if (DELIVERED_STATUS.equalsIgnoreCase(event.getShippingStatus())) {
            log.info("Updating Order Status");
            log.info("COMPLETED");
            orderService.updateOrderStatus(event.getOrderId(), OrderStatus.COMPLETED);
        }

        log.info("------------------------------");
    }
}

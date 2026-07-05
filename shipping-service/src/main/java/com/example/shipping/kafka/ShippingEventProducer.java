package com.example.shipping.kafka;

import com.example.shipping.event.ShippingStatusEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ShippingEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topic.shipping-events}")
    private String shippingEventsTopic;

    public void publishShippingStatusEvent(ShippingStatusEvent event) {
        log.info("SHIPPING SERVICE");
        log.info("Publishing");
        log.info("ShippingStatusEvent");
        log.info("Order : {}", event.getOrderId());
        log.info("Status : {}", event.getShippingStatus());
        log.info("------------------------------");

        kafkaTemplate.send(shippingEventsTopic, String.valueOf(event.getOrderId()), event);
    }
}

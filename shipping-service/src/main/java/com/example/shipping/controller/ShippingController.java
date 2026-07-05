package com.example.shipping.controller;

import com.example.shipping.event.ShippingStatus;
import com.example.shipping.event.ShippingStatusEvent;
import com.example.shipping.kafka.ShippingEventProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/shipping")
@RequiredArgsConstructor
public class ShippingController {

    private final ShippingEventProducer shippingEventProducer;

    @PostMapping("/{orderId}/deliver")
    public ResponseEntity<Void> deliverOrder(@PathVariable Long orderId) {
        ShippingStatusEvent event = ShippingStatusEvent.builder()
                .orderId(orderId)
                .shippingStatus(ShippingStatus.DELIVERED.name())
                .updatedAt(LocalDateTime.now())
                .build();

        shippingEventProducer.publishShippingStatusEvent(event);

        return ResponseEntity.ok().build();
    }
}

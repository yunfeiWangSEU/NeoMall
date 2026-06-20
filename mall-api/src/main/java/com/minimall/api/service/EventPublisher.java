package com.minimall.api.service;

import com.minimall.api.config.AsyncMessagingConfig;
import java.util.Map;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class EventPublisher {
  private final RabbitTemplate rabbitTemplate;

  public EventPublisher(RabbitTemplate rabbitTemplate) {
    this.rabbitTemplate = rabbitTemplate;
  }

  public void publishProductSync(Long productId) {
    try {
      rabbitTemplate.convertAndSend(AsyncMessagingConfig.EXCHANGE, "product.search.sync", Map.of("productId", productId));
    } catch (Exception ignored) {
      // MQ can be offline during local frontend/API development.
    }
  }
}


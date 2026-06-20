package com.minimall.api.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AsyncMessagingConfig {
  public static final String EXCHANGE = "mini.mall.events";
  public static final String PRODUCT_SEARCH_QUEUE = "mini.mall.product.search";

  @Bean
  DirectExchange miniMallExchange() {
    return new DirectExchange(EXCHANGE, true, false);
  }

  @Bean
  Queue productSearchQueue() {
    return new Queue(PRODUCT_SEARCH_QUEUE, true);
  }

  @Bean
  Binding productSearchBinding(Queue productSearchQueue, DirectExchange miniMallExchange) {
    return BindingBuilder.bind(productSearchQueue).to(miniMallExchange).with("product.search.sync");
  }
}


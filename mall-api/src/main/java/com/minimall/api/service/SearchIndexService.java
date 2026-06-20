package com.minimall.api.service;

import com.minimall.api.domain.Product;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class SearchIndexService {
  private final RestClient restClient;

  public SearchIndexService(@Value("${mini-mall.elasticsearch-url}") String elasticsearchUrl) {
    this.restClient = RestClient.builder().baseUrl(elasticsearchUrl).build();
  }

  public void indexProduct(Product product) {
    try {
      Map<String, Object> document = Map.of(
        "id", product.getId(),
        "name", product.getName(),
        "subtitle", product.getSubtitle(),
        "categoryId", product.getCategory().getId(),
        "status", product.getStatus().name(),
        "sales", product.getSales(),
        "minPriceCents", product.getSkus().stream().map(sku -> sku.getPriceCents()).min(Long::compareTo).orElse(0L)
      );
      restClient.put()
        .uri("/mini_mall_products/_doc/{id}", product.getId())
        .body(document)
        .retrieve()
        .toBodilessEntity();
    } catch (Exception ignored) {
      // Elasticsearch is optional in local development; MySQL remains the source of truth.
    }
  }
}


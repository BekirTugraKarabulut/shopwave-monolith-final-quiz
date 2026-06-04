package com.shopwave.client;

import com.shopwave.dto.InventoryDto;
import com.shopwave.dto.QuantityRequest;
import com.shopwave.exception.InventoryReservationFailedException;
import com.shopwave.exception.InventoryServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryClient {

    private final RestClient inventoryRestClient;

    public InventoryDto getByProductId(Long productId) {
        try {
            return inventoryRestClient.get()
                    .uri("/api/v1/inventory/products/{productId}", productId)
                    .retrieve()
                    .body(InventoryDto.class);
        } catch (RestClientResponseException ex) {
            throw new InventoryServiceUnavailableException(
                    "Inventory request failed for productId=" + productId + ": " + ex.getResponseBodyAsString(), ex);
        } catch (RestClientException ex) {
            throw new InventoryServiceUnavailableException(
                    "Inventory service unreachable while reading productId=" + productId, ex);
        }
    }

    public List<InventoryDto> lowStock(int threshold) {
        try {
            InventoryDto[] response = inventoryRestClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/api/v1/inventory/low-stock")
                    .queryParam("threshold", threshold)
                    .build())
                    .retrieve()
                    .body(InventoryDto[].class);
            return response == null ? List.of() : Arrays.asList(response);
        } catch (RestClientException ex) {
            throw new InventoryServiceUnavailableException("Inventory service unreachable while reading low stock", ex);
        }
    }

    public InventoryDto addStock(Long productId, int quantity) {
        try {
            return inventoryRestClient.post()
                    .uri("/api/v1/inventory/products/{productId}/stock", productId)
                    .body(new QuantityRequest(quantity))
                    .retrieve()
                    .body(InventoryDto.class);
        } catch (RestClientResponseException ex) {
            throw new InventoryServiceUnavailableException(
                    "Inventory request failed while adding stock for productId=" + productId + ": " + ex.getResponseBodyAsString(), ex);
        } catch (RestClientException ex) {
            throw new InventoryServiceUnavailableException(
                    "Inventory service unreachable while adding stock for productId=" + productId, ex);
        }
    }

    public void reserve(Long productId, int quantity) {
        postReservationOperation("reserve", productId, quantity);
    }

    public void release(Long productId, int quantity) {
        postReservationOperation("release", productId, quantity);
    }

    public void deduct(Long productId, int quantity) {
        postReservationOperation("deduct", productId, quantity);
    }

    private void postReservationOperation(String operation, Long productId, int quantity) {
        try {
            inventoryRestClient.post()
                    .uri("/api/v1/inventory/products/{productId}/" + operation, productId)
                    .body(new QuantityRequest(quantity))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 409) {
                throw new InventoryReservationFailedException(
                        operation + " failed for productId=" + productId + ": " + ex.getResponseBodyAsString(), ex);
            }
            throw new InventoryServiceUnavailableException(
                    "Inventory request failed while " + operation + " productId=" + productId + ": " + ex.getResponseBodyAsString(), ex);
        } catch (RestClientException ex) {
            throw new InventoryServiceUnavailableException(
                    "Inventory service unreachable while " + operation + " productId=" + productId, ex);
        }
    }
}

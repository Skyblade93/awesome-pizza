package it.test.awesome_pizzeria.service;

import it.test.awesome_pizzeria.dto.request.CreateOrderRequest;
import it.test.awesome_pizzeria.dto.response.OrderResponse;

import java.util.List;
import java.util.Optional;

public interface OrderService {

    OrderResponse createOrder(CreateOrderRequest request);

    OrderResponse getOrder(String orderCode);

    List<OrderResponse> getOrderQueue();

    Optional<OrderResponse> takeNextOrder();

    OrderResponse markOrderReady(String orderCode);

    OrderResponse completeOrder(String orderCode);

    List<OrderResponse> getInPreparationQueue();

    List<OrderResponse> getReadyQueue();
}
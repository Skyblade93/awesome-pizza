package it.test.awesome_pizzeria.service.impl;

import it.test.awesome_pizzeria.dto.request.CreateOrderRequest;
import it.test.awesome_pizzeria.dto.response.OrderResponse;
import it.test.awesome_pizzeria.entity.Order;
import it.test.awesome_pizzeria.entity.OrderStatus;
import it.test.awesome_pizzeria.exception.OrderNotFoundException;
import it.test.awesome_pizzeria.mapper.OrderMapper;
import it.test.awesome_pizzeria.repository.OrderRepository;
import it.test.awesome_pizzeria.service.OrderService;
import it.test.awesome_pizzeria.util.GenerateCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final GenerateCode generateCode;


    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {

        Order order = orderMapper.toEntity(request);

        order.setOrderCode(generateCode.generate());
        order.setOrderStatus(OrderStatus.RECEIVED);

        order.getPizzas()
                .forEach(pizza -> pizza.setOrder(order));

        Order savedOrder = orderRepository.save(order);

        return orderMapper.toResponse(savedOrder);
    }


    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrder(String orderCode) {

        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() ->
                        new OrderNotFoundException(orderCode)
                );

        return orderMapper.toResponse(order);
    }


    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrderQueue() {

        List<Order> orders =
                orderRepository.findByOrderStatusOrderByCreatedAtAsc(
                        OrderStatus.RECEIVED
                );

        return orders.stream()
                .map(orderMapper::toResponse)
                .toList();
    }


    @Override
    @Transactional
    public Optional<OrderResponse> takeNextOrder() {

        return orderRepository
                .findFirstByOrderStatusOrderByCreatedAtAsc(
                        OrderStatus.RECEIVED
                )
                .map(order -> {

                    order.startPreparation();

                    return orderMapper.toResponse(order);
                });
    }


    @Override
    @Transactional
    public OrderResponse markOrderReady(String orderCode) {

        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() ->
                        new OrderNotFoundException(orderCode)
                );

        order.markAsReady();

        return orderMapper.toResponse(order);
    }


    @Override
    @Transactional
    public OrderResponse completeOrder(String orderCode) {

        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() ->
                        new OrderNotFoundException(orderCode)
                );

        order.complete();

        return orderMapper.toResponse(order);
    }

    @Override
    public List<OrderResponse> getInPreparationQueue() {
        List<Order> orders =
                orderRepository.findByOrderStatusOrderByCreatedAtAsc(
                        OrderStatus.IN_PREPARATION
                );

        return orders.stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Override
    public List<OrderResponse> getReadyQueue() {
        List<Order> orders =
                orderRepository.findByOrderStatusOrderByCreatedAtAsc(
                        OrderStatus.READY
                );

        return orders.stream()
                .map(orderMapper::toResponse)
                .toList();
    }
}
package it.test.awesome_pizzeria.serviceTest;

import it.test.awesome_pizzeria.dto.response.OrderResponse;
import it.test.awesome_pizzeria.entity.Order;
import it.test.awesome_pizzeria.entity.OrderStatus;
import it.test.awesome_pizzeria.exception.InvalidOrderStatusException;
import it.test.awesome_pizzeria.exception.OrderNotFoundException;
import it.test.awesome_pizzeria.mapper.OrderMapper;
import it.test.awesome_pizzeria.repository.OrderRepository;
import it.test.awesome_pizzeria.service.impl.OrderServiceImpl;
import it.test.awesome_pizzeria.util.GenerateCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private GenerateCode generateCode;

    @InjectMocks
    private OrderServiceImpl orderService;


    // ============================================================
    // TAKE NEXT ORDER
    // ============================================================

    @Test
    void takeNextOrder_shouldStartPreparationForFirstReceivedOrder() {

        Order order = new Order();
        order.setOrderCode("ORD-001");
        order.setOrderStatus(OrderStatus.RECEIVED);

        OrderResponse response = new OrderResponse();
        response.setOrderCode("ORD-001");
        response.setOrderStatus(OrderStatus.IN_PREPARATION);

        when(orderRepository.findFirstByOrderStatusOrderByCreatedAtAsc(
                OrderStatus.RECEIVED
        )).thenReturn(Optional.of(order));

        when(orderMapper.toResponse(order))
                .thenReturn(response);

        Optional<OrderResponse> result =
                orderService.takeNextOrder();

        assertTrue(result.isPresent());

        assertEquals(
                "ORD-001",
                result.get().getOrderCode()
        );

        assertEquals(
                OrderStatus.IN_PREPARATION,
                order.getOrderStatus()
        );

        verify(orderRepository)
                .findFirstByOrderStatusOrderByCreatedAtAsc(
                        OrderStatus.RECEIVED
                );

        verify(orderMapper)
                .toResponse(order);
    }


    @Test
    void takeNextOrder_shouldReturnEmpty_whenQueueIsEmpty() {

        when(orderRepository.findFirstByOrderStatusOrderByCreatedAtAsc(
                OrderStatus.RECEIVED
        )).thenReturn(Optional.empty());

        Optional<OrderResponse> result =
                orderService.takeNextOrder();

        assertTrue(result.isEmpty());

        verify(orderMapper, never())
                .toResponse(any());
    }


    // ============================================================
    // MARK ORDER READY
    // ============================================================

    @Test
    void markOrderReady_shouldMarkOrderAsReady_whenInPreparation() {

        String orderCode = "ORD-001";

        Order order = new Order();
        order.setOrderCode(orderCode);
        order.setOrderStatus(OrderStatus.IN_PREPARATION);

        OrderResponse response = new OrderResponse();
        response.setOrderCode(orderCode);
        response.setOrderStatus(OrderStatus.READY);

        when(orderRepository.findByOrderCode(orderCode))
                .thenReturn(Optional.of(order));

        when(orderMapper.toResponse(order))
                .thenReturn(response);

        OrderResponse result =
                orderService.markOrderReady(orderCode);

        assertEquals(
                OrderStatus.READY,
                order.getOrderStatus()
        );

        assertEquals(
                OrderStatus.READY,
                result.getOrderStatus()
        );

        verify(orderMapper)
                .toResponse(order);
    }


    @Test
    void markOrderReady_shouldThrowException_whenOrderNotFound() {

        String orderCode = "ORD-UNKNOWN";

        when(orderRepository.findByOrderCode(orderCode))
                .thenReturn(Optional.empty());

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.markOrderReady(orderCode)
        );

        verify(orderMapper, never())
                .toResponse(any());
    }


    @Test
    void markOrderReady_shouldThrowException_whenOrderIsNotInPreparation() {

        String orderCode = "ORD-001";

        Order order = new Order();
        order.setOrderCode(orderCode);
        order.setOrderStatus(OrderStatus.RECEIVED);

        when(orderRepository.findByOrderCode(orderCode))
                .thenReturn(Optional.of(order));

        assertThrows(
                InvalidOrderStatusException.class,
                () -> orderService.markOrderReady(orderCode)
        );

        assertEquals(
                OrderStatus.RECEIVED,
                order.getOrderStatus()
        );

        verify(orderMapper, never())
                .toResponse(any());
    }


    // ============================================================
    // COMPLETE ORDER
    // ============================================================

    @Test
    void completeOrder_shouldCompleteOrder_whenReady() {

        String orderCode = "ORD-001";

        Order order = new Order();
        order.setOrderCode(orderCode);
        order.setOrderStatus(OrderStatus.READY);

        OrderResponse response = new OrderResponse();
        response.setOrderCode(orderCode);
        response.setOrderStatus(OrderStatus.COMPLETED);

        when(orderRepository.findByOrderCode(orderCode))
                .thenReturn(Optional.of(order));

        when(orderMapper.toResponse(order))
                .thenReturn(response);

        OrderResponse result =
                orderService.completeOrder(orderCode);

        assertEquals(
                OrderStatus.COMPLETED,
                order.getOrderStatus()
        );

        assertEquals(
                OrderStatus.COMPLETED,
                result.getOrderStatus()
        );

        verify(orderMapper)
                .toResponse(order);
    }


    @Test
    void completeOrder_shouldThrowException_whenOrderNotFound() {

        String orderCode = "ORD-UNKNOWN";

        when(orderRepository.findByOrderCode(orderCode))
                .thenReturn(Optional.empty());

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.completeOrder(orderCode)
        );

        verify(orderMapper, never())
                .toResponse(any());
    }


    @Test
    void completeOrder_shouldThrowException_whenOrderIsNotReady() {

        String orderCode = "ORD-001";

        Order order = new Order();
        order.setOrderCode(orderCode);
        order.setOrderStatus(OrderStatus.IN_PREPARATION);

        when(orderRepository.findByOrderCode(orderCode))
                .thenReturn(Optional.of(order));

        assertThrows(
                InvalidOrderStatusException.class,
                () -> orderService.completeOrder(orderCode)
        );

        assertEquals(
                OrderStatus.IN_PREPARATION,
                order.getOrderStatus()
        );

        verify(orderMapper, never())
                .toResponse(any());
    }


    // ============================================================
    // GET ORDER
    // ============================================================

    @Test
    void getOrder_shouldReturnOrder_whenExists() {

        String orderCode = "ORD-001";

        Order order = new Order();
        order.setOrderCode(orderCode);
        order.setOrderStatus(OrderStatus.READY);

        OrderResponse response = new OrderResponse();
        response.setOrderCode(orderCode);
        response.setOrderStatus(OrderStatus.READY);

        when(orderRepository.findByOrderCode(orderCode))
                .thenReturn(Optional.of(order));

        when(orderMapper.toResponse(order))
                .thenReturn(response);

        OrderResponse result =
                orderService.getOrder(orderCode);

        assertNotNull(result);

        assertEquals(
                orderCode,
                result.getOrderCode()
        );

        verify(orderMapper)
                .toResponse(order);
    }


    @Test
    void getOrder_shouldThrowException_whenNotFound() {

        String orderCode = "ORD-UNKNOWN";

        when(orderRepository.findByOrderCode(orderCode))
                .thenReturn(Optional.empty());

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.getOrder(orderCode)
        );

        verify(orderMapper, never())
                .toResponse(any());
    }


    // ============================================================
    // GET QUEUE RECEIVED ORDERS
    // ============================================================

    @Test
    void getOrderQueue_shouldReturnReceivedOrders() {

        Order order1 = new Order();
        order1.setOrderCode("ORD-001");
        order1.setOrderStatus(OrderStatus.RECEIVED);

        Order order2 = new Order();
        order2.setOrderCode("ORD-002");
        order2.setOrderStatus(OrderStatus.RECEIVED);

        when(orderRepository.findByOrderStatusOrderByCreatedAtAsc(
                OrderStatus.RECEIVED
        )).thenReturn(List.of(order1, order2));

        OrderResponse response1 = new OrderResponse();
        response1.setOrderCode("ORD-001");

        OrderResponse response2 = new OrderResponse();
        response2.setOrderCode("ORD-002");

        when(orderMapper.toResponse(order1))
                .thenReturn(response1);

        when(orderMapper.toResponse(order2))
                .thenReturn(response2);

        List<OrderResponse> result =
                orderService.getOrderQueue();

        assertEquals(2, result.size());

        assertEquals(
                "ORD-001",
                result.get(0).getOrderCode()
        );

        assertEquals(
                "ORD-002",
                result.get(1).getOrderCode()
        );
    }


    @Test
    void getOrderQueue_shouldReturnEmptyList_whenQueueIsEmpty() {

        when(orderRepository.findByOrderStatusOrderByCreatedAtAsc(
                OrderStatus.RECEIVED
        )).thenReturn(List.of());

        List<OrderResponse> result =
                orderService.getOrderQueue();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(orderMapper, never())
                .toResponse(any());
    }

    // ============================================================
    // GET QUEUE IN PREPARATION ORDERS
    // ============================================================

    @Test
    void getInPreparationQueue_shouldReturnInPreparationOrders() {

        Order order1 = new Order();
        order1.setOrderCode("ORD-001");
        order1.setOrderStatus(OrderStatus.IN_PREPARATION);

        Order order2 = new Order();
        order2.setOrderCode("ORD-002");
        order2.setOrderStatus(OrderStatus.IN_PREPARATION);

        when(orderRepository.findByOrderStatusOrderByCreatedAtAsc(
                OrderStatus.IN_PREPARATION
        )).thenReturn(List.of(order1, order2));

        OrderResponse response1 = new OrderResponse();
        response1.setOrderCode("ORD-001");

        OrderResponse response2 = new OrderResponse();
        response2.setOrderCode("ORD-002");

        when(orderMapper.toResponse(order1))
                .thenReturn(response1);

        when(orderMapper.toResponse(order2))
                .thenReturn(response2);

        List<OrderResponse> result =
                orderService.getInPreparationQueue();

        assertEquals(2, result.size());

        assertEquals(
                "ORD-001",
                result.get(0).getOrderCode()
        );

        assertEquals(
                "ORD-002",
                result.get(1).getOrderCode()
        );
    }


    @Test
    void getInPreparationQueue_shouldReturnEmptyList_whenQueueIsEmpty() {

        when(orderRepository.findByOrderStatusOrderByCreatedAtAsc(
                OrderStatus.IN_PREPARATION
        )).thenReturn(List.of());

        List<OrderResponse> result =
                orderService.getInPreparationQueue();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(orderMapper, never())
                .toResponse(any());
    }

    // ============================================================
    // GET QUEUE READY ORDERS
    // ============================================================

    @Test
    void getReadyQueue_shouldReturnReadyOrders() {

        Order order1 = new Order();
        order1.setOrderCode("ORD-001");
        order1.setOrderStatus(OrderStatus.READY);

        Order order2 = new Order();
        order2.setOrderCode("ORD-002");
        order2.setOrderStatus(OrderStatus.READY);

        when(orderRepository.findByOrderStatusOrderByCreatedAtAsc(
                OrderStatus.READY
        )).thenReturn(List.of(order1, order2));

        OrderResponse response1 = new OrderResponse();
        response1.setOrderCode("ORD-001");

        OrderResponse response2 = new OrderResponse();
        response2.setOrderCode("ORD-002");

        when(orderMapper.toResponse(order1))
                .thenReturn(response1);

        when(orderMapper.toResponse(order2))
                .thenReturn(response2);

        List<OrderResponse> result =
                orderService.getReadyQueue();

        assertEquals(2, result.size());

        assertEquals(
                "ORD-001",
                result.get(0).getOrderCode()
        );

        assertEquals(
                "ORD-002",
                result.get(1).getOrderCode()
        );
    }


    @Test
    void getReadyQueue_shouldReturnEmptyList_whenQueueIsEmpty() {

        when(orderRepository.findByOrderStatusOrderByCreatedAtAsc(
                OrderStatus.READY
        )).thenReturn(List.of());

        List<OrderResponse> result =
                orderService.getReadyQueue();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(orderMapper, never())
                .toResponse(any());
    }
}
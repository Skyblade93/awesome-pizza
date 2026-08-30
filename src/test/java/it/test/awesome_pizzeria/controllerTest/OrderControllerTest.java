package it.test.awesome_pizzeria.controllerTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.test.awesome_pizzeria.controller.OrderController;
import it.test.awesome_pizzeria.dto.request.CreateOrderRequest;
import it.test.awesome_pizzeria.dto.request.PizzaRequest;
import it.test.awesome_pizzeria.dto.response.OrderResponse;
import it.test.awesome_pizzeria.entity.OrderStatus;
import it.test.awesome_pizzeria.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private OrderService orderService;


    // ============================================================
    // CREATE ORDER
    // ============================================================

    @Test
    void createOrder_shouldReturn201() throws Exception {

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("Mario");

        PizzaRequest pizza = new PizzaRequest();
        pizza.setType("Margherita");
        pizza.setQuantity(2);

        request.setPizzas(List.of(pizza));

        OrderResponse response = new OrderResponse();
        response.setOrderCode("ORD-001");
        response.setOrderStatus(OrderStatus.RECEIVED);

        when(orderService.createOrder(any(CreateOrderRequest.class)))
                .thenReturn(response);

        mockMvc.perform(
                        post("/api/v1/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(request)
                                )
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderCode")
                        .value("ORD-001"))
                .andExpect(jsonPath("$.orderStatus")
                        .value("RECEIVED"));

        verify(orderService)
                .createOrder(any(CreateOrderRequest.class));
    }


    // ============================================================
    // GET ORDER
    // ============================================================

    @Test
    void getOrder_shouldReturn200_whenOrderExists() throws Exception {

        String orderCode = "ORD-001";

        OrderResponse response = new OrderResponse();
        response.setOrderCode(orderCode);
        response.setOrderStatus(OrderStatus.RECEIVED);

        when(orderService.getOrder(orderCode))
                .thenReturn(response);

        mockMvc.perform(
                        get("/api/v1/orders/{orderCode}", orderCode)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderCode")
                        .value(orderCode))
                .andExpect(jsonPath("$.orderStatus")
                        .value("RECEIVED"));

        verify(orderService)
                .getOrder(orderCode);
    }


    // ============================================================
    // GET ORDER QUEUE
    // ============================================================

    @Test
    void getOrderQueue_shouldReturn200_whenOrdersExist()
            throws Exception {

        OrderResponse response1 = new OrderResponse();
        response1.setOrderCode("ORD-001");
        response1.setOrderStatus(OrderStatus.RECEIVED);

        OrderResponse response2 = new OrderResponse();
        response2.setOrderCode("ORD-002");
        response2.setOrderStatus(OrderStatus.RECEIVED);

        when(orderService.getOrderQueue())
                .thenReturn(List.of(response1, response2));

        mockMvc.perform(
                        get("/api/v1/orders/queue/received")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()")
                        .value(2))
                .andExpect(jsonPath("$[0].orderCode")
                        .value("ORD-001"))
                .andExpect(jsonPath("$[0].orderStatus")
                        .value("RECEIVED"))
                .andExpect(jsonPath("$[1].orderCode")
                        .value("ORD-002"))
                .andExpect(jsonPath("$[1].orderStatus")
                        .value("RECEIVED"));

        verify(orderService)
                .getOrderQueue();
    }


    @Test
    void getOrderQueue_shouldReturn200_whenQueueIsEmpty()
            throws Exception {

        when(orderService.getOrderQueue())
                .thenReturn(List.of());

        mockMvc.perform(
                        get("/api/v1/orders/queue/received")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()")
                        .value(0));

        verify(orderService)
                .getOrderQueue();
    }
    // ============================================================
    // GET IN_PREPARATION QUEUE
    // ============================================================

    @Test
    void getInPreparationQueue_shouldReturn200_whenOrdersExist()
            throws Exception {

        OrderResponse response1 = new OrderResponse();
        response1.setOrderCode("ORD-001");
        response1.setOrderStatus(OrderStatus.IN_PREPARATION);

        OrderResponse response2 = new OrderResponse();
        response2.setOrderCode("ORD-002");
        response2.setOrderStatus(OrderStatus.IN_PREPARATION);

        when(orderService.getInPreparationQueue())
                .thenReturn(List.of(response1, response2));

        mockMvc.perform(
                        get("/api/v1/orders/queue/in-preparation")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()")
                        .value(2))
                .andExpect(jsonPath("$[0].orderCode")
                        .value("ORD-001"))
                .andExpect(jsonPath("$[0].orderStatus")
                        .value("IN_PREPARATION"))
                .andExpect(jsonPath("$[1].orderCode")
                        .value("ORD-002"))
                .andExpect(jsonPath("$[1].orderStatus")
                        .value("IN_PREPARATION"));

        verify(orderService)
                .getInPreparationQueue();
    }


    @Test
    void getInPreparationQueue_shouldReturn200_whenQueueIsEmpty()
            throws Exception {

        when(orderService.getInPreparationQueue())
                .thenReturn(List.of());

        mockMvc.perform(
                        get("/api/v1/orders/queue/in-preparation")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()")
                        .value(0));

        verify(orderService)
                .getInPreparationQueue();
    }

    // ============================================================
    // GET READY QUEUE
    // ============================================================

    @Test
    void getReadyQueue_shouldReturn200_whenOrdersExist()
            throws Exception {

        OrderResponse response1 = new OrderResponse();
        response1.setOrderCode("ORD-001");
        response1.setOrderStatus(OrderStatus.READY);

        OrderResponse response2 = new OrderResponse();
        response2.setOrderCode("ORD-002");
        response2.setOrderStatus(OrderStatus.READY);

        when(orderService.getReadyQueue())
                .thenReturn(List.of(response1, response2));

        mockMvc.perform(
                        get("/api/v1/orders/queue/ready")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()")
                        .value(2))
                .andExpect(jsonPath("$[0].orderCode")
                        .value("ORD-001"))
                .andExpect(jsonPath("$[0].orderStatus")
                        .value("READY"))
                .andExpect(jsonPath("$[1].orderCode")
                        .value("ORD-002"))
                .andExpect(jsonPath("$[1].orderStatus")
                        .value("READY"));

        verify(orderService)
                .getReadyQueue();
    }


    @Test
    void getReadyQueue_shouldReturn200_whenQueueIsEmpty()
            throws Exception {

        when(orderService.getOrderQueue())
                .thenReturn(List.of());

        mockMvc.perform(
                        get("/api/v1/orders/queue/ready")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()")
                        .value(0));

        verify(orderService)
                .getReadyQueue();
    }

    // ============================================================
    // TAKE NEXT ORDER
    // RECEIVED → IN_PREPARATION
    // ============================================================

    @Test
    void takeNextOrder_shouldReturn200_whenOrderExists()
            throws Exception {

        OrderResponse response = new OrderResponse();

        response.setOrderCode("ORD-001");
        response.setOrderStatus(OrderStatus.IN_PREPARATION);

        when(orderService.takeNextOrder())
                .thenReturn(Optional.of(response));

        mockMvc.perform(
                        patch("/api/v1/orders/next")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderCode")
                        .value("ORD-001"))
                .andExpect(jsonPath("$.orderStatus")
                        .value("IN_PREPARATION"));

        verify(orderService)
                .takeNextOrder();
    }


    @Test
    void takeNextOrder_shouldReturn204_whenNoOrderExists()
            throws Exception {

        when(orderService.takeNextOrder())
                .thenReturn(Optional.empty());

        mockMvc.perform(
                        patch("/api/v1/orders/next")
                )
                .andExpect(status().isNoContent());

        verify(orderService)
                .takeNextOrder();
    }


    // ============================================================
    // MARK ORDER READY
    // IN_PREPARATION → READY
    // ============================================================

    @Test
    void markOrderReady_shouldReturn200_whenOrderIsInPreparation()
            throws Exception {

        String orderCode = "ORD-001";

        OrderResponse response = new OrderResponse();

        response.setOrderCode(orderCode);
        response.setOrderStatus(OrderStatus.READY);

        when(orderService.markOrderReady(orderCode))
                .thenReturn(response);

        mockMvc.perform(
                        patch(
                                "/api/v1/orders/{orderCode}/ready",
                                orderCode
                        )
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderCode")
                        .value(orderCode))
                .andExpect(jsonPath("$.orderStatus")
                        .value("READY"));

        verify(orderService)
                .markOrderReady(orderCode);
    }


    // ============================================================
    // COMPLETE ORDER
    // READY → COMPLETED
    // ============================================================

    @Test
    void completeOrder_shouldReturn200_whenOrderIsReady()
            throws Exception {

        String orderCode = "ORD-001";

        OrderResponse response = new OrderResponse();

        response.setOrderCode(orderCode);
        response.setOrderStatus(OrderStatus.COMPLETED);

        when(orderService.completeOrder(orderCode))
                .thenReturn(response);

        mockMvc.perform(
                        patch(
                                "/api/v1/orders/{orderCode}/complete",
                                orderCode
                        )
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderCode")
                        .value(orderCode))
                .andExpect(jsonPath("$.orderStatus")
                        .value("COMPLETED"));

        verify(orderService)
                .completeOrder(orderCode);
    }
}
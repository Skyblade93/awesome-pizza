package it.test.awesome_pizzeria.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.test.awesome_pizzeria.dto.request.CreateOrderRequest;
import it.test.awesome_pizzeria.dto.response.OrderResponse;
import it.test.awesome_pizzeria.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(
        name = "Orders",
        description = "API for managing pizza orders"
)
public class OrderController {

    private final OrderService orderService;


    // ============================================================
    // CREATE ORDER
    // ============================================================

    @Operation(
            summary = "Create a new order",
            description = """
                    Creates a new pizza order.
                    The order is initially created with status RECEIVED.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Order successfully created",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrderResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid order data",
                    content = @Content
            )
    })
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(orderService.createOrder(request));
    }


    // ============================================================
    // GET ORDER
    // ============================================================

    @Operation(
            summary = "Get an order",
            description = "Returns an order identified by its order code."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Order found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrderResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Order not found",
                    content = @Content
            )
    })
    @GetMapping("/{orderCode}")
    public ResponseEntity<OrderResponse> getOrder(
            @Parameter(
                    description = "Unique order code",
                    example = "ORD-12345678"
            )
            @PathVariable String orderCode
    ) {

        return ResponseEntity.ok(
                orderService.getOrder(orderCode)
        );
    }


    // ============================================================
    // GET ORDER QUEUE
    // ============================================================

    @Operation(
            summary = "Get order queue",
            description = """
                    Returns all orders currently waiting in the queue.
                    Only orders with status RECEIVED are returned,
                    ordered from the oldest to the newest.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Order queue successfully retrieved"
    )
    @GetMapping("/queue/received")
    public ResponseEntity<List<OrderResponse>> getOrderQueue() {

        return ResponseEntity.ok(
                orderService.getOrderQueue()
        );
    }

    // ============================================================
    // GET IN_PREPARATION QUEUE
    // ============================================================

    @Operation(
            summary = "Get in-preparation queue",
            description = """
                    Returns all orders currently in preparation.
                    Only orders with status IN_PREPARATION are returned,
                    ordered from the oldest to the newest.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Order queue successfully retrieved"
    )
    @GetMapping("/queue/in-preparation")
    public ResponseEntity<List<OrderResponse>> getInPreparationQueue() {

        return ResponseEntity.ok(
                orderService.getInPreparationQueue()
        );
    }

    // ============================================================
    // GET READY QUEUE
    // ============================================================

    @Operation(
            summary = "Get ready queue",
            description = """
                    Returns all orders currently ready.
                    Only orders with status READY are returned,
                    ordered from the oldest to the newest.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Order queue successfully retrieved"
    )
    @GetMapping("/queue/ready")
    public ResponseEntity<List<OrderResponse>> getReadyQueue() {

        return ResponseEntity.ok(
                orderService.getReadyQueue()
        );
    }


    // ============================================================
    // TAKE NEXT ORDER
    // RECEIVED → IN_PREPARATION
    // ============================================================

    @Operation(
            summary = "Take next order",
            description = """
                    Takes the oldest order currently in status RECEIVED
                    and moves it to IN_PREPARATION.
                    
                    If there are no orders waiting in the queue,
                    no order is returned.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Next order successfully taken",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrderResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = "No orders available in the queue"
            )
    })
    @PatchMapping("/next")
    public ResponseEntity<OrderResponse> takeNextOrder() {

        Optional<OrderResponse> order =
                orderService.takeNextOrder();

        return order
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.noContent().build()
                );
    }


    // ============================================================
    // MARK ORDER READY
    // IN_PREPARATION → READY
    // ============================================================

    @Operation(
            summary = "Mark order as ready",
            description = """
                    Marks an order as READY after preparation is completed.
                    The order must currently have status IN_PREPARATION.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Order marked as READY",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrderResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Order not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid order status",
                    content = @Content
            )
    })
    @PatchMapping("/{orderCode}/ready")
    public ResponseEntity<OrderResponse> markOrderReady(
            @Parameter(
                    description = "Unique order code",
                    example = "ORD-12345678"
            )
            @PathVariable String orderCode
    ) {

        return ResponseEntity.ok(
                orderService.markOrderReady(orderCode)
        );
    }


    // ============================================================
    // COMPLETE ORDER
    // READY → COMPLETED
    // ============================================================

    @Operation(
            summary = "Complete an order",
            description = """
                    Marks an order as COMPLETED.
                    The order must currently have status READY.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Order successfully completed",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrderResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Order not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid order status",
                    content = @Content
            )
    })
    @PatchMapping("/{orderCode}/complete")
    public ResponseEntity<OrderResponse> completeOrder(
            @Parameter(
                    description = "Unique order code",
                    example = "ORD-12345678"
            )
            @PathVariable String orderCode
    ) {

        return ResponseEntity.ok(
                orderService.completeOrder(orderCode)
        );
    }
}
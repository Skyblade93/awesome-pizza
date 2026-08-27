package it.test.awesome_pizzeria.dto.response;

import it.test.awesome_pizzeria.entity.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class OrderResponse {

    private String orderCode;

    private String customerName;

    private OrderStatus orderStatus;

    private List<PizzaResponse> pizzas;
}

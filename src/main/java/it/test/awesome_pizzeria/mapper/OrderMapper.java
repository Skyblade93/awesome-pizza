package it.test.awesome_pizzeria.mapper;

import it.test.awesome_pizzeria.dto.request.CreateOrderRequest;
import it.test.awesome_pizzeria.dto.response.OrderResponse;
import it.test.awesome_pizzeria.entity.Order;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring",
        uses = PizzaMapper.class
)
public interface OrderMapper {

    OrderResponse toResponse(Order order);

    Order toEntity(CreateOrderRequest createOrderRequest );
}

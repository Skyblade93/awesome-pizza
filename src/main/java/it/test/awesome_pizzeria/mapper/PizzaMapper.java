package it.test.awesome_pizzeria.mapper;

import it.test.awesome_pizzeria.dto.request.PizzaRequest;
import it.test.awesome_pizzeria.dto.response.PizzaResponse;
import it.test.awesome_pizzeria.entity.Pizza;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PizzaMapper {

    Pizza toEntity(PizzaRequest pizzaRequest);

    PizzaResponse toResponse(Pizza pizza);
}

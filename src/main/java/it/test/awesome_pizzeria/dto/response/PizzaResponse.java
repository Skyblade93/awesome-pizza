package it.test.awesome_pizzeria.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PizzaResponse {

    private String type;
    private Integer quantity;
    private String notes;
}

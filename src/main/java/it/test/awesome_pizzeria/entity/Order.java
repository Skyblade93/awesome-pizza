package it.test.awesome_pizzeria.entity;

import it.test.awesome_pizzeria.exception.InvalidOrderStatusException;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "orders")
public class Order extends BaseEntity {

    @Column(nullable = false, unique = true, updatable = false)
    private String orderCode;

    @Column(nullable = false)
    private String customerName;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Pizza> pizzas;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus orderStatus;


    public void startPreparation() {

        if (this.orderStatus != OrderStatus.RECEIVED) {
            throw new InvalidOrderStatusException(
                    "Order cannot start preparation from status "
                            + this.orderStatus
            );
        }

        this.orderStatus = OrderStatus.IN_PREPARATION;
    }


    public void markAsReady() {

        if (this.orderStatus != OrderStatus.IN_PREPARATION) {
            throw new InvalidOrderStatusException(
                    "Order cannot be marked as ready from status "
                            + this.orderStatus
            );
        }

        this.orderStatus = OrderStatus.READY;
    }


    public void complete() {

        if (this.orderStatus != OrderStatus.READY) {
            throw new InvalidOrderStatusException(
                    "Order cannot be completed from status "
                            + this.orderStatus
            );
        }

        this.orderStatus = OrderStatus.COMPLETED;
    }
}

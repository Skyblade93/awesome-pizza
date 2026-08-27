package it.test.awesome_pizzeria.repository;

import it.test.awesome_pizzeria.entity.Order;
import it.test.awesome_pizzeria.entity.OrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    Optional<Order> findByOrderCode(String orderCode);

    List<Order> findByOrderStatusOrderByCreatedAtAsc(
            OrderStatus orderStatus
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Order> findFirstByOrderStatusOrderByCreatedAtAsc(
            OrderStatus orderStatus
    );
}

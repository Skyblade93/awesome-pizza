package it.test.awesome_pizzeria.repository;

import it.test.awesome_pizzeria.entity.Pizza;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PizzaRepository extends JpaRepository<Pizza, UUID> {
}

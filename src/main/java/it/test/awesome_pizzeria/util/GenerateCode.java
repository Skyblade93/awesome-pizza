package it.test.awesome_pizzeria.util;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class GenerateCode {

    public String generate() {
        return "ORD-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }
}
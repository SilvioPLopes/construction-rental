package com.constructionrental.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {

    @Test
    void deveCriarClienteCompleto() {
        Customer customer = new Customer(
                1L,
                "Maria Silva",
                "111.222.333-44",
                "maria@email.com",
                "(11) 99999-0000",
                "Av. Paulista, 1000 - SP"
        );

        assertNotNull(customer);
        assertEquals("Maria Silva", customer.getName());
        assertEquals("(11) 99999-0000", customer.getPhone());
    }

    @Test
    void naoDeveCriarClienteSemTelefone() {
        assertThrows(IllegalArgumentException.class, () -> new Customer(1L, "Maria", "123", "email@teste.com", null, "Rua A"));
    }

    @Test
    void naoDeveCriarClienteSemEndereco() {
        assertThrows(IllegalArgumentException.class, () -> new Customer(1L, "Maria", "123", "email@teste.com", "9999-9999", ""));
    }
}
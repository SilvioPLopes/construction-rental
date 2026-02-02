package com.constructionrental.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class RentalTest {


    Customer customer = new Customer(1L, "João", "123", "email", "11999", "Rua A");
    Machine machine = new Machine(1L, "Trator", "Desc", BigDecimal.TEN, MachineStatus.AVAILABLE);

    @Test
    void deveCriarAluguelValido() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        LocalDateTime fim = LocalDateTime.now().plusDays(5);

        Rental rental = new Rental(customer, machine, inicio, fim);


        assertDoesNotThrow(rental::validate);

        assertEquals(customer, rental.getCustomer());
    }

    @Test
    void naoDeveCriarAluguelComDataFinalAntesDaInicial() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(5);
        LocalDateTime fim = LocalDateTime.now().plusDays(1); // Data errada (antes do início)

        Rental rental = new Rental(customer, machine, inicio, fim);


        assertThrows(IllegalArgumentException.class, rental::validate);
    }

    @Test
    void naoDeveCriarAluguelSemCliente() {
        Rental rental = new Rental(null, machine, LocalDateTime.now(), LocalDateTime.now().plusDays(1));

        assertThrows(IllegalArgumentException.class, rental::validate);
    }
}
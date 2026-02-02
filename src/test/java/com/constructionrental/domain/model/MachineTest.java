package com.constructionrental.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MachineTest {

    @Test
    void deveCriarMaquinaValida() {
        Machine machine = new Machine(1L, "Trator", "Forte", new BigDecimal("100.00"), MachineStatus.AVAILABLE);
        assertNotNull(machine);
        assertEquals("Trator", machine.getName());
    }

    @Test
    void naoDeveCriarMaquinaComPrecoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Machine(1L, "Trator", "Desc", new BigDecimal("-50.00"), MachineStatus.AVAILABLE));
    }

    @Test
    void naoDeveAlugarMaquinaJaAlugada() {
        Machine machine = new Machine(1L, "Trator", "Desc", new BigDecimal("100.00"), MachineStatus.RENTED);

        assertThrows(IllegalStateException.class, machine::rent);
    }
}
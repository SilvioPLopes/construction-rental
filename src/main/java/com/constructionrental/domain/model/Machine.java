package com.constructionrental.domain.model;

import com.constructionrental.application.service.exception.BusinessException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Machine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private BigDecimal dailyPrice;
    private MachineStatus status;
    @Version
    private Long version;

    public Machine(Long id, String name, String description, BigDecimal dailyPrice, MachineStatus status) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome da máquina é obrigatório e não pode ser vazio.");
        }
        if (dailyPrice == null || dailyPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O preço deve ser maior que zero.");
        }

        this.id = id;
        this.name = name;
        this.description = description;
        this.dailyPrice = dailyPrice;
        this.status = status;
    }

    public void rent() {
        if (status != MachineStatus.AVAILABLE) {
            throw new BusinessException("Máquina indisponível para aluguel. Status atual: " + status);
        }
        this.status = MachineStatus.RENTED;
    }

    public void returnMachine() {
        if (status != MachineStatus.RENTED) {
            throw new BusinessException("Não é possível devolver uma máquina que não está alugada.");
        }
        this.status = MachineStatus.AVAILABLE;
    }

    // NOVO MÉTODO: Devolução com dano
    public void returnBroken() {
        if (status != MachineStatus.RENTED) {
            throw new BusinessException("Não é possível reportar dano em uma máquina que não está alugada.");
        }
        this.status = MachineStatus.BROKEN;
    }
    public void repair() {
        if (status != MachineStatus.BROKEN && status != MachineStatus.MAINTENANCE) {
            throw new BusinessException("Apenas máquinas quebradas ou em manutenção podem ser reparadas.");
        }
        this.status = MachineStatus.AVAILABLE;
    }
}
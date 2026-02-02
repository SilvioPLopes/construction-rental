package com.constructionrental.domain.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;


    @ManyToOne
    @JoinColumn(name = "machine_id", nullable = false)
    private Machine machine;

    @Column(nullable = false)
    private LocalDateTime startDate;

    @Column(nullable = false)
    private LocalDateTime endDate;

    private LocalDateTime actualReturnDate;

    private BigDecimal totalValue;


    public Rental(Customer customer, Machine machine, LocalDateTime startDate, LocalDateTime endDate) {
        this.customer = customer;
        this.machine = machine;
        this.startDate = startDate;
        this.endDate = endDate;
    }


    public void finalizeRental(LocalDateTime returnDate) {
        this.actualReturnDate = returnDate;

        if (returnDate.isAfter(endDate)) {
            long extraDays = ChronoUnit.DAYS.between(endDate, returnDate);
            if (extraDays < 1) extraDays = 1;

            BigDecimal penalty = machine.getDailyPrice().multiply(BigDecimal.valueOf(extraDays));

            if (this.totalValue == null) this.totalValue = BigDecimal.ZERO;
            this.totalValue = this.totalValue.add(penalty);
        }
    }

    @PrePersist
    public void validate() {
        if (customer == null) throw new IllegalArgumentException("O cliente é obrigatório.");
        if (machine == null) throw new IllegalArgumentException("A máquina é obrigatória.");
        if (startDate == null) throw new IllegalArgumentException("A data de início é obrigatória.");
        if (endDate == null) throw new IllegalArgumentException("A data de fim é obrigatória.");
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("A data de devolução deve ser posterior à data de início.");
        }
    }
}
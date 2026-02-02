package com.constructionrental.application.service;

import com.constructionrental.application.service.exception.BusinessException;
import com.constructionrental.domain.model.Customer;
import com.constructionrental.domain.model.Machine;
import com.constructionrental.domain.model.MachineStatus;
import com.constructionrental.domain.model.Rental;
import com.constructionrental.infrastructure.adapters.out.persistence.SpringCustomerRepository;
import com.constructionrental.infrastructure.adapters.out.persistence.SpringMachineRepository;
import com.constructionrental.infrastructure.adapters.out.persistence.SpringRentalRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class RentalService {

    private final SpringRentalRepository rentalRepository;
    private final SpringMachineRepository machineRepository;
    private final SpringCustomerRepository customerRepository;

    @Transactional
    public Rental rentMachine(Rental rental) {
        Customer customer = customerRepository.findById(rental.getCustomer().getId())
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado."));

        if (customer.isBlocked()) {
            throw new BusinessException("Cliente bloqueado por baixo score. Pontuação atual: " + customer.getScore());
        }

        Machine machine = machineRepository.findById(rental.getMachine().getId())
                .orElseThrow(() -> new IllegalArgumentException("Máquina não encontrada."));

        if (machine.getStatus() != MachineStatus.AVAILABLE) {
            throw new BusinessException("Máquina indisponível para aluguel. Status: " + machine.getStatus());
        }

        machine.setStatus(MachineStatus.RENTED);
        machineRepository.save(machine);

        long days = ChronoUnit.DAYS.between(rental.getStartDate(), rental.getEndDate());
        if (days < 1) days = 1;

        BigDecimal totalValue = machine.getDailyPrice().multiply(BigDecimal.valueOf(days));


        BigDecimal discountPercentage = BigDecimal.ZERO;


        long activeRentals = rentalRepository.countActiveRentals(customer.getId());
        long totalMachines = activeRentals + 1;

        if (totalMachines >= 15) {
            discountPercentage = discountPercentage.add(new BigDecimal("0.10")); // 10%
        } else if (totalMachines >= 7) {
            discountPercentage = discountPercentage.add(new BigDecimal("0.08")); // 8%
        } else if (totalMachines >= 3) {
            discountPercentage = discountPercentage.add(new BigDecimal("0.05")); // 5%
        }

        if (customer.getScore() != null && customer.getScore() > 200) {
            discountPercentage = discountPercentage.add(new BigDecimal("0.10")); // +10%
        }

        if (discountPercentage.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discountValue = totalValue.multiply(discountPercentage);
            totalValue = totalValue.subtract(discountValue);
        }

        rental.setTotalValue(totalValue.setScale(2, java.math.RoundingMode.FLOOR));

        rental.setCustomer(customer);
        rental.setMachine(machine);
        return rentalRepository.save(rental);
    }

    @Transactional
    public void returnMachine(Long rentalId, boolean isBroken) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("Aluguel não encontrado."));


        rental.finalizeRental(LocalDateTime.now());


        Customer customer = rental.getCustomer();


        if (isBroken) {

            rental.getMachine().returnBroken();
            customer.reduceScore(50);
        } else {

            rental.getMachine().returnMachine();

            if (rental.getActualReturnDate().isAfter(rental.getEndDate())) {
                long daysLate = ChronoUnit.DAYS.between(rental.getEndDate(), rental.getActualReturnDate());
                if (daysLate < 1) daysLate = 1;

                customer.reduceScore((int) daysLate * 5);
            } else {
                customer.addScore(10);
            }
        }


        rentalRepository.save(rental);
        machineRepository.save(rental.getMachine());
        customerRepository.save(customer); // <--- Atualiza o score no banco
    }
}
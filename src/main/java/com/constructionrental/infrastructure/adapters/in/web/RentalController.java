package com.constructionrental.infrastructure.adapters.in.web;

import com.constructionrental.application.service.RentalService;
import com.constructionrental.domain.model.Customer;
import com.constructionrental.domain.model.Machine;
import com.constructionrental.domain.model.Rental;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    @PostMapping
    public ResponseEntity<Rental> create(@RequestBody RentalRequest request) {
        // 1. Cria o Cliente apenas com o ID (vindo do DTO)
        Customer customer = new Customer();
        customer.setId(request.customerId());

        // 2. Cria a Máquina apenas com o ID (vindo do DTO)
        Machine machine = new Machine();
        machine.setId(request.machineId());

        // 3. Monta a Entidade Rental para passar para o Service
        Rental rental = new Rental();
        rental.setCustomer(customer);
        rental.setMachine(machine);
        rental.setStartDate(request.startDate());
        rental.setEndDate(request.endDate());

        // 4. Chama o serviço
        Rental newRental = rentalService.rentMachine(rental);

        return ResponseEntity.created(URI.create("/rentals/" + newRental.getId()))
                .body(newRental);
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<Void> returnMachine(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "false") boolean isBroken
    ) {
        rentalService.returnMachine(id, isBroken);
        return ResponseEntity.noContent().build();
    }
}
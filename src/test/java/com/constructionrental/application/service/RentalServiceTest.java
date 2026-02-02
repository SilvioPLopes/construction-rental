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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class RentalServiceTest {

    @Autowired
    private RentalService rentalService;

    @Autowired
    private SpringCustomerRepository customerRepository;

    @Autowired
    private SpringMachineRepository machineRepository;

    @Autowired
    private SpringRentalRepository rentalRepository;

    @Test
    void deveRealizarAluguelComSucessoECalcularValor() {

        Customer customer = customerRepository.save(new Customer(null, "Teste", "999.999.999-99", "email@teste.com", "1199999", "Rua Teste"));
        Machine machine = machineRepository.save(new Machine(null, "Escavadeira", "Forte", new BigDecimal("500"), MachineStatus.AVAILABLE));

        Rental rental = new Rental();
        rental.setCustomer(customer);
        rental.setMachine(machine);
        rental.setStartDate(LocalDateTime.now().plusDays(1));
        rental.setEndDate(LocalDateTime.now().plusDays(5));

        Rental rentalSalvo = rentalService.rentMachine(rental);

        assertNotNull(rentalSalvo.getId());
        assertEquals(MachineStatus.RENTED, rentalSalvo.getMachine().getStatus());
        assertEquals(0, new BigDecimal("2000").compareTo(rentalSalvo.getTotalValue()), "O valor total deve ser 2000");
    }

    @Test
    void deveRealizarCicloCompletoAluguelEDevolucao() {

        Customer customer = customerRepository.save(new Customer(null, "Ciclo", "111.222.333-44", "ciclo@teste.com", "11999", "Rua C"));
        Machine machine = machineRepository.save(new Machine(null, "Trator Retorno", "Forte", new BigDecimal("100"), MachineStatus.AVAILABLE));

        Rental rental = new Rental();
        rental.setCustomer(customer);
        rental.setMachine(machine);
        rental.setStartDate(LocalDateTime.now().plusDays(1));
        rental.setEndDate(LocalDateTime.now().plusDays(5));

        Rental rentalSalvo = rentalService.rentMachine(rental);
        Long rentalId = rentalSalvo.getId();


        assertEquals(MachineStatus.RENTED, machineRepository.findById(machine.getId()).get().getStatus());


        rentalService.returnMachine(rentalId, false);


        Machine machineAtualizada = machineRepository.findById(machine.getId()).get();
        Rental rentalAtualizado = rentalRepository.findById(rentalId).get();

        assertEquals(MachineStatus.AVAILABLE, machineAtualizada.getStatus(), "A máquina deve estar disponível novamente após a devolução");
        assertNotNull(rentalAtualizado.getActualReturnDate(), "A data de devolução real deve estar registrada");
    }

    @Test
    void deveLancarErroAoAlugarMaquinaJaAlugada() {

        Customer customer1 = customerRepository.save(new Customer(null, "João", "111.111.111-11", "joao@email.com", "123", "Rua A"));
        Customer customer2 = customerRepository.save(new Customer(null, "Maria", "222.222.222-22", "maria@email.com", "456", "Rua B"));

        Machine machine = machineRepository.save(new Machine(null, "Trator Disputado", "Forte", new BigDecimal("100"), MachineStatus.AVAILABLE));


        Rental rental1 = new Rental();
        rental1.setCustomer(customer1);
        rental1.setMachine(machine);
        rental1.setStartDate(LocalDateTime.now().plusDays(1));
        rental1.setEndDate(LocalDateTime.now().plusDays(5));

        rentalService.rentMachine(rental1);


        Rental rental2 = new Rental();
        rental2.setCustomer(customer2);
        rental2.setMachine(machine);
        rental2.setStartDate(LocalDateTime.now().plusDays(2));
        rental2.setEndDate(LocalDateTime.now().plusDays(6));


        BusinessException exception = assertThrows(BusinessException.class, () -> {
            rentalService.rentMachine(rental2);
        });


        assertEquals("Máquina indisponível para aluguel. Status: RENTED", exception.getMessage());
    }

    @Test
    void deveAplicarDescontoDePacoteParaSeteMaquinas() {

        Customer customer = customerRepository.save(new Customer(null, "Cliente Atacadista", "555.555.555-55", "atacado@teste.com", "119999", "Rua D"));

        criarAlugueisFicticios(customer, 6);

        Machine machine = machineRepository.save(new Machine(null, "Máquina Nova", "Forte", new BigDecimal("100.00"), MachineStatus.AVAILABLE));

        Rental rental = new Rental();
        rental.setCustomer(customer);
        rental.setMachine(machine);
        rental.setStartDate(LocalDateTime.now().plusDays(1));
        rental.setEndDate(LocalDateTime.now().plusDays(6));

        Rental novoAluguel = rentalService.rentMachine(rental);


        BigDecimal valorEsperado = new BigDecimal("460.00");

        assertEquals(0, valorEsperado.compareTo(novoAluguel.getTotalValue()),
                "O valor deve ter 8% de desconto. Valor calculado: " + novoAluguel.getTotalValue());
    }

    @Test
    void deveLancarErroDeConcorrenciaAoTentarAtualizarMaquinaDesatualizada() {

        Machine maquinaInicial = machineRepository.saveAndFlush(new Machine(null, "Trator Concorrência", "Forte", BigDecimal.TEN, MachineStatus.AVAILABLE));

        // Guardamos o ID e a Versão original (0)
        Long id = maquinaInicial.getId();
        Long versaoAntiga = maquinaInicial.getVersion();


        Machine usuarioA = machineRepository.findById(id).get();
        usuarioA.setStatus(MachineStatus.RENTED);
        machineRepository.saveAndFlush(usuarioA);


        Machine usuarioB = new Machine();
        usuarioB.setId(id);
        usuarioB.setVersion(versaoAntiga);
        usuarioB.setName("Trator Concorrência");
        usuarioB.setDailyPrice(BigDecimal.TEN);
        usuarioB.setStatus(MachineStatus.MAINTENANCE);


        assertThrows(org.springframework.orm.ObjectOptimisticLockingFailureException.class, () -> {
            machineRepository.save(usuarioB);
        });
    }

    private void criarAlugueisFicticios(Customer customer, int quantidade) {
        IntStream.range(0, quantidade).forEach(i -> {
            Machine m = machineRepository.save(new Machine(null, "Maq " + i, "Desc", new BigDecimal("100"), MachineStatus.AVAILABLE));

            Rental r = new Rental();
            r.setCustomer(customer);
            r.setMachine(m);
            r.setStartDate(LocalDateTime.now());
            r.setEndDate(LocalDateTime.now().plusDays(5));
            r.setTotalValue(new BigDecimal("500"));


            m.setStatus(MachineStatus.RENTED);
            machineRepository.save(m);
            rentalRepository.save(r);
        });
    }
}
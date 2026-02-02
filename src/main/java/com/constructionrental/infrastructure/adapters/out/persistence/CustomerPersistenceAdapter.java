package com.constructionrental.infrastructure.adapters.out.persistence;

import com.constructionrental.application.ports.out.CustomerRepositoryPort;
import com.constructionrental.domain.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CustomerPersistenceAdapter implements CustomerRepositoryPort {

    private final SpringCustomerRepository springCustomerRepository;

    @Override
    public Customer save(Customer customer) {
        return springCustomerRepository.save(customer);
    }

    @Override
    public Optional<Customer> findByCpf(String cpf) {
        return springCustomerRepository.findByCpf(cpf);
    }
}
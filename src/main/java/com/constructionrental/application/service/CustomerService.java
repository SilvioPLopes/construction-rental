package com.constructionrental.application.service;

import com.constructionrental.application.ports.out.CustomerRepositoryPort;
import com.constructionrental.domain.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepositoryPort customerRepositoryPort;

    public Customer createCustomer(Customer customer) {
        if (customerRepositoryPort.findByCpf(customer.getCpf()).isPresent()) {
            throw new IllegalArgumentException("Já existe um cliente cadastrado com este CPF.");
        }
        return customerRepositoryPort.save(customer);
    }
}
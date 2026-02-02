package com.constructionrental.application.ports.out;

import com.constructionrental.domain.model.Customer;

import java.util.Optional;

public interface CustomerRepositoryPort {
    Customer save(Customer customer);
    Optional<Customer> findByCpf(String cpf);
}
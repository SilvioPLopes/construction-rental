package com.constructionrental.domain.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String cpf;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private String address;

    private Integer score;


    public Customer(Long id, String name, String cpf, String email, String phone, String address) {
        this.id = id;
        this.name = name;
        this.cpf = cpf;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.score = 100;
        validate();
    }

    public void addScore(int points) {
        if (this.score == null) this.score = 100;
        this.score += points;
    }

    public void reduceScore(int points) {
        if (this.score == null) this.score = 100;
        this.score -= points;
    }

    public boolean isBlocked() {
        return this.score != null && this.score < 0;
    }


    @PrePersist
    public void validate() {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("O nome é obrigatório.");
        if (cpf == null || cpf.isBlank()) throw new IllegalArgumentException("O CPF é obrigatório.");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("O e-mail é obrigatório.");
        if (phone == null || phone.isBlank()) throw new IllegalArgumentException("O telefone é obrigatório.");
        if (address == null || address.isBlank()) throw new IllegalArgumentException("O endereço é obrigatório.");
    }
}
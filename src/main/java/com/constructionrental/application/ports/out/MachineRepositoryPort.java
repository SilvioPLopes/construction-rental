package com.constructionrental.application.ports.out;

import com.constructionrental.domain.model.Machine;

import java.util.List;
import java.util.Optional;

public interface MachineRepositoryPort {

    Machine save(Machine machine);

    Optional<Machine> findById(Long id);

    List<Machine> findAll();
}
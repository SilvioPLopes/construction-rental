package com.constructionrental.infrastructure.adapters.out.persistence;

import com.constructionrental.application.ports.out.MachineRepositoryPort;
import com.constructionrental.domain.model.Machine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MachinePersistenceAdapter implements MachineRepositoryPort {

    private final SpringMachineRepository springMachineRepository;

    @Override
    public Machine save(Machine machine) {
        return springMachineRepository.save(machine);
    }

    @Override
    public Optional<Machine> findById(Long id) {
        return springMachineRepository.findById(id);
    }

    @Override
    public List<Machine> findAll() {
        return springMachineRepository.findAll();
    }
}
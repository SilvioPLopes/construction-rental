package com.constructionrental.application.service;

import com.constructionrental.application.ports.out.MachineRepositoryPort;
import com.constructionrental.domain.model.Machine;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MachineService {

    private final MachineRepositoryPort machineRepository;

    public List<Machine> listAll() {
        return machineRepository.findAll();
    }

    public Machine save(Machine machine) {
        return machineRepository.save(machine);
    }

    @Transactional
    public void repairMachine(Long id) {
        Machine machine = machineRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Máquina não encontrada."));

        machine.repair(); // Chama a regra da entidade

        machineRepository.save(machine);
    }
}
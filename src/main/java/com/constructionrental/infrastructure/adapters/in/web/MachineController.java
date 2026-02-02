package com.constructionrental.infrastructure.adapters.in.web;

import com.constructionrental.application.service.MachineService;
import com.constructionrental.domain.model.Machine;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/machines")
@RequiredArgsConstructor
public class MachineController {

    private final MachineService service;

    @PostMapping
    public Machine create(@RequestBody Machine machine) {
        return service.save(machine);
    }

    @GetMapping
    public List<Machine> list() {
        return service.listAll();
    }

    @PatchMapping("/{id}/repair")
    public ResponseEntity<Void> repair(@PathVariable Long id) {
        service.repairMachine(id);
        return ResponseEntity.noContent().build();
    }
}
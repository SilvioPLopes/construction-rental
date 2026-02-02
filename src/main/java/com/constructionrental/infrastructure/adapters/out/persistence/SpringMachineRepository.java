package com.constructionrental.infrastructure.adapters.out.persistence;

import com.constructionrental.domain.model.Machine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringMachineRepository extends JpaRepository<Machine, Long> {
}
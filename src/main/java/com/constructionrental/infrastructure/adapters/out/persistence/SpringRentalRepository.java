package com.constructionrental.infrastructure.adapters.out.persistence;

import com.constructionrental.domain.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringRentalRepository extends JpaRepository<Rental, Long> {
    @Query("SELECT COUNT(r) FROM Rental r WHERE r.customer.id = :customerId AND r.actualReturnDate IS NULL")
    long countActiveRentals(@Param("customerId") Long customerId);
}
package com.constructionrental.infrastructure.adapters.in.web;

import java.time.LocalDateTime;

public record RentalRequest(
        Long customerId,
        Long machineId,
        LocalDateTime startDate,
        LocalDateTime endDate
) {}
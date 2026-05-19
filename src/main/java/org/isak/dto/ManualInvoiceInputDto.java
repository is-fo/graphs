package org.isak.dto;

import java.time.LocalDate;

public record ManualInvoiceInputDto(
        LocalDate date,
        String supplierName,
        String description,
        Double totalAmount,
        Double vatAmount
) {}
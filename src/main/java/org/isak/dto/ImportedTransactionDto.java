package org.isak.dto;

import java.util.List;

public record ImportedTransactionDto(
        String id,
        String date,
        String type,
        String supplierName,
        String description,
        Double totalAmount,
        List<BokforingsradDto> accountingRows
) {}

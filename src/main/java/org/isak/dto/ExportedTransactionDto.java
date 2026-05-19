package org.isak.dto;

import java.util.List;

public record ExportedTransactionDto(
        String id,
        String date,
        String type,
        String supplierName,
        String description,
        Double totalAmount,
        Double momsAmount,
        String status,
        String aiReasoning,
        String aiExplanation,
        List<BokforingsradDto> accountingRows
) {}

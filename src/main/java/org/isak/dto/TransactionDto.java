package org.isak.dto;

import java.util.List;

public record TransactionDto(
        String id,
        String date,
        String description,
        List<BokforingsradDto> rows
) {}

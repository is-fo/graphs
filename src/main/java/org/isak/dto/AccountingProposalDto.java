package org.isak.dto;

import java.util.List;

public record AccountingProposalDto(
        String reasoning,
        String explanation,
        List<BokforingsradDto> rows
) {}

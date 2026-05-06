package org.isak.dto;

public record BokforingsradDto(
        String accountNumber,
        double amount,
        String type
) {}

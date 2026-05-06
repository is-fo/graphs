package org.isak.dto;

import java.util.List;

public record BasAccountDto(
        String code,
        String name,
        List<String> metadata,
        List<BasAccountDto> children
) {}

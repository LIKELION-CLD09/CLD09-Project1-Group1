package com.firstproject.accountbook.domain.transaction.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class TransactionSingleResponseDto {
    @NotNull
    private Long id;

    @NotNull
    private String date;

    @NotNull
    private String category;

    @NotNull
    private String type;

    @NotNull
    @Positive
    private Long amount;

    private String description;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

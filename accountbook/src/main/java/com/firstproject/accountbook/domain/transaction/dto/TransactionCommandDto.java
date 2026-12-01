package com.firstproject.accountbook.domain.transaction.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class TransactionCommandDto {
    @NotNull
    private String date;

    @NotNull
    private String category;

    @NotNull
    private TransactionType type;

    @NotNull
    @Positive
    private Long amount;

    private String memo;
}

package com.firstproject.accountbook.domain.transaction.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDateTime;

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

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}

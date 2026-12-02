package com.firstproject.accountbook.domain.transaction.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.firstproject.accountbook.domain.transaction.entity.Transaction;
import lombok.Getter;
import lombok.Builder;

@Getter 
@Builder 
public class TransactionResponse {

    private final Long id;
    private final String date; //엔티티의 transcationDate
    private final String category;
    private final String type;
    private final Long amount;
    private final String memo; //엔티티의 descriprion

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private final LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private final LocalDateTime updatedAt;

    public static TransactionResponse from (Transaction transaction) {
        return TransactionResponse.builder()
            .id(transaction.getId())
            .date(transaction.getTransactionDate())
            .category (transaction.getCategory())
            .type(transaction.getType())
            .amount(transaction.getAmount())
            .memo(transaction.getDescription())
            .createdAt(transaction.getCreatedAt())
            .updatedAt(transaction.getUpdatedAt())
            .build();
    }
}

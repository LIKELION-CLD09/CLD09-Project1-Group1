package com.firstproject.accountbook.domain.transaction.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.firstproject.accountbook.domain.transaction.entity.Transaction;
import lombok.Getter;

@Getter 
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

    public TransactionResponse(Transaction transaction) {
        this.id = transaction.getId();
        this.date = transaction.getTransactionDate();
        this.category = transaction.getCategory();
        this.type = transaction.getType();
        this.amount = transaction.getAmount();
        this.memo = transaction.getDescription();
        this.createdAt = transaction.getCreatedAt();
        this.updatedAt = transaction.getUpdatedAt();
    }
    public static TransactionResponse from (Transaction transaction) {
        return new TransactionResponse(transaction);
    }
}

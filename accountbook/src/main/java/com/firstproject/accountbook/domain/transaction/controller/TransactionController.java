package com.firstproject.accountbook.domain.transaction.controller;

import com.firstproject.accountbook.domain.transaction.dto.TransactionResponse;
import com.firstproject.accountbook.domain.transaction.service.TransactionService;
import com.firstproject.accountbook.global.common.ApiResponse;
import com.firstproject.accountbook.global.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;



@RestController 
@RequestMapping ("/api/v1/transactions")
@RequiredArgsConstructor 
public class TransactionController {
    
    private final TransactionService transactionService;

    @GetMapping
    public ApiResponse<List<TransactionResponse>> getTransactions(
        @AuthenticationPrincipal CustomUserDetails userDetails,
        @RequestParam (required = false) String yearMonth,
        @RequestParam (required = false) String date) 
        
           { List<TransactionResponse> transactions = 
            transactionService.getTransactions(userDetails.getUserId(), yearMonth, date);
        
            return ApiResponse.ok(transactions);}

    
    }
    

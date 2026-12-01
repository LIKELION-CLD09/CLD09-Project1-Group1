package com.firstproject.accountbook.domain.transaction.controller;

import com.firstproject.accountbook.domain.transaction.dto.TransactionCommandDto;
import com.firstproject.accountbook.domain.transaction.dto.TransactionSingleResponseDto;
import com.firstproject.accountbook.domain.transaction.service.TransactionCommandService;
import com.firstproject.accountbook.global.common.ApiResponse;
import com.firstproject.accountbook.global.security.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "거래내역 관리 (CUD)", description = "거래내역 생성, 수정, 삭제 API")
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionCommandController {
    private final TransactionCommandService transactionCommandService;

    @Operation(summary = "거래내역 생성", description = "새로운 거래내역을 등록합니다.")
    @PostMapping
    public ApiResponse<Long> createTransaction(@AuthenticationPrincipal CustomUserDetails principal,
                                               @Valid @RequestBody TransactionCommandDto request) {

        return ApiResponse.ok(transactionCommandService.createTransaction(principal, request));
    }

    @Operation(summary = "거래 내역 단건 조회", description = "거래 내역을 단건 조회합니다.")
    @GetMapping
    public ApiResponse<TransactionSingleResponseDto> getTransaction(@AuthenticationPrincipal CustomUserDetails principal,
                                                                    @NotNull @PathVariable Long id,
                                                                    @Valid @RequestBody TransactionCommandDto request) {

        return ApiResponse.ok(transactionCommandService.getTransaction(principal, id, request));
    }

    @Operation(summary = "거래내역 수정", description = "기존 거래내역의 금액, 내용 등을 수정합니다.")
    @PutMapping
    public ApiResponse<Long> updateTransaction(@AuthenticationPrincipal CustomUserDetails principal,
                                               @NotNull @PathVariable Long id,
                                               @Valid @RequestBody TransactionCommandDto request) {

        return ApiResponse.ok(transactionCommandService.updateTransaction(principal, id, request));
    }

    @Operation(summary = "거래내역 삭제", description = "특정 거래내역을 삭제합니다.")
    @DeleteMapping
    public ApiResponse<Long> deleteTransaction(@AuthenticationPrincipal CustomUserDetails principal,
                                               @NonNull @PathVariable Long id) {

        return ApiResponse.ok(transactionCommandService.deleteTransaction(principal, id));
    }
}

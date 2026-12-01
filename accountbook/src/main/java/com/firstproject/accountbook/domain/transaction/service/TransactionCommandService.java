package com.firstproject.accountbook.domain.transaction.service;

import com.firstproject.accountbook.domain.account.entity.Account;
import com.firstproject.accountbook.domain.transaction.AccountRepository;
import com.firstproject.accountbook.domain.transaction.dto.TransactionCommandDto;
import com.firstproject.accountbook.domain.transaction.dto.TransactionSingleResponseDto;
import com.firstproject.accountbook.domain.transaction.entity.Transaction;
import com.firstproject.accountbook.domain.transaction.repository.TransactionRepository;
import com.firstproject.accountbook.domain.user.entity.User;
import com.firstproject.accountbook.domain.user.repository.UserRepository;
import com.firstproject.accountbook.global.exception.BusinessException;
import com.firstproject.accountbook.global.exception.ErrorCode;
import com.firstproject.accountbook.global.security.CustomUserDetails;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionCommandService {
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository; //임의의 accountRepository

    @Transactional
    public Long createTransaction(CustomUserDetails principal, TransactionCommandDto dto){
        Account account = returnAccount(principal);

        Transaction transaction = Transaction.builder()
                .account(account)
                .amount(dto.getAmount())
                .type(dto.getType())
                .category(dto.getCategory())
                .description(dto.getDescription())
                .transactionDate(dto.getDate())
                .build();

        return transactionRepository.save(transaction).getId();
    }

    @Transactional
    public TransactionSingleResponseDto getTransaction(CustomUserDetails principal, Long transactionId, TransactionCommandDto dto){
        Account account = returnAccount(principal);

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new EntityNotFoundException("거래 내역을 찾을 수 없습니다.")); //모든 예외로 던짐

        if (!transaction.getAccount().getId().equals(account.getId())) { //접근 권한 확인
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        return TransactionSingleResponseDto.builder()
                .id(transaction.getId())
                .date(transaction.getTransactionDate())
                .category(transaction.getCategory())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .description(transaction.getDescription())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .build();
    }

    @Transactional
    public Long updateTransaction(CustomUserDetails principal, Long transactionId, TransactionCommandDto dto) {
        Account account = returnAccount(principal);

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new EntityNotFoundException("거래 내역을 찾을 수 없습니다.")); //모든 예외로 던짐

        if (!transaction.getAccount().getId().equals(account.getId())) { //접근 권한 확인
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        transaction.update(
                dto.getAmount(),
                dto.getType(),
                dto.getCategory(),
                dto.getDescription(),
                dto.getDate()
        );

        return transactionId;
    }

    @Transactional
    public Long deleteTransaction(CustomUserDetails principal, Long transactionId){
        Account account = returnAccount(principal);

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new EntityNotFoundException("거래 내역을 찾을 수 없습니다.")); //모든 예외로 던짐

        if (!transaction.getAccount().getId().equals(account.getId())) { //접근 권한 확인
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        transactionRepository.delete(transaction);

        return transactionId;
    }

    // account 리턴해주는 메서드
    private Account returnAccount(CustomUserDetails principal){
        User userId = userRepository.findByEmail(principal.getEmail())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return accountRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND)); //findByUserId 추가해야 할듯
    }
}

package com.firstproject.accountbook.domain.transaction.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.firstproject.accountbook.domain.transaction.dto.TransactionResponse;
import com.firstproject.accountbook.domain.transaction.entity.Transaction;
import com.firstproject.accountbook.domain.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
@Transactional (readOnly = true)
public class TransactionService {
        private final TransactionRepository transactionRepository;

        public List<TransactionResponse> getTransactions(Long userId, String yearMonth, String date) {
            List<Transaction> transactions;

            if (date != null) { //더 구체적인 조건이 date라서 처음 if문 조건으로 사용
                // 일별 거래 조회 
                transactions = transactionRepository.findByAccount_User_IdAndTransactionDate(userId, date);}
            else if (yearMonth != null) {
                //월별 거래 조회
                transactions = transactionRepository.findByAccount_User_IdAndTransactionDateStartingWith(userId, yearMonth);}
            else {
                // 전체 거래 조회
                transactions = transactionRepository.findByAccount_User_Id(userId);}
            
        return transactions.stream() //TransactionResponse으로 dto로 변환하고 결과를 리스트로 반환함
                .map(TransactionResponse::from)
                .toList();
        }
}

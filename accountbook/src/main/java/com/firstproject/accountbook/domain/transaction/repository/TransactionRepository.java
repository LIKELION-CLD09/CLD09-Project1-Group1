package com.firstproject.accountbook.domain.transaction.repository;

import com.firstproject.accountbook.domain.account.entity.Account;
import com.firstproject.accountbook.domain.transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    //월별 거래 조회
     List<Transaction> findByAccount_User_IdAndTransactionDateStartingWith(Long userId, String yearMonth);
    //일별 거래 조회
     List<Transaction> findByAccount_User_IdAndTransactionDate(Long userId, String date);
    //상관없이 본인의 거래 조회
     List<Transaction> findByAccount_User_Id(Long userId);

     // 더미 데이터 확인용
     boolean existsByAccountAndDescriptionStartingWith(Account account, String prefix);
}


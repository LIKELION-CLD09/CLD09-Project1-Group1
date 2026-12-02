package com.firstproject.accountbook.global.dummy;

import com.firstproject.accountbook.domain.account.entity.Account;
import com.firstproject.accountbook.domain.account.repository.AccountRepository;
import com.firstproject.accountbook.domain.transaction.entity.Transaction;
import com.firstproject.accountbook.domain.transaction.repository.TransactionRepository;
import com.firstproject.accountbook.domain.user.entity.User;
import com.firstproject.accountbook.domain.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DummyDataInitializer implements ApplicationRunner {
private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String TEST_EMAIL = "project1test@example.com";

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        User testUser = userRepository.findByEmail(TEST_EMAIL)
                .orElseGet(this::createTestUser);

        Account testAccount = accountRepository.findByUser(testUser)
                .orElseGet(() -> createTestAccount(testUser));

        // 해당 계좌에 이미 시드 데이터가 있는지 체크
        boolean hasSeedData = transactionRepository.existsByAccountAndDescriptionStartingWith(testAccount, "[SEED]");
        if (hasSeedData) {
            log.info("테스트 계좌({})의 초기 거래내역이 이미 존재합니다. 시드 삽입을 건너뜁니다.", testAccount.getId());
            return;
        }

        List<Transaction> transactions = new ArrayList<>();
        int year = 2026;

        for (int month = 9; month <= 12; month++) {
            transactions.addAll(createMonthlyTransactions(testAccount, year, month));
        }

        transactionRepository.saveAll(transactions);
        log.info("테스트 계정({}) 및 9~12월 거래내역 {}건 자동 삽입 완료", TEST_EMAIL, transactions.size());
    }

    private User createTestUser() {
        User user = User.builder()
                .email(TEST_EMAIL)
                .password(passwordEncoder.encode("test1234"))
                .name("tester")
                .phoneNumber("01011111111")
                .build();
        return userRepository.save(user);
    }

    private Account createTestAccount(User user) {
        Account account = Account.builder()
                .user(user)
                .build();
        return accountRepository.save(account);
    }

    private List<Transaction> createMonthlyTransactions(Account account, int year, int month) {
        List<Transaction> list = new ArrayList<>();

        // 1. 수입: 매월 25일 급여 + 월별 추가 수입
        list.add(buildTx(account, "INCOME", "급여", 2800000L,
                formatDate(year, month, 25), "[SEED] " + month + "월 급여"));

        if (month == 9 || month == 11) {
            list.add(buildTx(account, "INCOME", "용돈/기타수입", 150000L,
                    formatDate(year, month, 10), "[SEED] " + month + "월 추가 수입"));
        } else if (month == 12) {
            list.add(buildTx(account, "INCOME", "상여/보너스", 500000L,
                    formatDate(year, month, 20), "[SEED] 12월 연말 상여"));
        }

        // 2. 고정 지출: 매월 1일 주거/통신
        list.add(buildTx(account, "EXPENSE", "주거/관리비", 550000L,
                formatDate(year, month, 1), "[SEED] " + month + "월 월세/관리비"));
        list.add(buildTx(account, "EXPENSE", "통신비", 65000L,
                formatDate(year, month, 5), "[SEED] " + month + "월 휴대폰/인터넷"));

        // 3. 변동 지출: 식비, 카페, 교통, 쇼핑/생활
        list.add(buildTx(account, "EXPENSE", "식비", 18000L,
                formatDate(year, month, 3), "[SEED] 점심 식사"));
        list.add(buildTx(account, "EXPENSE", "카페/간식", 6500L,
                formatDate(year, month, 7), "[SEED] 커피 및 디저트"));
        list.add(buildTx(account, "EXPENSE", "교통비", 72000L,
                formatDate(year, month, 12), "[SEED] 대중교통 정기/이용"));
        list.add(buildTx(account, "EXPENSE", "식비", 42000L,
                formatDate(year, month, 16), "[SEED] 저녁 모임/외식"));
        list.add(buildTx(account, "EXPENSE", "쇼핑/생활", (month == 11 || month == 12) ? 145000L : 68000L,
                formatDate(year, month, 21), "[SEED] 생필품/쇼핑"));

        return list;
    }

    // "2026-9-1" 형태로 앞자리 0 없이 문자열 조합
    private String formatDate(int year, int month, int day) {
        return year + "-" + month + "-" + day;
    }

    private Transaction buildTx(Account account, String typeName, String categoryName,
                              Long amount, String date, String memo) {
        // 실제 Transaction 엔티티의 필드명, Enum(TransactionType 등)에 맞춰 주석 해제 및 수정
        return Transaction.builder()
                .account(account)
                .type(typeName)
                .amount(amount)
                .category(categoryName)
                .transactionDate(date)
                .description(memo)
                .build();
    }
}

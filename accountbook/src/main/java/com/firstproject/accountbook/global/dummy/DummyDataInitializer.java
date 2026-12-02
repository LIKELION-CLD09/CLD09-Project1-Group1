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
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${TEST_USER_EMAIL:project1test@example.com}")
    private String testEmail;

    @Value("${TEST_USER_PHONE:01011111111}")
    private String testPhoneNumber;

    @Value("${TEST_USER_PASSWORD:test1234}")
    private String testPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        User testUser = userRepository.findByEmail(testEmail)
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
        log.info("테스트 계정({}) 및 9~12월 거래내역 {}건 자동 삽입 완료", testEmail, transactions.size());
    }

    private User createTestUser() {
        User user = User.builder()
                .email(testEmail)
                .password(passwordEncoder.encode(testPassword))
                .name("tester")
                .phoneNumber(testPhoneNumber)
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

        // ==========================================
        // 1. 고정 내역 (매월 반복되는 고정 수입 / 고정 지출)
        // ==========================================
        list.add(buildTx(account, "INCOME", "급여", 2800000L,
                formatDate(year, month, 25), "[SEED] [고정] " + month + "월 급여"));
        list.add(buildTx(account, "EXPENSES", "주거/관리비", 550000L,
                formatDate(year, month, 1), "[SEED] [고정] " + month + "월 월세 및 관리비"));
        list.add(buildTx(account, "EXPENSES", "통신비", 65000L,
                formatDate(year, month, 5), "[SEED] [고정] " + month + "월 휴대폰/인터넷"));
        list.add(buildTx(account, "EXPENSES", "보험비", 85000L,
                formatDate(year, month, 15), "[SEED] [고정] " + month + "월 실비/건강보험"));

        // ==========================================
        // 2. 비고정 내역 (월별 상황/소비 패턴에 따른 변동 내역)
        // ==========================================
        switch (month) {
            case 9 -> {
                // 9월: 개강/환절기 시작, 비교적 차분한 소비
                list.add(buildTx(account, "INCOME", "용돈/기타수입", 150000L,
                        formatDate(year, month, 10), "[SEED] [비고정] 9월 추가 수입"));
                list.add(buildTx(account, "EXPENSES", "식비", 16000L,
                        formatDate(year, month, 3), "[SEED] [비고정] 점심 식사"));
                list.add(buildTx(account, "EXPENSES", "카페/간식", 6000L,
                        formatDate(year, month, 7), "[SEED] [비고정] 아이스 아메리카노"));
                list.add(buildTx(account, "EXPENSES", "기타/복권", 5000L,
                        formatDate(year, month, 8), "[SEED] [비고정] 이번 주 로또 한 장"));
                list.add(buildTx(account, "EXPENSES", "교통비", 68000L,
                        formatDate(year, month, 12), "[SEED] [비고정] 대중교통 이용"));
                list.add(buildTx(account, "EXPENSES", "외식", 38000L,
                        formatDate(year, month, 16), "[SEED] [비고정] 저녁 외식"));
                list.add(buildTx(account, "EXPENSES", "주유/기름값", 54000L,
                        formatDate(year, month, 19), "[SEED] [비고정] 9월 주유"));
                list.add(buildTx(account, "EXPENSES", "쇼핑/생활", 62000L,
                        formatDate(year, month, 21), "[SEED] [비고정] 환절기 생필품"));
                list.add(buildTx(account, "EXPENSES", "외식", 32000L,
                        formatDate(year, month, 27), "[SEED] [비고정] 주말 분식/야식 외식"));
            }
            case 10 -> {
                // 10월: 야외 활동·주유 증가 + 이스터 에그(로또 5등 당첨)
                list.add(buildTx(account, "EXPENSES", "식비", 18500L,
                        formatDate(year, month, 3), "[SEED] [비고정] 점심 식사"));
                list.add(buildTx(account, "EXPENSES", "카페/간식", 7500L,
                        formatDate(year, month, 7), "[SEED] [비고정] 커피 및 베이커리"));
                list.add(buildTx(account, "EXPENSES", "기타/복권", 5000L,
                        formatDate(year, month, 8), "[SEED] [비고정] 이번 주 로또 한 장"));
                list.add(buildTx(account, "EXPENSES", "교통비", 74000L,
                        formatDate(year, month, 12), "[SEED] [비고정] 대중교통 이용"));
                list.add(buildTx(account, "EXPENSES", "외식", 46000L,
                        formatDate(year, month, 16), "[SEED] [비고정] 가을 저녁 외식"));
                list.add(buildTx(account, "INCOME", "기타수입/행운", 5000L,
                        formatDate(year, month, 18), "[SEED] [비고정] 로또 5등 소확행 당첨"));
                list.add(buildTx(account, "EXPENSES", "주유/기름값", 72000L,
                        formatDate(year, month, 19), "[SEED] [비고정] 10월 나들이 주유"));
                list.add(buildTx(account, "EXPENSES", "쇼핑/생활", 78000L,
                        formatDate(year, month, 21), "[SEED] [비고정] 생활용품 구매"));
                list.add(buildTx(account, "EXPENSES", "외식", 39000L,
                        formatDate(year, month, 28), "[SEED] [비고정] 주말 고기/외식"));
            }
            case 11 -> {
                // 11월: 추워지면서 따뜻한 음료·외식·쇼핑 지출 상승
                list.add(buildTx(account, "INCOME", "용돈/기타수입", 150000L,
                        formatDate(year, month, 10), "[SEED] [비고정] 11월 추가 수입"));
                list.add(buildTx(account, "EXPENSES", "식비", 19000L,
                        formatDate(year, month, 3), "[SEED] [비고정] 점심 식사"));
                list.add(buildTx(account, "EXPENSES", "카페/간식", 8000L,
                        formatDate(year, month, 7), "[SEED] [비고정] 따뜻한 라떼/디저트"));
                list.add(buildTx(account, "EXPENSES", "기타/복권", 5000L,
                        formatDate(year, month, 8), "[SEED] [비고정] 이번 주 로또 한 장"));
                list.add(buildTx(account, "EXPENSES", "교통비", 70000L,
                        formatDate(year, month, 12), "[SEED] [비고정] 대중교통 이용"));
                list.add(buildTx(account, "EXPENSES", "외식", 48000L,
                        formatDate(year, month, 16), "[SEED] [비고정] 저녁 모임 외식"));
                list.add(buildTx(account, "EXPENSES", "주유/기름값", 63000L,
                        formatDate(year, month, 19), "[SEED] [비고정] 11월 주유"));
                list.add(buildTx(account, "EXPENSES", "쇼핑/생활", 135000L,
                        formatDate(year, month, 21), "[SEED] [비고정] 겨울 대비 쇼핑/생필품"));
                list.add(buildTx(account, "EXPENSES", "외식", 41000L,
                        formatDate(year, month, 27), "[SEED] [비고정] 주말 외식"));
            }
            case 12 -> {
                // 12월: 연말 상여 수입 + 모임/외식/선물 지출 증가
                list.add(buildTx(account, "INCOME", "상여/보너스", 500000L,
                        formatDate(year, month, 20), "[SEED] [비고정] 12월 연말 상여"));
                list.add(buildTx(account, "EXPENSES", "식비", 20000L,
                        formatDate(year, month, 3), "[SEED] [비고정] 점심 식사"));
                list.add(buildTx(account, "EXPENSES", "카페/간식", 8500L,
                        formatDate(year, month, 7), "[SEED] [비고정] 카페 음료 및 간식"));
                list.add(buildTx(account, "EXPENSES", "기타/복권", 5000L,
                        formatDate(year, month, 8), "[SEED] [비고정] 연말 기대 로또 한 장"));
                list.add(buildTx(account, "EXPENSES", "교통비", 76000L,
                        formatDate(year, month, 12), "[SEED] [비고정] 대중교통 및 연말 이동"));
                list.add(buildTx(account, "EXPENSES", "외식", 62000L,
                        formatDate(year, month, 16), "[SEED] [비고정] 연말 모임 외식"));
                list.add(buildTx(account, "EXPENSES", "주유/기름값", 67000L,
                        formatDate(year, month, 19), "[SEED] [비고정] 12월 주유"));
                list.add(buildTx(account, "EXPENSES", "쇼핑/생활", 150000L,
                        formatDate(year, month, 21), "[SEED] [비고정] 연말 선물 및 생활쇼핑"));
                list.add(buildTx(account, "EXPENSES", "외식", 54000L,
                        formatDate(year, month, 28), "[SEED] [비고정] 연말 마무리 외식"));
            }
            default -> {
            }
        }

        return list;
    }

    // "2026-09-01" 형태로 월/일 앞자리 0을 붙여 문자열 조합
    private String formatDate(int year, int month, int day) {
        return String.format("%04d-%02d-%02d", year, month, day);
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

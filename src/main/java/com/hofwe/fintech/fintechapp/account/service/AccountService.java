package com.hofwe.fintech.fintechapp.account.service;

import com.hofwe.fintech.fintechapp.account.domain.Account;
import com.hofwe.fintech.fintechapp.account.dto.AccountCreateRequest;
import com.hofwe.fintech.fintechapp.account.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AccountService {

    private IBanGenerator iBanGenerator;
    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }


    /**
     * Opens a new account for the specified user.
     *
     * The method generates a unique IBAN, creates an account with an initial
     * zero balance, and stores it in the database.
     *
     * @param request account opening request containing owner id and currency
     * @return newly opened account
     */
    public Account createAccount(AccountCreateRequest request) {

        Long userId = request.userId();
        String currency = request.currency();

        String accountNumber;
        do {accountNumber = iBanGenerator.generateIBan();
        } while ((accountRepository.findByAccountNumber(accountNumber))
                .isPresent());

        Account account = new Account(userId,accountNumber,BigDecimal.ZERO,currency);
        return accountRepository.save(account);
    }

    @Transactional
    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        if(fromAccountId == null || toAccountId == null) {
            throw new IllegalArgumentException("fromAccountId and toAccountId cannot be null");
        }

        if(amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("amount must be greater than 0");
        }

        if(fromAccountId.equals(toAccountId)) {
            throw new IllegalArgumentException("fromAccountId and toAccountId cannot be the same");
        }

        Account from = accountRepository.findById(fromAccountId).orElseThrow(
                () -> new IllegalArgumentException("fromAccountId not found"));

        Account to = accountRepository.findById(toAccountId).orElseThrow(
                ()->new IllegalArgumentException("toAccountId not found"));

        from.debit(amount);
        to.credit(amount);
    }
}

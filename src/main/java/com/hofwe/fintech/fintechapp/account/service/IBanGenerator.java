package com.hofwe.fintech.fintechapp.account.service;

import java.util.Random;

/**
 * Generates account number
 */
public class IBanGenerator {

    private final Random random = new Random();

    public String generateIBan() {
        StringBuilder accountNumber = new StringBuilder("PL2410");
        for (int i = 0; i < 20; i++) {
            accountNumber.append(random.nextInt(10));
        }
        return accountNumber.toString();
    }
}

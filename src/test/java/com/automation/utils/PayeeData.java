package com.automation.utils;

import java.util.Random;

public record PayeeData(String name, String address, String city, String state,
                        String zipCode, String phone, String accountNumber) {

    private static final Random RANDOM = new Random();

    public static PayeeData random() {
        return new PayeeData(
                "Payee" + (1000 + RANDOM.nextInt(9000)),
                (100 + RANDOM.nextInt(900)) + " Bill Street",
                "Chennai",
                "Tamil Nadu",
                String.valueOf(600000 + RANDOM.nextInt(100)),
                "9" + (100000000 + RANDOM.nextInt(900000000)),
                String.valueOf(10000000 + RANDOM.nextInt(90000000)));
    }
}
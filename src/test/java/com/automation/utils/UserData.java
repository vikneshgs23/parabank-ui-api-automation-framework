package com.automation.utils;

import java.util.Random;

public class UserData {

    private static final String[] FIRST_NAMES = {"Arun", "Meena", "Karthik", "Divya", "Suresh", "Priya"};
    private static final String[] LAST_NAMES = {"Kumar", "Raj", "Iyer", "Nair", "Menon", "Pillai"};
    private static final Random RANDOM = new Random();

    public String firstName;
    public String lastName;
    public String address;
    public String city;
    public String state;
    public String zipCode;
    public String phone;
    public String ssn;
    public String username;
    public String password;

    public static UserData random() {
        UserData u = new UserData();
        u.firstName = FIRST_NAMES[RANDOM.nextInt(FIRST_NAMES.length)];
        u.lastName = LAST_NAMES[RANDOM.nextInt(LAST_NAMES.length)];
        u.address = (100 + RANDOM.nextInt(900)) + " Test Street";
        u.city = "Chennai";
        u.state = "Tamil Nadu";
        u.zipCode = String.valueOf(600000 + RANDOM.nextInt(100));
        u.phone = "9" + (100000000 + RANDOM.nextInt(900000000));
        u.ssn = String.format("%03d-%02d-%04d", RANDOM.nextInt(900) + 100, RANDOM.nextInt(90) + 10, RANDOM.nextInt(9000) + 1000);
        u.username = "user" + System.currentTimeMillis() + RANDOM.nextInt(100);
        u.password = "Pass" + (1000 + RANDOM.nextInt(9000)) + "!";
        return u;
    }
}
package com.server.energydesk.shipper;

import com.github.javafaker.Faker;

public class ShipperTestData {
    private static final Faker faker = new Faker();

    public static Shipper.ShipperBuilder defaultShipper() {
        return Shipper.builder()
                .companyName(faker.company().name())
                .email(faker.internet().emailAddress())
                .address(faker.address().fullAddress())
                .phone(faker.phoneNumber().phoneNumber());
    }
}

package com.server.energydesk.shipper;

import com.github.javafaker.Faker;
import com.server.energydesk.FakerSingleton;
import com.server.energydesk.shipper.entity.Shipper;

public class ShipperTestData {
    private static final Faker faker = FakerSingleton.getFaker();

    public static Shipper.ShipperBuilder defaultShipper() {
        return Shipper.builder()
                .companyName(faker.company().name())
                .email(faker.internet().emailAddress())
                .address(faker.address().fullAddress())
                .phone(faker.phoneNumber().phoneNumber());
    }
}

package com.server.energydesk.shipper;

import com.github.javafaker.Faker;
import com.server.energydesk.FakerSingleton;
import com.server.energydesk.shipper.entity.Shipper;

import java.util.List;
import java.util.stream.IntStream;

public class ShipperTestData {
    private static final Faker faker = FakerSingleton.getFaker();

    public static Shipper.ShipperBuilder defaultShipper() {
        return Shipper.builder()
                .companyName(faker.company().name())
                .email(faker.internet().emailAddress())
                .address(faker.address().fullAddress())
                .phone(faker.phoneNumber().subscriberNumber(10));
    }

    private static Shipper getShipper(int id) {
        String convertedId = String.valueOf(id);
        String companyName = faker.company().name().concat(convertedId);
        return Shipper
                .builder()
                .companyName(companyName)
                .email(faker.internet().emailAddress(companyName))
                .address(faker.address().fullAddress())
                .phone(faker.phoneNumber().subscriberNumber(10).concat(convertedId))
                .build();
    }

    public static List<Shipper> defaultShippers() {
        return IntStream.range(0, 10).mapToObj(ShipperTestData::getShipper).toList();
    }
}

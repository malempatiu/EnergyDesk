package com.server.energydesk.operator;

import com.github.javafaker.Faker;
import com.server.energydesk.FakerSingleton;
import com.server.energydesk.operator.entity.Operator;

import java.util.List;
import java.util.stream.IntStream;

public class OperatorTestData {
    private static final Faker faker = FakerSingleton.getFaker();

    public static Operator.OperatorBuilder defaultOperator() {
        return Operator
                .builder()
                .companyName(faker.company().name())
                .email(faker.internet().emailAddress())
                .address(faker.address().fullAddress())
                .phone(faker.phoneNumber().subscriberNumber(10));
    }

    private static Operator getOperator(int id) {
        String convertedId = String.valueOf(id);
        String companyName = faker.company().name().concat(convertedId);
        return Operator
                .builder()
                .companyName(companyName)
                .email(faker.internet().emailAddress(companyName))
                .address(faker.address().fullAddress())
                .phone(faker.phoneNumber().subscriberNumber(10).concat(convertedId))
                .build();
    }

    public static List<Operator>  defaultOperators() {
        return IntStream.range(0, 10).mapToObj(OperatorTestData::getOperator).toList();
    }
}

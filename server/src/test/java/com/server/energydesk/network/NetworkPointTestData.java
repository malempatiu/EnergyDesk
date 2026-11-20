package com.server.energydesk.network;

import com.github.javafaker.Faker;
import com.server.energydesk.FakerSingleton;

public class NetworkPointTestData {
    private static final Faker faker = FakerSingleton.getFaker();

    public static NetworkPoint.NetworkPointBuilder defaultNetworkPoint() {
        return NetworkPoint
                .builder()
                .name(faker.address().fullAddress())
                .country(faker.address().country())
                .flowUnit("kWh/h")
                .pointType(NetworkPointType.ENTRY)
                .typeOfGas("H-gas");
    }
}

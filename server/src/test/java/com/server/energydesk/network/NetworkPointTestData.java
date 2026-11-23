package com.server.energydesk.network;

import com.github.javafaker.Faker;
import com.server.energydesk.FakerSingleton;
import com.server.energydesk.network.entity.NetworkPoint;
import com.server.energydesk.network.entity.NetworkPointType;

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

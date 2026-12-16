package com.server.energydesk.networkpoint;

import com.github.javafaker.Faker;
import com.server.energydesk.FakerSingleton;
import com.server.energydesk.networkpoint.entity.NetworkPoint;
import com.server.energydesk.networkpoint.entity.NetworkPointType;

import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

public class NetworkPointTestData {
    private static final Faker faker = FakerSingleton.getFaker();
    private static final Random random = new Random();
    private static final NetworkPointType[] pointTypes = NetworkPointType.values();

    public static NetworkPoint.NetworkPointBuilder defaultNetworkPoint() {
        return NetworkPoint
                .builder()
                .name(faker.address().fullAddress())
                .country(faker.address().country())
                .flowUnit("kWh/h")
                .pointType(pointTypes[0])
                .typeOfGas("H-gas");
    }

    private static NetworkPoint getNetworkPoint(int id) {
        return NetworkPoint
                .builder()
                .name(faker.address().fullAddress())
                .country(faker.address().country())
                .flowUnit("kWh/h")
                .pointType(pointTypes[random.nextInt(pointTypes.length)])
                .typeOfGas("H-gas")
                .build();
    }

    public static List<NetworkPoint> defaultNetworkPoints() {
        return IntStream.range(0, 10).mapToObj(NetworkPointTestData::getNetworkPoint).toList();
    }
}

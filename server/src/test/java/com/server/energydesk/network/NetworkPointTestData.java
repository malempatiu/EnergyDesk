package com.server.energydesk.network;

public class NetworkPointTestData {
    public static NetworkPoint.NetworkPointBuilder defaultNetworkPoint() {
        return NetworkPoint.builder().country("Germany").type(NetworkPointType.ENTRY).name("27988 Hude, Kirchkimmen 34");
    }
}

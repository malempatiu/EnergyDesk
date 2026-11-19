package com.server.energydesk.shipper;

public class ShipperTestData {
    public static Shipper.ShipperBuilder defaultShipper() {
        return Shipper.builder().companyName("GasMove").email("info@gasmove.com").country("Germany");
    }
}

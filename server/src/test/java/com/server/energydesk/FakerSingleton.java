package com.server.energydesk;

import com.github.javafaker.Faker;

public final class FakerSingleton {
    private static Faker faker;

    public static Faker getFaker() {
        if (faker == null) {
            faker = new Faker();
        }
        return faker;
    }
}

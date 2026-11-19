package com.server.energydesk.operator;

import com.server.energydesk.operator.entity.Operator;

import java.util.List;
import java.util.stream.IntStream;

public class OperatorTestData {
    private static final String[] companies = {
                "company1",
                "company2",
                "company3",
                "company4",
                "company5",
                "company6",
                "company7",
                "company8",
                "company9",
                "company10"
    };
    private static final String[] countries = {
            "country1",
            "country2",
            "country3",
            "country4",
            "country5",
            "country6",
            "country7",
            "country8",
            "country9",
            "country10"
    };
    public static Operator.OperatorBuilder defaultOperator() {
        return Operator.builder().companyName("Acme Energy").email("info@acme.com").country("Germany");
    }

    private static Operator getOperator(int id) {
        return Operator
                .builder()
                .companyName(companies[id])
                .email("info@"+companies[id]+".com")
                .country(countries[id])
                .build();
    }

    public static List<Operator>  defaultOperators() {
        return IntStream.range(0, 10).mapToObj(OperatorTestData::getOperator).toList();
    }
}

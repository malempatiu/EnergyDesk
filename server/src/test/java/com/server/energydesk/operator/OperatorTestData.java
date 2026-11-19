package com.server.energydesk.operator;

public class OperatorTestData {
    public static Operator.OperatorBuilder defaultOperator() {
        return Operator.builder().companyName("Acme Energy").email("info@acme.com").country("Germany");
    }
}

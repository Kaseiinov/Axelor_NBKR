package com.axelor.gts.utils;

public final class SoapFaultBuilder {
    private SoapFaultBuilder() {}

    public static String build(String code, String message) {
        return """
                <soap:Fault>
                    <faultcode>%s</faultcode>
                    <faultstring>%s</faultstring>
                </soap:Fault>
                """.formatted(code, message);
    }
}

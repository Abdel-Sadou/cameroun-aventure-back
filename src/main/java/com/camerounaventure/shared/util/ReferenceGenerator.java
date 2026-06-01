package com.camerounaventure.shared.util;

import java.time.Year;

public class ReferenceGenerator {

    private ReferenceGenerator() {}

    public static String booking(int sequence) {
        return String.format("CA-%d-%05d", Year.now().getValue(), sequence);
    }

    public static String quote(int sequence) {
        return String.format("DEV-%d-%05d", Year.now().getValue(), sequence);
    }
}

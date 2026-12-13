package io.github.markdechamps.arbiter.adapter.web;

import java.util.Locale;

final class Labels {
    private Labels() {}

    /** An enum constant as a word: RUNNING becomes Running. */
    static String of(Enum<?> constant) {
        String lower = constant.name().toLowerCase(Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}

package io.github.markdechamps.fideswiss.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class EncodingTest {

    private static final String NAME = "Zoë Müller";

    @Test
    @Tag("AC-1")
    @DisplayName("AC-1: UTF-8 bytes decode to the original text")
    void AC_1_decodes_utf8_bytes() {
        assertThat(Encoding.decode(NAME.getBytes(StandardCharsets.UTF_8))).isEqualTo(NAME);
    }

    @Test
    @Tag("AC-2")
    @DisplayName("AC-2: ISO-8859-1 bytes fall back and decode to the original text")
    void AC_2_decodes_iso_8859_1_bytes_by_fallback() {
        byte[] bytes = NAME.getBytes(StandardCharsets.ISO_8859_1);
        assertThat(bytes[2] & 0xFF).isEqualTo(0xEB);
        assertThat(Encoding.decode(bytes)).isEqualTo(NAME);
    }

    @Test
    @Tag("AC-3")
    @DisplayName("AC-3: ASCII bytes decode to the same text")
    void AC_3_decodes_ascii_bytes() {
        String text = "Plain ASCII 123";
        assertThat(Encoding.decode(text.getBytes(StandardCharsets.US_ASCII))).isEqualTo(text);
    }

    @Test
    @Tag("AC-4")
    @DisplayName("AC-4: an empty byte array decodes to the empty string")
    void AC_4_decodes_empty_bytes_to_empty_string() {
        assertThat(Encoding.decode(new byte[0])).isEmpty();
    }
}

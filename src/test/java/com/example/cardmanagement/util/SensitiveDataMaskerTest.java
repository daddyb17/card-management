package com.example.cardmanagement.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SensitiveDataMaskerTest {

    @Test
    void mask_masksLongNumericTokensAndIcNoField() {
        String input = """
                {"pan":"1234567890123456","icNo":"900101-01-1234","email":"user@example.com","phone":"+60123456789"}
                """;

        String masked = SensitiveDataMasker.mask(input);

        assertThat(masked).contains("123456******3456");
        assertThat(masked).contains("\"icNo\":\"***\"");
        assertThat(masked).contains("\"email\":\"u***@example.com\"");
        assertThat(masked).contains("\"phone\":\"***89\"");
    }

    @Test
    void mask_returnsInputForBlankValues() {
        assertThat(SensitiveDataMasker.mask("")).isEmpty();
        assertThat(SensitiveDataMasker.mask("   ")).isEqualTo("   ");
        assertThat(SensitiveDataMasker.mask(null)).isNull();
    }
}

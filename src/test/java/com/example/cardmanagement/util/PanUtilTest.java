package com.example.cardmanagement.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.cardmanagement.exception.BadRequestException;
import org.junit.jupiter.api.Test;

class PanUtilTest {

    @Test
    void extractBin_returnsFirstSixDigits() {
        assertThat(PanUtil.extractBin("123456789012")).isEqualTo("123456");
    }

    @Test
    void maskPan_masksMiddleDigitsForMinAndMaxLengths() {
        assertThat(PanUtil.maskPan("123456789012")).isEqualTo("123456**9012");
        assertThat(PanUtil.maskPan("1234567890123456789")).isEqualTo("123456*********6789");
    }

    @Test
    void maskNumericToken_returnsSameValueForNonPanInput() {
        assertThat(PanUtil.maskNumericToken("abc123")).isEqualTo("abc123");
        assertThat(PanUtil.maskNumericToken(null)).isNull();
    }

    @Test
    void validatePan_throwsForInvalidPan() {
        assertThatThrownBy(() -> PanUtil.validatePan("12345"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("PAN must contain 12-19 digits");
    }
}

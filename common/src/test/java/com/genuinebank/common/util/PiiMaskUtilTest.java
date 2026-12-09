package com.genuinebank.common.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PiiMaskUtilTest {

    @Test
    void maskSsn_standardFormat_returnsMasked() {
        assertEquals("***--**1234", PiiMaskUtil.maskSsn("123-45-1234"));
    }

    @Test
    void maskSsn_null_returnsEmpty() {
        assertEquals("", PiiMaskUtil.maskSsn(null));
    }

    @Test
    void maskSsn_empty_returnsEmpty() {
        assertEquals("", PiiMaskUtil.maskSsn(""));
    }

    @Test
    void maskSsn_lessThan4Digits_returnsMaskedWithAvailable() {
        assertEquals("***--**12", PiiMaskUtil.maskSsn("12"));
    }

    @Test
    void maskAccountNumber_standard_returnsLast4Masked() {
        assertEquals("****1234", PiiMaskUtil.maskAccountNumber("123456781234"));
    }

    @Test
    void maskAccountNumber_null_returnsEmpty() {
        assertEquals("", PiiMaskUtil.maskAccountNumber(null));
    }

    @Test
    void maskAccountNumber_4DigitsOrLess_returnsAllMasked() {
        assertEquals("****1234", PiiMaskUtil.maskAccountNumber("1234"));
    }

    @Test
    void maskCardNumber_delegatesToAccountMask() {
        assertEquals("****5678", PiiMaskUtil.maskCardNumber("4111111111115678"));
    }

    @Test
    void maskEmail_standard_returnsMasked() {
        assertEquals("j***e@domain.com", PiiMaskUtil.maskEmail("john.doe@domain.com"));
    }

    @Test
    void maskEmail_null_returnsEmpty() {
        assertEquals("", PiiMaskUtil.maskEmail(null));
    }

    @Test
    void maskPhone_standard_returnsLast4Masked() {
        assertEquals("***-***-1234", PiiMaskUtil.maskPhone("555-123-1234"));
    }

    @Test
    void maskPhone_null_returnsEmpty() {
        assertEquals("", PiiMaskUtil.maskPhone(null));
    }

    @Test
    void maskName_singleWord_returnsMasked() {
        assertEquals("J***", PiiMaskUtil.maskName("John"));
    }

    @Test
    void maskName_multiWord_returnsEachMasked() {
        assertEquals("J*** D***", PiiMaskUtil.maskName("John Doe"));
    }

    @Test
    void maskName_null_returnsEmpty() {
        assertEquals("", PiiMaskUtil.maskName(null));
    }
}
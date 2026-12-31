package com.agriconnect;

import com.agriconnect.util.OrderNumberGenerator;
import com.agriconnect.util.SlugUtils;
import com.agriconnect.util.TokenHashUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UtilityUnitTest {

    @Test
    void slugUtilsProducesCleanUniqueSlugs() {
        assertEquals("organic-vine-tomatoes", SlugUtils.toSlug("Organic Vine Tomatoes!"));
        String s1 = SlugUtils.toUniqueSlug("Alphonso Mango");
        String s2 = SlugUtils.toUniqueSlug("Alphonso Mango");
        assertNotEquals(s1, s2);
        assertTrue(s1.startsWith("alphonso-mango-"));
    }

    @Test
    void orderNumberGeneratorCreatesStructuredCodes() {
        String orderNo = OrderNumberGenerator.generateOrderNumber();
        assertTrue(orderNo.startsWith("ORD-"));
        assertTrue(OrderNumberGenerator.generateSellerOrderNumber(orderNo, 1).endsWith("-S1"));
        assertTrue(OrderNumberGenerator.generatePaymentReference(true).startsWith("SIM-TXN-"));
        assertTrue(OrderNumberGenerator.generateTrackingNumber().startsWith("TRK-"));
    }

    @Test
    void tokenHashUtilsProducesConsistentSha256() {
        String raw = TokenHashUtils.generateRawToken();
        assertNotNull(raw);
        assertEquals(64, TokenHashUtils.sha256Hex(raw).length());
        assertEquals(TokenHashUtils.sha256Hex(raw), TokenHashUtils.sha256Hex(raw));
    }
}

package com.redhat.training.billing;

import io.quarkus.test.junit.QuarkusTest;
import java.util.Optional;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ExamGraderTest {

    @Inject
    InvoiceService invoiceService;

    @Test
    @Order(1)
    @DisplayName("1. InvoiceService: Direct properties, default values, Optional and expressions")
    void testDirectPropertiesInInvoiceService() {
        assertEquals("Issued by RedHat Cloud - Mode: standard", invoiceService.getFooterText(),
                "Unexpected value for getFooterText()");

        assertEquals(50, invoiceService.getMaxItems(),
                "Unexpected value for getMaxItems()");

        assertEquals("NONE", invoiceService.getDiscountCouponOrDefault(),
                "Unexpected value for getDiscountCouponOrDefault()");
    }

    @Test
    @Order(2)
    @DisplayName("2. BillingConfig: Mapped configuration interface and profile overrides")
    void testBillingConfigMapping() {
        BillingConfig config = invoiceService.getBillingConfig();
        assertNotNull(config, "getBillingConfig() returned null");

        assertEquals("RedHat Cloud", config.companyName(),
                "Unexpected value for companyName()");

        assertEquals(21, config.taxRate(),
                "Unexpected value for taxRate() in test profile");

        assertTrue(config.autoApprove(),
                "Unexpected value for autoApprove()");

        assertEquals("USD", config.currencyCode(),
                "Unexpected value for currencyCode()");

        assertNotNull(config.promoCode(), "promoCode() returned null instead of Optional");
        assertTrue(config.promoCode().isEmpty(),
                "promoCode() should be empty when not configured");

        assertNotNull(config.contact(), "contact() returned null");
        assertEquals("billing@redhat.com", config.contact().email(),
                "Unexpected value for contact().email()");

        assertNotNull(config.contact().department(), "contact().department() returned null instead of Optional");
        assertTrue(config.contact().department().isEmpty(),
                "contact().department() should be empty when not configured");
    }

    @Test
    @Order(3)
    @DisplayName("3. AuditConfigHelper: Programmatic configuration lookup")
    void testProgrammaticLookup() {
        assertEquals("RedHat Cloud", AuditConfigHelper.getRequiredProperty("billing.company-name"),
                "Unexpected value from getRequiredProperty('billing.company-name')");

        Optional<Integer> taxRate = AuditConfigHelper.getOptionalIntProperty("billing.tax-rate");
        assertTrue(taxRate.isPresent(), "Expected present Optional for 'billing.tax-rate'");
        assertEquals(21, taxRate.get(), "Unexpected value for 'billing.tax-rate' in test profile");

        Optional<Integer> missing = AuditConfigHelper.getOptionalIntProperty("billing.non-existent");
        assertTrue(missing.isEmpty(), "Expected empty Optional for non-existent property");
    }

    @Test
    @Order(4)
    @DisplayName("4. BillingResource: REST endpoints integration")
    void testRestEndpoints() {
        given()
            .when().get("/api/billing/info")
            .then()
            .statusCode(200)
            .body("footerText", is("Issued by RedHat Cloud - Mode: standard"))
            .body("maxItems", is(50))
            .body("discountCoupon", is("NONE"));

        given()
            .when().get("/api/billing/audit/billing.contact.email")
            .then()
            .statusCode(200)
            .body("key", is("billing.contact.email"))
            .body("value", is("billing@redhat.com"));
    }
}

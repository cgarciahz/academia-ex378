package com.redhat.training.billing;

import java.util.Optional;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

// MIRA: Acá se usa @ApplicationScoped porque este bean/servicio no guarda estado por petición HTTP;
// una única instancia compartida atiende a todas las solicitudes.
@ApplicationScoped
public class InvoiceService {



    // TODO: Inject the BillingConfig mapping interface
    @Inject 
    BillingConfig billingConfig;

    // TODO: Inject the "invoice.footer-text" configuration property
    @ConfigProperty(name = "invoice.footer-text")
    String footerText;

    // TODO: Inject the "invoice.max-items" configuration property with a default value of 50
    @ConfigProperty(name="invoice.max-items", defaultValue = "50")
    int maxItems;

    // TODO: Inject the optional "invoice.discount-coupon" configuration property
    @ConfigProperty(name="invoice.discount-coupon")
    Optional<String> discountCoupon;

    public BillingConfig getBillingConfig() {
        return billingConfig;
    }

    public String getFooterText() {
        return footerText;
    }

    public int getMaxItems() {
        return maxItems;
    }

    public String getDiscountCouponOrDefault() {
        // TODO: Return the discountCoupon value if present, or "NONE" otherwise

        return this.discountCoupon.orElse("NONE");
    }
}

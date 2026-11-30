package com.redhat.training.billing;

import java.util.Optional;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.WithName;

// TODO: Map this interface to the "billing" configuration prefix
@ConfigMapping(prefix = "billing")
public interface BillingConfig {

    // TODO: Map to the company-name property
    @WithName(value = "company-name")
    String companyName();

    // TODO: Map to the tax-rate property
    @WithName(value = "tax-rate")
    int taxRate();

    // TODO: Map to the auto-approve property with a default value of "true"
    @WithDefault(value = "true")
    boolean autoApprove();

    // TODO: Map explicitly to the "currency" property name with a default value of "USD"
    @WithName("currency")
    @WithDefault(value = "USD")
    String currencyCode();

    // TODO: Map to the optional promo-code property
    @WithName("promo-code")
    Optional<String> promoCode();

    // TODO: Map to the nested "contact" configuration group
    ContactConfig contact();

    interface ContactConfig {
        // TODO: Map to the contact email property
        String email();

        // TODO: Map to the optional contact department property
        Optional<String> department();
    }
}

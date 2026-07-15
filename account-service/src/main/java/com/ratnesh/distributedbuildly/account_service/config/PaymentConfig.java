package com.ratnesh.distributedbuildly.account_service.config;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentConfig {

    @Value("${stripe.api.secret}")
    private String stripeSecretKey;

    // @Value fields are injected after the constructor executes, so initialization
// that depends on them should be done in @PostConstruct
    @PostConstruct      // runs once when application starts
    public void init(){
        //stripe sdk initialised
        Stripe.apiKey = stripeSecretKey;
    }

}

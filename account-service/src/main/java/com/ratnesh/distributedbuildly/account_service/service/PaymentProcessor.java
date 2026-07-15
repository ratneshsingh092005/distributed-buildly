package com.ratnesh.distributedbuildly.account_service.service;


import com.ratnesh.distributedbuildly.account_service.dto.Subscription.CheckoutRequest;
import com.ratnesh.distributedbuildly.account_service.dto.Subscription.CheckoutResponse;
import com.ratnesh.distributedbuildly.account_service.dto.Subscription.PortalResponse;
import com.stripe.model.StripeObject;

import java.util.Map;

public interface PaymentProcessor {

    CheckoutResponse createCheckoutSessionUrl(CheckoutRequest request);

    PortalResponse openCustomerPortal();

    void handleWebhookEvent(String type, StripeObject stripeObject, Map<String, String> metadata);
}

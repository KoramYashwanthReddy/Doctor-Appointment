package com.yashwanth.doctor.service.payment;

import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RazorpayPaymentGateway implements PaymentGateway {

    private final RazorpayClient razorpayClient;
    private final String publicKey;
    private final String webhookSecret;

    public RazorpayPaymentGateway(RazorpayClient razorpayClient,
                                  @Value("${razorpay.key}") String publicKey,
                                  @Value("${razorpay.webhook.secret:}") String webhookSecret) {
        this.razorpayClient = razorpayClient;
        this.publicKey = publicKey;
        this.webhookSecret = webhookSecret;
    }

    @Override
    public String createOrder(double amount) {
        try {
            long amountInPaise = Math.round(amount * 100.0d);

            JSONObject request = new JSONObject();
            request.put("amount", amountInPaise);
            request.put("currency", "INR");
            request.put("receipt", "rcpt_" + System.currentTimeMillis());
            request.put("payment_capture", 1);

            com.razorpay.Order order = razorpayClient.orders.create(request);
            return order.get("id").toString();
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to create Razorpay order", ex);
        }
    }

    @Override
    public boolean verifyPayment(String orderId,
                                 String paymentId,
                                 String signature) {
        try {
            JSONObject attributes = new JSONObject();
            attributes.put("razorpay_order_id", orderId);
            attributes.put("razorpay_payment_id", paymentId);

            Utils.verifyPaymentSignature(attributes, signature);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    @Override
    public void refund(String paymentId, double amount) {
        try {
            long amountInPaise = Math.round(amount * 100.0d);

            JSONObject request = new JSONObject();
            request.put("amount", amountInPaise);
            request.put("speed", "normal");

            razorpayClient.payments.refund(paymentId, request);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to refund Razorpay payment", ex);
        }
    }

    public void verifyWebhookSignature(String payload, String signature) {
        try {
            Utils.verifyWebhookSignature(
                    payload,
                    signature,
                    webhookSecret
            );
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid Razorpay webhook signature", ex);
        }
    }

    public String getPublicKey() {
        return publicKey;
    }
}

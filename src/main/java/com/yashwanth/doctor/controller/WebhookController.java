package com.yashwanth.doctor.controller;

import com.yashwanth.doctor.service.PaymentService;
import com.yashwanth.doctor.service.payment.RazorpayPaymentGateway;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payment")
public class WebhookController {

    private final PaymentService paymentService;
    private final RazorpayPaymentGateway razorpayPaymentGateway;

    public WebhookController(PaymentService paymentService,
                             RazorpayPaymentGateway razorpayPaymentGateway) {
        this.paymentService = paymentService;
        this.razorpayPaymentGateway = razorpayPaymentGateway;
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> webhook(@RequestBody String payload,
                                          @RequestHeader("X-Razorpay-Signature") String signature) {
        razorpayPaymentGateway.verifyWebhookSignature(payload, signature);

        JSONObject event = new JSONObject(payload);
        if ("payment.captured".equalsIgnoreCase(event.optString("event"))) {
            JSONObject paymentEntity = event
                    .getJSONObject("payload")
                    .getJSONObject("payment")
                    .getJSONObject("entity");

            String orderId = paymentEntity.optString("order_id", null);
            String paymentId = paymentEntity.optString("id", null);

            if (orderId != null && paymentId != null) {
                paymentService.processWebhookPaymentSuccess(orderId, paymentId);
            }
        }

        return ResponseEntity.ok("Webhook processed");
    }
}

package com.yashwanth.doctor.service.payment;

public interface PaymentGateway {

    String createOrder(double amount);

    boolean verifyPayment(String orderId,
                          String paymentId,
                          String signature);

    void refund(String paymentId, double amount);
}
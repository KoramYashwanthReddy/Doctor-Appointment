package com.yashwanth.doctor.service;

import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class InvoiceNumberGeneratorService {

    private final AtomicLong counter = new AtomicLong(1);

    public String generateInvoiceNumber() {

        long number = counter.getAndIncrement();
        return "INV-" + Year.now().getValue() + "-" + String.format("%05d", number);
    }
}
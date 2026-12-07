package com.yashwanth.doctor.service;

import com.yashwanth.doctor.entity.Payment;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;

@Service
public class InvoiceGeneratorService {

    public byte[] generateInvoice(Payment payment) throws Exception {

        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter.getInstance(document, out);
        document.open();

        document.add(new Paragraph("INVOICE"));
        document.add(new Paragraph("Invoice No: " + payment.getInvoiceNumber()));
        document.add(new Paragraph("Date: " + LocalDate.now()));
        document.add(new Paragraph("Doctor: " +
                payment.getAppointment().getDoctorName()));
        document.add(new Paragraph("Patient: " +
                payment.getAppointment().getPatientEmail()));
        document.add(new Paragraph("Total: ₹" + payment.getAmount()));
        document.add(new Paragraph("Platform Fee: ₹" + payment.getPlatformFee()));
        document.add(new Paragraph("Doctor Earning: ₹" + payment.getDoctorEarning()));

        document.close();
        return out.toByteArray();
    }
}
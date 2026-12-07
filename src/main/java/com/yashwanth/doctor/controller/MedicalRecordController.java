package com.yashwanth.doctor.controller;

import com.yashwanth.doctor.service.MedicalRecordService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    private final MedicalRecordService service;

    public MedicalRecordController(MedicalRecordService service) {
        this.service = service;
    }

    // ================= UPLOAD =================
    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<String> upload(
            @RequestParam("appointmentId") Long appointmentId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("role") String role
    ) throws Exception {

        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("File is missing");
        }

        String response = service.uploadRecord(appointmentId, file, role);
        return ResponseEntity.ok(response);
    }

    // ================= DOWNLOAD =================
    @GetMapping("/{id}")
    public ResponseEntity<byte[]> download(
            @PathVariable("id") Long id,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) String patientEmail
    ) throws Exception {

        byte[] fileBytes = service.downloadRecord(id, doctorId, patientEmail);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=medical_record_" + id)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(fileBytes);
    }
}
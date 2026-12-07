package com.yashwanth.doctor.service;

import com.yashwanth.doctor.entity.Appointment;
import com.yashwanth.doctor.entity.MedicalRecord;
import com.yashwanth.doctor.repository.AppointmentRepository;
import com.yashwanth.doctor.repository.MedicalRecordRepository;
import com.yashwanth.doctor.security.FileEncryptionUtil;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

@Service
public class MedicalRecordService {

    private final MedicalRecordRepository repository;
    private final AppointmentRepository appointmentRepository;

    private static final String STORAGE_PATH = "secure-storage";

    public MedicalRecordService(MedicalRecordRepository repository,
                                AppointmentRepository appointmentRepository) {
        this.repository = repository;
        this.appointmentRepository = appointmentRepository;
    }

    public String uploadRecord(Long appointmentId,
                               MultipartFile file,
                               String role) throws Exception {

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));

        if (appointment.getDoctor() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Doctor not linked to appointment");
        }

        byte[] encryptedBytes = FileEncryptionUtil.encrypt(file.getBytes());

        Path storageDir = Paths.get(STORAGE_PATH);
        Files.createDirectories(storageDir);

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filePath = storageDir.resolve(fileName);

        Files.write(filePath, encryptedBytes);

        MedicalRecord record = new MedicalRecord();
        record.setAppointmentId(appointmentId);
        record.setDoctorId(appointment.getDoctor().getId());
        record.setPatientId(null); // you don't use patient entity yet
        record.setFileName(file.getOriginalFilename());
        record.setFileType(file.getContentType());
        record.setEncryptedFilePath(filePath.toString());
        record.setUploadedBy(role);
        record.setCreatedAt(LocalDateTime.now());

        repository.save(record);

        return "Medical record uploaded successfully";
    }

    public byte[] downloadRecord(Long recordId,
                                 Long doctorId,
                                 String patientEmail) throws Exception {

        MedicalRecord record = repository.findById(recordId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));

        Appointment appointment = appointmentRepository.findById(record.getAppointmentId())
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));

        boolean isDoctor = false;
        if (doctorId != null && record.getDoctorId() != null) {
            isDoctor = record.getDoctorId().equals(doctorId);
        }

        boolean isPatient = false;
        if (patientEmail != null && appointment.getPatientEmail() != null) {
            isPatient = appointment.getPatientEmail().equals(patientEmail);
        }

        if (!isDoctor && !isPatient) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access Denied");
        }

        byte[] encryptedBytes =
                Files.readAllBytes(Paths.get(record.getEncryptedFilePath()));

        return FileEncryptionUtil.decrypt(encryptedBytes);
    }
}
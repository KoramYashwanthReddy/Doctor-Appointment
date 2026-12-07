package com.yashwanth.doctor.util;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class SymptomSpecializationMapper {

    private static final Map<String, String> symptomMap = new HashMap<>();

    static {
        symptomMap.put("fever", "General Physician");
        symptomMap.put("cold", "General Physician");
        symptomMap.put("cough", "General Physician");
        symptomMap.put("headache", "Neurologist");
        symptomMap.put("migraine", "Neurologist");
        symptomMap.put("chest pain", "Cardiologist");
        symptomMap.put("heart problem", "Cardiologist");
        symptomMap.put("skin rash", "Dermatologist");
        symptomMap.put("pregnancy", "Gynecologist");
        symptomMap.put("stomach pain", "Gastroenterologist");
        symptomMap.put("bone fracture", "Orthopedic");
    }

    public String mapSymptomToSpecialization(String symptom) {

        if (symptom == null || symptom.trim().isEmpty()) {
            return "General Physician";
        }

        String lower = symptom.toLowerCase();

        for (Map.Entry<String, String> entry : symptomMap.entrySet()) {
            if (lower.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        return "General Physician";
    }
}
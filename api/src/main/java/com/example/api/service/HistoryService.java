package com.example.api.service;

import com.example.api.model.ProcessedFormula;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class HistoryService {

    private static final String HISTORY_FILE = "first_round.json";
    private final ObjectMapper objectMapper;

    public HistoryService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public synchronized void appendToHistory(ProcessedFormula data) throws IOException {
        File file = new File(HISTORY_FILE);
        List<ProcessedFormula> history;

        if (file.exists() && file.length() > 0) {
            history = objectMapper.readValue(file, new TypeReference<>() {});
        } else {
            history = new ArrayList<>();
        }

        history.add(data);

        objectMapper.writeValue(file, history);
        System.out.println("Histórico salvo em " + file.getAbsolutePath());
    }
}
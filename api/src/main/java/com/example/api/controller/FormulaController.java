package com.example.api.controller;

import com.example.api.dto.FormulaRequest;
import com.example.api.model.ProcessedFormula;
import com.example.api.model.ProcessedToken;
import com.example.api.service.FormulaProcessing;
import com.example.api.service.HistoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/formulas")
public class FormulaController {

    private final FormulaProcessing formulaService;
    private final HistoryService historyService;

    public FormulaController(FormulaProcessing formulaService, HistoryService historyService) {
        this.formulaService = formulaService;
        this.historyService = historyService;
    }

    @PostMapping("/process")
    public ResponseEntity<?> ProcessedToken(@RequestBody FormulaRequest request) {
        String formula = request.getFormula();

        if (formula == null || formula.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("A fórmula não pode ser vazia.");
        }

        try {
            List<String> tokens = formulaService.processFormulaWithGrammar(formula);

            //ProcessedFormula processedData = new ProcessedFormula(formula, tokens);
            ProcessedToken processedData = new ProcessedToken(tokens);

            //historyService.appendToHistory(processedData);
            historyService.appendToHistory(processedData);

            return ResponseEntity.ok(processedData);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Falha ao processar a fórmula: " + e.getMessage());
        }
    }

    @PostMapping(value = "/process-file", consumes = "multipart/form-data")
    public ResponseEntity<?> processFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Arquivo vazio.");
        }

        List<ProcessedToken> processedList = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            // List<String> lines = reader.lines().collect(Collectors.toList());
            List<String> lines = reader.lines().toList();

            for (String formula : lines) {
                if (formula.trim().isEmpty()) {
                    continue; // Linha em branco
                }

                String tokens = String.valueOf(formulaService.processFormulaWithGrammar(formula));

                //ProcessedFormula processedData = new ProcessedFormula(formula, tokens);
                ProcessedToken  processedToken = new ProcessedToken(Collections.singletonList(tokens));

                //historyService.appendToHistory(processedData);
                historyService.appendToHistory(processedToken);

                processedList.add(processedToken);
            }

            return ResponseEntity.ok(processedList);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao processar o arquivo: " + e.getMessage());
        }
    }
}
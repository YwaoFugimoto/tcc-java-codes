package com.example.api.service;

import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.List;

@Service
public class FormulaProcessing {

    public List<String> processFormulaWithGrammar(String formula) throws Exception {
        String scriptPathInWsl = "/home/default/tcc-codes/grammar2.6";
        ProcessBuilder pb = new ProcessBuilder();
        pb.command("wsl", scriptPathInWsl);
        pb.redirectErrorStream(true);
        Process process = pb.start();

        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()))) {
            bw.write(formula);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String rawTokens = reader.readLine();

            int exitCode = process.waitFor();
            System.out.println("Processo '" + scriptPathInWsl + "' finalizado com código: " + exitCode);

            if (rawTokens == null) {

                String errorOutput = new String(process.getInputStream().readAllBytes());
                if (exitCode != 0) {
                    throw new RuntimeException("Script falhou, token nulo. Código " + exitCode + ". Saída: " + errorOutput);
                }
                return java.util.Collections.emptyList();
            }

            if (exitCode != 0) {
                throw new RuntimeException("Script falhou. Código " + exitCode + ". Saída: " + rawTokens);
            }

            // Returns a String
            String[] tokenArray = rawTokens.trim().split("\\s+");
            return java.util.Arrays.asList(tokenArray);
        }
    }
}
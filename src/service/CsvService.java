package service;

import model.CostRecord;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CsvService {

    public List<CostRecord> loadFromCsv(File file) throws IOException {
        List<CostRecord> records = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            if (line == null) {
                return records;
            }

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 2) {
                    continue;
                }
                String period = parts[0].trim();
                double cost = Double.parseDouble(parts[1].trim());
                records.add(new CostRecord(period, cost));
            }
        }

        return records;
    }

    public void saveToCsv(File file, List<CostRecord> records) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.println("period,cost");
            for (CostRecord record : records) {
                writer.println(record.getPeriod() + "," + record.getCost());
            }
        }
    }
}

package service;

import model.CostRecord;
import service.ForecastService.ForecastResult;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class JsonExportService {

    public void exportToJson(File file,
                             List<CostRecord> records,
                             ForecastResult result) throws IOException {

        File parent = file.getParentFile();

        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(
                        new FileOutputStream(file),
                        StandardCharsets.UTF_8))) {

            writer.println("{");

            writer.println("  \"generatedAt\": \"" +
                    LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    + "\",");

            writer.printf("  \"prediction\": %.2f,%n", result.getPrediction());
            writer.printf("  \"mae\": %.4f,%n", result.getMae());
            writer.printf("  \"mse\": %.4f,%n", result.getMse());
            writer.printf("  \"rmse\": %.4f,%n", result.getRmse());
            writer.printf("  \"r2\": %.4f,%n", result.getR2());

            writer.println("  \"records\": [");

            for (int i = 0; i < records.size(); i++) {
                CostRecord record = records.get(i);

                writer.println("    {");
                writer.println("      \"period\": \"" + record.getPeriod() + "\",");
                writer.println("      \"cost\": " + record.getCost());
                writer.print("    }");

                if (i < records.size() - 1) {
                    writer.println(",");
                } else {
                    writer.println();
                }
            }

            writer.println("  ]");

            writer.println("}");
        }
    }
}
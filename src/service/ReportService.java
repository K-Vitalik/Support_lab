package service;

import model.CostRecord;
import service.ForecastService.ForecastResult;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ReportService {

    public void saveReport(File file, List<CostRecord> records, ForecastResult result) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.println("ЗВІТ ПРО РОБОТУ ПРОГРАМИ");
            writer.println("Прогнозування фінансових витрат проєкту");
            writer.println();
            writer.println("Історичні дані:");
            for (CostRecord record : records) {
                writer.println(record.getPeriod() + " -> " + record.getCost());
            }
            writer.println();
            writer.println("Результати моделі:");
            writer.printf("Коефіцієнт нахилу: %.4f%n", result.getSlope());
            writer.printf("Вільний член: %.4f%n", result.getIntercept());
            writer.printf("MAE: %.4f%n", result.getMae());
            writer.printf("MSE: %.4f%n", result.getMse());
            writer.printf("RMSE: %.4f%n", result.getRmse());
            writer.printf("R²: %.4f%n", result.getR2());
            writer.printf("Прогноз на наступний квартал: %.2f%n", result.getPrediction());
        }
    }
}

 
import model.CostRecord;
import service.ForecastService;

import java.util.ArrayList;
import java.util.List;

public class ForecastServiceManualTest {

    public static void main(String[] args) {
        testPredictionForValidData();
        testExceptionForNotEnoughData();
    }

    private static void testPredictionForValidData() {
        ForecastService service = new ForecastService();

        List<CostRecord> records = new ArrayList<>();
        records.add(new CostRecord("Q1 2024", 10000));
        records.add(new CostRecord("Q2 2024", 12000));
        records.add(new CostRecord("Q3 2024", 14000));
        records.add(new CostRecord("Q4 2024", 16000));

        try {
            ForecastService.ForecastResult result = service.trainAndPredict(records);

            if (result != null &&
                result.getPrediction() > 0 &&
                result.getPredictedValues() != null &&
                result.getPredictedValues().length == 4) {
                System.out.println("TEST 1 PASS: прогноз для коректних даних обчислено правильно");
            } else {
                System.out.println("TEST 1 FAIL: некоректний результат прогнозування");
            }
        } catch (Exception e) {
            System.out.println("TEST 1 FAIL: виняток не очікувався -> " + e.getMessage());
        }
    }

    private static void testExceptionForNotEnoughData() {
        ForecastService service = new ForecastService();

        List<CostRecord> records = new ArrayList<>();
        records.add(new CostRecord("Q1 2024", 10000));
        records.add(new CostRecord("Q2 2024", 12000));

        try {
            service.trainAndPredict(records);
            System.out.println("TEST 2 FAIL: очікувався виняток при недостатній кількості даних");
        } catch (IllegalArgumentException e) {
            if ("Для навчання моделі потрібно щонайменше 3 записи.".equals(e.getMessage())) {
                System.out.println("TEST 2 PASS: виняток для недостатньої кількості даних працює правильно");
            } else {
                System.out.println("TEST 2 FAIL: текст винятку неправильний -> " + e.getMessage());
            }
        } catch (Exception e) {
            System.out.println("TEST 2 FAIL: отримано неочікуваний виняток -> " + e.getMessage());
        }
    }
}
package service;

import model.CostRecord;

import java.util.List;

public class ForecastService {

    public static class ForecastResult {
        private final double slope;
        private final double intercept;
        private final double prediction;
        private final double mae;
        private final double mse;
        private final double rmse;
        private final double r2;
        private final double[] predictedValues;

        public ForecastResult(double slope, double intercept, double prediction,
                              double mae, double mse, double rmse, double r2,
                              double[] predictedValues) {
            this.slope = slope;
            this.intercept = intercept;
            this.prediction = prediction;
            this.mae = mae;
            this.mse = mse;
            this.rmse = rmse;
            this.r2 = r2;
            this.predictedValues = predictedValues;
        }

        public double getSlope() { return slope; }
        public double getIntercept() { return intercept; }
        public double getPrediction() { return prediction; }
        public double getMae() { return mae; }
        public double getMse() { return mse; }
        public double getRmse() { return rmse; }
        public double getR2() { return r2; }
        public double[] getPredictedValues() { return predictedValues; }
    }

    public ForecastResult trainAndPredict(List<CostRecord> records) {
        int n = records.size();
        if (n < 3) {
            throw new IllegalArgumentException("Для навчання моделі потрібно щонайменше 3 записи.");
        }

        double sumX = 0;
        double sumY = 0;
        double sumXY = 0;
        double sumX2 = 0;

        for (int i = 0; i < n; i++) {
            double x = i + 1;
            double y = records.get(i).getCost();
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
        }

        double denominator = n * sumX2 - sumX * sumX;
        if (denominator == 0) {
            throw new IllegalArgumentException("Недостатньо різноманітних даних для побудови моделі.");
        }

        double slope = (n * sumXY - sumX * sumY) / denominator;
        double intercept = (sumY - slope * sumX) / n;

        double[] predicted = new double[n];
        double mae = 0;
        double mse = 0;
        double meanY = sumY / n;
        double ssTot = 0;
        double ssRes = 0;

        for (int i = 0; i < n; i++) {
            double x = i + 1;
            double actual = records.get(i).getCost();
            double pred = slope * x + intercept;
            predicted[i] = pred;

            mae += Math.abs(actual - pred);
            mse += Math.pow(actual - pred, 2);
            ssTot += Math.pow(actual - meanY, 2);
            ssRes += Math.pow(actual - pred, 2);
        }

        mae /= n;
        mse /= n;
        double rmse = Math.sqrt(mse);
        double r2 = ssTot == 0 ? 1.0 : 1.0 - (ssRes / ssTot);
        double prediction = slope * (n + 1) + intercept;

        return new ForecastResult(slope, intercept, prediction, mae, mse, rmse, r2, predicted);
    }
}

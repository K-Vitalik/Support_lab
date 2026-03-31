package ui;

import model.CostRecord;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ChartPanel extends JPanel {
    private List<CostRecord> records;
    private double[] predictedValues;
    private Double futurePrediction;

    public void setData(List<CostRecord> records, double[] predictedValues, Double futurePrediction) {
        this.records = records;
        this.predictedValues = predictedValues;
        this.futurePrediction = futurePrediction;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int padding = 50;

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);

        g2.setColor(Color.BLACK);
        g2.drawLine(padding, height - padding, width - padding, height - padding);
        g2.drawLine(padding, padding, padding, height - padding);

        if (records == null || records.isEmpty()) {
            g2.drawString("Немає даних для побудови графіка", width / 2 - 90, height / 2);
            return;
        }

        double max = 0;
        for (CostRecord record : records) {
            max = Math.max(max, record.getCost());
        }
        if (futurePrediction != null) {
            max = Math.max(max, futurePrediction);
        }
        if (max == 0) {
            max = 1;
        }

        int count = records.size();
        int chartWidth = width - 2 * padding;
        int chartHeight = height - 2 * padding;
        int step = count > 1 ? chartWidth / count : chartWidth;

        int prevX = -1;
        int prevY = -1;

        g2.setColor(new Color(33, 150, 243));
        for (int i = 0; i < count; i++) {
            int x = padding + i * step;
            int y = (int) (height - padding - (records.get(i).getCost() / max) * chartHeight);
            g2.fillOval(x - 4, y - 4, 8, 8);
            if (prevX != -1) {
                g2.drawLine(prevX, prevY, x, y);
            }
            g2.drawString(records.get(i).getPeriod(), x - 15, height - padding + 20);
            prevX = x;
            prevY = y;
        }

        if (predictedValues != null) {
            g2.setColor(new Color(255, 152, 0));
            prevX = -1;
            prevY = -1;
            for (int i = 0; i < predictedValues.length; i++) {
                int x = padding + i * step;
                int y = (int) (height - padding - (predictedValues[i] / max) * chartHeight);
                g2.fillOval(x - 3, y - 3, 6, 6);
                if (prevX != -1) {
                    g2.drawLine(prevX, prevY, x, y);
                }
                prevX = x;
                prevY = y;
            }

            if (futurePrediction != null) {
                int x = padding + count * step;
                int y = (int) (height - padding - (futurePrediction / max) * chartHeight);
                g2.setColor(Color.RED);
                g2.fillOval(x - 5, y - 5, 10, 10);
                g2.drawString("Прогноз", x - 20, y - 10);
            }
        }
    }
}

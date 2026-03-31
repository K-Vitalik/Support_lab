package ui;

import model.CostRecord;
import service.ConfigService;
import service.CsvService;
import service.ForecastService;
import service.ForecastService.ForecastResult;
import service.ReportService;
import util.LoggerUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class MainFrame extends JFrame {
    private final List<CostRecord> records = new ArrayList<>();
    private final DefaultTableModel tableModel;
    private final JTextField periodField;
    private final JTextField costField;
    private final JTextArea resultArea;
    private final ChartPanel chartPanel;
    private final Logger logger = LoggerUtil.getLogger();
    private final CsvService csvService = new CsvService();
    private final ForecastService forecastService = new ForecastService();
    private final ReportService reportService = new ReportService();
    private ForecastResult lastResult;
    private final ConfigService configService;

    public MainFrame(ConfigService configService) {
        this.configService = configService;

        setTitle(configService.get("app.name") + " v" + configService.get("app.version"));
        setSize(configService.getInt("window.width", 1100), configService.getInt("window.height", 750));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(2, 1));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Введення даних"));
        inputPanel.add(new JLabel("Період:"));
        periodField = new JTextField(10);
        inputPanel.add(periodField);
        inputPanel.add(new JLabel("Витрати:"));
        costField = new JTextField(10);
        inputPanel.add(costField);

        JButton addButton = new JButton("Додати");
        JButton loadButton = new JButton("Завантажити CSV");
        JButton saveCsvButton = new JButton("Зберегти CSV");
        inputPanel.add(addButton);
        inputPanel.add(loadButton);
        inputPanel.add(saveCsvButton);
        topPanel.add(inputPanel);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionPanel.setBorder(BorderFactory.createTitledBorder("Операції"));
        JButton trainButton = new JButton("Навчити модель");
        JButton reportButton = new JButton("Зберегти звіт");
        JButton clearButton = new JButton("Очистити");
        JButton demoButton = new JButton("Заповнити прикладом");
        actionPanel.add(trainButton);
        actionPanel.add(reportButton);
        actionPanel.add(clearButton);
        actionPanel.add(demoButton);
        topPanel.add(actionPanel);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"Період", "Витрати"}, 0);
        JTable table = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(table);

        chartPanel = new ChartPanel();
        chartPanel.setPreferredSize(new Dimension(500, 300));
        chartPanel.setBorder(BorderFactory.createTitledBorder("Графік"));

        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, chartPanel);
        centerSplit.setDividerLocation(400);
        add(centerSplit, BorderLayout.CENTER);

        resultArea = new JTextArea(8, 20);
        resultArea.setEditable(false);
        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createTitledBorder("Результати"));
        add(resultScroll, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addRecord());
        loadButton.addActionListener(e -> loadCsv());
        saveCsvButton.addActionListener(e -> saveCsv());
        trainButton.addActionListener(e -> trainModel());
        reportButton.addActionListener(e -> saveReport());
        clearButton.addActionListener(e -> clearAll());
        demoButton.addActionListener(e -> fillDemoData());
    }

    private void addRecord() {
        String period = periodField.getText().trim();
        String costText = costField.getText().trim();

        if (period.isEmpty()) {
            showError("Введіть період.");
            return;
        }

        double cost;
        try {
            cost = Double.parseDouble(costText);
            if (cost < 0) {
                showError("Витрати не можуть бути від’ємними.");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Введіть коректне числове значення витрат.");
            return;
        }

        CostRecord record = new CostRecord(period, cost);
        records.add(record);
        tableModel.addRow(new Object[]{period, cost});
        periodField.setText("");
        costField.setText("");
        logger.info("Додано запис: " + period + ", " + cost);
    }

    private void loadCsv() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                List<CostRecord> loaded = csvService.loadFromCsv(chooser.getSelectedFile());
                clearAll();
                for (CostRecord record : loaded) {
                    records.add(record);
                    tableModel.addRow(new Object[]{record.getPeriod(), record.getCost()});
                }
                logger.info("CSV завантажено: " + chooser.getSelectedFile().getAbsolutePath());
            } catch (Exception e) {
                logger.severe("Помилка завантаження CSV: " + e.getMessage());
                showError("Не вдалося завантажити CSV.");
            }
        }
    }

    private void saveCsv() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                csvService.saveToCsv(chooser.getSelectedFile(), records);
                logger.info("CSV збережено: " + chooser.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this, "CSV успішно збережено.");
            } catch (Exception e) {
                logger.severe("Помилка збереження CSV: " + e.getMessage());
                showError("Не вдалося зберегти CSV.");
            }
        }
    }

    private void trainModel() {
        try {
            lastResult = forecastService.trainAndPredict(records);
            resultArea.setText("");
            resultArea.append("Результати моделі:\n");
            resultArea.append(String.format("MAE: %.4f%n", lastResult.getMae()));
            resultArea.append(String.format("MSE: %.4f%n", lastResult.getMse()));
            resultArea.append(String.format("RMSE: %.4f%n", lastResult.getRmse()));
            resultArea.append(String.format("R²: %.4f%n", lastResult.getR2()));
            resultArea.append(String.format("Прогноз витрат на наступний квартал: %.2f%n", lastResult.getPrediction()));
            chartPanel.setData(records, lastResult.getPredictedValues(), lastResult.getPrediction());
            logger.info("Модель успішно навчена");
        } catch (Exception e) {
            logger.severe("Помилка навчання моделі: " + e.getMessage());
            showError(e.getMessage());
        }
    }

    private void saveReport() {
        if (lastResult == null) {
            showError("Спочатку навчіть модель.");
            return;
        }

        try {
            File reportFile = new File(configService.get("default.report.path"));
            reportService.saveReport(reportFile, records, lastResult);
            logger.info("Звіт збережено: " + reportFile.getAbsolutePath());
            JOptionPane.showMessageDialog(this, "Звіт успішно збережено:\n" + reportFile.getAbsolutePath());
        } catch (Exception e) {
            logger.severe("Помилка збереження звіту: " + e.getMessage());
            showError("Не вдалося зберегти звіт.");
        }
    }

    private void clearAll() {
        records.clear();
        tableModel.setRowCount(0);
        resultArea.setText("");
        chartPanel.setData(null, null, null);
        lastResult = null;
        logger.info("Дані очищено");
    }

    private void fillDemoData() {
        clearAll();
        addDemo("Q1 2024", 12000);
        addDemo("Q2 2024", 14500);
        addDemo("Q3 2024", 16000);
        addDemo("Q4 2024", 18500);
        addDemo("Q1 2025", 21000);
    }

    private void addDemo(String period, double cost) {
        records.add(new CostRecord(period, cost));
        tableModel.addRow(new Object[]{period, cost});
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Помилка", JOptionPane.ERROR_MESSAGE);
    }
}

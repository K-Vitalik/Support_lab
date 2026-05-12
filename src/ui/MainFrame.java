package ui;

import model.CostRecord;
import service.ConfigService;
import service.CsvService;
import service.ForecastService;
import service.ForecastService.ForecastResult;
import service.JsonExportService;
import service.ReportService;
import util.LoggerUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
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
    private final JsonExportService jsonExportService = new JsonExportService();

    private ForecastResult lastResult;

    private final ConfigService configService;

    public MainFrame(ConfigService configService) {

        this.configService = configService;

        setTitle(configService.get("app.name")
                + " v"
                + configService.get("app.version"));

        setSize(
                configService.getInt("window.width", 1100),
                configService.getInt("window.height", 750)
        );

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(2, 1));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.setBorder(
                BorderFactory.createTitledBorder("Введення даних")
        );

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

        actionPanel.setBorder(
                BorderFactory.createTitledBorder("Операції")
        );

        JButton trainButton = new JButton("Навчити модель");
        JButton reportButton = new JButton("Зберегти звіт");
        JButton jsonButton = new JButton("Export JSON");
        JButton clearButton = new JButton("Очистити");
        JButton demoButton = new JButton("Заповнити прикладом");

        actionPanel.add(trainButton);
        actionPanel.add(reportButton);
        actionPanel.add(jsonButton);
        actionPanel.add(clearButton);
        actionPanel.add(demoButton);

        topPanel.add(actionPanel);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"Період", "Витрати"},
                0
        );

        JTable table = new JTable(tableModel);

        JScrollPane tableScroll = new JScrollPane(table);

        chartPanel = new ChartPanel();

        chartPanel.setPreferredSize(new Dimension(500, 300));

        chartPanel.setBorder(
                BorderFactory.createTitledBorder("Графік")
        );

        JSplitPane centerSplit = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                tableScroll,
                chartPanel
        );

        centerSplit.setDividerLocation(400);

        add(centerSplit, BorderLayout.CENTER);

        resultArea = new JTextArea();

        resultArea.setEditable(false);

        resultArea.setBorder(
                BorderFactory.createTitledBorder("Результати")
        );

        add(new JScrollPane(resultArea), BorderLayout.SOUTH);

        addButton.addActionListener(e -> addRecord());

        loadButton.addActionListener(e -> loadCsv());

        saveCsvButton.addActionListener(e -> saveCsv());

        trainButton.addActionListener(e -> trainModel());

        reportButton.addActionListener(e -> saveReport());

        jsonButton.addActionListener(e -> exportJson());

        clearButton.addActionListener(e -> clearAll());

        demoButton.addActionListener(e -> fillDemoData());

        logger.info("Головне вікно відкрито");
    }

    private void addRecord() {

        String period = periodField.getText().trim();

        String costText = costField.getText().trim();

        if (period.isEmpty()) {
            logger.warning("Поле періоду порожнє");
            showError("Введіть період.");
            return;
        }

        if (!period.matches("^Q[1-4]\\s\\d{4}$")) {
            logger.warning("Некоректний формат періоду: " + period);
            showError("Некоректний формат періоду. Приклад: Q1 2024");
            return;
        }

        if (costText.isEmpty()) {
            logger.warning("Поле витрат порожнє");
            showError("Введіть витрати.");
            return;
        }

        double cost;

        try {

            cost = Double.parseDouble(costText);

            if (cost < 0) {
                logger.warning("Введено від’ємне значення: " + costText);
                showError("Витрати не можуть бути від’ємними.");
                return;
            }

        } catch (NumberFormatException e) {

            logger.warning("Некоректне число: " + costText);

            showError("Введіть коректне число.");

            return;
        }

        CostRecord record = new CostRecord(period, cost);

        records.add(record);

        sortRecords();

        refreshTable();

        periodField.setText("");
        costField.setText("");

        logger.info("Додано запис: " + period);
    }

    private void loadCsv() {

        JFileChooser chooser = new JFileChooser();

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            try {

                List<CostRecord> loaded =
                        csvService.loadFromCsv(chooser.getSelectedFile());

                clearAll();

                records.addAll(loaded);

                sortRecords();

                refreshTable();

                logger.info("CSV завантажено");

                JOptionPane.showMessageDialog(
                        this,
                        "CSV успішно завантажено."
                );

            } catch (Exception e) {

                logger.severe("Помилка CSV: " + e.getMessage());

                showError("Не вдалося завантажити CSV.");
            }
        }
    }

    private void saveCsv() {

        JFileChooser chooser = new JFileChooser();

        int result = chooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            try {

                sortRecords();

                csvService.saveToCsv(
                        chooser.getSelectedFile(),
                        records
                );

                logger.info("CSV збережено");

                JOptionPane.showMessageDialog(
                        this,
                        "CSV успішно збережено."
                );

            } catch (Exception e) {

                logger.severe("Помилка CSV: " + e.getMessage());

                showError("Не вдалося зберегти CSV.");
            }
        }
    }

    private void trainModel() {

        try {

            sortRecords();

            refreshTable();

            lastResult = forecastService.trainAndPredict(records);

            resultArea.setText("");

            resultArea.append("Результати моделі:\n");

            resultArea.append(
                    String.format("MAE: %.4f%n", lastResult.getMae())
            );

            resultArea.append(
                    String.format("MSE: %.4f%n", lastResult.getMse())
            );

            resultArea.append(
                    String.format("RMSE: %.4f%n", lastResult.getRmse())
            );

            resultArea.append(
                    String.format("R²: %.4f%n", lastResult.getR2())
            );

            resultArea.append(
                    String.format(
                            "Прогноз: %.2f%n",
                            lastResult.getPrediction()
                    )
            );

            chartPanel.setData(
                    records,
                    lastResult.getPredictedValues(),
                    lastResult.getPrediction()
            );

            logger.info("Модель навчена");

        } catch (Exception e) {

            logger.severe("Помилка моделі: " + e.getMessage());

            showError(e.getMessage());
        }
    }

    private void saveReport() {

        if (lastResult == null) {

            logger.warning("Спроба зберегти звіт без моделі");

            showError("Спочатку навчіть модель.");

            return;
        }

        try {

            sortRecords();

            refreshTable();

            File reportFile =
                    new File(configService.get("default.report.path"));

            reportService.saveReport(
                    reportFile,
                    records,
                    lastResult
            );

            logger.info("Звіт збережено");

            JOptionPane.showMessageDialog(
                    this,
                    "Звіт успішно збережено."
            );

        } catch (Exception e) {

            logger.severe("Помилка звіту: " + e.getMessage());

            showError("Не вдалося зберегти звіт.");
        }
    }

    private void exportJson() {

        if (lastResult == null) {

            logger.warning("Спроба експорту JSON без моделі");

            showError("Спочатку навчіть модель.");

            return;
        }

        JFileChooser chooser = new JFileChooser();

        chooser.setSelectedFile(
                new File("forecast_result.json")
        );

        int result = chooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            try {

                File file = chooser.getSelectedFile();

                jsonExportService.exportToJson(
                        file,
                        records,
                        lastResult
                );

                logger.info("JSON експортовано");

                JOptionPane.showMessageDialog(
                        this,
                        "JSON файл успішно збережено."
                );

            } catch (Exception e) {

                logger.severe("Помилка JSON: " + e.getMessage());

                showError("Не вдалося експортувати JSON.");
            }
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

        records.add(new CostRecord("Q1 2024", 12000));
        records.add(new CostRecord("Q2 2024", 14500));
        records.add(new CostRecord("Q3 2024", 16000));
        records.add(new CostRecord("Q4 2024", 18500));
        records.add(new CostRecord("Q1 2025", 21000));

        sortRecords();

        refreshTable();

        logger.info("Демо дані додано");
    }

    private void sortRecords() {

        records.sort(
                Comparator.comparingInt(CostRecord::getYear)
                        .thenComparingInt(CostRecord::getQuarter)
        );
    }

    private void refreshTable() {

        tableModel.setRowCount(0);

        for (CostRecord record : records) {

            tableModel.addRow(
                    new Object[]{
                            record.getPeriod(),
                            record.getCost()
                    }
            );
        }
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Помилка",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
import service.ConfigService;
import ui.MainFrame;
import util.LoggerUtil;

import javax.swing.*;
import java.util.logging.Logger;

public class Main {
    public static void main(String[] args) {
        Logger logger = LoggerUtil.getLogger();

        SwingUtilities.invokeLater(() -> {
            try {
                ConfigService configService = new ConfigService("config.properties");
                MainFrame frame = new MainFrame(configService);
                frame.setVisible(true);
                logger.info("Програму запущено");
            } catch (Exception e) {
                logger.severe("Критична помилка запуску: " + e.getMessage());
                JOptionPane.showMessageDialog(null,
                        "Не вдалося запустити програму: " + e.getMessage(),
                        "Помилка",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

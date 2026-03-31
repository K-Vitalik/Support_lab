package util;

import java.io.File;
import java.io.IOException;
import java.util.logging.*;

public class LoggerUtil {
    private static Logger logger;

    public static Logger getLogger() {
        if (logger == null) {
            logger = Logger.getLogger("ProjectCostForecastLogger");
            logger.setUseParentHandlers(false);

            try {
                File logDir = new File("logs");
                if (!logDir.exists()) {
                    logDir.mkdirs();
                }

                FileHandler fileHandler = new FileHandler("logs/app.log", true);
                fileHandler.setFormatter(new SimpleFormatter());
                logger.addHandler(fileHandler);
                logger.setLevel(Level.ALL);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return logger;
    }
}

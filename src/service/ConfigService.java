package service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class ConfigService {
    private final Properties properties = new Properties();

    public ConfigService(String configPath) throws IOException {
        boolean loaded = false;

        File file = new File(configPath);
        if (file.exists()) {
            try (InputStream fis = new FileInputStream(file)) {
                properties.load(new InputStreamReader(fis, StandardCharsets.UTF_8));
                loaded = true;
            }
        }

        if (!loaded) {
            InputStream resourceStream = ConfigService.class.getClassLoader().getResourceAsStream("config.properties");
            if (resourceStream != null) {
                try (InputStream is = resourceStream) {
                    properties.load(new InputStreamReader(is, StandardCharsets.UTF_8));
                    loaded = true;
                }
            }
        }

        if (!loaded) {
            throw new FileNotFoundException("Не знайдено файл config.properties. Розмісти його в корені проєкту або в папці src.");
        }
    }

    public String get(String key) {
        return properties.getProperty(key);
    }

    public int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(properties.getProperty(key));
        } catch (Exception e) {
            return defaultValue;
        }
    }
}


package ru.promo.weather;

import java.io.InputStream;
import java.util.Properties;

public class Main {

    public static void main(String[] args) {

        try {
            Properties properties = new Properties();

            try (InputStream input = Main.class
                    .getClassLoader()
                    .getResourceAsStream("application.properties")) {

                if (input == null) {
                    throw new IllegalStateException(
                            "application.properties не найден"
                    );
                }

                properties.load(input);
            }

            String apiKey = properties.getProperty("api.key");

            double latitude = Double.parseDouble(
                    properties.getProperty("weather.lat")
            );

            double longitude = Double.parseDouble(
                    properties.getProperty("weather.lon")
            );

            int limit = Integer.parseInt(
                    properties.getProperty("weather.limit")
            );

            WeatherService service = new WeatherService(apiKey);

            String json = service.getForecast(
                    latitude,
                    longitude,
                    limit
            );

            System.out.println("===== ПОЛНЫЙ JSON =====");
            System.out.println(json);

            WeatherResponse.printTemperatureInformation(json, limit);

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}

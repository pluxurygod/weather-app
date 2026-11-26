
package ru.promo.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class WeatherResponse {

    private static final ObjectMapper MAPPER =
            new ObjectMapper();

    private WeatherResponse() {
    }

    public static void printTemperatureInformation(
            String jsonResponse,
            int limit
    ) throws Exception {

        JsonNode root = MAPPER.readTree(jsonResponse);

        // Текущая температура.
        JsonNode currentTemperature =
                root.path("fact").path("temp");

        if (!currentTemperature.isNumber()) {
            throw new IllegalStateException(
                    "Поле fact.temp отсутствует"
            );
        }

        System.out.println();
        System.out.println("===== РЕЗУЛЬТАТЫ =====");

        System.out.println(
                "Текущая температура: "
                        + currentTemperature.asInt() + " °C"
        );

        // Получаем прогноз.
        JsonNode forecasts = root.path("forecasts");

        if (!forecasts.isArray()) {
            throw new IllegalStateException(
                    "Массив forecasts отсутствует"
            );
        }

        int days = Math.min(limit, forecasts.size());

        if (days == 0) {
            throw new IllegalStateException(
                    "Нет данных прогноза"
            );
        }

        BigDecimal sum = BigDecimal.ZERO;

        for (int i = 0; i < days; i++) {

            JsonNode tempAvg = forecasts.get(i)
                    .path("parts")
                    .path("day")
                    .path("temp_avg");

            if (!tempAvg.isNumber()) {
                throw new IllegalStateException(
                        "Нет temp_avg для дня " + i
                );
            }

            sum = sum.add(tempAvg.decimalValue());
        }

        BigDecimal average = sum.divide(
                BigDecimal.valueOf(days),
                2,
                RoundingMode.HALF_UP
        );

        System.out.println(
                "Средняя температура за "
                        + days + " суток: "
                        + average.toPlainString() + " °C"
        );

        System.out.println("======================");
    }
}

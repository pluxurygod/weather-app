
package ru.promo.weather;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;

public class WeatherService {

    private static final String API_URL =
            "https://api.weather.yandex.ru/v2/forecast";

    private final String apiKey;
    private final HttpClient httpClient;

    public WeatherService(String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    public String getForecast(
            double latitude,
            double longitude,
            int limit
    ) throws IOException, InterruptedException {

        String requestUrl = String.format(
                Locale.ROOT,
                "%s?lat=%s&lon=%s&limit=%d",
                API_URL,
                Double.toString(latitude),
                Double.toString(longitude),
                limit
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(requestUrl))
                .timeout(Duration.ofSeconds(30))
                .header("X-Yandex-Weather-Key", apiKey)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200
                || response.statusCode() >= 300) {
            throw new IOException(
                    "Ошибка HTTP " + response.statusCode()
                            + ": " + response.body()
            );
        }

        return response.body();
    }
}

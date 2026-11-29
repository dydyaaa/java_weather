package weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {

    private static final String API_URL = "https://api.weather.yandex.ru/v2/forecast";
    private static final double DEFAULT_LAT = 55.75;
    private static final double DEFAULT_LON = 37.62;
    private static final int LIMIT = 7;

    public static void main(String[] args) throws Exception {
        String apiKey = loadApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            System.err.println("Ошибка: задайте API-ключ в переменной окружения YANDEX_WEATHER_KEY или в файле .env");
            System.exit(1);
        }

        Scanner scanner = new Scanner(System.in);
        double lat = readCoordinate(scanner, "широту (lat)", DEFAULT_LAT);
        double lon = readCoordinate(scanner, "долготу (lon)", DEFAULT_LON);

        String url = API_URL + "?lat=" + lat + "&lon=" + lon + "&limit=" + LIMIT;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("X-Yandex-Weather-Key", apiKey)
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            System.err.println("Ошибка сервиса: HTTP " + response.statusCode());
            System.err.println(response.body());
            System.exit(1);
        }

        System.out.println("=== Полный ответ сервиса (JSON) ===");
        System.out.println(response.body());

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        int currentTemp = root.path("fact").path("temp").asInt();
        System.out.println();
        System.out.println("Текущая температура (fact.temp): " + currentTemp + " °C");

        JsonNode forecasts = root.path("forecasts");
        double sum = 0;
        int count = 0;
        int days = Math.min(LIMIT, forecasts.size());
        for (int i = 0; i < days; i++) {
            JsonNode tempAvg = forecasts.get(i).path("parts").path("day").path("temp_avg");
            if (tempAvg.isNumber()) {
                sum += tempAvg.asDouble();
                count++;
            }
        }
        if (count > 0) {
            System.out.printf("Средняя температура по прогнозу за %d суток: %.1f °C%n", count, sum / count);
        } else {
            System.out.println("Не удалось получить temp_avg из прогноза");
        }
    }

    private static double readCoordinate(Scanner scanner, String name, double defaultValue) {
        while (true) {
            System.out.printf("Введите %s [%s]: ", name, defaultValue);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return defaultValue;
            }
            try {
                return Double.parseDouble(input.replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Некорректное число, попробуйте ещё раз.");
            }
        }
    }

    private static String loadApiKey() {
        String fromEnv = System.getenv("YANDEX_WEATHER_KEY");
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.trim();
        }
        Path envFile = Path.of(".env");
        if (!Files.exists(envFile)) {
            return null;
        }
        try {
            for (String line : Files.readAllLines(envFile)) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int eq = line.indexOf('=');
                if (eq > 0 && line.substring(0, eq).trim().equals("YANDEX_WEATHER_KEY")) {
                    return line.substring(eq + 1).trim();
                }
            }
        } catch (IOException e) {
            System.err.println("Не удалось прочитать .env: " + e.getMessage());
        }
        return null;
    }
}

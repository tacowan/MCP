package com.mcp.flightbooking.handler;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mcp.flightbooking.model.Flight;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FlightSearchHandler implements HttpHandler {
    private final Gson gson;

    public FlightSearchHandler() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("GET".equals(exchange.getRequestMethod())) {
            handleSearch(exchange);
        } else {
            sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
        }
    }

    private void handleSearch(HttpExchange exchange) throws IOException {
        URI requestURI = exchange.getRequestURI();
        Map<String, String> params = parseQueryParams(requestURI.getQuery());

        String origin = params.getOrDefault("origin", "DFW");
        String destination = params.getOrDefault("destination", "LAX");
        String date = params.getOrDefault("date", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE));

        // Return dummy flight data
        List<Flight> flights = generateDummyFlights(origin, destination);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("origin", origin);
        response.put("destination", destination);
        response.put("date", date);
        response.put("flights", flights);
        response.put("count", flights.size());

        String jsonResponse = gson.toJson(response);
        sendResponse(exchange, 200, jsonResponse);
    }

    private List<Flight> generateDummyFlights(String origin, String destination) {
        List<Flight> flights = new ArrayList<>();
        LocalDateTime baseTime = LocalDateTime.now().plusDays(1).withHour(8).withMinute(0);

        flights.add(new Flight(
                "AA100",
                "American Airlines",
                origin,
                destination,
                baseTime,
                baseTime.plusHours(3),
                299.99,
                "Economy",
                50
        ));

        flights.add(new Flight(
                "AA200",
                "American Airlines",
                origin,
                destination,
                baseTime.plusHours(4),
                baseTime.plusHours(7),
                349.99,
                "Economy",
                35
        ));

        flights.add(new Flight(
                "AA300",
                "American Airlines",
                origin,
                destination,
                baseTime.plusHours(8),
                baseTime.plusHours(11),
                599.99,
                "Business",
                15
        ));

        return flights;
    }

    private Map<String, String> parseQueryParams(String query) {
        Map<String, String> params = new HashMap<>();
        if (query != null && !query.isEmpty()) {
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                String[] keyValue = pair.split("=");
                if (keyValue.length == 2) {
                    String key = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8);
                    String value = URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8);
                    params.put(key, value);
                }
            }
        }
        return params;
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        byte[] responseBytes = response.getBytes();
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }
}

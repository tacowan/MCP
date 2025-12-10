package com.mcp.flightbooking.handler;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mcp.flightbooking.model.Booking;
import com.mcp.flightbooking.model.Flight;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class BookingHandler implements HttpHandler {
    private final Gson gson;
    private final Random random;

    public BookingHandler() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
        this.random = new Random();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            handleCreateBooking(exchange);
        } else {
            sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
        }
    }

    private void handleCreateBooking(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        
        try {
            JsonObject jsonRequest = JsonParser.parseString(body).getAsJsonObject();
            
            // Validate required fields
            if (!jsonRequest.has("passengerName") || jsonRequest.get("passengerName").isJsonNull()) {
                throw new IllegalArgumentException("passengerName is required");
            }
            if (!jsonRequest.has("passengerEmail") || jsonRequest.get("passengerEmail").isJsonNull()) {
                throw new IllegalArgumentException("passengerEmail is required");
            }
            if (!jsonRequest.has("flightNumber") || jsonRequest.get("flightNumber").isJsonNull()) {
                throw new IllegalArgumentException("flightNumber is required");
            }
            
            String passengerName = jsonRequest.get("passengerName").getAsString();
            String passengerEmail = jsonRequest.get("passengerEmail").getAsString();
            String flightNumber = jsonRequest.get("flightNumber").getAsString();

            // Generate dummy booking
            String bookingReference = generateBookingReference();
            
            // Create a dummy flight based on flight number
            Flight flight = createDummyFlight(flightNumber);
            
            Booking booking = new Booking(
                    bookingReference,
                    passengerName,
                    passengerEmail,
                    flight,
                    LocalDateTime.now(),
                    "CONFIRMED",
                    flight.getPrice()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Booking created successfully");
            response.put("booking", booking);

            String jsonResponse = gson.toJson(response);
            sendResponse(exchange, 201, jsonResponse);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Invalid request: " + e.getMessage());
            
            String jsonResponse = gson.toJson(errorResponse);
            sendResponse(exchange, 400, jsonResponse);
        }
    }

    private String generateBookingReference() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private Flight createDummyFlight(String flightNumber) {
        LocalDateTime departureTime = LocalDateTime.now().plusDays(7).withHour(10).withMinute(0);
        return new Flight(
                flightNumber,
                "American Airlines",
                "DFW",
                "LAX",
                departureTime,
                departureTime.plusHours(3),
                299.99,
                "Economy",
                50
        );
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

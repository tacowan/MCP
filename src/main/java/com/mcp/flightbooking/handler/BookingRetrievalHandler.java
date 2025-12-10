package com.mcp.flightbooking.handler;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mcp.flightbooking.model.Booking;
import com.mcp.flightbooking.model.Flight;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class BookingRetrievalHandler implements HttpHandler {
    private final Gson gson;

    public BookingRetrievalHandler() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("GET".equals(exchange.getRequestMethod())) {
            handleRetrieveBooking(exchange);
        } else {
            sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
        }
    }

    private void handleRetrieveBooking(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String[] pathParts = path.split("/");
        
        if (pathParts.length < 3) {
            sendResponse(exchange, 400, "{\"error\":\"Booking reference is required\"}");
            return;
        }

        String bookingReference = pathParts[pathParts.length - 1];
        
        // Validate booking reference (alphanumeric only)
        if (!bookingReference.matches("^[A-Z0-9]{1,20}$")) {
            sendResponse(exchange, 400, "{\"error\":\"Invalid booking reference format\"}");
            return;
        }

        // Return dummy booking data
        Booking booking = generateDummyBooking(bookingReference);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("booking", booking);

        String jsonResponse = gson.toJson(response);
        sendResponse(exchange, 200, jsonResponse);
    }

    private Booking generateDummyBooking(String bookingReference) {
        LocalDateTime departureTime = LocalDateTime.now().plusDays(7).withHour(10).withMinute(0);
        
        Flight flight = new Flight(
                "AA100",
                "American Airlines",
                "DFW",
                "LAX",
                departureTime,
                departureTime.plusHours(3),
                299.99,
                "Economy",
                50
        );

        return new Booking(
                bookingReference,
                "John Doe",
                "john.doe@example.com",
                flight,
                LocalDateTime.now().minusDays(1),
                "CONFIRMED",
                299.99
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

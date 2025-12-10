package com.mcp.flightbooking;

import com.mcp.flightbooking.handler.BookingHandler;
import com.mcp.flightbooking.handler.BookingRetrievalHandler;
import com.mcp.flightbooking.handler.FlightSearchHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * MCP Flight Booking Server
 * A gateway server for booking flights on AA.com with stubbed endpoints returning dummy data.
 */
public class MCPFlightBookingServer {
    private static final int DEFAULT_PORT = 8080;
    private static final int THREAD_POOL_SIZE = 10;

    private HttpServer server;
    private final int port;

    public MCPFlightBookingServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);

        // Register endpoints
        server.createContext("/api/flights/search", new FlightSearchHandler());
        server.createContext("/api/bookings", new BookingHandler());
        server.createContext("/api/bookings/", new BookingRetrievalHandler());
        server.createContext("/health", exchange -> {
            String response = "{\"status\":\"UP\",\"service\":\"MCP Flight Booking Server\"}";
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            byte[] responseBytes = response.getBytes();
            exchange.sendResponseHeaders(200, responseBytes.length);
            exchange.getResponseBody().write(responseBytes);
            exchange.getResponseBody().close();
        });

        server.setExecutor(Executors.newFixedThreadPool(THREAD_POOL_SIZE));
        server.start();

        System.out.println("===========================================");
        System.out.println("MCP Flight Booking Server started!");
        System.out.println("Port: " + port);
        System.out.println("===========================================");
        System.out.println("\nAvailable Endpoints:");
        System.out.println("  GET  /health - Health check endpoint");
        System.out.println("  GET  /api/flights/search?origin=DFW&destination=LAX&date=2024-12-15");
        System.out.println("  POST /api/bookings - Create a new booking");
        System.out.println("  GET  /api/bookings/{bookingReference} - Retrieve a booking");
        System.out.println("\nExample curl commands:");
        System.out.println("  curl http://localhost:" + port + "/health");
        System.out.println("  curl \"http://localhost:" + port + "/api/flights/search?origin=DFW&destination=LAX\"");
        System.out.println("  curl -X POST http://localhost:" + port + "/api/bookings \\");
        System.out.println("       -H \"Content-Type: application/json\" \\");
        System.out.println("       -d '{\"passengerName\":\"John Doe\",\"passengerEmail\":\"john@example.com\",\"flightNumber\":\"AA100\"}'");
        System.out.println("  curl http://localhost:" + port + "/api/bookings/ABC123");
        System.out.println("\nPress Ctrl+C to stop the server");
        System.out.println("===========================================");
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            System.out.println("Server stopped");
        }
    }

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        
        // Check if port is provided as command line argument
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port number. Using default port: " + DEFAULT_PORT);
                port = DEFAULT_PORT;
            }
        }

        MCPFlightBookingServer server = new MCPFlightBookingServer(port);
        
        try {
            server.start();
            
            // Add shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\nShutting down server...");
                server.stop();
            }));
            
            // Keep the server running
            Thread.currentThread().join();
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        } catch (InterruptedException e) {
            System.err.println("Server interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}

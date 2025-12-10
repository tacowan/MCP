# MCP Flight Booking Server

A Java-based MCP (Model Context Protocol) server that provides a gateway to booking flights on AA.com. This server provides RESTful API endpoints with stubbed functionality returning dummy data for demonstration purposes.

## Features

- **Flight Search**: Search for available flights between airports
- **Flight Booking**: Create flight bookings with passenger information
- **Booking Retrieval**: Retrieve existing booking details by reference number
- **Health Check**: Monitor server status

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Building the Project

```bash
mvn clean package
```

This will create an executable JAR file in the `target` directory.

## Running the Server

### Using Maven

```bash
mvn compile exec:java -Dexec.mainClass="com.mcp.flightbooking.MCPFlightBookingServer"
```

### Using the JAR file

```bash
java -jar target/mcp-flight-booking-server.jar
```

### With Custom Port

```bash
java -jar target/mcp-flight-booking-server.jar 9090
```

Default port is 8080 if not specified.

## API Endpoints

### Health Check
```bash
GET /health
```

Response:
```json
{
  "status": "UP",
  "service": "MCP Flight Booking Server"
}
```

### Search Flights
```bash
GET /api/flights/search?origin=DFW&destination=LAX&date=2024-12-15
```

Parameters:
- `origin` (optional): Origin airport code (default: DFW)
- `destination` (optional): Destination airport code (default: LAX)
- `date` (optional): Travel date in ISO format (default: current date)

Response:
```json
{
  "success": true,
  "origin": "DFW",
  "destination": "LAX",
  "date": "2024-12-15",
  "flights": [
    {
      "flightNumber": "AA100",
      "airline": "American Airlines",
      "origin": "DFW",
      "destination": "LAX",
      "departureTime": "2024-12-15T08:00:00",
      "arrivalTime": "2024-12-15T11:00:00",
      "price": 299.99,
      "cabinClass": "Economy",
      "availableSeats": 50
    }
  ],
  "count": 3
}
```

### Create Booking
```bash
POST /api/bookings
Content-Type: application/json

{
  "passengerName": "John Doe",
  "passengerEmail": "john@example.com",
  "flightNumber": "AA100"
}
```

Response:
```json
{
  "success": true,
  "message": "Booking created successfully",
  "booking": {
    "bookingReference": "ABC123",
    "passengerName": "John Doe",
    "passengerEmail": "john@example.com",
    "flight": { ... },
    "bookingTime": "2024-12-10T21:30:00",
    "status": "CONFIRMED",
    "totalPrice": 299.99
  }
}
```

### Retrieve Booking
```bash
GET /api/bookings/{bookingReference}
```

Response:
```json
{
  "success": true,
  "booking": {
    "bookingReference": "ABC123",
    "passengerName": "John Doe",
    "passengerEmail": "john.doe@example.com",
    "flight": { ... },
    "bookingTime": "2024-12-09T21:30:00",
    "status": "CONFIRMED",
    "totalPrice": 299.99
  }
}
```

## Example Usage

```bash
# Check server health
curl http://localhost:8080/health

# Search for flights
curl "http://localhost:8080/api/flights/search?origin=DFW&destination=LAX"

# Create a booking
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{"passengerName":"John Doe","passengerEmail":"john@example.com","flightNumber":"AA100"}'

# Retrieve a booking
curl http://localhost:8080/api/bookings/ABC123
```

## Architecture

The server is built using:
- **Java 17**: Latest LTS version with modern language features
- **Java HttpServer**: Built-in lightweight HTTP server
- **Gson**: JSON serialization/deserialization
- **Maven**: Build and dependency management

## Project Structure

```
src/main/java/com/mcp/flightbooking/
├── MCPFlightBookingServer.java          # Main server class
├── model/
│   ├── Flight.java                      # Flight domain model
│   └── Booking.java                     # Booking domain model
└── handler/
    ├── FlightSearchHandler.java         # Flight search endpoint handler
    ├── BookingHandler.java              # Booking creation endpoint handler
    ├── BookingRetrievalHandler.java     # Booking retrieval endpoint handler
    └── LocalDateTimeAdapter.java        # JSON date/time adapter
```

## Notes

- All endpoints return dummy/stubbed data for demonstration purposes
- No actual database or external API integration
- Designed as a proof-of-concept gateway server
- Production use would require integration with real AA.com APIs and data persistence

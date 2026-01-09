# Sports Venue Booking System

A complete backend API for managing sports venues, time slots, and bookings with concurrency safety and availability checking.

## Features

- **Venue Management**: Create, read, update, delete sports venues
- **Time Slot Management**: Create time slots with automatic overlap prevention
- **Availability API**: Find available venues by sport type and time range
- **Booking System**: Book slots with concurrency safety and double-booking prevention
- **External Sports Integration**: Fetch sports data from external API
- **PostgreSQL Database**: Robust data persistence with proper indexing

## Tech Stack

- **Java 17** with Spring Boot 3.2.0
- **PostgreSQL 15** database
- **Docker & Docker Compose** for containerization
- **REST APIs** with proper validation and error handling

## Quick Start

### Prerequisites

- Docker and Docker Compose
- Git

### Clone and Run

1. Clone the repository:
```bash
git clone <repository-url>
cd sports-venue-booking
```

2. Start the application:
```bash
docker-compose up --build
```

3. The API will be available at: `http://localhost:8080`
4. Database will be running at: `localhost:5432`

### Verify Installation

Check if services are running:
```bash
docker-compose ps
```

You should see:
- `sports-venue-app` (Up)
- `sports-venue-postgres` (Up, healthy)

## API Endpoints

### Venue Management

#### Create Venue
```bash
curl -X POST http://localhost:8080/venues \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Central Stadium",
    "location": "Downtown",
    "capacity": 1000,
    "description": "Main sports venue",
    "isActive": true
  }'
```

#### List All Venues
```bash
curl http://localhost:8080/venues
```

#### Get Venue by ID
```bash
curl http://localhost:8080/venues/1
```

#### Update Venue
```bash
curl -X PUT http://localhost:8080/venues/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Stadium Name",
    "location": "New Location",
    "capacity": 1200
  }'
```

#### Delete Venue
```bash
curl -X DELETE http://localhost:8080/venues/1
```

### Time Slot Management

#### Create Time Slot
```bash
curl -X POST http://localhost:8080/venues/1/slots \
  -H "Content-Type: application/json" \
  -d '{
    "sportCode": "FOOTBALL",
    "startTime": "2026-01-15T10:00:00",
    "endTime": "2026-01-15T12:00:00",
    "price": 50.00,
    "maxParticipants": 22
  }'
```

#### List Slots by Venue
```bash
curl http://localhost:8080/venues/1/slots
```

#### Delete Slot
```bash
curl -X DELETE http://localhost:8080/venues/1/slots/1
```

### Availability & Sports

#### Find Available Venues
```bash
curl "http://localhost:8080/venues/available?sportCode=FOOTBALL&startTime=2026-01-15T10:00:00&endTime=2026-01-15T12:00:00"
```

#### Get All Sports
```bash
curl http://localhost:8080/venues/sports
```

### Booking Management

#### Create Booking
```bash
curl -X POST http://localhost:8080/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "slotId": 1,
    "userId": "user123",
    "userName": "John Doe",
    "userEmail": "john@example.com",
    "userPhone": "+1234567890",
    "totalPrice": 50.00,
    "notes": "Team practice"
  }'
```

#### Get User Bookings
```bash
curl "http://localhost:8080/bookings?userId=user123"
```

#### Get Booking by ID
```bash
curl http://localhost:8080/bookings/1
```

#### Cancel Booking
```bash
curl -X PUT http://localhost:8080/bookings/1/cancel
```

## Demo Script

Run the comprehensive demo script to see all features in action:

```bash
chmod +x demo.sh
./demo.sh
```

The demo script will:
- Create multiple venues
- Add time slots with different sports
- Demonstrate availability checking
- Show booking creation and validation
- Test double-booking prevention
- Demonstrate booking cancellation
- Show overlap prevention for time slots

## Business Rules

### Core Assumptions
- **Booking Model**: One booking = one time slot only
- **Slot Immutability**: Time slots cannot be changed once booked
- **Cancellation**: Cancelled bookings immediately free up the slot
- **Concurrency**: System prevents double-bookings using pessimistic locking
- **Time Validation**: Cannot book past slots; minimum 2-hour cancellation window

### Slot Overlap Prevention
- Slots for the same venue cannot overlap in time
- Database constraints ensure data integrity
- Validation occurs at both application and database levels

### External Sports API
- Sports data fetched from: `https://stapubox.com/sportslist/`
- Sport codes cached locally for performance
- Invalid sport codes are rejected during operations

## Database Schema

### Tables
- `sports`: Cached sports data from external API
- `venues`: Sports venues with location and capacity
- `slots`: Time slots linked to venues with sport types
- `bookings`: User bookings of time slots

### Key Constraints
- Unique venue-slot-time combinations
- Foreign key relationships with cascade operations
- Database-level validation for data integrity

## Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Controllers   │───▶│    Services     │───▶│  Repositories   │
│                 │    │                 │    │                 │
│ • VenueController│    │ • VenueService │    │ • VenueRepository│
│ • SlotController │    │ • SlotService  │    │ • SlotRepository │
│ • BookingController│   │ • BookingService│   │ • BookingRepository│
│ • AvailabilityCtrl│    │ • AvailabilitySvc│    │ • SportRepository│
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌─────────────────┐
                    │   PostgreSQL   │
                    │     Database   │
                    └─────────────────┘
```

## Error Handling

The API returns standard HTTP status codes:
- `200 OK`: Successful operations
- `201 Created`: Resource creation
- `400 Bad Request`: Validation errors
- `404 Not Found`: Resource not found
- `409 Conflict`: Concurrency issues, double bookings

## Testing

### Unit Tests
```bash
./mvnw test
```

### Integration Tests
```bash
./mvnw verify
```

### Manual Testing
Use the provided `demo.sh` script or test individual endpoints with curl/Postman.

## Docker Commands

### Start Services
```bash
docker-compose up -d
```

### Stop Services
```bash
docker-compose down
```

### View Logs
```bash
docker-compose logs -f app
```

### Rebuild After Changes
```bash
docker-compose up --build --force-recreate
```

### Clean Up
```bash
docker-compose down -v  # Remove volumes too
docker system prune -f
```

## Configuration

### Environment Variables
- `SPRING_DATASOURCE_URL`: PostgreSQL connection URL
- `SPRING_DATASOURCE_USERNAME`: Database username
- `SPRING_DATASOURCE_PASSWORD`: Database password
- `SPRING_JPA_HIBERNATE_DDL_AUTO`: Database schema handling
- `SPORTS_API_URL`: External sports API URL

### Database Configuration
The application uses PostgreSQL with the following settings:
- Database: `sports_venue_db`
- Username: `appuser`
- Password: `apppassword`
- Port: `5432`

## Development

### Local Development (without Docker)
1. Install PostgreSQL locally
2. Update `application.properties` with local database URL
3. Run: `./mvnw spring-boot:run`

### Adding New Features
1. Create entity classes in `entity` package
2. Add repository interfaces
3. Implement service logic
4. Create REST controllers
5. Add validation and error handling

## Performance Considerations

- Database indexes on frequently queried fields
- Pessimistic locking for booking operations
- External API data caching
- Connection pooling via HikariCP

## Security Considerations

- Input validation on all endpoints
- SQL injection prevention via JPA
- Proper error messages without sensitive data
- No authentication implemented (add as needed)

## Production Deployment

For production deployment:
1. Use environment-specific configuration
2. Set up proper logging
3. Configure database connection pooling
4. Add monitoring and health checks
5. Set up CI/CD pipelines
6. Use managed PostgreSQL instance
7. Configure SSL/TLS
8. Add rate limiting and security headers

## Troubleshooting

### Common Issues

**Port already in use:**
```bash
# Check what's using the port
lsof -i :8080
# Kill the process or change port in docker-compose.yml
```

**Database connection issues:**
```bash
# Check database logs
docker-compose logs postgres
# Verify database is healthy
docker-compose ps
```

**Application won't start:**
```bash
# Check application logs
docker-compose logs app
# Common issues: database not ready, port conflicts
```

**Permission issues on Mac/Linux:**
```bash
# Make demo script executable
chmod +x demo.sh
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make changes with tests
4. Run demo script to verify functionality
5. Submit pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.
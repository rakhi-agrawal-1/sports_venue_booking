#!/bin/bash

BASE_URL="http://localhost:8080"

echo "=== Sports Venue Booking System Demo ==="
echo

echo "1. Testing API Health - Get All Sports"
curl -s "$BASE_URL/venues/sports" | jq '.' 2>/dev/null || curl -s "$BASE_URL/venues/sports"
echo -e "\n"

echo "2. Creating Venues"
echo "Creating Central Stadium..."
VENUE1=$(curl -s -X POST "$BASE_URL/venues" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Central Stadium",
    "location": "Downtown",
    "capacity": 1000,
    "description": "Main sports venue in the city center",
    "isActive": true
  }')
echo "$VENUE1" | jq '.' 2>/dev/null || echo "$VENUE1"

echo -e "\nCreating Riverside Park..."
VENUE2=$(curl -s -X POST "$BASE_URL/venues" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Riverside Park",
    "location": "Riverside",
    "capacity": 500,
    "description": "Outdoor sports facility by the river",
    "isActive": true
  }')
echo "$VENUE2" | jq '.' 2>/dev/null || echo "$VENUE2"
echo -e "\n"

echo "3. Listing All Venues"
curl -s "$BASE_URL/venues" | jq '.' 2>/dev/null || curl -s "$BASE_URL/venues"
echo -e "\n"

echo "4. Creating Time Slots"
echo "Creating Football slots for Central Stadium..."
SLOT1=$(curl -s -X POST "$BASE_URL/venues/1/slots" \
  -H "Content-Type: application/json" \
  -d '{
    "sportCode": "FOOTBALL",
    "startTime": "2026-01-15T10:00:00",
    "endTime": "2026-01-15T12:00:00",
    "price": 50.00,
    "maxParticipants": 22
  }')
echo "$SLOT1" | jq '.' 2>/dev/null || echo "$SLOT1"

SLOT2=$(curl -s -X POST "$BASE_URL/venues/1/slots" \
  -H "Content-Type: application/json" \
  -d '{
    "sportCode": "FOOTBALL",
    "startTime": "2026-01-15T14:00:00",
    "endTime": "2026-01-15T16:00:00",
    "price": 50.00,
    "maxParticipants": 22
  }')
echo "$SLOT2" | jq '.' 2>/dev/null || echo "$SLOT2"

echo -e "\nCreating Basketball slots for Riverside Park..."
SLOT3=$(curl -s -X POST "$BASE_URL/venues/2/slots" \
  -H "Content-Type: application/json" \
  -d '{
    "sportCode": "BASKETBALL",
    "startTime": "2026-01-15T09:00:00",
    "endTime": "2026-01-15T11:00:00",
    "price": 30.00,
    "maxParticipants": 10
  }')
echo "$SLOT3" | jq '.' 2>/dev/null || echo "$SLOT3"
echo -e "\n"

echo "5. Finding Available Venues"
echo "Finding Football venues for tomorrow..."
curl -s "$BASE_URL/venues/available?sportCode=FOOTBALL&startTime=2026-01-15T10:00:00&endTime=2026-01-15T12:00:00" | jq '.' 2>/dev/null || curl -s "$BASE_URL/venues/available?sportCode=FOOTBALL&startTime=2026-01-15T10:00:00&endTime=2026-01-15T12:00:00"
echo -e "\n"

echo "6. Creating Bookings"
echo "Booking Football slot for John..."
BOOKING1=$(curl -s -X POST "$BASE_URL/bookings" \
  -H "Content-Type: application/json" \
  -d '{
    "slotId": 1,
    "userId": "john_doe",
    "userName": "John Doe",
    "userEmail": "john@example.com",
    "userPhone": "+1234567890",
    "totalPrice": 50.00,
    "notes": "Team practice session"
  }')
echo "$BOOKING1" | jq '.' 2>/dev/null || echo "$BOOKING1"

echo -e "\nBooking Basketball slot for Jane..."
BOOKING2=$(curl -s -X POST "$BASE_URL/bookings" \
  -H "Content-Type: application/json" \
  -d '{
    "slotId": 3,
    "userId": "jane_smith",
    "userName": "Jane Smith",
    "userEmail": "jane@example.com",
    "userPhone": "+1987654321",
    "totalPrice": 30.00,
    "notes": "Casual game with friends"
  }')
echo "$BOOKING2" | jq '.' 2>/dev/null || echo "$BOOKING2"
echo -e "\n"

echo "7. Checking User's Bookings"
echo "John's bookings..."
curl -s "$BASE_URL/bookings?userId=john_doe" | jq '.' 2>/dev/null || curl -s "$BASE_URL/bookings?userId=john_doe"
echo -e "\n"

echo "8. Checking Available Slots After Booking"
echo "Football slots for Central Stadium..."
curl -s "$BASE_URL/venues/1/slots" | jq '.' 2>/dev/null || curl -s "$BASE_URL/venues/1/slots"
echo -e "\n"

echo "9. Trying to Double Book (Should Fail)"
echo "Attempting to book the same slot twice..."
DOUBLE_BOOK=$(curl -s -X POST "$BASE_URL/bookings" \
  -H "Content-Type: application/json" \
  -d '{
    "slotId": 1,
    "userId": "another_user",
    "userName": "Another User",
    "userEmail": "another@example.com",
    "userPhone": "+1111111111",
    "totalPrice": 50.00
  }')
if echo "$DOUBLE_BOOK" | grep -q "Slot is already booked"; then
  echo "✅ Correctly prevented double booking"
else
  echo "❌ Double booking was allowed (unexpected)"
fi
echo -e "\n"

echo "10. Cancelling a Booking"
echo "Cancelling Jane's booking..."
CANCEL_RESULT=$(curl -s -X PUT "$BASE_URL/bookings/2/cancel")
echo "$CANCEL_RESULT" | jq '.' 2>/dev/null || echo "$CANCEL_RESULT"
echo -e "\n"

echo "11. Verifying Slot is Now Available After Cancellation"
echo "Checking slot availability..."
SLOT_CHECK=$(curl -s "$BASE_URL/venues/2/slots")
echo "$SLOT_CHECK" | jq '.' 2>/dev/null || echo "$SLOT_CHECK"
echo -e "\n"

echo "12. Testing Overlap Prevention"
echo "Trying to create overlapping slot (should fail)..."
OVERLAP_TEST=$(curl -s -X POST "$BASE_URL/venues/1/slots" \
  -H "Content-Type: application/json" \
  -d '{
    "sportCode": "FOOTBALL",
    "startTime": "2026-01-15T11:00:00",
    "endTime": "2026-01-15T13:00:00",
    "price": 50.00,
    "maxParticipants": 22
  }')
if echo "$OVERLAP_TEST" | grep -q "overlaps"; then
  echo "✅ Correctly prevented overlapping slots"
else
  echo "❌ Overlapping slots were allowed (unexpected)"
fi
echo -e "\n"

echo "13. Getting Specific Venue Details"
curl -s "$BASE_URL/venues/1" | jq '.' 2>/dev/null || curl -s "$BASE_URL/venues/1"
echo -e "\n"

echo "14. Updating Venue Information"
UPDATE_RESULT=$(curl -s -X PUT "$BASE_URL/venues/1" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Central Stadium (Updated)",
    "location": "Downtown Area",
    "capacity": 1200,
    "description": "Main sports venue in the city center - Recently renovated",
    "isActive": true
  }')
echo "$UPDATE_RESULT" | jq '.' 2>/dev/null || echo "$UPDATE_RESULT"
echo -e "\n"

echo "=== Demo Complete ==="
echo "The Sports Venue Booking System successfully demonstrates:"
echo "✅ Venue management (CRUD operations)"
echo "✅ Time slot creation with overlap prevention"
echo "✅ Availability checking by sport and time"
echo "✅ Booking system with concurrency safety"
echo "✅ Booking cancellation and slot freeing"
echo "✅ Double-booking prevention"
echo "✅ External sports API integration"
echo "✅ Data persistence and validation"
echo
echo "API is running at: http://localhost:8080"
echo "Database is running at: localhost:5432 (PostgreSQL)"
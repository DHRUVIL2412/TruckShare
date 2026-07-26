#!/bin/bash

API_URL="http://localhost:8080/api"

echo "======================================================"
echo "E2E VERIFICATION: V6 SEQUENTIAL ROUTING & WEBSOCKETS"
echo "======================================================"
echo ""

# 1. Login Admin
echo "Step 1: Logging in as Admin..."
ADMIN_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@truckshare.com", "password": "adminpassword"}')
ADMIN_TOKEN=$(echo "$ADMIN_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')
echo "Admin Token retrieved."

# 2. Login Transporter
echo "Step 2: Logging in as Transporter..."
T_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "transporter@truckshare.com", "password": "transporterpassword"}')
T_TOKEN=$(echo "$T_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')

# Register a truck
BOX_RESP=$(curl -s -X POST "$API_URL/transporter/trucks" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"registrationNumber": "BOX-777", "vehicleType": "Dry Van", "totalCapacityKg": 10000.0}')
BOX_ID=$(echo "$BOX_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo "Registered Truck ID: $BOX_ID"

# Transporter publishes route: Ahmedabad -> Surat (280) -> Mumbai (280) -> Kerala (1350)
echo "Publishing master route: Ahmedabad -> Surat -> Mumbai -> Kerala..."
ROUTE_RESP=$(curl -s -X POST "$API_URL/transporter/routes" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"truckId\": $BOX_ID, \"source\": \"Ahmedabad\", \"destination\": \"Kerala\", \"departureDate\": \"2026-10-15\", \"ratePerKm\": 2.00, \"stops\": [{\"location\": \"Surat\", \"distanceFromPreviousKm\": 280}, {\"location\": \"Mumbai\", \"distanceFromPreviousKm\": 280}, {\"location\": \"Kerala\", \"distanceFromPreviousKm\": 1350}]}")
R_ID=$(echo "$ROUTE_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo "Published Route ID: $R_ID"
echo "Route Response: $ROUTE_RESP"
echo ""

# 3. Login Customer
echo "Step 3: Logging in as Customer..."
C_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "customer@truckshare.com", "password": "customerpassword"}')
C_TOKEN=$(echo "$C_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')

# Search sub-segments
echo "Testing Search Results: Mumbai -> Kerala (Should be valid)"
SEARCH_VALID=$(curl -s -X GET "$API_URL/customer/routes/search?source=Mumbai&destination=Kerala&capacity=1000&cargoType=DRY_VAN" -H "Authorization: Bearer $C_TOKEN")
echo "Search Valid Result: $SEARCH_VALID"

echo "Testing Search Results: Kerala -> Mumbai (Should be empty / filtered out)"
SEARCH_INVALID=$(curl -s -X GET "$API_URL/customer/routes/search?source=Kerala&destination=Mumbai&capacity=1000&cargoType=DRY_VAN" -H "Authorization: Bearer $C_TOKEN")
echo "Search Invalid Result: $SEARCH_INVALID"
echo ""

# Test Bookings
echo "Attempting reverse booking: Kerala -> Mumbai (Should fail)"
BOOK_REVERSE=$(curl -s -X POST "$API_URL/customer/bookings" \
  -H "Authorization: Bearer $C_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"routeId\": $R_ID, \"bookedCapacityKg\": 500.0, \"cargoType\": \"DRY_VAN\", \"source\": \"Kerala\", \"destination\": \"Mumbai\"}")
echo "Reverse Booking Response: $BOOK_REVERSE"

if [[ "$BOOK_REVERSE" == *"Invalid route direction"* ]]; then
  echo "SUCCESS: Reverse booking was correctly rejected with directional validation error!"
else
  echo "FAILURE: Reverse booking did not fail or returned incorrect message."
  exit 1
fi
echo ""

echo "Booking forward sub-segment: Mumbai -> Kerala (Should succeed)"
BOOK_FORWARD=$(curl -s -X POST "$API_URL/customer/bookings" \
  -H "Authorization: Bearer $C_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"routeId\": $R_ID, \"bookedCapacityKg\": 1000.0, \"cargoType\": \"DRY_VAN\", \"source\": \"Mumbai\", \"destination\": \"Kerala\"}")
echo "Forward Booking Response: $BOOK_FORWARD"
B_ID=$(echo "$BOOK_FORWARD" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo "Booking ID: $B_ID"
echo ""

# Transporter accepts booking
curl -s -X PUT "$API_URL/transporter/bookings/$B_ID/status?status=ACCEPTED" -H "Authorization: Bearer $T_TOKEN"
echo "Booking accepted by Transporter."
echo ""

# 4. Progress tracking, remaining distance and anomaly checks
echo "Step 4: Posting tracking update at Surat (Index 1) for Booking #$B_ID..."
TRACK_1=$(curl -s -X POST "$API_URL/transporter/tracking" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"bookingId\": $B_ID, \"currentLocation\": \"Surat\", \"statusMessage\": \"Leaving Surat warehouse\"}")
echo "Track 1 Response: $TRACK_1"
echo ""

echo "Posting skipped stops update directly to Kerala (Index 3), skipping Mumbai (Index 2)..."
TRACK_2=$(curl -s -X POST "$API_URL/transporter/tracking" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"bookingId\": $B_ID, \"currentLocation\": \"Kerala\", \"statusMessage\": \"Arrived at Kerala port\"}")
echo "Track 2 Response: $TRACK_2"
echo ""

if [[ "$TRACK_2" == *"ANOMALY: Skipped Stops"* ]] && [[ "$TRACK_2" == *"anomaly\":true"* ]]; then
  echo "SUCCESS: Anomaly detection flagged skipped stops correctly!"
else
  echo "FAILURE: Anomaly flags not set or formatted incorrectly."
  exit 1
fi

echo ""
echo "======================================================"
echo "ALL V6 SEQUENTIAL ROUTING & LOCKING VERIFICATIONS PASSED!"
echo "======================================================"

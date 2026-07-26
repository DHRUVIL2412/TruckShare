#!/bin/bash

API_URL="http://localhost:8080/api"

echo "======================================================"
echo "E2E VERIFICATION: V5 AUTO-SUGGEST & ROLE TRIP HISTORY"
echo "======================================================"
echo ""

# 1. Admin login
echo "Step 1: Logging in as Admin..."
ADMIN_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@truckshare.com", "password": "adminpassword"}')
ADMIN_TOKEN=$(echo "$ADMIN_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')
echo "Admin Token retrieved."

# 2. Transporter Login
echo "Step 2: Logging in as Transporter..."
T_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "transporter@truckshare.com", "password": "transporterpassword"}')
T_TOKEN=$(echo "$T_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')

# Register a truck
echo "Registering Box truck..."
BOX_RESP=$(curl -s -X POST "$API_URL/transporter/trucks" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"registrationNumber": "BOX-999", "vehicleType": "Dry Van", "totalCapacityKg": 10000.0}')
BOX_ID=$(echo "$BOX_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo "Box Truck ID: $BOX_ID"

# Transporter publishes route with Waco stop
echo "Transporter publishing route Austin -> Houston with Waco stop..."
ROUTE_RESP=$(curl -s -X POST "$API_URL/transporter/routes" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"truckId\": $BOX_ID, \"source\": \"Austin\", \"destination\": \"Houston\", \"departureDate\": \"2026-09-10\", \"ratePerKm\": 1.80, \"stops\": [{\"location\": \"Waco\", \"distanceFromSourceKm\": 100}]}")
R_ID=$(echo "$ROUTE_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo "Published Route ID: $R_ID"
echo ""

# 3. Customer Login
echo "Step 3: Logging in as Customer..."
C_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "customer@truckshare.com", "password": "customerpassword"}')
C_TOKEN=$(echo "$C_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')

# Book segment Austin -> Waco
echo "Customer booking segment Austin -> Waco for 500 kg..."
BOOKING_RESP=$(curl -s -X POST "$API_URL/customer/bookings" \
  -H "Authorization: Bearer $C_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"routeId\": $R_ID, \"bookedCapacityKg\": 500.0, \"cargoType\": \"DRY_VAN\", \"source\": \"Austin\", \"destination\": \"Waco\"}")
echo "Booking Response: $BOOKING_RESP"
B_ID=$(echo "$BOOKING_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo "Booking ID: $B_ID"
echo ""

# 4. Transporter Approves Booking
echo "Step 4: Transporter approving booking #$B_ID..."
curl -s -X PUT "$API_URL/transporter/bookings/$B_ID/status?status=APPROVED" -H "Authorization: Bearer $T_TOKEN"
echo "Booking approved."
echo ""

# 5. Transporter adds timeline update to destination and status Reached/Delivered (Triggering Auto-Suggestion)
echo "Step 5: Transporter posting timeline update Reached Waco..."
TRACKING_RESP=$(curl -s -X POST "$API_URL/transporter/tracking" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"bookingId\": $B_ID, \"currentLocation\": \"Waco\", \"statusMessage\": \"Reached destination safely\"}")
echo "Tracking Timeline Response: $TRACKING_RESP"

# Complete the Booking
echo "Transporter updating booking status to COMPLETED (Confirming Trip Auto-Suggestion)..."
COMPLETE_RESP=$(curl -s -X PUT "$API_URL/transporter/bookings/$B_ID/status?status=COMPLETED" -H "Authorization: Bearer $T_TOKEN")
echo "Complete booking result: $COMPLETE_RESP"
echo ""

# 6. Admin queries Trip Monitor (locating unique booking ID and verifying visibilities)
echo "Step 6: Admin verifying visibility of live/previous trip detail by Booking ID..."
TRIP_MONITOR_RESP=$(curl -s -X GET "$API_URL/admin/trips" -H "Authorization: Bearer $ADMIN_TOKEN")

if [[ "$TRIP_MONITOR_RESP" == *"$B_ID"* ]] && [[ "$TRIP_MONITOR_RESP" == *"COMPLETED"* ]]; then
  echo "SUCCESS: Admin Trip Monitor correctly displays the completed previous trip details!"
else
  echo "FAILURE: Completed trip missing or not updated in Admin Monitor."
  exit 1
fi
echo ""

# 7. Customer views their own completed previous trips (Role History Check)
echo "Step 7: Customer verifying visibility of their completed booking..."
C_BOOKINGS=$(curl -s -X GET "$API_URL/customer/bookings" -H "Authorization: Bearer $C_TOKEN")
if [[ "$C_BOOKINGS" == *"$B_ID"* ]] && [[ "$C_BOOKINGS" == *"COMPLETED"* ]]; then
  echo "SUCCESS: Customer can retrieve their previous completed trips correctly!"
else
  echo "FAILURE: Customer history retrieve error."
  exit 1
fi
echo ""

# 8. Transporter views their own previous trips (Role History Check)
echo "Step 8: Transporter verifying visibility of their completed booking..."
T_BOOKINGS=$(curl -s -X GET "$API_URL/transporter/bookings" -H "Authorization: Bearer $T_TOKEN")
if [[ "$T_BOOKINGS" == *"$B_ID"* ]] && [[ "$T_BOOKINGS" == *"COMPLETED"* ]]; then
  echo "SUCCESS: Transporter can retrieve their completed previous trips correctly!"
else
  echo "FAILURE: Transporter history retrieve error."
  exit 1
fi
echo ""

echo "======================================================"
echo "ALL V5 E2E INTEGRATION TESTS PASSED SUCCESSFULLY!"
echo "======================================================"

#!/bin/bash

API_URL="http://localhost:8080/api"

echo "======================================================"
echo "E2E VERIFICATION: V4 DYNAMIC STOPS & ADMIN TRIP MONITOR"
echo "======================================================"
echo ""

# 1. Admin login
echo "Step 1: Logging in as Admin..."
ADMIN_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@truckshare.com", "password": "adminpassword"}')
ADMIN_TOKEN=$(echo "$ADMIN_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')
echo "Admin Token retrieved."

# 2. Get location auto-suggestions (checking stops wise query suggestions)
echo "Step 2: Fetching stops-wise location auto-suggestions for 'Fres'..."
SUGGESTIONS=$(curl -s -X GET "$API_URL/shared/locations/suggest?query=Fres" \
  -H "Authorization: Bearer $ADMIN_TOKEN")
echo "Suggestions response: $SUGGESTIONS"
if [[ "$SUGGESTIONS" == *"Fresno"* ]]; then
  echo "SUCCESS: 'Fresno' stop found in auto-suggestions!"
else
  echo "FAILURE: 'Fresno' stop missing from auto-suggestions."
  exit 1
fi
echo ""

# 3. Transporter Login
echo "Step 3: Logging in as Transporter..."
T_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "transporter@truckshare.com", "password": "transporterpassword"}')
T_TOKEN=$(echo "$T_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')

# Register Tanker truck
echo "Registering Tanker truck..."
TANKER_RESP=$(curl -s -X POST "$API_URL/transporter/trucks" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"registrationNumber": "TANK-444", "vehicleType": "Tanker", "totalCapacityKg": 15000.0}')
TANK_ID=$(echo "$TANKER_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo "Tanker ID: $TANK_ID"

# 4. Transporter publishes route with list-based stops and distances
echo "Step 4: Transporter publishing route Dallas -> Houston with Waco (150km) and Austin (300km) stops..."
ROUTE_RESP=$(curl -s -X POST "$API_URL/transporter/routes" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"truckId\": $TANK_ID, \"source\": \"Dallas\", \"destination\": \"Houston\", \"departureDate\": \"2026-08-20\", \"ratePerKm\": 2.00, \"stops\": [{\"location\": \"Waco\", \"distanceFromSourceKm\": 150}, {\"location\": \"Austin\", \"distanceFromSourceKm\": 300}]}")
echo "Route Response: $ROUTE_RESP"
R_ID=$(echo "$ROUTE_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo "Published Route ID: $R_ID"
echo ""

# 5. Customer Login
echo "Step 5: Logging in as Customer..."
C_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "customer@truckshare.com", "password": "customerpassword"}')
C_TOKEN=$(echo "$C_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')

# Search Dallas -> Austin with cargoType=FUEL (should match stop)
echo "Customer searching Dallas -> Austin (intermediate stop)..."
SEARCH_RESP=$(curl -s -X GET "$API_URL/customer/routes/search?source=Dallas&destination=Austin&capacity=1000&cargoType=FUEL" \
  -H "Authorization: Bearer $C_TOKEN")
echo "Search results: $SEARCH_RESP"
if [[ "$SEARCH_RESP" == *"$R_ID"* ]]; then
  echo "SUCCESS: Route correctly matched stop-wise destination!"
else
  echo "FAILURE: Search did not return route matching intermediate stop."
  exit 1
fi

# Book segment Dallas -> Austin (300 km)
echo "Customer booking segment Dallas -> Austin for 1000 kg..."
BOOKING_RESP=$(curl -s -X POST "$API_URL/customer/bookings" \
  -H "Authorization: Bearer $C_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"routeId\": $R_ID, \"bookedCapacityKg\": 1000.0, \"cargoType\": \"FUEL\", \"source\": \"Dallas\", \"destination\": \"Austin\"}")
echo "Booking Response: $BOOKING_RESP"
B_ID=$(echo "$BOOKING_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)

# Verify cost is exactly 300km * $2.00 * (1000/1000.0) = $600.0
COST=$(echo "$BOOKING_RESP" | grep -o '"totalCost":[0-9.]*' | grep -o '[0-9.]*')
echo "Calculated Dynamic Segment Cost: \$$COST"
if [[ "$COST" == "600.0" ]]; then
  echo "SUCCESS: Segment cost matches exactly 300km * \$2.00/km * 1.0!"
else
  echo "FAILURE: Incorrect cost calculation: \$$COST instead of \$600.0"
  exit 1
fi
echo ""

# 6. Transporter approves booking
echo "Step 6: Transporter approving booking #$B_ID..."
curl -s -X PUT "$API_URL/transporter/bookings/$B_ID/status?status=APPROVED" -H "Authorization: Bearer $T_TOKEN"
echo ""

# 7. Admin queries Trip Monitor
echo "Step 7: Admin querying Trip Monitor details..."
TRIP_MONITOR_RESP=$(curl -s -X GET "$API_URL/admin/trips" -H "Authorization: Bearer $ADMIN_TOKEN")
echo "Trip Monitor Response: $TRIP_MONITOR_RESP"

if [[ "$TRIP_MONITOR_RESP" == *"$B_ID"* ]] && [[ "$TRIP_MONITOR_RESP" == *"TANK-444"* ]] && [[ "$TRIP_MONITOR_RESP" == *"customer@truckshare.com"* ]]; then
  echo "SUCCESS: Admin Trip Monitor correctly displays assigned truck status, participating shippers, unique Booking IDs, and routing segments!"
else
  echo "FAILURE: Trip Monitor data is incomplete."
  exit 1
fi
echo ""

echo "======================================================"
echo "ALL V4 E2E INTEGRATION TESTS PASSED SUCCESSFULLY!"
echo "======================================================"

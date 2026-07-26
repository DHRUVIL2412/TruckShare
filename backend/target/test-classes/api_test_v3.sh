#!/bin/bash

API_URL="http://localhost:8080/api"

echo "======================================================"
echo "E2E VERIFICATION: V3 INTEGRATION TEST SUITE"
echo "======================================================"
echo ""

# 1. Admin login to setup approved transporter & customer
echo "Step 1: Logging in as Admin..."
ADMIN_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@truckshare.com", "password": "adminpassword"}')
ADMIN_TOKEN=$(echo "$ADMIN_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')
echo "Admin Token retrieved."

# 2. Get location auto-suggestions
echo "Step 2: Fetching location auto-suggestions for 'Da'..."
SUGGESTIONS=$(curl -s -X GET "$API_URL/shared/locations/suggest?query=Da" \
  -H "Authorization: Bearer $ADMIN_TOKEN")
echo "Suggestions response: $SUGGESTIONS"
if [[ "$SUGGESTIONS" == *"Dallas"* ]]; then
  echo "SUCCESS: 'Dallas' found in auto-suggestions."
else
  echo "FAILURE: 'Dallas' missing from auto-suggestions."
  exit 1
fi
echo ""

# 3. Transporter Login
echo "Step 3: Logging in as Transporter..."
T_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "transporter@truckshare.com", "password": "transporterpassword"}')
T_TOKEN=$(echo "$T_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')

# Register Tanker and Dry Van trucks
echo "Registering Tanker truck..."
TANKER_RESP=$(curl -s -X POST "$API_URL/transporter/trucks" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"registrationNumber": "TANK-111", "vehicleType": "Tanker", "totalCapacityKg": 10000.0}')
TANK_ID=$(echo "$TANKER_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo "Tanker ID: $TANK_ID"

echo "Registering Dry Van truck..."
DRYVAN_RESP=$(curl -s -X POST "$API_URL/transporter/trucks" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"registrationNumber": "DRYVAN-222", "vehicleType": "Dry Van", "totalCapacityKg": 8000.0}')
DRY_ID=$(echo "$DRYVAN_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo "Dry Van ID: $DRY_ID"
echo ""

# 4. Transporter publishes routes
echo "Step 4: Publishing routes..."
# Tanker Route: Dallas to Houston (stops: Waco,Austin), rate: 2.50
TANK_ROUTE_RESP=$(curl -s -X POST "$API_URL/transporter/routes" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"truckId\": $TANK_ID, \"source\": \"Dallas\", \"destination\": \"Houston\", \"departureDate\": \"2026-08-15\", \"ratePerKm\": 2.50, \"stops\": \"Waco,Austin\"}")
TANK_ROUTE_ID=$(echo "$TANK_ROUTE_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo "Tanker Route ID: $TANK_ROUTE_ID (stops: Waco,Austin, rate: \$2.50)"

# Dry Van Route: Dallas to Houston (stops: Waco,Austin), rate: 1.50
DRY_ROUTE_RESP=$(curl -s -X POST "$API_URL/transporter/routes" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"truckId\": $DRY_ID, \"source\": \"Dallas\", \"destination\": \"Houston\", \"departureDate\": \"2026-08-15\", \"ratePerKm\": 1.50, \"stops\": \"Waco,Austin\"}")
DRY_ROUTE_ID=$(echo "$DRY_ROUTE_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo "Dry Van Route ID: $DRY_ROUTE_ID (stops: Waco,Austin, rate: \$1.50)"
echo ""

# 5. Customer Login
echo "Step 5: Logging in as Customer..."
C_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "customer@truckshare.com", "password": "customerpassword"}')
C_TOKEN=$(echo "$C_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')

# Search with cargoType=FUEL (should only match Tanker route)
echo "Customer searching Dallas -> Austin (intermediate stop) with cargoType=FUEL..."
FUEL_SEARCH_RESP=$(curl -s -X GET "$API_URL/customer/routes/search?source=Dallas&destination=Austin&capacity=2000&cargoType=FUEL" \
  -H "Authorization: Bearer $C_TOKEN")
echo "Fuel search results: $FUEL_SEARCH_RESP"

if [[ "$FUEL_SEARCH_RESP" == *"TANK-111"* ]] && [[ "$FUEL_SEARCH_RESP" != *"DRYVAN-222"* ]]; then
  echo "SUCCESS: Fuel cargo correctly filtered out the Dry Van vehicle type!"
else
  echo "FAILURE: Fuel search results are incorrect."
  exit 1
fi
echo ""

# 6. Safety restriction validation on bookings
echo "Step 6: Customer attempting incompatible booking (FUEL on Dry Van Route)..."
BAD_BOOKING_RESP=$(curl -s -X POST "$API_URL/customer/bookings" \
  -H "Authorization: Bearer $C_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"routeId\": $DRY_ROUTE_ID, \"bookedCapacityKg\": 1000.0, \"cargoType\": \"FUEL\"}")
echo "Response: $BAD_BOOKING_RESP"
if [[ "$BAD_BOOKING_RESP" == *"incompatible with cargo type"* ]]; then
  echo "SUCCESS: System blocked incompatible cargo selection!"
else
  echo "FAILURE: System accepted incompatible cargo!"
  exit 1
fi
echo ""

# 7. Customer books FUEL on Tanker Route & verifies pricing
echo "Step 7: Customer booking FUEL on Tanker Route..."
BOOKING_RESP=$(curl -s -X POST "$API_URL/customer/bookings" \
  -H "Authorization: Bearer $C_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"routeId\": $TANK_ROUTE_ID, \"bookedCapacityKg\": 1000.0, \"cargoType\": \"FUEL\"}")
echo "Booking Response: $BOOKING_RESP"
B1_ID=$(echo "$BOOKING_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)

# Check cost
COST=$(echo "$BOOKING_RESP" | grep -o '"totalCost":[0-9.]*' | grep -o '[0-9.]*')
echo "Calculated Dynamic Cost: \$$COST"
if (( $(echo "$COST > 0" | bc -l) )); then
  echo "SUCCESS: Dynamic cost populated based on distance and rate."
else
  echo "FAILURE: Invalid booking cost."
  exit 1
fi
echo ""

# 8. Load Consolidation: Booking a second request on same route
echo "Step 8: Booking second request on same Tanker Route (consolidation test)..."
BOOKING2_RESP=$(curl -s -X POST "$API_URL/customer/bookings" \
  -H "Authorization: Bearer $C_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"routeId\": $TANK_ROUTE_ID, \"bookedCapacityKg\": 2000.0, \"cargoType\": \"FUEL\"}")
echo "Booking 2 Response: $BOOKING2_RESP"
B2_ID=$(echo "$BOOKING2_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo ""

# 9. Transporter approves both bookings to verify consolidation capacity reductions
echo "Step 9: Transporter approving booking #$B1_ID and #$B2_ID..."
curl -s -X PUT "$API_URL/transporter/bookings/$B1_ID/status?status=APPROVED" -H "Authorization: Bearer $T_TOKEN"
curl -s -X PUT "$API_URL/transporter/bookings/$B2_ID/status?status=APPROVED" -H "Authorization: Bearer $T_TOKEN"

# Query route to inspect capacity: should be 10000 - 1000 - 2000 = 7000 kg
ROUTE_DETAIL=$(curl -s -X GET "$API_URL/transporter/routes" -H "Authorization: Bearer $T_TOKEN")
echo "Routes Status: $ROUTE_DETAIL"
CAPACITY=$(echo "$ROUTE_DETAIL" | grep -o '{"id":'$TANK_ROUTE_ID',[^}]*' | grep -o '"availableCapacityKg":[0-9.]*' | grep -o '[0-9.]*')
echo "Available Capacity on Tanker Route: $CAPACITY kg"
if [[ "$CAPACITY" == "7000.0" ]]; then
  echo "SUCCESS: Load consolidation works! Multi-customer orders approved and subtracted simultaneously."
else
  echo "FAILURE: Capacity did not update correctly."
  exit 1
fi
echo ""

# 10. Rejection reason validation workflow
echo "Step 10: Creating booking request to test rejection reasons..."
BOOKING3_RESP=$(curl -s -X POST "$API_URL/customer/bookings" \
  -H "Authorization: Bearer $C_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"routeId\": $TANK_ROUTE_ID, \"bookedCapacityKg\": 500.0, \"cargoType\": \"LIQUID\"}")
B3_ID=$(echo "$BOOKING3_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)

echo "Transporter declining booking #$B3_ID without specifying reason (should fail)..."
FAIL_DECLINE=$(curl -s -X PUT "$API_URL/transporter/bookings/$B3_ID/status?status=REJECTED" \
  -H "Authorization: Bearer $T_TOKEN")
echo "Decline without reason response: $FAIL_DECLINE"
if [[ "$FAIL_DECLINE" == *"Rejection reason is required"* ]]; then
  echo "SUCCESS: Rejection blocked on empty reason."
else
  echo "FAILURE: Rejection completed without reason."
  exit 1
fi

echo "Transporter declining booking #$B3_ID with reason='Capacity full'..."
SUCCEED_DECLINE=$(curl -s -X PUT "$API_URL/transporter/bookings/$B3_ID/status?status=REJECTED&reason=Capacity%20full" \
  -H "Authorization: Bearer $T_TOKEN")
echo "Decline with reason response: $SUCCEED_DECLINE"

# Verify customer gets the rejection reason
CUSTOMER_BOOKINGS=$(curl -s -X GET "$API_URL/customer/bookings" -H "Authorization: Bearer $C_TOKEN")
REASON=$(echo "$CUSTOMER_BOOKINGS" | grep -o '{"id":'$B3_ID',[^}]*' | grep -o '"rejectionReason":"[^"]*' | grep -o '[^"]*$')
echo "Rejection Reason returned to Customer: '$REASON'"
if [[ "$REASON" == "Capacity full" ]]; then
  echo "SUCCESS: Rejection reason successfully persisted and returned to shipper."
else
  echo "FAILURE: Rejection reason not returned."
  exit 1
fi
echo ""

echo "======================================================"
echo "ALL V3 E2E INTEGRATION TESTS PASSED SUCCESSFULLY!"
echo "======================================================"

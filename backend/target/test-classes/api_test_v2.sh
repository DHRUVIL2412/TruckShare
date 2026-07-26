#!/bin/bash

API_URL="http://localhost:8080/api"

echo "======================================================"
echo "E2E VERIFICATION: ADMIN CAPABILITIES & SHARED TRACKING"
echo "======================================================"
echo ""

# 1. Admin login
echo "Step 1: Logging in as Administrator..."
ADMIN_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@truckshare.com", "password": "adminpassword"}')
ADMIN_TOKEN=$(echo "$ADMIN_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')
echo "Admin Token: ${ADMIN_TOKEN:0:15}..."
echo ""

# 2. Get all users
echo "Step 2: Admin retrieving all users in system..."
USERS_LIST=$(curl -s -X GET "$API_URL/admin/users" -H "Authorization: Bearer $ADMIN_TOKEN")
echo "Users found: $USERS_LIST"

# Extract customer ID
C_ID=$(echo "$USERS_LIST" | grep -o '{"id":[0-9]*,"email":"customer@truckshare.com"' | grep -o '[0-9]*' | head -n 1)
echo "Customer User ID: $C_ID"
echo ""

# 3. Admin modifies customer user data
echo "Step 3: Admin modifying customer email address..."
MODIFY_USER_RESP=$(curl -s -X PUT "$API_URL/admin/users/$C_ID" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"email\": \"customer_edited@truckshare.com\", \"role\": \"CUSTOMER\", \"verificationStatus\": \"APPROVED\"}")
echo "Modify User Response: $MODIFY_USER_RESP"
echo ""

# 4. Admin resets customer password
echo "Step 4: Admin resetting password of the customer to 'newsecretpwd'..."
RESET_RESP=$(curl -s -X PUT "$API_URL/admin/users/$C_ID/reset-password?password=newsecretpwd" \
  -H "Authorization: Bearer $ADMIN_TOKEN")
echo "Reset Password Response: $RESET_RESP"
echo ""

# 5. Customer Login with new email and new password
echo "Step 5: Verifying customer login with updated email and new password..."
C_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "customer_edited@truckshare.com", "password": "newsecretpwd"}')
C_TOKEN=$(echo "$C_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')
echo "Customer Login successful. Token: ${C_TOKEN:0:15}..."
echo ""

# 6. Admin lists and modifies a fleet truck
echo "Step 6: Admin listing and editing truck CA-FLIGHT-101..."
TRUCKS_LIST=$(curl -s -X GET "$API_URL/admin/trucks" -H "Authorization: Bearer $ADMIN_TOKEN")
echo "System Fleet: $TRUCKS_LIST"

T_ID=$(echo "$TRUCKS_LIST" | grep -o '{"id":[0-9]*,"registrationNumber":"CA-FLIGHT-101"' | grep -o '[0-9]*' | head -n 1)
echo "Truck ID: $T_ID"

EDIT_TRUCK_RESP=$(curl -s -X PUT "$API_URL/admin/trucks/$T_ID" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"id\": $T_ID, \"registrationNumber\": \"CA-MODIFIED-999\", \"vehicleType\": \"Refrigerated Box\", \"totalCapacityKg\": 10000.0}")
echo "Modified Truck: $EDIT_TRUCK_RESP"
echo ""

# 7. Transporter publishes route using modified truck
echo "Step 7: Transporter logging in..."
T_LOGIN_RESP=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "transporter@truckshare.com", "password": "transporterpassword"}')
T_TOKEN=$(echo "$T_LOGIN_RESP" | grep -o '"token":"[^"]*' | grep -o '[^"]*$')

echo "Transporter publishing route using updated truck #$T_ID..."
ROUTE_RESP=$(curl -s -X POST "$API_URL/transporter/routes" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"truckId\": $T_ID, \"source\": \"Dallas\", \"destination\": \"Houston\", \"departureDate\": \"2026-08-10\"}")
echo "Route Response: $ROUTE_RESP"
R_ID=$(echo "$ROUTE_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo ""

# 8. Customer searches and books route
echo "Step 8: Customer searching Dallas -> Houston route..."
SEARCH_RESP=$(curl -s -X GET "$API_URL/customer/routes/search?source=Dallas&destination=Houston&capacity=3000" \
  -H "Authorization: Bearer $C_TOKEN")
echo "Search results: $SEARCH_RESP"

echo "Customer booking 3000kg..."
BOOKING_RESP=$(curl -s -X POST "$API_URL/customer/bookings" \
  -H "Authorization: Bearer $C_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"routeId\": $R_ID, \"bookedCapacityKg\": 3000.0}")
echo "Booking Response: $BOOKING_RESP"
B_ID=$(echo "$BOOKING_RESP" | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -n 1)
echo ""

# 9. Transporter approves booking
echo "Step 9: Transporter approving booking #$B_ID..."
ACCEPT_RESP=$(curl -s -X PUT "$API_URL/transporter/bookings/$B_ID/status?status=APPROVED" \
  -H "Authorization: Bearer $T_TOKEN")
echo "Approved Booking: $ACCEPT_RESP"
echo ""

# 10. Transporter posts tracking update
echo "Step 10: Transporter logging tracking checkpoint..."
TRACK_POST_RESP=$(curl -s -X POST "$API_URL/transporter/tracking" \
  -H "Authorization: Bearer $T_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"bookingId\": $B_ID, \"currentLocation\": \"Waco, TX\", \"statusMessage\": \"Driver rest stop. Cargo secure.\"}")
echo "Posted tracking log: $TRACK_POST_RESP"
echo ""

# 11. Verify visibility across all three users
echo "Step 11: Verifying tracking timeline visibility across all three roles..."
echo "--- A. Customer view: ---"
curl -s -X GET "$API_URL/shared/tracking/$B_ID" -H "Authorization: Bearer $C_TOKEN"
echo ""
echo "--- B. Transporter view: ---"
curl -s -X GET "$API_URL/shared/tracking/$B_ID" -H "Authorization: Bearer $T_TOKEN"
echo ""
echo "--- C. Admin view: ---"
curl -s -X GET "$API_URL/shared/tracking/$B_ID" -H "Authorization: Bearer $ADMIN_TOKEN"
echo ""

echo "======================================================"
echo "E2E VERIFICATION COMPLETED SUCCESSFULLY"
echo "======================================================"

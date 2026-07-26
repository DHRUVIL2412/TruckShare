# TruckShare: Multi-Customer Cargo platform

TruckShare is a cargo space sharing and route consolidation platform. It enables transporters to publish routes, manage truck capacities, and track shipments, while customers (shippers) can search for compatible vehicle options, book partial cargo space, and track transit logs in real time.

---

## Key Features

### 1. One-Way Routing & Sequential Index Validation
- Enforces strict forward-travel logic. Shippers can search for or book segments along a route (e.g., Ahmedabad &rarr; Mumbai &rarr; Kerala) only if the drop-off index is greater than the pick-up index.
- Automatically rejects backward bookings (e.g., Kerala &rarr; Mumbai) with validation errors.

### 2. Multi-Customer Capacity Consolidation
- Allows multiple shippers to consolidate their loads on a single route if the total capacity limits of the assigned transporter truck are respected.
- Re-calculates and manages remaining weight allocations dynamically.

### 3. Cargo Type Safety Constraints
- Applies strict vehicle cargo compatibility rules. For instance, liquid/fuel shipments can only be assigned to Tanker trucks, and refrigerated cargo requires reefers/box trucks.

### 4. Dynamic Stops Itinerary & Pricing
- Transporters manually add route stops sequentially, entering segment distances relative to the previous stop.
- The system aggregates stop distances to compute overall trip lengths and dynamic segment-based customer booking pricing.

### 5. Remaining Distance & Anomaly Progress Flags
- Dynamically recalculates the remaining distance to the customer's drop-off stop as the transporter updates location tracking updates.
- Identifies and flags skipped stops anomalies (e.g., jumping from Index 1 directly to Index 3) with `anomaly: true` and warning tags in the timeline logs.

### 6. Concurrency Database Locking
- Uses JPA `@Version` optimistic locking on `Route` and `Booking` records to prevent overwrites or data loss during concurrent status or capacity modifications.

### 7. WebSocket Real-Time Synchronization
- Features a real-time WebSocket messaging service `/ws-updates` that instantly pushes updates to active Admin, Transporter, and Customer panels without page reloads.

### 8. Role-Based Dashboards & Booking Search
- **Customer Panel**: Displays active cargo spaces and filters completed previous trips history.
- **Transporter Panel**: Standardizes incoming booking requests, completion suggetions, and tracking post updates.
- **Admin Panel**: Monitors all active and completed routes with custom status filter toggles and supports global search by unique Booking ID, pulling complete linked shipper, transporter, and timeline profiles.

---

## Technical Stack
- **Backend**: Spring Boot 3, Spring Security, JPA Hibernate, H2 In-Memory Database, WebSockets.
- **Frontend**: Angular, Tailwind CSS/Vanilla CSS, Reactive Forms, WebSocket client.

---

## Database Credentials & Access
- **H2 Console URL**: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:trucksharedb`
- **User**: `sa`
- **Password**: *(Leave blank)*

### Seeded Accounts
*   **Admin Account**:
    - **Email**: `admin@truckshare.com`
    - **Password**: `adminpassword`
*   **Transporter Account**:
    - **Email**: `transporter@truckshare.com`
    - **Password**: `transporterpassword`
*   **Customer Account**:
    - **Email**: `customer@truckshare.com`
    - **Password**: `customerpassword`

---

## Getting Started & Execution

### Prerequisites
- Java Development Kit (JDK) 17 or higher
- Maven 3.6+
- Node.js 18+ and npm

### 1. Run the Backend Server
```bash
cd backend
mvn clean spring-boot:run
```
The backend initializes and boots up on port `8080`.

### 2. Run the Frontend Client
```bash
cd frontend
npm install
npm start
```
The Angular development client will compile and launch on `http://localhost:4200`.

### 3. Automated Integration Tests
You can execute E2E test scripts inside `backend/src/test/resources` to verify routing:
```bash
cd backend
./src/test/resources/api_test_v6.sh
```

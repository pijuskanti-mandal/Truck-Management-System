# Truck Management System – Backend API

## Overview

The **Truck Management System** is a backend REST API designed to manage trucks, drivers, and trips for fleet owners or transport administrators.
The system focuses on **correct business state management**, **data integrity**, and **real-world operational constraints**, rather than just CRUD operations.

This project demonstrates how a real logistics system handles:

* Resource allocation (truck & driver)
* Availability tracking
* Trip lifecycle management
* Strict validation and state transitions

---

## Problem Statement

In real-world transport operations:

* Trucks and drivers are often misallocated
* A driver may appear “available” while already assigned
* Trips are updated incorrectly after execution has started
* Systems lack proper lifecycle validation

Most simple fleet systems fail to enforce **business rules at the backend**, leading to data inconsistency and operational issues.

---

## Solution Approach

This system enforces **business-driven validations** at every critical operation:

* Trucks and drivers are treated as **stateful resources**
* A dedicated `DriverAssignment` entity ensures correct ownership and availability
* Trip creation and updates are allowed **only in valid states**
* Resource reassignment automatically releases previous allocations

The backend acts as the **single source of truth**, preventing invalid operations regardless of client behavior.

---

## System Roles

### Admin

* Manages trucks
* Assigns drivers
* Creates and controls trips
* Owns all operational resources

### Driver

* Assigned to an admin through a controlled assignment lifecycle
* Can only participate in trips when available

---

## Core Features

* Admin registration and login
* Truck creation, update, and status management
* Driver management and employment status tracking
* Driver assignment with lifecycle control
* Trip creation with strict validations
* Trip updates allowed only before execution
* Automatic truck and driver state transitions

---

## Domain Modeling (Key Design Decision)

### Why `DriverAssignment`?

Instead of directly linking Driver → Admin, a separate `DriverAssignment` entity was introduced to:

* Track assignment history
* Support resignations
* Prevent drivers from being shared across admins
* Control driver availability independently

This design reflects **real organizational constraints** and avoids tight coupling.

---

## Entity Relationships (High Level)

* **Admin → Truck** : One-to-Many
* **Admin → DriverAssignment** : One-to-Many
* **Driver → DriverAssignment** : One-to-Many (over time)
* **Trip → Truck** : Many-to-One
* **Trip → DriverAssignment** : Many-to-One

Refer to the ER diagram in the `docs/` folder for visual clarity.

---

## Business Rules & Validations

Some critical rules enforced at the service layer:

* A truck must belong to the same admin creating the trip
* A truck must be `AVAILABLE` before assignment
* A driver must be `AVAILABLE` before assignment
* A trip cannot be updated once it moves beyond `CREATED`
* Reassigning a driver or truck automatically releases the previous resource
* Status transitions are explicitly controlled

These validations ensure **data consistency under concurrent operations**.

---

## API Design Philosophy

* RESTful URL design
* Clear resource ownership (`/admins/{id}/trucks`)
* Status-based filtering endpoints
* Clean separation between Controller, Service, and Repository layers
* `ResponseEntity` used for explicit HTTP semantics

---

## Postman Collection

A complete Postman collection is provided to test all APIs:

* Organized by module (Admin, Driver, Truck, Trip)
* Includes request payloads and query parameters
* No screenshots — fully executable requests only

Location:

```
docs/postman/Truck-Management-System.postman_collection.json
```

---

## Technology Stack

* Java
* Spring Boot
* Spring Data JPA (Hibernate)
* MySQL
* Maven
* Postman

---

## Project Structure

```
Truck-Management-System/
│
├── backend/
│   ├── pom.xml
│   ├── mvnw
│   ├── mvnw.cmd
│   ├── .mvn/
│   └── src/
│
├── docs/
│   ├── er-diagram/
│   └── postman/
│
└── README.md

```

This structure keeps **business logic**, **documentation**, and **testing artifacts** cleanly separated.

---

## How to Run Locally

1. Clone the repository
2. Configure database credentials in `application.properties`
3. Run the Spring Boot application
4. Import Postman collection
5. Test APIs in logical order (Admin → Truck → Driver → Assignment → Trip)

---

## Future Improvements

* Locking-based actions to prevent duplicate operations under concurrent requests
* Authentication using JWT
* Pagination and sorting for large datasets
* Trip analytics and reporting
* Audit logs for assignments and trips

These enhancements can be layered without changing the core design.

---

## Author

**Pijuskanti Mandal**
Backend Engineer
Focused on clean architecture, domain modeling, and business correctness

---

### Final Note

This project is intentionally **logic-heavy** rather than feature-heavy.
It demonstrates how backend systems should **protect business rules**, not just expose endpoints.


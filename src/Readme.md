Name: Prince Rajeshbhai Patel
Student Id: s4117351
Advanced Programming

CareHome Management System

A Java-based application for managing staff, residents, prescriptions, and daily operations in a residential care facility.
Built with JavaFX, SQLite, and Gradle, following the MVC + DAO architecture pattern.

How to Run
You can build and run the entire project using Gradle:
./gradlew clean run

Project Structure
src/
 ├─ main/java/org/rmit/
 │   ├─ controller/      → Core business logic (CareHome.java)
 │   ├─ db/              → DAO classes for SQLite access
 │   ├─ model/           → Entity models (Staff, Resident, Prescription, etc.)
 │   ├─ auth/            → Session and role validation
 │   ├─ exceptions/      → Custom exception classes
 │   └─ ui/              → JavaFX controllers and FXML views

 Architecture Overview

The project uses a multi-layered architecture to separate concerns:
Model-	Plain Java classes representing real entities (Resident, Bed, Staff, etc.)
DAO -(Data Access Object)	Handles all SQLite operations using JDBC
Controller (Business Logic)-	Core orchestration layer (e.g. CareHome.java)
View (UI)	-JavaFX interface for end users
Auth	- Session and role-based permission handling

Database

The app uses an embedded SQLite database named carehome.db.
Automatically created by DatabaseManager.java
Schema includes tables:
staff, residents, wards, rooms, beds
shifts, prescriptions, medicines
administrations, logs, and archive tables
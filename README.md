# 🏨 Hotel Booker API

A modern hotel booking management system built with **Spring Boot 3**, **MongoDB**, and **JWT authentication**, packaged
with **Docker Compose** for easy deployment.

---

## 🚀 Quick Start

### 1️⃣ Clone the repository

```bash
git clone https://github.com/<your-username>/hotel-booker.git
cd hotel-booker
2️⃣ Build and start the containers
bash
Копировать код
docker compose up --build
Once the build completes, the application will be available at:
👉 http://localhost:8080

🧩 Tech Stack
Layer	Technologies
Language	Java 17
Framework	Spring Boot 3 (Web, Data MongoDB, Security, Validation)
Database	MongoDB
Security	Spring Security, JWT
Build tool	Maven
Containerization	Docker, Docker Compose
Testing	JUnit 5, Mockito
Others	Lombok, Actuator, Springdoc OpenAPI (optional Swagger UI)

🧠 Core Features
🏨 Hotel Management — create, update, and manage hotels and rooms

🛏️ Room & Room Type Management — track availability and capacity

📅 Booking System — book, confirm, and cancel reservations

🔒 JWT Authentication — secure login & registration

📊 MongoDB Integration — persistent data layer

🧱 Dockerized Deployment — all services run in isolated containers

🗂️ Project Structure
css
Копировать код
src/
 ├─ main/
 │   ├─ java/org/hotel/booker/
 │   │   ├─ controller/        → REST endpoints
 │   │   ├─ service/           → Business logic
 │   │   ├─ repository/        → Mongo repositories
 │   │   ├─ model/             → Entities and enums
 │   │   ├─ security/          → JWT & authentication
 │   │   └─ config/            → Spring configuration
 │   └─ resources/
 │       ├─ application.properties
 │       └─ static/
 └─ test/                      → Unit tests for all services
🔐 Authentication
🔸 Register
POST /api/auth/register

json
Копировать код
{
  "username": "user1",
  "password": "password123",
  "email": "user@example.com"
}
🔸 Login
POST /api/auth/login

→ Returns JWT token:

json
Копировать код
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
Use this token for all authorized endpoints:

makefile
Копировать код
Authorization: Bearer <token>
🧱 Docker Setup
Your docker-compose.yml runs both the API and MongoDB:

yaml
Копировать код
version: "3.9"
services:
  mongo:
    image: mongo:6
    ports:
      - "27017:27017"
    volumes:
      - mongo-data:/data/db

  hotel-booker:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - mongo
    environment:
      - SPRING_DATA_MONGODB_URI=mongodb://mongo:27017/hotelbooker
      - JWT_SECRET=mySuperSecretKeyThatIsAtLeast256BitsLongAndVerySecure12345
      - JWT_EXPIRATION=6000000

volumes:
  mongo-data:
Run everything:

bash
Копировать код
docker compose up --build
📘 Example API Endpoints
Method	Endpoint	Description
POST	/api/auth/register	Register new user
POST	/api/auth/login	Login and get JWT
GET	/api/v1/hotels	List hotels
POST	/api/v1/bookings	Create a booking
POST	/api/v1/bookings/{id}/cancel	Cancel a booking
GET	/api/v1/hotels/{hotelId}/room-types	List room types
GET	/api/v1/hotels/{hotelId}/rooms	List rooms in hotel

🧪 Running Tests
bash
Копировать код
mvn test
All service-level tests are implemented with Mockito and cover key business logic:

BookingServiceImplTest

HotelServiceImplTest

RoomServiceImplTest

RoomTypeServiceImplTest

RoomAvailabilityServiceImplTest

🐳 Building the Docker Image
If you want to build the image manually:

bash
Копировать код
mvn clean package -DskipTests
docker build -t hotel-booker .
docker run -p 8080:8080 hotel-booker
📈 Optional Enhancements
Add Swagger UI via springdoc-openapi-starter-webmvc-ui

Deploy to Render / Railway / AWS ECS / Azure

Add CI pipeline with GitHub Actions








# Bravofit - Containerized Spring Boot Backend
## Project Description
Containerized backend application for fitness tracking, built with a layered multi-module architecture and designed for scalable REST API development.

## Key Features
- Create and manage workout plans
- Organize exercises and tags
- Track workout sessions and performance
- Schedule recurring and one-time workouts
- Filter and categorize fitness data
- Swagger API documentation

## Personal Contribution
Primarily responsible for the implementation of the `Metrics`, `TrackedWorkout` and `WorkoutTracker` domains, including entities, services, repositories, REST controllers and business logic.

## Tech Stack
- Java
- Spring Boot
- Spring Web
- Spring Data JPA
- PostgreSQL
- Docker / Docker Compose
- Maven
- Lombok
- Swagger / OpenAPI
- JUnit 5

## Architecture & Patterns
- Layered architecture
- Multi-Module project structure
- Dependency Injection (Spring)
- Factory Method 
- Repository and Service Layer patterns
- Containerized deployment (Docker)

## Setup & Start
### Prerequisites
- Docker installed and running

### Steps
1. Clone the repository: `git clone https://github.com/fleischhauer-dev/bravofit-backend.git`
2. Ensure that the required ports are not already in use:
   - `8080`
   - `5432`
   - `5050`
3. Copy `.env.example` to `.env` and adjust the values if needed
4. Start the application with `docker compose up --build`
5. Access the services:
   - API: http://localhost:8080
   - pgAdmin (optional): http://localhost:5050

## Testing
Testing can be performed using the following methods:

- Run tests with `mvn test`
- Import the Postman collection from the project root: `postman_collection.json`

## Documentation
The API is documented via Swagger:

http://localhost:8080/swagger

The API uses Basic Authentication.  
A test user is automatically created on startup:

- User: alice@example.com
- Password: password

Additional project documentation can be found in the `docs/` directory.
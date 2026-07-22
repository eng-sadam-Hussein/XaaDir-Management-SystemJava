# XaaDir Attendance Management System



XaaDir is a professional full-stack attendance management system designed for schools and educational institutions. It provides secure role-based access, academic management, student enrollment, teacher assignments, attendance tracking, reporting, and audit logs.



## Technology Stack



### Backend

\- Java 21

\- Spring Boot 3

\- Spring Security

\- JWT Authentication

\- Spring Data JPA

\- Hibernate

\- Flyway

\- Maven



### Frontend

\- React 18

\- Vite

\- Tailwind CSS

\- Axios

\- React Router

\- Recharts



### Database

\- PostgreSQL 17

\- Relational database design

\- Views, functions, indexes, constraints, and audit logging



## Project Structure



\- `backend/` â€” Spring Boot REST API

\- `frontend/` â€” React frontend application

\- `database/` â€” PostgreSQL scripts and installation tools



## Main Features



\- Secure login with JWT authentication

\- Role-based authorization

\- Administrator, Academic Officer, and Teacher accounts

\- Academic years and terms

\- Classes and subjects

\- Student registration and enrollment

\- Teacher assignments

\- Attendance sessions

\- Present, absent, late, and excused status

\- Attendance submission and locking

\- Attendance correction workflow

\- Dashboard statistics

\- Reports and CSV export

\- Audit logs

\- System and database health monitoring

\- Responsive user interface

\- Light and dark modes



## Requirements



\- Java 21 or later

\- Maven 3.9 or later

\- Node.js 20 or later

\- npm

\- PostgreSQL 17

\- Git



## Database Setup



Open the `database` folder and follow the included setup instructions.



Default local database configuration:



\- Database: `xaadir\_db`

\- Host: `127.0.0.1`

\- Port: `5433`

\- Username: `postgres`



Never commit database passwords, JWT secrets, or local environment files.



## Backend Setup



Open PowerShell inside the project root:



&#x20;   cd backend



&#x20;   $env:XAADIR\_DB\_URL="jdbc:postgresql://127.0.0.1:5433/xaadir\_db"

&#x20;   $env:XAADIR\_DB\_USERNAME="postgres"

&#x20;   $env:XAADIR\_DB\_PASSWORD="YOUR\_DATABASE\_PASSWORD"



&#x20;   mvn spring-boot:run



Backend URL:



&#x20;   http://localhost:8080



Health endpoint:



&#x20;   http://localhost:8080/actuator/health



Swagger documentation:



&#x20;   http://localhost:8080/swagger-ui.html



## Frontend Setup



&#x20;   cd frontend

&#x20;   npm install

&#x20;   npm run dev



Frontend URL:



&#x20;   http://localhost:5173



API base URL:



&#x20;   http://localhost:8080/api/v1



## Initial Administrator



After starting the backend, open Swagger and execute:



&#x20;   POST /api/v1/auth/bootstrap-admin



Then log in using:



&#x20;   POST /api/v1/auth/login



Create your own secure administrator credentials. Never commit real usernames or passwords.



## Security



\- BCrypt password hashing

\- JWT access tokens

\- Spring Security

\- Role-based permissions

\- Request validation

\- Protected API endpoints

\- PostgreSQL constraints

\- Audit logging

\- Environment-based secret configuration



## Author



\*\*Saiman Hussein Mohamed\*\*



GitHub: https://github.com/eng-sadam-Hussein



## Repository



https://github.com/eng-sadam-Hussein/XaaDir-Management-SystemJava



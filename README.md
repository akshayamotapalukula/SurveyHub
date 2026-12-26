# SurveyHub – Online Poll & Survey System

## Project Overview

SurveyHub is a web-based Online Poll and Survey System developed using Java Spring Boot and MySQL. It allows users to create and manage surveys, collect responses, and analyze results through interactive charts.

The system provides role-based access for administrators and normal users, making survey management secure and organized.

## Features

- User registration, login, and logout.
- Role-based authentication (Admin and User).
- Admin dashboard and user management.
- Create, edit, and delete surveys.
- Support for multiple question types:
  - Single Choice
  - Multiple Choice
  - Rating
  - Text Input
- Unique survey sharing links.
- Online response collection.
- Duplicate response prevention.
- Survey analytics and interactive charts.
- Export survey results to PDF and Excel.
- Secure access to surveys and results.

## Technologies Used

**Backend**
- Java
- Spring Boot
- Spring Data JPA
- Spring Security
- Hibernate

**Frontend**
- HTML
- CSS
- JavaScript
- Thymeleaf
- Bootstrap 5
- Chart.js

**Database**
- MySQL

**Testing and Tools**
- JUnit
- Mockito
- Maven
- Postman
- Visual Studio Code
- Git and GitHub

## Project Structure

```text
survey-system/
├── src/
│   ├── main/
│   │   ├── java/com/survey/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   └── test/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Requirements

- Java 21
- MySQL 8
- Maven
- Visual Studio Code or IntelliJ IDEA

## How to Run the Project

1. Clone the repository:

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

2. Open the project folder.

3. Create a MySQL database:

```sql
CREATE DATABASE survey_db;
```

4. Configure your MySQL database username and password in `application.properties`.

5. Run the application:

```bash
.\mvnw.cmd spring-boot:run
```

6. Open the application:

```text
http://localhost:8082
```

## Testing

Run the test cases using:

```bash
.\mvnw.cmd clean test
```

## Project Objective

The main objective of SurveyHub is to simplify online survey creation, response collection, and result analysis through a secure and user-friendly web application.

## Author

Developed as part of the Online Poll & Survey System project – Task ID: JV-BN-005.

## Screenshots

### Login Page
![Login](screenshots/login.png)

### Registration Page
![Registration](screenshots/register.png)

### User Dashboard
![User Dashboard](screenshots/user-dashboard.png)

### Admin Dashboard
![Admin Dashboard](screenshots/admin-dashboard.png)

### Survey Creation
![Create Survey](screenshots/create-survey.png)

### Manage Survey
![Manage Survey](screenshots/manage-survey.png)

### Take Survey
![Take Survey](screenshots/take-survey.png)

### Survey Results
![Survey Results](screenshots/survey-results.png)

### Export Results
![Export Results](screenshots/export.png)
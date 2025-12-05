Name : Giriraj kanva
Roll Number : 47 
Registration Number : 23071047
Batch : A3 
Branch : Computer Technology 

Project
🎓 Student Management System

A simple but feature-rich Student Management web app built with:

Spring Boot (REST API)

H2 In-Memory Database

HTML + CSS + Vanilla JavaScript (no frameworks)

You can add, edit, delete, search and filter students, plus view quick stats like total students, average age, and distribution by course.

✨ Features

✅ Add / Edit / Delete students

✅ Unique email validation

✅ Search students by name

✅ Filter students by course and age range

✅ Stats:

Total students

Average age

Count per course + “top” course

✅ H2 in-memory DB (no installation needed)

✅ Clean, responsive UI (filters + table + summary cards)

🏗 Tech Stack
Layer	Technology
Backend	Spring Boot, Spring Web, Spring Data JPA
Database	H2 (in-memory)
Frontend	HTML, CSS, JavaScript (Vanilla)
Build	Maven
Language	Java 17
📁 Project Structure
student-management/
│
├── src/
│   ├── main/
│   │   ├── java/com/module1/studentmanagement/
│   │   │   ├── controller/StudentController.java
│   │   │   ├── model/Student.java
│   │   │   ├── repository/StudentRepository.java
│   │   │   └── StudentManagementApplication.java
│   │   └── resources/
│   │       ├── static/
│   │       │   └── index.html        # Frontend UI
│   │       └── application.properties
│   └── test/...
│
├── pom.xml
└── README.md

🔌 REST API Endpoints
Core CRUD
Method	Endpoint	Description
GET	/api/students	Get all students
GET	/api/students/{id}	Get a student by ID
POST	/api/students	Create a new student
PUT	/api/students/{id}	Update a student
DELETE	/api/students/{id}	Delete a student

Student JSON structure:

{
  "id": 1,
  "firstName": "Rahul",
  "lastName": "Sharma",
  "email": "rahul@example.com",
  "course": "BCA",
  "age": 20,
  "enrollmentDate": "2025-01-10"
}


Note: id is auto-generated. email must be unique.

Extra Endpoints (Search, Filter, Stats)
🔍 Search & Filter

GET /api/students/search

Query params (all optional):

name – partial match on full name

course – partial match on course name

minAge – minimum age

maxAge – maximum age

Example:

GET /api/students/search?name=ram&course=BCA&minAge=18&maxAge=22

📚 Distinct Courses

GET /api/students/courses

Returns a list of all distinct course names:

["BCA", "B.Tech CSE", "MBA"]

📊 Stats

GET /api/students/stats

Returns:

{
  "totalStudents": 10,
  "averageAge": 20.4,
  "courseCounts": {
    "BCA": 4,
    "B.Tech CSE": 3,
    "Unknown": 1
  }
}

⚙️ Configuration

src/main/resources/application.properties:

spring.application.name=student-management

spring.datasource.url=jdbc:h2:mem:studentdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console


H2 Console:
👉 http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:studentdb

🚀 How to Run
1️⃣ Clone the repo
git clone https://github.com/<your-username>/student-management.git
cd student-management

2️⃣ Run with Maven
mvn spring-boot:run


or:

./mvnw spring-boot:run

3️⃣ Open the Frontend

Open in your browser:

👉 http://localhost:8080/

You’ll see:

Search + filters on top

Students table with Edit/Delete

Stats (total students, average age, top course)

Form to add/update students

🧪 Quick Test via cURL or Postman

Create a student:

curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Rahul",
    "lastName": "Sharma",
    "email": "rahul@example.com",
    "course": "BCA",
    "age": 20,
    "enrollmentDate": "2025-01-10"
  }'


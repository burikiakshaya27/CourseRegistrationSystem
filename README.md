# Course Registration System (Java + JSP + MySQL)

## Requirements
- JDK 17
- Eclipse IDE for Enterprise Java and Web Developers
- Apache Tomcat 10.1+
- MySQL Server 8.0+ and Maven support in Eclipse

## 1. Create the database
Start MySQL. In MySQL Workbench or the MySQL command line, run `database.sql`. The application also creates the tables on startup, but the database itself must exist first.

```sql
CREATE DATABASE course_registration;
```

## 2. Configure database login
Default settings are MySQL URL `jdbc:mysql://localhost:3306/course_registration`, username `root`, and an empty password. If your MySQL password is not empty, set environment variables before starting Eclipse/Tomcat: `DB_USER` and `DB_PASSWORD`. You can also override the URL with `DB_URL`. Do not put real passwords in source control.

## 3. Import into Eclipse
1. Extract this ZIP.
2. Eclipse → File → Import → Maven → Existing Maven Projects.
3. Select the extracted `CourseRegistrationWeb` folder and Finish.
4. Right-click project → Maven → Update Project.
5. Add the project to Tomcat 10.1 and start the server.
6. Open `http://localhost:8080/CourseRegistrationWeb/`.

## Features
- Add and view students.
- Add and view courses (course code, title, seat capacity).
- Register students and drop registrations.
- View a student's registered courses.
- Prevent duplicate registrations and enforce course capacity.
- Persistent MySQL storage with foreign keys.

## Tables
- `students`: student details.
- `courses`: course catalogue and capacity.
- `registrations`: student-course relationship; composite primary key prevents duplicates.

Sample students and courses are inserted only if their IDs/codes do not already exist. Data remains in MySQL after Tomcat restarts.

package com.college.registration;

import java.sql.*;
import java.util.*;

public final class DB {
    private static final String URL = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/course_registration?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String PASS = System.getenv().getOrDefault("DB_PASSWORD", "0207");
    private DB() {}
    public static Connection get() throws SQLException { return DriverManager.getConnection(URL, USER, PASS); }
    public static void initialize() throws SQLException {
        try (Connection c=get(); Statement s=c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS students (id INT PRIMARY KEY, name VARCHAR(100) NOT NULL, department VARCHAR(60) NOT NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS courses (code VARCHAR(20) PRIMARY KEY, title VARCHAR(120) NOT NULL, capacity INT NOT NULL CHECK (capacity > 0))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS registrations (student_id INT NOT NULL, course_code VARCHAR(20) NOT NULL, registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY(student_id,course_code), FOREIGN KEY(student_id) REFERENCES students(id) ON DELETE CASCADE, FOREIGN KEY(course_code) REFERENCES courses(code) ON DELETE CASCADE)");
            s.executeUpdate("INSERT IGNORE INTO students(id,name,department) VALUES (101,'Akash','CSE'),(102,'Ananya','IT'),(103,'Rahul','ECE')");
            s.executeUpdate("INSERT IGNORE INTO courses(code,title,capacity) VALUES ('CS101','Java Programming',30),('CS102','Database Management',30),('CS103','Data Structures',25)");
        }
    }
    public static List<Student> students() { List<Student> a=new ArrayList<>(); try(Connection c=get(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT * FROM students ORDER BY id")){while(r.next())a.add(new Student(r.getInt("id"),r.getString("name"),r.getString("department")));}catch(SQLException e){throw new RuntimeException(e);} return a; }
    public static List<Course> courses() { List<Course> a=new ArrayList<>(); try(Connection c=get(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT * FROM courses ORDER BY code")){while(r.next())a.add(new Course(r.getString("code"),r.getString("title"),r.getInt("capacity")));}catch(SQLException e){throw new RuntimeException(e);} return a; }
    public static Course findCourse(String code) { try(Connection c=get(); PreparedStatement s=c.prepareStatement("SELECT * FROM courses WHERE code=?")){s.setString(1,code.toUpperCase());try(ResultSet r=s.executeQuery()){return r.next()?new Course(r.getString("code"),r.getString("title"),r.getInt("capacity")):null;}}catch(SQLException e){throw new RuntimeException(e);} }
    public static long count(String code) { try(Connection c=get();PreparedStatement s=c.prepareStatement("SELECT COUNT(*) FROM registrations WHERE course_code=?")){s.setString(1,code);try(ResultSet r=s.executeQuery()){r.next();return r.getLong(1);}}catch(SQLException e){throw new RuntimeException(e);} }
    public static long totalRegistrations() { try(Connection c=get();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COUNT(*) FROM registrations")){r.next();return r.getLong(1);}catch(SQLException e){throw new RuntimeException(e);} }
    public static Set<String> registrationsFor(int id) { Set<String> a=new LinkedHashSet<>();try(Connection c=get();PreparedStatement s=c.prepareStatement("SELECT course_code FROM registrations WHERE student_id=? ORDER BY course_code")){s.setInt(1,id);try(ResultSet r=s.executeQuery()){while(r.next())a.add(r.getString(1));}}catch(SQLException e){throw new RuntimeException(e);}return a; }
    public static String addStudent(int id,String name,String dept) { try(Connection c=get();PreparedStatement s=c.prepareStatement("INSERT INTO students VALUES(?,?,?)")){s.setInt(1,id);s.setString(2,name);s.setString(3,dept);s.executeUpdate();return "Student added successfully!";}catch(SQLIntegrityConstraintViolationException e){return "Student ID already exists.";}catch(SQLException e){return "Unable to add student: "+e.getMessage();} }
    public static String addCourse(String code,String title,int capacity) { try(Connection c=get();PreparedStatement s=c.prepareStatement("INSERT INTO courses VALUES(?,?,?)")){s.setString(1,code.toUpperCase());s.setString(2,title);s.setInt(3,capacity);s.executeUpdate();return "Course added successfully!";}catch(SQLIntegrityConstraintViolationException e){return "Course code already exists.";}catch(SQLException e){return "Unable to add course: "+e.getMessage();} }
    public static String register(int id,String code) { try(Connection c=get()){c.setAutoCommit(false);try(PreparedStatement st=c.prepareStatement("SELECT id FROM students WHERE id=?")){st.setInt(1,id);try(ResultSet r=st.executeQuery()){if(!r.next())return rollback(c,"Student ID not found.");}} int cap;try(PreparedStatement st=c.prepareStatement("SELECT capacity FROM courses WHERE code=? FOR UPDATE")){st.setString(1,code.toUpperCase());try(ResultSet r=st.executeQuery()){if(!r.next())return rollback(c,"Course not found.");cap=r.getInt(1);}} if(countIn(c,code)>=cap)return rollback(c,"Course is full.");try(PreparedStatement st=c.prepareStatement("INSERT INTO registrations(student_id,course_code) VALUES(?,?)")){st.setInt(1,id);st.setString(2,code.toUpperCase());st.executeUpdate();}c.commit();return "Registration successful!";}catch(SQLIntegrityConstraintViolationException e){return "Already registered or invalid details.";}catch(SQLException e){return "Registration failed: "+e.getMessage();} }
    private static long countIn(Connection c,String code)throws SQLException{try(PreparedStatement s=c.prepareStatement("SELECT COUNT(*) FROM registrations WHERE course_code=?")){s.setString(1,code.toUpperCase());try(ResultSet r=s.executeQuery()){r.next();return r.getLong(1);}}}
    private static String rollback(Connection c,String m)throws SQLException{c.rollback();return m;}
    public static String drop(int id,String code) { try(Connection c=get();PreparedStatement s=c.prepareStatement("DELETE FROM registrations WHERE student_id=? AND course_code=?")){s.setInt(1,id);s.setString(2,code.toUpperCase());return s.executeUpdate()>0?"Course dropped successfully.":"Registration not found.";}catch(SQLException e){return "Unable to drop course: "+e.getMessage();} }
}

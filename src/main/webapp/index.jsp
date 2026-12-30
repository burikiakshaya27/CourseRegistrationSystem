<%@ page import="com.college.registration.*" %>
<%@ page import="java.util.*" %>
<%
    String message = (String) session.getAttribute("message");
    session.removeAttribute("message");
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Course Registration System</title>
<link rel="stylesheet" href="style.css">
</head>
<body>
<header class="topbar">
  <div class="brand"><div class="brand-icon">CR</div><div><h1>Course Registration</h1><p>Student Academic Portal</p></div></div>
  <span class="status">● Online Portal</span>
</header>
<main class="container">
  <section class="welcome">
    <div><p class="eyebrow">STUDENT DASHBOARD</p><h2>Manage your courses</h2><p class="sub">Register for courses, review available subjects and manage enrolments.</p></div>
    <div class="welcome-mark">✦</div>
  </section>

  <% if (message != null) { %><div class="notice"><%= message %></div><% } %>

  <section class="stats">
    <div class="stat"><span>Total Students</span><strong><%= DB.students().size() %></strong></div>
    <div class="stat"><span>Available Courses</span><strong><%= DB.courses().size() %></strong></div>
    <div class="stat"><span>Total Registrations</span><strong><%= DB.totalRegistrations() %></strong></div>
  </section>

  <section class="grid">
    <div class="panel">
      <div class="panel-heading"><div><p class="eyebrow">ENROLMENT</p><h3>Register for a course</h3></div><span class="circle">＋</span></div>
      <form action="register" method="post">
        <input type="hidden" name="action" value="register">
        <label>Student ID</label><input type="number" name="studentId" placeholder="Enter student ID" required>
        <label>Select course</label><select name="courseCode" required><option value="">Choose a course</option>
          <% for (Course c : DB.courses()) { %><option value="<%= c.getCode() %>"><%= c.getCode() %> — <%= c.getTitle() %></option><% } %>
        </select>
        <button type="submit">Register Now <span>→</span></button>
      </form>
      <div class="hint">Use a student ID listed in the Students section.</div>
    </div>

    <div class="panel">
      <div class="panel-heading"><div><p class="eyebrow">MANAGE</p><h3>Drop a course</h3></div><span class="circle">↘</span></div>
      <form action="register" method="post">
        <input type="hidden" name="action" value="drop">
        <label>Student ID</label><input type="number" name="studentId" placeholder="Enter student ID" required>
        <label>Course code</label><input type="text" name="courseCode" placeholder="Example: CS101" required>
        <button class="secondary" type="submit">Drop Course <span>→</span></button>
      </form>
      <div class="hint">Dropping removes the course from that student's registrations.</div>
    </div>
  </section>

  <section class="panel table-panel">
    <div class="panel-heading"><div><p class="eyebrow">CATALOGUE</p><h3>Available courses</h3></div><span class="tag">COURSE LIST</span></div>
    <div class="table-wrap"><table><thead><tr><th>Course code</th><th>Course name</th><th>Capacity</th><th>Enrolled</th><th>Seats left</th></tr></thead><tbody>
    <% for (Course c : DB.courses()) { long n = RegistrationStore.count(c.getCode()); %>
      <tr><td><b><%= c.getCode() %></b></td><td><%= c.getTitle() %></td><td><%= c.getCapacity() %></td><td><%= n %></td><td><span class="seat"><%= c.getCapacity()-n %></span></td></tr>
    <% } %>
    </tbody></table></div>
  </section>

  <section class="panel table-panel">
    <div class="panel-heading"><div><p class="eyebrow">ADMINISTRATION</p><h3>Add a new course</h3></div><span class="tag">DATABASE</span></div>
    <form class="add-form" action="add-course" method="post">
      <input type="text" name="code" placeholder="Course code (e.g. CS201)" required maxlength="20">
      <input type="text" name="title" placeholder="Course name" required maxlength="120">
      <input type="number" name="capacity" placeholder="Seat capacity" min="1" required>
      <button type="submit">Add Course</button>
    </form>
  </section>

  <section class="grid lower">
    <div class="panel">
      <div class="panel-heading"><div><p class="eyebrow">DIRECTORY</p><h3>Students</h3></div></div>
      <div class="table-wrap"><table><thead><tr><th>ID</th><th>Name</th><th>Department</th></tr></thead><tbody>
      <% for (Student s : DB.students()) { %><tr><td><b><%= s.getId() %></b></td><td><%= s.getName() %></td><td><%= s.getDepartment() %></td></tr><% } %>
      </tbody></table></div>
      <form class="add-form" action="add-student" method="post">
        <h4>Add student</h4><input type="number" name="id" placeholder="Student ID" required>
        <input type="text" name="name" placeholder="Student name" required>
        <input type="text" name="department" placeholder="Department" required>
        <button type="submit">Add Student</button>
      </form>
    </div>
    <div class="panel">
      <div class="panel-heading"><div><p class="eyebrow">MY RECORDS</p><h3>Student registrations</h3></div></div>
      <form method="get" action="">
        <label>Enter student ID to view registrations</label>
        <input type="number" name="viewStudent" placeholder="Student ID" value="<%= request.getParameter("viewStudent") == null ? "" : request.getParameter("viewStudent") %>" required>
        <button type="submit" class="secondary">View My Courses</button>
      </form>
      <% if (request.getParameter("viewStudent") != null) {
           try {
             int sid = Integer.parseInt(request.getParameter("viewStudent"));
             Student found = DB.students().stream().filter(s -> s.getId() == sid).findFirst().orElse(null);
      %>
        <div class="results"><% if (found == null) { %>Student ID not found.<% } else {
          Set<String> codes = DB.registrationsFor(sid);
          if (codes.isEmpty()) { %><%= found.getName() %> has no course registrations.<% } else { %>
          <b><%= found.getName() %> is registered for:</b>
          <% for (String code : codes) { Course c = RegistrationStore.findCourse(code); if (c != null) { %><div class="course-pill"><%= c.getCode() %> — <%= c.getTitle() %></div><% } } %>
          <% } } %></div>
      <% } catch (Exception e) { %><div class="results">Invalid student ID.</div><% } } %>
    </div>
  </section>
  <footer>Course Registration System <span>Built with Java Collection Framework</span></footer>
</main>
</body></html>

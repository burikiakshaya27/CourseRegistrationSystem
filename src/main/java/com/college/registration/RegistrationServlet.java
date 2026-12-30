package com.college.registration;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/register")
public class RegistrationServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        String message;

        try {
            int studentId = Integer.parseInt(request.getParameter("studentId"));
            String courseCode = request.getParameter("courseCode").trim();
            if ("drop".equals(action)) {
                message = RegistrationStore.drop(studentId, courseCode);
            } else {
                message = RegistrationStore.register(studentId, courseCode);
            }
        } catch (Exception e) {
            message = "Please enter a valid student ID and course code.";
        }

        request.getSession().setAttribute("message", message);
        response.sendRedirect(request.getContextPath() + "/");
    }
}

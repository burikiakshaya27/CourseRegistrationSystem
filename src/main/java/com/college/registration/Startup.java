package com.college.registration;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;
import java.sql.SQLException;
@WebListener public class Startup implements ServletContextListener { public void contextInitialized(ServletContextEvent e){try{Class.forName("com.mysql.cj.jdbc.Driver");DB.initialize();}catch(Exception ex){e.getServletContext().log("Database startup failed",ex);}} }

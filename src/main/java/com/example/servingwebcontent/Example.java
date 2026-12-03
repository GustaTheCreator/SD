package com.example.servingwebcontent;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Example servlet that demonstrates the use of annotations.
 * <p>
 * This servlet responds to HTTP GET requests by returning a simple HTML message.
 * </p>
 * 
 * @author YourName
 */
@WebServlet(
   name = "AnnotationExample",
   description = "Example Servlet Using Annotations",
   urlPatterns = {"/AnnotationExample"}
)
public class Example extends HttpServlet {
   
   /**
    * Constructs a new Example servlet.
    */
   public Example() {
   }

   /**
    * Handles HTTP GET requests.
    * <p>
    * This method sets the response content type to "text/html" and writes a simple HTML message.
    * </p>
    * 
    * @param request  the HttpServletRequest object that contains the request the client made to the servlet
    * @param response the HttpServletResponse object that contains the response the servlet returns to the client
    * @throws ServletException if the request for the GET could not be handled
    * @throws IOException if an input or output error is detected when the servlet handles the GET request
    */
   protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
      response.setContentType("text/html");
      PrintWriter out = response.getWriter();
      out.println("<p>Hello World!</p>");
   }
}

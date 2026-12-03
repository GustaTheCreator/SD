package com.example.servingwebcontent;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;

/**
 * A servlet that handles requests and renders Thymeleaf templates.
 * 
 * This servlet is mapped to all URLs ending with ".html" and uses the Thymeleaf
 * template engine to render views.
 */
@WebServlet(name = "thymeleaf", urlPatterns = "*.html")
public class ThymeleafServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ServletContextTemplateResolver resolver;

    /**
     * Initializes the servlet and sets up the Thymeleaf template resolver.
     * 
     * @param config the ServletConfig object that contains configuration
     *               information for this servlet
     * @throws ServletException if an exception occurs that interrupts the
     *                          servlet's normal operation
     */
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        resolver = new ServletContextTemplateResolver(this.getServletContext());

        System.out.println("+--------------------------+");
        System.out.println(this.getServletContext());
        System.out.println(this.getServletContext().getRealPath("index.html"));
        System.out.println("+--------------------------+");

        resolver.setPrefix("/templates/");
        resolver.setCacheable(true);
        resolver.setCacheTTLMs(60000L);
        resolver.setCharacterEncoding("utf-8");
    }

    /**
     * Handles the HTTP GET request.
     * 
     * @param request  the HttpServletRequest object that contains the request the
     *                 client has made of the servlet
     * @param response the HttpServletResponse object that contains the response the
     *                 servlet sends to the client
     * @throws ServletException if an input or output error is detected when the
     *                          servlet handles the GET request
     * @throws IOException      if the request for the GET could not be handled
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doService(request, response);
    }

    /**
     * Handles the HTTP POST request.
     * 
     * @param request  the HttpServletRequest object that contains the request the
     *                 client has made of the servlet
     * @param response the HttpServletResponse object that contains the response the
     *                 servlet sends to the client
     * @throws ServletException if an input or output error is detected when the
     *                          servlet handles the POST request
     * @throws IOException      if the request for the POST could not be handled
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doService(request, response);
    }

    /**
     * Processes the request by rendering the appropriate Thymeleaf template.
     * 
     * @param request  the HttpServletRequest object that contains the request the
     *                 client has made of the servlet
     * @param response the HttpServletResponse object that contains the response the
     *                 servlet sends to the client
     * @throws ServletException if an input or output error is detected when the
     *                          servlet handles the request
     * @throws IOException      if the request could not be handled
     */
    protected void doService(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding(resolver.getCharacterEncoding());

        TemplateEngine engine = new TemplateEngine();
        engine.setTemplateResolver(resolver);

        WebContext ctx = new WebContext(request, response, getServletContext(), request.getLocale());
        ctx.setVariable("name", "friendly student!!!!!");
        ctx.setVariable("thename", "Jonas");
        ctx.setVariable("completeurl", "http://localhost:8080/thymeleafServlet/hellofromservlet.html");

        String templateName = getTemplateName(request);
        String result = engine.process(templateName, ctx);

        PrintWriter out = null;
        try {
            out = response.getWriter();
            out.println(result);
        } finally {
            out.close();
        }
    }

    /**
     * Extracts the template name from the request URL.
     * 
     * @param request the HttpServletRequest object that contains the request the
     *                client has made of the servlet
     * @return the template name derived from the request URL
     */
    protected String getTemplateName(HttpServletRequest request) {
        String requestPath = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath == null) {
            contextPath = "";
        }

        return requestPath.substring(contextPath.length());
    }
}

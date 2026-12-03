package com.example.servingwebcontent;

import com.example.meta1.*;
import com.fasterxml.jackson.annotation.JsonCreator.Mode;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.lang.reflect.Array;
import java.rmi.NotBoundException;
import java.rmi.registry.LocateRegistry;
import java.util.*;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpSession;

import org.apache.logging.log4j.util.MessageSupplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.bind.annotation.*;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * The {@code GreetingController} class is a Spring MVC Controller that handles various web
 * requests for login, menu navigation, URL addition, word search, and URL search.
 * It also includes scheduled tasks to send updates through WebSocket.
 */
@Controller
@EnableScheduling
public class GreetingController {

    /** A list of search results consisting of arrays of strings. */
    public ArrayList<String[]> searchResult;

    /** The current page for pagination purposes. */
    public int currentPage;

    /** A list of URL connections. */
    public ArrayList<String> urlConnections;

    /** The gateway interface for RMI communication. */
    private static GatewayInterface gateway;

    /** The messaging template for sending WebSocket messages. */
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Constructs a new {@code GreetingController} and initializes the RMI registry.
     */
    public GreetingController() {
        try {
            Registry registry = LocateRegistry.getRegistry(2100);
            gateway = (GatewayInterface) registry.lookup("Gateway");
        } catch (Exception e) {
            System.err.println("Couldn't find Gateway!");
            // Handle exception appropriately
        }
    }

    /**
     * Redirects to the menu page.
     *
     * @return a redirect string to the menu page.
     */
    @GetMapping("/")
    public String redirect() {
        return "redirect:/login";
    }

    /**
     * Displays the login page.
     *
     * @return the login page view name.
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * Processes login requests.
     *
     * @param username the username provided by the user.
     * @param password the password provided by the user.
     * @param model    the model to hold attributes.
     * @return the view name based on login success or failure.
     */
    @PostMapping("/login")
    public String login(@RequestParam(name = "username", required = true) String username, @RequestParam(name = "password", required = true) String password, Model model) {
        if (username.equals("username") && password.equals("password")) {
            return "menu";
        } else {
            return "login";
        }
    }

    /**
     * Displays the menu page.
     *
     * @return the menu page view name.
     */
    @GetMapping("/menu")
    public String menu() {
        return "menu";
    }

    /**
     * Displays the add URL page.
     *
     * @return the add URL page view name.
     */
    @GetMapping("/addurl")
    public String addurl() {
        return "addurl";
    }

    /**
     * Processes requests to add a new URL.
     *
     * @param url the URL to be added.
     * @return a redirect string to the menu page.
     * @throws Exception if an error occurs during URL addition.
     */
    @PostMapping("/addurl")
    public String addUrl(@RequestParam(name = "url", required = true) String url) throws Exception {
        gateway.addUrl(url);
        return "menu";
    }

    /**
     * Displays the search words page.
     *
     * @return the search words page view name.
     */
    @GetMapping("/searchwords")
    public String search() {
        return "searchwords";
    }

    /**
     * Processes requests to search for words.
     *
     * @param text the text containing words to be searched.
     * @return a redirect string to the words result page.
     * @throws Exception if an error occurs during the search.
     */
    @PostMapping("/searchwords")
    public String search(@RequestParam(name = "text", required = true) String text) throws Exception {
        String[] words = text.split("\\s+"); // Split text into words
        searchResult = gateway.sendAnswer(words);
        currentPage = 0;
        return "redirect:/wordsresult";
    }

    /**
     * Displays the search results for words.
     *
     * @param model the model to hold attributes.
     * @param page  the page number for pagination.
     * @return the words result page view name.
     * @throws Exception if an error occurs while fetching search results.
     */
    @GetMapping("/wordsresult")
    public String showWordsResult(Model model, @RequestParam(defaultValue = "0") Integer page) throws Exception {
        int pageSize = 10;
        int start = page * pageSize;
        int end = Math.min(start + pageSize, searchResult.size());

        List<String[]> paginatedResult = searchResult.subList(start, end);

        model.addAttribute("results", paginatedResult);
        int currentPage = (page != null && page >= 0) ? page : 0;
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", (searchResult.size() + pageSize - 1) / pageSize);

        return "wordsresult";
    }

    /**
     * Displays the search URL page.
     *
     * @return the search URL page view name.
     */
    @GetMapping("/searchurl")
    public String searchurl() {
        return "searchurl";
    }

    /**
     * Processes requests to search for URLs.
     *
     * @param url the URL to be searched.
     * @return a redirect string to the URL result page.
     * @throws Exception if an error occurs during the search.
     */
    @PostMapping("/searchurl")
    public String searchurl(@RequestParam(name = "url", required = true) String url) throws Exception {
        urlConnections = gateway.sendUrlConnections(url);
        currentPage = 0;
        return "redirect:/urlresult";
    }

    /**
     * Displays the search results for URLs.
     *
     * @param model the model to hold attributes.
     * @param page  the page number for pagination.
     * @return the URL result page view name.
     * @throws Exception if an error occurs while fetching search results.
     */
    @GetMapping("/urlresult")
    public String showUrlResult(Model model, @RequestParam(defaultValue = "0") Integer page) throws Exception {
        int pageSize = 10;
        int start = page * pageSize;
        int end = Math.min(start + pageSize, urlConnections.size());

        List<String> paginatedResult = urlConnections.subList(start, end);

        model.addAttribute("results", paginatedResult);
        int currentPage = (page != null && page >= 0) ? page : 0;
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", (urlConnections.size() + pageSize - 1) / pageSize);

        return "urlresult";
    }

    /**
     * Sends status updates about barrels every 5 seconds.
     *
     * @throws Exception if an error occurs while fetching status.
     */
    @Scheduled(fixedRate = 5000)
    public void sendStatusBarrels() throws Exception {
        String status = gateway.statusBarrels();
        messagingTemplate.convertAndSend("/topic/statusBarrels", status);
    }

    /**
     * Sends average response updates every 5 seconds.
     *
     * @throws Exception if an error occurs while fetching the average response.
     */
    @Scheduled(fixedRate = 5000)
    public void sendAvgResponse() throws Exception {
        messagingTemplate.convertAndSend("/topic/avgResponse", gateway.avgResponse());
    }

    /**
     * Sends the top 10 results every 5 seconds.
     *
     * @throws Exception if an error occurs while fetching the top 10 results.
     */
    @Scheduled(fixedRate = 5000)
    public void sendTop10() throws Exception {
        String[] top10 = gateway.sendTop10();
        for (int i = 0; i < top10.length; i++) {
            messagingTemplate.convertAndSend("/topic/top" + (i + 1), top10[i]);
        }
    }
}

package com.courier.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Web controller for serving the static web interface.
 */
@Controller
public class WebController {



    /**
     * Serve the admin interface.
     * @return the admin.html page
     */
    @GetMapping("/admin")
    public String admin() {
        return "forward:/admin.html";
    }

    /**
     * Serve the customer interface.
     * @return the customer.html page
     */
    @GetMapping("/")
    public String customer() {
        return "forward:/customer.html";
    }

    /**
     * Serve the API test page.
     * @return the test.html page
     */
    @GetMapping("/test")
    public String test() {
        return "forward:/test.html";
    }

    /**
     * Serve the web interface for any other path that should show the SPA.
     * @return the index.html page
     */
    @GetMapping("/web/**")
    public String web() {
        return "forward:/index.html";
    }
}
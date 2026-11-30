package com.vaxtracker.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Lets the browser refresh or deep-link any React route (e.g. /doctor/patients/5) by serving index.html.
 * Paths containing a dot (JS, CSS, images) are excluded so they are served as normal static files.
 */
@Controller
public class SpaController {

    @GetMapping({
            "/",
            "/{a:[^\\.]*}",
            "/{a:[^\\.]*}/{b:[^\\.]*}",
            "/{a:[^\\.]*}/{b:[^\\.]*}/{c:[^\\.]*}"
    })
    public String forward() {
        return "forward:/index.html";
    }
}

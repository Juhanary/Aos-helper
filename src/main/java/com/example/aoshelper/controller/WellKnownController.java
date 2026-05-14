package com.example.aoshelper.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller to handle background requests from browsers/tools that should not
 * be handled by Vaadin's routing system.
 */
@RestController
public class WellKnownController {

    @GetMapping("/.well-known/appspecific/com.chrome.devtools.json")
    public ResponseEntity<Void> handleChromeDevTools() {
        return ResponseEntity.notFound().build();
    }
}

package com.netflix.clone.com.netflix.clone.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FrontendController {

    @GetMapping({
            "/reset-password",
            "/forgot-password",
            "/login",
            "/signup",
            "/verify-email",
            "/change-password",
            "/home"
    })
    public String forwardToAngular() {
        return "forward:/index.html";
    }
}

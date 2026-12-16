package com.example.mediconnect;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/** Adds the logged-in user's name and role to every page (used by the navbar). */
@ControllerAdvice
public class GlobalModel {
    @ModelAttribute("navName")
    public String navName(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (String) s.getAttribute("userName");
    }

    @ModelAttribute("navRole")
    public String navRole(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (String) s.getAttribute("userRole");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String fileTooLarge() {
        return "redirect:/records?tooLarge=1";
    }
}

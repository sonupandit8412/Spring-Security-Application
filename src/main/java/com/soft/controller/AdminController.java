package com.soft.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/")
public class AdminController {

	@GetMapping("/home")
    public String home(Principal principal, Model model) {
		
		model.addAttribute("user", principal.getName());
		return "admin_home";
	}
}

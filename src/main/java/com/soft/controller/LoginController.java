package com.soft.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.soft.entity.User;
import com.soft.repository.UserRepository;

@Controller
public class LoginController {

	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@GetMapping("/login")
	public String login() {
		return "login";
	}
	
	@GetMapping("/register")
    public String register() {
        return "register";
    }
	
	 

	    @PostMapping("/register")
	    public String registerUser(@RequestParam String username, 
	                               @RequestParam String password, 
	                               Model model) {
	    	
	    	System.out.println("Step 1 : "+username + " - "+password);
	    	
	        if (userRepository.findByUsername(username).isPresent()) {
	        	
	        	System.out.println("Step 2 : "+ userRepository.findByUsername(username));
	        	
	            model.addAttribute("error", "Username already exists!");
	            return "register";
	        }

	        System.out.println("Step 3 : "+username + " - "+password);
	        User user = new User();
	        user.setUsername(username);
	        user.setPassword(passwordEncoder.encode(password));
	        user.setRole("ROLE_USER"); // Default role
	        userRepository.save(user);

	        return "redirect:/login";
	    }
	    
	    @GetMapping("/403")
	    public String unauthorize() {
	        return "403";
	    }
	    
}

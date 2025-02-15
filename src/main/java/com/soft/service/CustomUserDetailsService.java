package com.soft.service;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.soft.entity.User;
import com.soft.repository.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService{

	@Autowired
	private UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		System.out.println("USER : "+username);

		User user = userRepository.findByUsername(username)
		    .orElseThrow(()-> new UsernameNotFoundException("User Not Found Exception."));

		return new org.springframework.security.core.userdetails.User(
				user.getUsername(),
				user.getPassword(),
				user.isEnabled(), // Account enabled status
                true,  // Account non-expired
                true,  // Credentials non-expired
                true,  // Account non-locked
				Collections.singleton(new SimpleGrantedAuthority(user.getRole()))  // Single role
				);
	}
	
	
}

package com.soft.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.soft.service.CustomUserDetailsService;

@Configuration
public class SecurityConfig {

	@Bean
	public UserDetailsService userDetailsService() {
		return new CustomUserDetailsService();
	}
	
	@Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Disable CSRF for development
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/","/register", "/css/**", "/js/**").permitAll()
                .requestMatchers("/login", "/403").permitAll() // ✅ Allow access to login and error pages
                .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN") // ✅ Use `hasAuthority`
                .requestMatchers("/user/**").hasAuthority("ROLE_USER")   // ✅ Use `hasAuthority`
                .anyRequest().authenticated()
            )
            
            .formLogin(form -> form
                    .loginPage("/login")
                    .successHandler((request, response, authentication) -> {
                        String role = authentication.getAuthorities().iterator().next().getAuthority();
                        if (role.equals("ROLE_ADMIN")) {
                            response.sendRedirect("/admin/home");
                        } else {
                            response.sendRedirect("/user/home");
                        }
                        
                    })
                    .failureHandler((request, response, exception) -> {
                        System.out.println("Login Failed: " + exception.getMessage()); // Logging
                        response.sendRedirect("/login?error"); // Redirect with error param
                    })
                    .permitAll()
                )
 
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
           .exceptionHandling(ex -> ex
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    System.out.println("Access Denied: " + accessDeniedException.getMessage()); // Logging
                    response.sendRedirect("/403"); // Redirect to custom 403 page
                })
                .authenticationEntryPoint((request, response, authException) -> {
                    System.out.println("Unauthorized Access: " + authException.getMessage()); // Logging
                    response.sendRedirect("/login?unauthorized"); // Redirect to login
                })
            );

        return http.build();
    }

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)throws Exception{
	
		return authenticationConfiguration.getAuthenticationManager();
	}
	
	@Bean
	public AuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider authProvider= new DaoAuthenticationProvider();
		authProvider.setUserDetailsService(userDetailsService());
		authProvider.setPasswordEncoder(passwordEncoder());
		return authProvider;
	}
}















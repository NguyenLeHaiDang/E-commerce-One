/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Application.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 *
 * @author ADMIN
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

    http
        .csrf(csrf -> csrf.disable())

        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/login.html", "/css/**", "/js/**", "/assets/**", "/oauth2/**").permitAll()
            .anyRequest().authenticated()
        )

        .formLogin(form -> form
    .loginPage("/login")
    .loginProcessingUrl("/login")
    .defaultSuccessUrl("/index.html", true)
    .permitAll()
)
.oauth2Login(oauth -> oauth
    .loginPage("/login")
    .defaultSuccessUrl("/index.html", true)
)

        .logout(logout -> logout
            .logoutSuccessUrl("/login.html?logout")
            .permitAll()
        );

    return http.build();
}
@Bean
public UserDetailsService users() {
    UserDetails user = User
        .withDefaultPasswordEncoder()
        .username("admin")
        .password("123")
        .roles("USER")
        .build();

    return new InMemoryUserDetailsManager(user);
}
        
}

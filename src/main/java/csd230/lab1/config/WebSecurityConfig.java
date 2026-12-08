package csd230.lab1.config;

import csd230.lab1.auth.JwtAuthorizationFilter;
import csd230.lab1.services.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;


@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthorizationFilter jwtAuthorizationFilter;
    private final Environment environment;


    public WebSecurityConfig(CustomUserDetailsService userDetailsService,
                             JwtAuthorizationFilter jwtAuthorizationFilter,
                             Environment environment
    ) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthorizationFilter = jwtAuthorizationFilter;
        this.environment = environment;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration)
            throws Exception {

        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        boolean render =
                environment.acceptsProfiles(Profiles.of("render"));

        http


                .authorizeHttpRequests(requests -> requests

                        .requestMatchers(
                                HttpMethod.GET,
                                "/index.html",
                                "/favicon.svg",
                                "/icons.svg",
                                "/assets/**"
                        ).permitAll()

                        .requestMatchers(
                                "/h2-console/**",
                                "/login",
                                "/css/**",
                                "/js/**",
                                "/error",
                                "/register"
                        ).permitAll()

                        .requestMatchers(
                                "/v3/api-docs",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs.yaml"
                        ).permitAll()

                        .requestMatchers(
                                "/api/rest/auth/**"
                        ).permitAll()

                        .requestMatchers(
                                "/books/add",
                                "/books/edit/**",
                                "/books/delete/**"
                        ).hasRole("ADMIN")

                        //.requestMatchers(
                                //HttpMethod.GET,
                              //  "/api/rest/**"
                        //).hasAnyRole("USER","ADMIN")

                        // .requestMatchers("/api/rest/**").permitAll()
                        // .requestMatchers("/api/rest/**")
                       // .hasRole("ADMIN")


                                // Current-user cart endpoints
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/rest/carts/mine"
                                ).hasAnyRole("USER", "ADMIN")

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/rest/carts/mine/products/*"
                                ).hasAnyRole("USER", "ADMIN")

                                .requestMatchers(
                                        HttpMethod.DELETE,
                                        "/api/rest/carts/mine/products/*"
                                ).hasAnyRole("USER", "ADMIN")

                                // Administrative cart endpoints
                                .requestMatchers(
                                        "/api/rest/carts",
                                        "/api/rest/carts/**"
                                ).hasRole("ADMIN")

                        .requestMatchers(request ->
                                render
                                        && "GET".equals(request.getMethod())
                                        && (
                                        request.getRequestURI().equals("/api/rest/books")
                                                || request.getRequestURI().equals("/api/rest/magazines")
                                ))
                        .permitAll()

                                // Inventory reads
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/rest/**"
                                ).hasAnyRole("USER", "ADMIN")

                                // Inventory writes
                                .requestMatchers(
                                        "/api/rest/**"
                                ).hasRole("ADMIN")

                        // Allow public access to registration page
                        .anyRequest().authenticated()

                )

        .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, authException) -> {
                    if (request.getRequestURI().startsWith("/api/rest/")) {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    } else {
                        response.sendRedirect("/login");
                    }
                }))

                .addFilterBefore(
                        jwtAuthorizationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/books", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );


        if (!render) {
            http.headers(headers -> headers.frameOptions(frame -> frame.disable())); }
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**","/api/rest/**"));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }


}

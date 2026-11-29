package cl.duoc.recetas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .formLogin(formLogin -> formLogin.disable())
                .httpBasic(httpBasicAuth -> httpBasicAuth.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setCharacterEncoding("UTF-8");
                            response.setContentType("application/json");
                            response.getWriter().write(
                                    "{\"status\":401,\"error\":\"Unauthorized\",\"mensaje\":\"Token ausente o inválido\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setCharacterEncoding("UTF-8");
                            response.setContentType("application/json");
                            response.getWriter().write(
                                    "{\"status\":403,\"error\":\"Forbidden\",\"mensaje\":\"No tiene permisos para esta operación\"}");
                        })
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/publico/**",
                                "/actuator/health",
                                "/swagger-ui/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/recetas/**").hasAnyRole("MEDICO", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/recetas/**").hasAnyRole("MEDICO", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/recetas/**").hasAnyRole("MEDICO", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/pacientes/**").hasAnyRole("MEDICO", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/pacientes/**").hasAnyRole("MEDICO", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/pacientes/**").hasAnyRole("MEDICO", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/sucursales/**").hasAnyRole("MEDICO", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/sucursales/**").hasAnyRole("MEDICO", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/sucursales/**").hasAnyRole("MEDICO", "ADMIN")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

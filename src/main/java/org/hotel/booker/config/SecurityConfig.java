package org.hotel.booker.config;

import org.hotel.booker.security.CustomUserDetailsService;
import org.hotel.booker.security.JwtAuthenticationFilter;
import org.hotel.booker.security.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    // Внедряем зависимости через конструктор
    public SecurityConfig(JwtService jwtService, CustomUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        JwtAuthenticationFilter jwtAuthFilter = new JwtAuthenticationFilter(jwtService, userDetailsService);
        http
                // Отключаем CSRF защиту (для REST API она не нужна)
                .csrf(AbstractHttpConfigurer::disable)
                // Настраиваем управление сессиями: STATELESS = не используем сессии
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Настраиваем правила доступа
                .authorizeHttpRequests(auth -> auth
                        // Разрешаем всем доступ к эндпоинтам аутентификации
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/v1/bookings/**").authenticated()
                        .requestMatchers("/api/v1/hotels/*/room-types/*/availability").hasRole("ADMIN")
                        .requestMatchers("/api/v1/hotels/*/room-types/*/availability/check").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/hotels/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/hotels/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/hotels/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/hotels/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/hotels/*/rooms").permitAll() // Просмотр для всех
                        .requestMatchers(HttpMethod.GET, "/api/v1/hotels/*/rooms/*").permitAll() // Просмотр конкретной комнаты
                        .requestMatchers(HttpMethod.POST, "/api/v1/hotels/*/rooms").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/hotels/*/rooms/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/hotels/*/rooms/*").hasRole("ADMIN")
                        // Все остальные запросы требуют аутентификации
                        .anyRequest().authenticated()
                )
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)) // ← ДОБАВЬ ЭТУ СТРОЧКУ
                )
                // Добавляем наш JWT-фильтр ДО стандартного фильтра аутентификации
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Бин AuthenticationManager (понадобится для эндпоинта логина)
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}

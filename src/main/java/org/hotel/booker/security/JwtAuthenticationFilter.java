package org.hotel.booker.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 1. Получаем заголовок Authorization
        SecurityContextHolder.clearContext();
        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response); // Пропускаем запрос дальше
            return;
        }

        // 2. Извлекаем JWT токен (убираем "Bearer " из начала строки)
        final String jwt = authHeader.substring(7);

        // 3. Извлекаем username из токена
        final String username = jwtService.extractUsername(jwt);

        // 4. Если username извлечен и пользователь еще не аутентифицирован в текущем контексте
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // 5. Загружаем UserDetails из базы
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            // 6. Проверяем валидность токена
            if (jwtService.isTokenValid(jwt, userDetails)) {
                // 7. Создаем объект аутентификации
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null, // credentials (пароль не нужен)
                        userDetails.getAuthorities() // роли пользователя
                );

                // 8. Добавляем детали запроса
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 9. Сохраняем аутентификацию в контексте Security
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}

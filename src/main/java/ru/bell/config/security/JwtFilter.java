package ru.bell.config.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        // 1. Получаем заголовок Authorization
        String authHeader = request.getHeader("Authorization");

        // 2. Проверяем, что это JWT токен (начинается с "Bearer ")
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // Убираем "Bearer "

            try {
                // 3. Извлекаем username из токена (и автоматически проверяем его валидность)
                String username = jwtUtil.extractUsername(token);

                // 4. Если пользователь еще не аутентифицирован в текущем запросе
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                    // 5. Загружаем данные пользователя из хранилища (тут из Memory)
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    // 6. Создаем объект аутентификации для Spring Security
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null, // пароль = null для JWT
                                    userDetails.getAuthorities()
                            );

                    // 7. Добавляем детали запроса (IP, сессия и т.д.)
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // 8. Сохраняем аутентификацию в контекст безопасности
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }


            } catch (ExpiredJwtException e) {
                // Токен просрочен
                response.setStatus(401);
                response.getWriter().write("{\"error\": \"Token expired\"}");
                logger.debug("Expired JWT token: " + e.getMessage());
                return;

            } catch (JwtException | IllegalArgumentException e) {
                // Невалидный токен
                response.setStatus(401);
                response.getWriter().write("{\"error\": \"Invalid token\"}");
                logger.debug("Invalid JWT token: " + e.getMessage());
                return;

            }
        }

        // 9. Передаем запрос дальше по цепочке фильтров
        chain.doFilter(request, response);
    }
}

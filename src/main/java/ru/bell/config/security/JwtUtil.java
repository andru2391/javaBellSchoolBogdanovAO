package ru.bell.config.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    // Секретный ключ для подписи токенов (генерируется автоматически)
    private final SecretKey secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    // Время жизни токена 10 часов
    private final long expiration = (1000 * 60 * 60) * 10;


     // Генерирует JWT токен для пользователя

    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)                    // Кому выдан токен
                .setIssuedAt(new Date())                 // Когда выдан
                .setExpiration(new Date(System.currentTimeMillis() + expiration)) // Когда истекает
                .signWith(secretKey)                     // Подписываем секретным ключом
                .compact();                              // Превращаем в строку
    }


     // Извлекает логин пользователя из токена

    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)                // Ключ для проверки подписи
                .build()
                .parseClaimsJws(token)                   // Сначала проверяем структуру токена,
                                                         // потом декодирование payload, парсинг в json, проверка срока действия и проверка хэшированной подписи
                .getBody()                               // Получаем данные
                .getSubject();                           // Извлекаем логин
    }

}

package com.ecommerce.service;

import com.ecommerce.model.User;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Minimal token-based session store, kept in memory.
 * On login/register we mint a UUID token and remember which user it belongs
 * to. The frontend stores this token (in localStorage) and sends it back on
 * the "Authorization" header for anything that needs to know who's logged in
 * (placing an order, admin product management, etc).
 *
 * In a production app this would be replaced with JWTs or Spring Security
 * sessions, but this is enough to demonstrate a real authenticated flow.
 */
@Service
public class SessionService {

    private final Map<String, Long> tokenToUserId = new ConcurrentHashMap<>();

    public String createSession(User user) {
        String token = UUID.randomUUID().toString();
        tokenToUserId.put(token, user.getId());
        return token;
    }

    public Long getUserId(String token) {
        return tokenToUserId.get(token);
    }

    public void invalidate(String token) {
        tokenToUserId.remove(token);
    }
}

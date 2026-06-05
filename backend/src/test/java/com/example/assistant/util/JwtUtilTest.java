package com.example.assistant.util;

import com.example.assistant.config.JwtProperties;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JwtUtilTest {

    @BeforeEach
    void setUp() {
        new JwtUtil(new JwtProperties());
    }

    @Test
    void tokenShouldContainUserIdAndUsername() {
        String token = JwtUtil.generateToken(1001L, "tester");
        Claims claims = JwtUtil.parseToken(token);
        assertEquals("1001", claims.getSubject());
        assertEquals("tester", claims.get("username"));
        assertEquals(1001L, JwtUtil.getUserId(token));
    }
}

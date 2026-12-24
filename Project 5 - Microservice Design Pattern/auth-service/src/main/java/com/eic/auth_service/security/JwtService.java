package com.eic.auth_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService
{
    private final SecretKey secretKey;
    private final long expirationMs;
    private static final String ISSUER = "EINFOCHIPS";
    //
    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-ms}") Long expirationMs)
    {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        // returns a cryptographic key which will be used to generate the JWT
        this.expirationMs = expirationMs;
    }
    //
    public String generateToken(String username, String role)
    {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuer(ISSUER)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(secretKey)
                // text = encodedHEADER.encodedPAYLOAD (BASE64)
                // signature = HMAC-SHA256(text, SECRET_KEY)
                .compact();
        // compact () assembles the final string: encdedHeader.encodedPayload.encodedSignature (JWT = HEADER . PAYLOAD . SIGNATURE)
    }
}

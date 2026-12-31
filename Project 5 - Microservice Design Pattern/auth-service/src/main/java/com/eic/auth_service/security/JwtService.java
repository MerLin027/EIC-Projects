package com.eic.auth_service.security;

import com.eic.auth_service.constants.AppConstants;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

import static com.eic.auth_service.constants.AppConstants.ROLE_CLAIM;

/**
 * Creates the signed JWTs handed out at login.
 * The other services verify them on their own, so they must use the same secret and issuer.
 */
@Service
public class JwtService
{
    private final SecretKey secretKey;
    private final long expirationMs;
    private final String JWT_ISSUER;
    //
    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-ms}") Long expirationMs,
                      @Value("${token.issuer}") String JWT_ISSUER)
    {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        // returns a cryptographic key which will be used to generate the JWT
        this.expirationMs = expirationMs;
        this.JWT_ISSUER = JWT_ISSUER;
    }
    //
    /**
     * Builds a signed token that expires after {@code jwt.expiration-ms}.
     *
     * @param username the user's email, stored as the token's subject
     * @param role     role name without the {@code ROLE_} prefix, e.g. "ADMIN"
     */
    public String generateToken(String username, String role)
    {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(username)
                .claim(ROLE_CLAIM, role)
                .issuer(JWT_ISSUER)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(secretKey)
                // text = encodedHEADER.encodedPAYLOAD (BASE64)
                // signature = HMAC-SHA256(text, SECRET_KEY)
                .compact();
        // compact () assembles the final string: encdedHeader.encodedPayload.encodedSignature (JWT = HEADER . PAYLOAD . SIGNATURE)
    }
}

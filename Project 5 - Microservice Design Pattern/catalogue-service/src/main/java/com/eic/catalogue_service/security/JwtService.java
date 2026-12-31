package com.eic.catalogue_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

/**
 * Verifies JWTs issued by the auth service. The secret and issuer must match the ones used there.
 */
@Service
public class JwtService
{
    private final SecretKey secretKey;
    private final String JWT_ISSUER;
    //
    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${token.issuer}") String JWT_ISSUER)
    {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        // returns a cryptographic key which will be used to generate the JWT
        this.JWT_ISSUER = JWT_ISSUER;
    }
    //
    /**
     * Verifies the token's signature, issuer and expiry, then returns its claims.
     *
     * @throws JwtException if the token is expired, malformed, or not signed by us
     */
    public Claims extractAllClaims(String token) throws JwtException
    {
        // This method asks JJWT to parse the token, verify its signature, check its expiration and THEN extract its
        // claims. Only then, the username is extracted from the subject claim

        return Jwts.parser()
                // Component that reads the incoming JWT
                .verifyWith(secretKey) // Configures the verification key
                .requireIssuer(JWT_ISSUER) // Configures the ISSUER
                .build()
                // Builds the configured parser
                .parseSignedClaims(token)
                // Parses the JWT - verifies its signature and validates it
                // Verifies the signature - reads header and payload, reconstructs original data, uses secret key to
                // calculate expected key, compares the expected signature to the incoming signature in the token
                // If the signatures do not match OR if the token is malformed, parsing fails with JwtException
                // If the token is null or empty, parsing fails with IllegalArgumentException
                // Validates claims - checks registered claims such as expiration
                // An expired token causes an ExpiredJwtException which is a type of JwtException
                // DOES NOT AUTHENTICATE AGAINST THE DB
                .getPayload(); // Once parsing succeeds, it retrieves JWT's payload as a Claims object
    }
}

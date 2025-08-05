package com.springboot.services;

import com.springboot.configs.JwtConfig;
import com.springboot.dtos.UserDto;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

@Service
@AllArgsConstructor
public class JwtService {
    private final JwtConfig jwtConfig;

    public String generateAccessToken(UserDto user) {
        return generateToken(user, jwtConfig.getAccessTokenExpiration());
    }

    public String generateRefreshToken(UserDto user) {
        int tokenExpiration = 604800; // 7 days
        return generateToken(user, jwtConfig.getRefreshTokenExpiration());
    }

    private String generateToken(UserDto user, int tokenExpiration) {

        return Jwts.builder()
                // set subject part of the jwt payload
                .subject(user.getId().toString())

                // set claims for the jwt payload
                .claims(Map.of(
                        "email", user.getEmail(),
                        "name", user.getName(),
                        "role", user.getRole()))

                // set date of creation of jwt
                .issuedAt(new Date())

                // set expiration date of jwt
                .expiration(new Date(System.currentTimeMillis() + 1000 * tokenExpiration))

                // generate a signature using the hmacSha256 algorithm with the secret key
                .signWith(jwtConfig.getSecretKey())

                // build the jwt and serialize it to a compact, URL-safe string
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            var claims = getClaims(token);
            return claims.getExpiration().after(new Date());
        }
        catch (JwtException e) {
            return false;
        }
    }

    private Claims getClaims(String token) {
        return // build a parser that can verify the signature of the jwt
                Jwts.parser()
                        // set the verifier algorithm to verify the signature with the secret key
                        .verifyWith(jwtConfig.getSecretKey())

                        // build the parser object
                        .build()

                        // parse the jwt and return the claims
                        .parseSignedClaims(token)

                        // get the claims from the parsed jwt
                        .getPayload();
    }

    public Long getUserIdFromToken(String token) {
        return Long.valueOf(getClaims(token).getSubject());
    }
}

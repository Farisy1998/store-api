package com.springboot.services;

import com.springboot.configs.JwtConfig;
import com.springboot.dtos.UserDto;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@AllArgsConstructor
public class JwtService {
    private final JwtConfig jwtConfig;

    public Jwt generateAccessToken(UserDto user) {
        return generateToken(user, jwtConfig.getAccessTokenExpiration());
    }

    public Jwt generateRefreshToken(UserDto user) {
        return generateToken(user, jwtConfig.getRefreshTokenExpiration());
    }

    private Jwt generateToken(UserDto user, long tokenExpiration) {
        var claims = Jwts.claims()
                // set subject part of the jwt payload
                .subject(user.getId().toString())

                // set claims for the jwt payload
                .add("email", user.getEmail())
                .add("name", user.getName())
                .add("role", user.getRole())

                // set date of creation of jwt
                .issuedAt(new Date())

                // set expiration date of jwt
                .expiration(new Date(System.currentTimeMillis() + 1000 * tokenExpiration))

                .build();

        return new Jwt(claims, jwtConfig.getSecretKey());
    }

    public Jwt parseToken(String token) {
        try {
            var claims = getClaims(token);
            return new Jwt(claims, jwtConfig.getSecretKey());
        } catch (JwtException e) {
            return null;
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
}

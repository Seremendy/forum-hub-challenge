package com.morello.crud_forum.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.morello.crud_forum.auth.domain.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;

@Component
public class TokenService {

    private final String secret;
    private final long expirationMs;
    private final String issuer;

    public TokenService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expirationMs,
            @Value("${jwt.issuer:crud-forum}") String issuer) {
        this.secret = secret;
        this.expirationMs = expirationMs;
        this.issuer = issuer;
    }

    /** Gera token HS256 com subject=login, iat/exp e issuer configuráveis */
    public String gerarToken(Usuario usuario) {
        var now = Instant.now();
        var exp = now.plusMillis(expirationMs);
        var algorithm = Algorithm.HMAC256(secret);

        return JWT.create()
                .withIssuer(issuer)
                .withSubject(usuario.getUsername())
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(exp))
                .sign(algorithm);
    }

    /** Valida token e retorna o subject (login). Lança JWTVerificationException se inválido. */
    public String getSubject(String token) throws JWTVerificationException {
        var algorithm = Algorithm.HMAC256(secret);
        return JWT.require(algorithm)
                .withIssuer(issuer)
                .build()
                .verify(token)
                .getSubject();
    }
}

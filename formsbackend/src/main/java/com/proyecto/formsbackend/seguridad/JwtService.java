package com.proyecto.formsbackend.seguridad;

import com.proyecto.formsbackend.config.AppProperties;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

/** Genera y valida los tokens JWT firmados con HMAC-SHA. */
@Service
public class JwtService {

    private final SecretKey clave;
    private final long expiracionMinutos;

    public JwtService(AppProperties propiedades) {
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(propiedades.jwt().secreto()));
        this.expiracionMinutos = propiedades.jwt().expiracionMinutos();
    }

    public TokenGenerado generar(UsuarioAutenticado usuario) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plus(expiracionMinutos, ChronoUnit.MINUTES);
        String token = Jwts.builder()
                .subject(usuario.email())
                .claim("id", usuario.id())
                .claim("rol", usuario.rol().name())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(expira))
                .signWith(clave)
                .compact();
        return new TokenGenerado(token, expira);
    }

    /** Devuelve el correo del token, o vacío si el token es inválido o expiró. */
    public Optional<String> extraerEmail(String token) {
        try {
            return Optional.ofNullable(Jwts.parser()
                    .verifyWith(clave)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject());
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    public record TokenGenerado(String token, Instant expiraEn) {
    }
}

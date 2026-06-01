package nutellim.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;
import java.util.Optional;

public class DefaultJwtService implements JwtService {
    // Clave secreta estática de longitud suficiente (256 bits mínimo) para HS256
    private static final String SECRET_STRING = "esta_es_una_clave_secreta_super_segura_de_32_bytes_para_firmar_jwt";
    private final Key signingKey;
    
    // El token durará 24 horas
    private static final long EXPIRATION_TIME_MS = 24 * 60 * 60 * 1000L;

    public DefaultJwtService() {
        this.signingKey = Keys.hmacShaKeyFor(SECRET_STRING.getBytes());
    }

    @Override
    public String generateToken(String email) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + EXPIRATION_TIME_MS))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    @Override
    public Optional<String> validateTokenAndGetEmail(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(signingKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            
            // Jwts.parserBuilder() valida automáticamente la expiración y lanza una excepción si expiró,
            // pero hacemos una validación manual por redundancia defensiva.
            if (claims.getExpiration().before(new Date())) {
                return Optional.empty();
            }
            
            return Optional.ofNullable(claims.getSubject());
        } catch (Exception e) {
            // Ante cualquier token malformado, expirado o con firma incorrecta, fallamos silenciosamente
            return Optional.empty();
        }
    }
}

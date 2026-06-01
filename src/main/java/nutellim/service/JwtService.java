package nutellim.service;

import java.util.Optional;

public interface JwtService {
    String generateToken(String email);
    Optional<String> validateTokenAndGetEmail(String token);
}

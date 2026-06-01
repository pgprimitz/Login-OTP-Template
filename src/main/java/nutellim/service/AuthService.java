package nutellim.service;

import java.util.Optional;

public interface AuthService {
    void register(String email, String password);
    Optional<String> verifyOtpAndIssueJwt(String email, String code);
    Optional<String> login(String email, String password);
}

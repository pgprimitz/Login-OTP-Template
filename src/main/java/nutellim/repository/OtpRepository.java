package nutellim.repository;

import nutellim.domain.Otp;
import java.util.Optional;

public interface OtpRepository {
    Optional<Otp> findByEmail(String email);
    void save(Otp otp);
    void deleteByEmail(String email);
}

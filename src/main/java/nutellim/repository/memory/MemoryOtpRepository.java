package nutellim.repository.memory;

import nutellim.domain.Otp;
import nutellim.repository.OtpRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MemoryOtpRepository implements OtpRepository {
    private static final Map<String, Otp> store = new ConcurrentHashMap<>();

    @Override
    public Optional<Otp> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return Optional.ofNullable(store.get(email.toLowerCase().trim()));
    }

    @Override
    public void save(Otp otp) {
        if (otp != null && otp.getEmail() != null) {
            store.put(otp.getEmail().toLowerCase().trim(), otp);
        }
    }

    @Override
    public void deleteByEmail(String email) {
        if (email != null) {
            store.remove(email.toLowerCase().trim());
        }
    }
}

package nutellim.repository.memory;

import nutellim.domain.User;
import nutellim.repository.UserRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MemoryUserRepository implements UserRepository {
    private static final Map<String, User> store = new ConcurrentHashMap<>();

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return Optional.ofNullable(store.get(email.toLowerCase().trim()));
    }

    @Override
    public void save(User user) {
        if (user != null && user.getEmail() != null) {
            store.put(user.getEmail().toLowerCase().trim(), user);
        }
    }
}

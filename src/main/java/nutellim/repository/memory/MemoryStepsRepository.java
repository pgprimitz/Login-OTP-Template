package nutellim.repository.memory;

import nutellim.domain.DailyStep;
import nutellim.repository.StepsRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MemoryStepsRepository implements StepsRepository {
    private static final Map<String, DailyStep> store = new ConcurrentHashMap<>();

    @Override
    public List<DailyStep> findByEmail(String email) {
        List<DailyStep> result = new ArrayList<>();
        if (email == null) return result;

        String searchEmail = email.toLowerCase().trim();
        for (DailyStep step : store.values()) {
            if (searchEmail.equals(step.getEmail().toLowerCase().trim())) {
                result.add(step);
            }
        }
        // Ordenar por fecha (opcional pero muy útil)
        result.sort((a, b) -> a.getDate().compareTo(b.getDate()));
        return result;
    }

    @Override
    public Optional<DailyStep> findByEmailAndDate(String email, String date) {
        if (email == null || date == null) return Optional.empty();
        String key = email.toLowerCase().trim() + "#" + date.trim();
        return Optional.ofNullable(store.get(key));
    }

    @Override
    public void save(DailyStep dailyStep) {
        if (dailyStep != null && dailyStep.getEmail() != null && dailyStep.getDate() != null) {
            String key = dailyStep.getEmail().toLowerCase().trim() + "#" + dailyStep.getDate().trim();
            store.put(key, dailyStep);
        }
    }
}

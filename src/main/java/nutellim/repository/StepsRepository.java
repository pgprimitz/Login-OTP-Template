package nutellim.repository;

import nutellim.domain.DailyStep;
import java.util.List;
import java.util.Optional;

public interface StepsRepository {
    List<DailyStep> findByEmail(String email);
    Optional<DailyStep> findByEmailAndDate(String email, String date);
    void save(DailyStep dailyStep);
}

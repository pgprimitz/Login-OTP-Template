package nutellim.service;

import nutellim.domain.DailyStep;
import nutellim.domain.StepsSummary;
import nutellim.repository.StepsRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class DefaultStepsService implements StepsService {

    private final StepsRepository stepsRepository;

    public DefaultStepsService(StepsRepository stepsRepository) {
        this.stepsRepository = stepsRepository;
    }

    @Override
    public void logSteps(String email, String date, int steps, int approxTime) {
        if (steps < 0 || approxTime < 0) {
            throw new IllegalArgumentException("Los pasos y el tiempo aproximado no pueden ser negativos.");
        }

        // Buscar si ya existe un registro para esa fecha y usuario
        Optional<DailyStep> existing = stepsRepository.findByEmailAndDate(email, date);

        if (existing.isPresent()) {
            DailyStep stepRecord = existing.get();
            // Actualizamos los pasos y tiempo estimado para ese día
            stepRecord.setSteps(steps);
            stepRecord.setApproxTime(approxTime);
            stepsRepository.save(stepRecord);
        } else {
            // Creamos un nuevo registro diario
            String id = UUID.randomUUID().toString();
            DailyStep newRecord = new DailyStep(id, email, date, steps, approxTime);
            stepsRepository.save(newRecord);
        }
    }

    @Override
    public StepsSummary getSummary(String email) {
        List<DailyStep> history = stepsRepository.findByEmail(email);

        int totalSteps = 0;
        int targetAchievedDays = 0;

        for (DailyStep record : history) {
            totalSteps += record.getSteps();
            if (record.getSteps() >= 10000) {
                targetAchievedDays++;
            }
        }

        double averageSteps = history.isEmpty() ? 0.0 : (double) totalSteps / history.size();

        return new StepsSummary(totalSteps, averageSteps, targetAchievedDays, history);
    }
}

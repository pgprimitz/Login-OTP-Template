package nutellim.service;

import nutellim.domain.StepsSummary;

public interface StepsService {
    void logSteps(String email, String date, int steps, int approxTime);
    StepsSummary getSummary(String email);
}

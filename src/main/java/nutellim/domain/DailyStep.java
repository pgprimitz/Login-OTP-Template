package nutellim.domain;

public class DailyStep {
    private String id;
    private String email;
    private String date;
    private int steps;
    private int approxTime;

    public DailyStep(String id, String email, String date, int steps, int approxTime) {
        this.id = id;
        this.email = email;
        this.date = date;
        this.steps = steps;
        this.approxTime = approxTime;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getSteps() {
        return steps;
    }

    public void setSteps(int steps) {
        this.steps = steps;
    }

    public int getApproxTime() {
        return approxTime;
    }

    public void setApproxTime(int approxTime) {
        this.approxTime = approxTime;
    }
}

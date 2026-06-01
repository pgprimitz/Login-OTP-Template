package nutellim.service;

public interface EmailService {
    void sendOtp(String toEmail, String otpCode);
}

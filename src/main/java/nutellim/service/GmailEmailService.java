package nutellim.service;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

public class GmailEmailService implements EmailService {

    private final String senderEmail;
    private final String appPassword;

    public GmailEmailService(String senderEmail, String appPassword) {
        this.senderEmail = senderEmail;
        this.appPassword = appPassword;
    }

    @Override
    public void sendOtp(String toEmail, String otpCode) {
        if (senderEmail == null || senderEmail.trim().isEmpty() || appPassword == null || appPassword.trim().isEmpty()) {
            System.err.println("❌ [MAIL SERVICE] ERROR: Credenciales de emisor o contraseña de aplicacion vacias.");
            return;
        }

        // Configuración del servidor SMTP de Gmail en puerto 587 (con TLS obligatorio de Google)
        Properties prop = new Properties();
        prop.put("mail.smtp.host", "smtp.gmail.com");
        prop.put("mail.smtp.port", "587");
        prop.put("mail.smtp.auth", "true");
        prop.put("mail.smtp.starttls.enable", "true");

        // Crear sesión autenticada con tus credenciales
        Session session = Session.getInstance(prop, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, appPassword);
            }
        });

        try {
            // Construir el mensaje de correo
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("🔑 Tu codigo de verificacion OTP");

            // Cuerpo del correo con diseño HTML elegante
            String emailContent = "<div style='font-family: Arial, sans-serif; padding: 20px; border: 1px solid #eee; border-radius: 8px; max-width: 500px;'>"
                    + "<h2 style='color: #4A90E2;'>¡Hola de parte de Nutellim!</h2>"
                    + "<p>Estás intentando registrarte en StepTracker. Tu código de verificación OTP es el siguiente:</p>"
                    + "<div style='background-color: #f7f9fc; padding: 15px; text-align: center; border-radius: 6px; margin: 20px 0;'>"
                    + "  <span style='font-size: 32px; font-weight: bold; letter-spacing: 5px; color: #333; font-family: monospace;'>" + otpCode + "</span>"
                    + "</div>"
                    + "<p style='color: #666; font-size: 13px;'>⚠️ Este código tiene una vigencia de 5 minutos. No lo compartas con nadie.</p>"
                    + "<hr style='border: 0; border-top: 1px solid #eee; margin-top: 25px;'>"
                    + "<p style='color: #999; font-size: 11px;'>StepTracker App - Cátedra de Programación III (TUP)</p>"
                    + "</div>";

            message.setContent(emailContent, "text/html; charset=utf-8");

            // Enviar el correo de manera asíncrona en un hilo separado
            // Esto evita que la respuesta HTTP del Servlet se congele esperando el handshake SMTP (que tarda 1-2 segundos)
            new Thread(() -> {
                try {
                    Transport.send(message);
                    System.out.println("📬 [REAL MAIL] OTP enviado de forma exitosa a " + toEmail);
                } catch (MessagingException e) {
                    System.err.println("❌ [MAIL SERVICE] ERROR al enviar correo mediante SMTP: " + e.getMessage());
                }
            }).start();

        } catch (MessagingException e) {
            System.err.println("❌ [MAIL SERVICE] ERROR al estructurar el mensaje: " + e.getMessage());
        }
    }
}

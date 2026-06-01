package nutellim.service;

import nutellim.domain.Otp;
import nutellim.domain.User;
import nutellim.repository.OtpRepository;
import nutellim.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;
import java.util.Random;
import java.util.UUID;

public class DefaultAuthService implements AuthService {

    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final Random random = new Random();

    // 5 minutos de expiración para el código OTP
    private static final long OTP_EXPIRATION_TIME_MS = 5 * 60 * 1000L;

    public DefaultAuthService(UserRepository userRepository, OtpRepository otpRepository, JwtService jwtService, EmailService emailService) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

    @Override
    public void register(String email, String password) {
        // 1. Validar si el usuario ya existe
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("El email ya se encuentra registrado.");
        }

        // 2. Hashear la contraseña usando BCrypt
        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());

        // 3. Crear el usuario en estado PENDING
        String userId = UUID.randomUUID().toString();
        User user = new User(userId, email, passwordHash, "PENDING");
        userRepository.save(user);

        // 4. Generar el código OTP (6 dígitos numéricos)
        String otpCode = String.format("%06d", random.nextInt(1000000));
        long expiresAt = System.currentTimeMillis() + OTP_EXPIRATION_TIME_MS;

        Otp otp = new Otp(email, otpCode, expiresAt);
        otpRepository.save(otp);

        // 5. Enviar el código OTP a través del servicio de emails inyectado
        System.out.println("📬 [AUTH SERVICE] Registrando usuario " + email + ". Gatillando servicio de envio de OTP...");
        emailService.sendOtp(email, otpCode);
    }

    @Override
    public Optional<String> verifyOtpAndIssueJwt(String email, String code) {
        // 1. Buscar si existe un OTP para este correo
        Optional<Otp> optionalOtp = otpRepository.findByEmail(email);
        if (!optionalOtp.isPresent()) {
            return Optional.empty();
        }

        Otp otp = optionalOtp.get();

        // 2. Validar que el código coincida y no esté expirado
        if (!otp.getCode().equals(code) || otp.isExpired()) {
            return Optional.empty();
        }

        // 3. Buscar el usuario correspondiente
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (!optionalUser.isPresent()) {
            return Optional.empty();
        }

        User user = optionalUser.get();

        // 4. Activar el usuario
        user.setStatus("ACTIVE");
        userRepository.save(user);

        // 5. Invalidar el OTP para evitar que sea reutilizado
        otpRepository.deleteByEmail(email);

        // 6. Generar y retornar el token JWT
        String jwt = jwtService.generateToken(email);
        return Optional.of(jwt);
    }

    @Override
    public Optional<String> login(String email, String password) {
        // 1. Buscar al usuario por correo
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (!userOpt.isPresent()) {
            return Optional.empty(); // Usuario no encontrado
        }

        User user = userOpt.get();

        // 2. Validar contraseña usando BCrypt
        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            return Optional.empty(); // Contraseña incorrecta
        }

        // 3. Validar si la cuenta ya está activada
        if ("PENDING".equals(user.getStatus())) {
            throw new IllegalStateException("La cuenta aun no esta verificada. Registrate nuevamente para generar un codigo OTP de activacion.");
        }

        // 4. Emitir el JWT directamente
        String jwt = jwtService.generateToken(email);
        return Optional.of(jwt);
    }
}

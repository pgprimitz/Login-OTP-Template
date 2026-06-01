package nutellim.service;

import junit.framework.TestCase;
import nutellim.domain.Otp;
import nutellim.domain.User;
import nutellim.repository.memory.MemoryOtpRepository;
import nutellim.repository.memory.MemoryUserRepository;

import java.util.Optional;

public class AuthServiceTest extends TestCase {

    private MemoryUserRepository userRepository;
    private MemoryOtpRepository otpRepository;
    private JwtService jwtService;
    private AuthService authService;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        // Inicializamos los mocks/repos en memoria limpios para cada test
        this.userRepository = new MemoryUserRepository();
        this.otpRepository = new MemoryOtpRepository();
        this.jwtService = new DefaultJwtService();
        
        // Inyectamos un Stub / Mock inline anónimo para EmailService offline
        EmailService emailServiceStub = new EmailService() {
            @Override
            public void sendOtp(String toEmail, String otpCode) {
                System.out.println("🧪 [TEST OFFLINE STUB] Capturando OTP " + otpCode + " para " + toEmail);
            }
        };
        
        this.authService = new DefaultAuthService(userRepository, otpRepository, jwtService, emailServiceStub);
    }

    public void testRegisterSuccess() {
        String email = "alumno@tup.edu.ar";
        String password = "passwordSegura123";

        authService.register(email, password);

        // 1. Validar que el usuario fue guardado correctamente
        Optional<User> userOpt = userRepository.findByEmail(email);
        assertTrue("El usuario deberia haberse registrado y guardado", userOpt.isPresent());
        
        // 2. Validar que el estado inicial del usuario es PENDING
        assertEquals("El estado inicial de registro debe ser PENDING", "PENDING", userOpt.get().getStatus());

        // 3. Validar que el OTP se guardo en el repositorio
        Optional<Otp> otpOpt = otpRepository.findByEmail(email);
        assertTrue("Deberia haberse guardado un codigo OTP para el email", otpOpt.isPresent());
        assertEquals("El codigo OTP debe ser de 6 digitos", 6, otpOpt.get().getCode().length());
    }

    public void testRegisterDuplicateEmailThrowsException() {
        String email = "duplicado@tup.edu.ar";
        authService.register(email, "password123");

        try {
            authService.register(email, "otraPassword");
            fail("Deberia haber lanzado una excepcion IllegalArgumentException al registrar un email duplicado.");
        } catch (IllegalArgumentException e) {
            // Exito: se lanzo la excepcion esperada con el mensaje correcto
            assertEquals("El email ya se encuentra registrado.", e.getMessage());
        }
    }

    public void testVerifyOtpSuccess() {
        String email = "exito@tup.edu.ar";
        authService.register(email, "password123");

        // Recuperamos el codigo OTP que se autogenero en memoria
        String generatedOtp = otpRepository.findByEmail(email).get().getCode();

        // Validamos el OTP
        Optional<String> tokenOpt = authService.verifyOtpAndIssueJwt(email, generatedOtp);
        assertTrue("Deberia retornar el JWT firmado si el OTP es correcto", tokenOpt.isPresent());
        assertTrue("El token JWT no puede estar vacio", tokenOpt.get().length() > 0);

        // Validamos que el estado del usuario cambio a ACTIVE
        assertEquals("El estado del usuario debe pasar a ACTIVE despues de validar el OTP", "ACTIVE", userRepository.findByEmail(email).get().getStatus());

        // Validamos que el OTP ya no existe en el repositorio (fue consumido)
        assertFalse("El OTP debe ser eliminado post-uso para evitar reutilizaciones", otpRepository.findByEmail(email).isPresent());
    }

    public void testVerifyOtpExpiredFails() {
        String email = "expirado@tup.edu.ar";
        authService.register(email, "password123");

        // Recuperamos el OTP y forzamos su expiracion (seteando expiresAt en el pasado)
        Otp otp = otpRepository.findByEmail(email).get();
        otp.setExpiresAt(System.currentTimeMillis() - 1000); // Expiro hace 1 segundo
        otpRepository.save(otp);

        // Intentamos verificar con el codigo correcto pero ya expirado
        Optional<String> tokenOpt = authService.verifyOtpAndIssueJwt(email, otp.getCode());
        assertFalse("No deberia emitirse un JWT si el OTP ya expiro", tokenOpt.isPresent());

        // El usuario debe seguir en PENDING
        assertEquals("El estado del usuario debe permanecer en PENDING", "PENDING", userRepository.findByEmail(email).get().getStatus());
    }

    public void testVerifyOtpWrongCodeFails() {
        String email = "incorrecto@tup.edu.ar";
        authService.register(email, "password123");

        // Intentamos verificar con un codigo OTP incorrecto
        Optional<String> tokenOpt = authService.verifyOtpAndIssueJwt(email, "999999");
        assertFalse("No deberia emitirse un JWT si el OTP es incorrecto", tokenOpt.isPresent());

        // El usuario debe seguir en PENDING
        assertEquals("El estado del usuario debe permanecer en PENDING", "PENDING", userRepository.findByEmail(email).get().getStatus());
    }
}

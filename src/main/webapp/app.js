/**
 * Frontend Interactivo - StepTracker App
 */

// 1. Deducir context path dinámicamente para soportar tanto Tomcat /LoginTest/ como root /
const getContextPath = () => {
    const path = window.location.pathname;
    const firstSlashIdx = path.indexOf('/', 1);
    if (firstSlashIdx === -1) return "";
    const context = path.substring(0, firstSlashIdx);
    // Excluir archivos o endpoints accidentales en la URL
    if (context.includes('.') || context.startsWith('/api') || context.startsWith('/index')) {
        return "";
    }
    return context;
};

const API_BASE = getContextPath();
let currentEmail = "";

// 2. Elementos del DOM
const alertEl = document.getElementById("alert");
const registerScreen = document.getElementById("register-screen");
const verifyScreen = document.getElementById("verify-screen");
const dashboardScreen = document.getElementById("dashboard-screen");

const regForm = document.getElementById("reg-form");
const verifyForm = document.getElementById("verify-form");
const stepsForm = document.getElementById("steps-form");

const otpInputs = document.querySelectorAll(".otp-input");
const btnReg = document.getElementById("btn-reg");
const btnVerify = document.getElementById("btn-verify");
const btnSteps = document.getElementById("btn-steps");
const btnLogout = document.getElementById("btn-logout");

// Stats del Dashboard
const statTotal = document.getElementById("stat-total");
const statAvg = document.getElementById("stat-avg");
const statDays = document.getElementById("stat-days");
const historyList = document.getElementById("history-list");

// 3. Inicialización al cargar la página
document.addEventListener("DOMContentLoaded", () => {
    // Configurar la fecha actual por defecto en el selector
    const today = new Date().toISOString().split('T')[0];
    document.getElementById("step-date").value = today;

    // Configurar inputs de OTP para que salten automáticamente de uno a otro
    setupOtpInputs();

    // Comprobar si ya existe una sesión JWT válida en el navegador
    const jwt = localStorage.getItem("jwt_token");
    if (jwt) {
        showScreen("dashboard");
        fetchDashboardData();
    } else {
        showScreen("register");
    }
});

// Navegación fluida de pantallas
function showScreen(screenName) {
    document.querySelectorAll(".screen").forEach(s => s.classList.remove("active"));
    showAlert("", ""); // Limpiar alertas anteriores

    if (screenName === "register") {
        registerScreen.classList.add("active");
    } else if (screenName === "verify") {
        verifyScreen.classList.add("active");
        otpInputs[0].focus();
    } else if (screenName === "dashboard") {
        dashboardScreen.classList.add("active");
    }
}

// Configurar comportamiento para los inputs del código OTP
function setupOtpInputs() {
    otpInputs.forEach((input, index) => {
        input.addEventListener("input", (e) => {
            const val = e.target.value;
            // Solo permitir números
            e.target.value = val.replace(/[^0-9]/g, "");
            if (e.target.value.length === 1 && index < otpInputs.length - 1) {
                otpInputs[index + 1].focus();
            }
        });

        input.addEventListener("keydown", (e) => {
            if (e.key === "Backspace" && !e.target.value && index > 0) {
                otpInputs[index - 1].focus();
            }
        });
    });
}

// Alertas del sistema
function showAlert(message, type) {
    alertEl.className = "alert";
    alertEl.style.display = "none";
    if (message) {
        alertEl.classList.add(`alert-${type}`);
        alertEl.innerText = message;
        alertEl.style.display = "block";
    }
}

// Variable de control para alternar entre Registro y Login directo
let isLoginMode = false;

const toggleAuthMode = document.getElementById("toggle-auth-mode");
const regTitle = document.getElementById("reg-title");
const regSubtitle = document.getElementById("reg-subtitle");

toggleAuthMode.addEventListener("click", (e) => {
    e.preventDefault();
    isLoginMode = !isLoginMode;
    showAlert("", ""); // Limpiar alertas previas
    
    if (isLoginMode) {
        regTitle.innerText = "Iniciar Sesión 🏃";
        regSubtitle.innerText = "Ingresá tus credenciales registradas para acceder directamente a tu StepTracker.";
        btnReg.innerText = "Ingresar";
        toggleAuthMode.innerText = "¿No tenés cuenta? Registrate";
    } else {
        regTitle.innerText = "StepTracker 🏃";
        regSubtitle.innerText = "Creá tu cuenta de forma rápida y gratuita para comenzar a registrar tu actividad diaria.";
        btnReg.innerText = "Crear Cuenta";
        toggleAuthMode.innerText = "¿Ya tenés cuenta? Iniciar Sesión";
    }
});

// 4. API: Registrar / Iniciar Sesión de Usuario
regForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const email = document.getElementById("reg-email").value.trim();
    const password = document.getElementById("reg-password").value;

    setLoading(btnReg, true);
    showAlert("", "");

    if (isLoginMode) {
        // --- FLUJO DE INICIO DE SESIÓN DIRECTO ---
        try {
            const response = await fetch(`${API_BASE}/api/auth/login`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ email, password })
            });

            const data = await response.json();

            if (response.ok) {
                localStorage.setItem("jwt_token", data.token);
                showAlert("¡Sesión iniciada con éxito! Accediendo...", "success");
                setTimeout(() => {
                    showScreen("dashboard");
                    fetchDashboardData();
                }, 1000);
            } else {
                showAlert(data.error || "Credenciales incorrectas: Email o password invalidos.", "danger");
            }
        } catch (err) {
            showAlert("Error de conexion con el servidor backend.", "danger");
        } finally {
            setLoading(btnReg, false);
        }
    } else {
        // --- FLUJO DE REGISTRO CON DOBLE FACTOR OTP ---
        try {
            const response = await fetch(`${API_BASE}/api/auth/register`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ email, password })
            });

            const data = await response.json();

            if (response.ok) {
                currentEmail = email; // Guardar correo para el verify
                showAlert("¡Usuario creado! Revisa tu correo real (o consola si no lo configuraste).", "success");
                setTimeout(() => showScreen("verify"), 1500);
            } else {
                showAlert(data.error || "Error al registrar el usuario.", "danger");
            }
        } catch (err) {
            showAlert("Error de conexion con el servidor backend.", "danger");
        } finally {
            setLoading(btnReg, false);
        }
    }
});

// 5. API: Verificar OTP y Recibir JWT
verifyForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    
    // Unir los 6 inputs individuales en un único código OTP
    let otpCode = "";
    otpInputs.forEach(input => otpCode += input.value);

    if (otpCode.length < 6) {
        showAlert("Por favor ingresa los 6 digitos del codigo OTP.", "danger");
        return;
    }

    setLoading(btnVerify, true);
    showAlert("", "");

    try {
        const response = await fetch(`${API_BASE}/api/auth/verify`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email: currentEmail, code: otpCode })
        });

        const data = await response.json();

        if (response.ok) {
            localStorage.setItem("jwt_token", data.token);
            // Limpiar inputs OTP
            otpInputs.forEach(i => i.value = "");
            showAlert("¡Codigo verificado con exito! Accediendo...", "success");
            setTimeout(() => {
                showScreen("dashboard");
                fetchDashboardData();
            }, 1200);
        } else {
            showAlert(data.error || "Codigo OTP incorrecto, inexistente o expirado.", "danger");
        }
    } catch (err) {
        showAlert("Error de conexion al verificar el codigo OTP.", "danger");
    } finally {
        setLoading(btnVerify, false);
    }
});

// Volver al registro
document.getElementById("btn-back-to-register").addEventListener("click", (e) => {
    e.preventDefault();
    showScreen("register");
});

// 6. API: Obtener Reporte de Pasos (Dashboard)
async function fetchDashboardData() {
    const jwt = localStorage.getItem("jwt_token");
    if (!jwt) {
        logout();
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/api/steps`, {
            method: "GET",
            headers: {
                "Authorization": `Bearer ${jwt}`
            }
        });

        if (response.status === 401) {
            // Token expirado o inválido, desloguear
            logout();
            return;
        }

        const data = await response.json();

        if (response.ok) {
            // Renderizar contadores agregados
            statTotal.innerText = data.totalSteps.toLocaleString();
            statAvg.innerText = Math.round(data.averageSteps).toLocaleString();
            statDays.innerText = data.targetAchievedDays;

            // Renderizar historial de pasos
            renderHistory(data.history);
        } else {
            console.error("Error al obtener reporte: " + data.error);
        }
    } catch (err) {
        console.error("Error de conexion al obtener historial.");
    }
}

function renderHistory(list) {
    historyList.innerHTML = "";
    if (!list || list.length === 0) {
        historyList.innerHTML = "<div style='text-align: center; color: #88749a; font-size: 14px; padding: 20px 0;'>No hay registros para este usuario. ¡Comienza a caminar!</div>";
        return;
    }

    // Ordenar por fecha descendente
    list.sort((a, b) => b.date.localeCompare(a.date));

    list.forEach(item => {
        const achievedClass = item.steps >= 10000 ? "style='border-left: 4px solid #10b981;'" : "";
        const div = document.createElement("div");
        div.className = "history-item";
        div.innerHTML = `
            <div ${achievedClass}>
                <div class="history-date">${formatDate(item.date)}</div>
                <div class="history-time">⏳ ${item.approxTime} min</div>
            </div>
            <div class="history-steps">🏃 ${item.steps.toLocaleString()}</div>
        `;
        historyList.appendChild(div);
    });
}

function formatDate(dateStr) {
    // Convierte "2026-06-01" en un formato más amigable "01 de Jun."
    const parts = dateStr.split('-');
    if (parts.length !== 3) return dateStr;
    const months = ["Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"];
    const day = parseInt(parts[2], 10);
    const month = months[parseInt(parts[1], 10) - 1];
    return `${day} de ${month}.`;
}

// 7. API: Registrar Actividad de Pasos
stepsForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const date = document.getElementById("step-date").value;
    const steps = parseInt(document.getElementById("step-count").value, 10);
    const approxTime = parseInt(document.getElementById("step-time").value, 10);

    const jwt = localStorage.getItem("jwt_token");
    if (!jwt) {
        logout();
        return;
    }

    setLoading(btnSteps, true);
    showAlert("", "");

    try {
        const response = await fetch(`${API_BASE}/api/steps`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${jwt}`
            },
            body: JSON.stringify({ date, steps, approxTime })
        });

        const data = await response.json();

        if (response.ok) {
            showAlert("¡Pasos registrados con éxito!", "success");
            // Limpiar inputs numéricos
            document.getElementById("step-count").value = "";
            document.getElementById("step-time").value = "";
            // Refrescar Dashboard
            await fetchDashboardData();
        } else {
            showAlert(data.error || "Error al registrar pasos.", "danger");
        }
    } catch (err) {
        showAlert("Error de conexion al guardar la actividad.", "danger");
    } finally {
        setLoading(btnSteps, false);
    }
});

// 8. Logout
btnLogout.addEventListener("click", (e) => {
    e.preventDefault();
    logout();
});

function logout() {
    localStorage.removeItem("jwt_token");
    currentEmail = "";
    document.getElementById("reg-email").value = "";
    document.getElementById("reg-password").value = "";
    showScreen("register");
}

// Helpers
function setLoading(button, isLoading) {
    if (isLoading) {
        button.disabled = true;
        const spinner = document.createElement("span");
        spinner.className = "spinner";
        button.dataset.originalText = button.innerHTML;
        button.innerHTML = "";
        button.appendChild(spinner);
    } else {
        button.disabled = false;
        if (button.dataset.originalText) {
            button.innerHTML = button.dataset.originalText;
        }
    }
}

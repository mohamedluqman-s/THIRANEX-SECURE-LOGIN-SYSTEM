document.addEventListener("DOMContentLoaded", function () {
    // Show / Hide Password toggles
    document.querySelectorAll("[data-toggle-password]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            const targetId = btn.getAttribute("data-toggle-password");
            const input = document.getElementById(targetId);
            if (!input) return;
            const isPassword = input.type === "password";
            input.type = isPassword ? "text" : "password";
            const icon = btn.querySelector("i");
            if (icon) {
                icon.className = isPassword ? "bi bi-eye-slash" : "bi bi-eye";
            }
            btn.setAttribute("aria-label", isPassword ? "Hide password" : "Show password");
        });
    });

    // Live Password Strength Meter
    const pwInput = document.querySelector("[data-password-strength]");
    const meterFill = document.getElementById("passwordStrengthFill");
    const meterText = document.getElementById("passwordStrengthText");

    if (pwInput && meterFill && meterText) {
        pwInput.addEventListener("input", function () {
            const val = pwInput.value || "";
            let score = 0;
            if (val.length >= 8) score++;
            if (/[A-Z]/.test(val)) score++;
            if (/[a-z]/.test(val)) score++;
            if (/[0-9]/.test(val)) score++;
            if (/[^A-Za-z0-9\s]/.test(val)) score++;

            const pct = (score / 5) * 100;
            meterFill.style.width = pct + "%";

            if (val.length === 0) {
                meterFill.style.backgroundColor = "#e2e8f0";
                meterText.textContent = "Min 8 chars, upper, lower, number & special char";
                meterText.className = "form-text text-muted";
            } else if (score <= 2) {
                meterFill.style.backgroundColor = "#dc2626";
                meterText.textContent = "Weak password";
                meterText.className = "form-text text-danger fw-semibold";
            } else if (score <= 4) {
                meterFill.style.backgroundColor = "#d97706";
                meterText.textContent = "Moderate password — add all required character types";
                meterText.className = "form-text text-warning fw-semibold";
            } else {
                meterFill.style.backgroundColor = "#059669";
                meterText.textContent = "Strong password";
                meterText.className = "form-text text-success fw-semibold";
            }
        });
    }

    // Confirm password live match indicator
    const confirmInput = document.getElementById("confirmPassword");
    if (pwInput && confirmInput) {
        const checkMatch = function () {
            if (!confirmInput.value) {
                confirmInput.setCustomValidity("");
                return;
            }
            if (confirmInput.value !== pwInput.value) {
                confirmInput.setCustomValidity("Passwords do not match");
            } else {
                confirmInput.setCustomValidity("");
            }
        };
        pwInput.addEventListener("input", checkMatch);
        confirmInput.addEventListener("input", checkMatch);
    }

    // Copy TOTP secret button
    const copyBtn = document.getElementById("copyTotpSecret");
    if (copyBtn) {
        copyBtn.addEventListener("click", function () {
            const secretEl = document.getElementById("totpSecretText");
            if (!secretEl) return;
            navigator.clipboard.writeText(secretEl.textContent.trim()).then(function () {
                copyBtn.innerHTML = '<i class="bi bi-check2 me-1"></i>Copied';
                setTimeout(function () {
                    copyBtn.innerHTML = '<i class="bi bi-clipboard me-1"></i>Copy Secret';
                }, 2000);
            });
        });
    }

    // Render TOTP QR Code if QRCode library & container exist
    const qrContainer = document.getElementById("totpQrCode");
    if (qrContainer && typeof QRCode !== "undefined") {
        const uri = qrContainer.getAttribute("data-otp-uri");
        if (uri) {
            new QRCode(qrContainer, {
                text: uri,
                width: 168,
                height: 168,
                colorDark: "#0b192e",
                colorLight: "#ffffff",
                correctLevel: QRCode.CorrectLevel.M
            });
        }
    }
});

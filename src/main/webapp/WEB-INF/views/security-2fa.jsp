<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Two-Factor Authentication" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<main class="container py-4 py-lg-5 flex-grow-1">
    <div class="row justify-content-center">
        <div class="col-md-8 col-lg-6">
            <div class="dash-card p-4">
                <div class="d-flex align-items-center justify-content-between mb-3">
                    <div>
                        <div class="text-primary fw-semibold small mb-1">
                            <i class="bi bi-phone-vibrate-fill me-1"></i> TOTP MULTI-FACTOR SECURITY
                        </div>
                        <h1 class="h4 fw-bold mb-0">Two-Factor Authentication</h1>
                    </div>
                    <c:choose>
                        <c:when test="${user.totpEnabled}">
                            <span class="security-badge badge-secure"><i class="bi bi-check-circle-fill"></i> Enabled</span>
                        </c:when>
                        <c:otherwise>
                            <span class="security-badge badge-warn"><i class="bi bi-dash-circle-fill"></i> Disabled</span>
                        </c:otherwise>
                    </c:choose>
                </div>

                <c:if test="${not empty error}">
                    <div class="alert alert-danger d-flex align-items-center gap-2 small" role="alert">
                        <i class="bi bi-exclamation-triangle-fill"></i>
                        <span><c:out value="${error}"/></span>
                    </div>
                </c:if>
                <c:if test="${not empty success}">
                    <div class="alert alert-success d-flex align-items-center gap-2 small" role="alert">
                        <i class="bi bi-check-circle-fill"></i>
                        <span><c:out value="${success}"/></span>
                    </div>
                </c:if>

                <c:choose>
                    <c:when test="${user.totpEnabled}">
                        <p class="text-muted small mb-4">
                            Your account is protected with RFC 6238 Time-Based One-Time Passwords (TOTP).
                            You will be prompted for a 6-digit code from your authenticator app at each sign-in.
                        </p>
                        <form method="post" action="${pageContext.request.contextPath}/security-2fa">
                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="action" value="disable">

                            <div class="mb-3">
                                <label for="currentPassword" class="form-label">Confirm Password to Disable 2FA</label>
                                <div class="input-group">
                                    <input type="password" class="form-control" id="currentPassword" name="currentPassword"
                                           autocomplete="current-password" required>
                                    <button class="btn btn-toggle-pw" type="button" data-toggle-password="currentPassword"
                                            aria-label="Show password">
                                        <i class="bi bi-eye"></i>
                                    </button>
                                </div>
                            </div>

                            <div class="d-flex gap-2">
                                <button type="submit" class="btn btn-danger flex-grow-1">
                                    <i class="bi bi-shield-x me-1"></i> Disable 2FA
                                </button>
                                <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline-secondary">
                                    Back
                                </a>
                            </div>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <p class="text-muted small mb-3">
                            Scan this QR code with Google Authenticator, Microsoft Authenticator, or Authy,
                            or enter the Base32 secret key manually.
                        </p>

                        <div class="d-flex flex-column align-items-center mb-3">
                            <div class="p-2 bg-white border rounded-3 mb-3">
                                <img src="<c:out value='${qrCodeDataUri}'/>"
                                     alt="Scan this QR code with Google Authenticator"
                                     width="200" height="200" class="d-block">
                            </div>
                            <div class="w-100">
                                <div class="secret-box mb-2" id="totpSecretText"><c:out value="${totpSecret}"/></div>
                                <button type="button" id="copyTotpSecret" class="btn btn-outline-secondary btn-sm w-100">
                                    <i class="bi bi-clipboard me-1"></i>Copy Secret
                                </button>
                            </div>
                        </div>

                        <form method="post" action="${pageContext.request.contextPath}/security-2fa">
                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="action" value="enable">

                            <div class="mb-3">
                                <label for="code" class="form-label">Enter 6-Digit Verification Code</label>
                                <input type="text" class="form-control text-center fw-bold" id="code" name="code"
                                       placeholder="000000" inputmode="numeric" pattern="[0-9]{6}"
                                       maxlength="6" autocomplete="one-time-code" required>
                            </div>

                            <div class="d-flex gap-2">
                                <button type="submit" class="btn btn-primary-secure flex-grow-1">
                                    <i class="bi bi-shield-check me-1"></i> Verify &amp; Enable 2FA
                                </button>
                                <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline-secondary">
                                    Back
                                </a>
                            </div>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

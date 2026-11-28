<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Two-Factor Verification" scope="request"/>
<c:set var="bodyClass" value="auth-bg" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<main class="auth-wrapper">
    <div class="auth-card">
        <div class="d-flex align-items-center gap-2 text-primary fw-semibold small mb-2">
            <i class="bi bi-phone-vibrate-fill"></i> TWO-FACTOR AUTHENTICATION
        </div>
        <h1 class="auth-title">Verify your identity</h1>
        <p class="auth-subtitle">Enter the 6-digit code from your authenticator app.</p>

        <c:if test="${not empty error}">
            <div class="alert alert-danger d-flex align-items-center gap-2 small" role="alert">
                <i class="bi bi-exclamation-triangle-fill"></i>
                <span><c:out value="${error}"/></span>
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/verify-2fa">
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">

            <div class="mb-4">
                <label for="code" class="form-label">6-Digit TOTP Code</label>
                <input type="text" class="form-control form-control-lg text-center fw-bold"
                       id="code" name="code" placeholder="000000" inputmode="numeric"
                       pattern="[0-9]{6}" maxlength="6" autocomplete="one-time-code" required autofocus>
            </div>

            <button type="submit" class="btn btn-primary-secure w-100">
                <i class="bi bi-shield-check me-1"></i> Verify &amp; Sign In
            </button>
        </form>

        <hr class="my-4">
        <p class="text-center small text-muted mb-0">
            <a href="${pageContext.request.contextPath}/login" class="text-decoration-none">
                &larr; Back to Sign In
            </a>
        </p>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

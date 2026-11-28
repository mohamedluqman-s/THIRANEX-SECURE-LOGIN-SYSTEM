<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Forgot Password" scope="request"/>
<c:set var="bodyClass" value="auth-bg" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<main class="auth-wrapper">
    <div class="auth-card">
        <div class="d-flex align-items-center gap-2 text-primary fw-semibold small mb-2">
            <i class="bi bi-key-fill"></i> ACCOUNT RECOVERY
        </div>
        <h1 class="auth-title">Reset your password</h1>
        <p class="auth-subtitle">Enter your registered email address to receive a single-use reset link.</p>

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
        <c:if test="${not empty devResetLink}">
            <div class="alert alert-warning small" role="alert">
                <div class="fw-bold mb-1"><i class="bi bi-tools me-1"></i>Development Mode Testing Link</div>
                <div class="mb-2">SMTP email delivery is not configured. Use this single-use link (expires in 15 mins):</div>
                <a href="<c:out value='${devResetLink}'/>" class="btn btn-sm btn-outline-dark w-100 text-truncate">
                    Open Password Reset Page
                </a>
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/forgot-password">
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">

            <div class="mb-4">
                <label for="email" class="form-label">Email Address</label>
                <input type="email" class="form-control" id="email" name="email"
                       placeholder="you@example.com" maxlength="150" required autofocus>
            </div>

            <button type="submit" class="btn btn-primary-secure w-100">
                <i class="bi bi-envelope-check me-1"></i> Request Reset Link
            </button>
        </form>

        <hr class="my-4">
        <p class="text-center small text-muted mb-0">
            Remembered your password?
            <a href="${pageContext.request.contextPath}/login" class="fw-semibold text-decoration-none">
                Back to Sign In
            </a>
        </p>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

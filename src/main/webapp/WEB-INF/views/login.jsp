<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Sign In" scope="request"/>
<c:set var="bodyClass" value="auth-bg" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<main class="auth-wrapper">
    <div class="auth-card">
        <div class="d-flex align-items-center gap-2 text-primary fw-semibold small mb-2">
            <i class="bi bi-shield-check"></i> ZERO-TRUST AUTHENTICATION
        </div>
        <h1 class="auth-title">Welcome back</h1>
        <p class="auth-subtitle">Sign in to your Thiranex SecureAuth account.</p>

        <c:if test="${param.registered == 'true'}">
            <div class="alert alert-success d-flex align-items-center gap-2 small" role="alert">
                <i class="bi bi-check-circle-fill"></i>
                <span>Account created successfully. You can now sign in.</span>
            </div>
        </c:if>
        <c:if test="${param.loggedOut == 'true'}">
            <div class="alert alert-info d-flex align-items-center gap-2 small" role="alert">
                <i class="bi bi-info-circle-fill"></i>
                <span>You have been securely logged out.</span>
            </div>
        </c:if>
        <c:if test="${param.expired == 'true'}">
            <div class="alert alert-warning d-flex align-items-center gap-2 small" role="alert">
                <i class="bi bi-clock-history"></i>
                <span>Your session expired. Please sign in again.</span>
            </div>
        </c:if>
        <c:if test="${param.reset == 'true'}">
            <div class="alert alert-success d-flex align-items-center gap-2 small" role="alert">
                <i class="bi bi-check-circle-fill"></i>
                <span>Password reset successful. Sign in with your new password.</span>
            </div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-danger d-flex align-items-center gap-2 small" role="alert">
                <i class="bi bi-exclamation-triangle-fill"></i>
                <span><c:out value="${error}"/></span>
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login" novalidate>
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">

            <div class="mb-3">
                <label for="identifier" class="form-label">Email or Username</label>
                <input type="text" class="form-control" id="identifier" name="identifier"
                       value="<c:out value='${identifier}'/>" placeholder="you@example.com or username"
                       autocomplete="username" required autofocus>
            </div>

            <div class="mb-3">
                <div class="d-flex justify-content-between align-items-center">
                    <label for="password" class="form-label mb-1">Password</label>
                    <a href="${pageContext.request.contextPath}/forgot-password" class="small text-decoration-none">
                        Forgot password?
                    </a>
                </div>
                <div class="input-group">
                    <input type="password" class="form-control" id="password" name="password"
                           placeholder="Enter your password" autocomplete="current-password" required>
                    <button class="btn btn-toggle-pw" type="button" data-toggle-password="password"
                            aria-label="Show password">
                        <i class="bi bi-eye"></i>
                    </button>
                </div>
            </div>

            <div class="mb-4 form-check">
                <input type="checkbox" class="form-check-input" id="rememberMe" name="rememberMe">
                <label class="form-check-label small text-muted" for="rememberMe">
                    Remember this device for 14 days (rotated cryptographic token)
                </label>
            </div>

            <button type="submit" class="btn btn-primary-secure w-100">
                <i class="bi bi-box-arrow-in-right me-1"></i> Sign In
            </button>
        </form>

        <hr class="my-4">
        <p class="text-center small text-muted mb-0">
            Don't have an account?
            <a href="${pageContext.request.contextPath}/register" class="fw-semibold text-decoration-none">
                Create an account
            </a>
        </p>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

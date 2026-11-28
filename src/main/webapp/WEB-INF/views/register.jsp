<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Create Account" scope="request"/>
<c:set var="bodyClass" value="auth-bg" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<main class="auth-wrapper">
    <div class="auth-card auth-card-wide">
        <div class="d-flex align-items-center gap-2 text-primary fw-semibold small mb-2">
            <i class="bi bi-person-badge-fill"></i> NEW ACCOUNT REGISTRATION
        </div>
        <h1 class="auth-title">Create your account</h1>
        <p class="auth-subtitle">Protected with BCrypt password hashing and strict input validation.</p>

        <c:if test="${not empty error}">
            <div class="alert alert-danger d-flex align-items-center gap-2 small" role="alert">
                <i class="bi bi-exclamation-triangle-fill"></i>
                <span><c:out value="${error}"/></span>
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/register">
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">

            <div class="mb-3">
                <label for="fullName" class="form-label">Full Name</label>
                <input type="text" class="form-control" id="fullName" name="fullName"
                       value="<c:out value='${fullName}'/>" placeholder="Jane Doe"
                       minlength="2" maxlength="100" required autofocus>
            </div>

            <div class="row g-3 mb-3">
                <div class="col-md-6">
                    <label for="email" class="form-label">Email Address</label>
                    <input type="email" class="form-control" id="email" name="email"
                           value="<c:out value='${email}'/>" placeholder="jane@example.com"
                           maxlength="150" required>
                </div>
                <div class="col-md-6">
                    <label for="username" class="form-label">Username</label>
                    <input type="text" class="form-control" id="username" name="username"
                           value="<c:out value='${username}'/>" placeholder="jane_doe"
                           minlength="3" maxlength="50" pattern="[a-zA-Z0-9][a-zA-Z0-9._-]{2,49}" required>
                </div>
            </div>

            <div class="mb-3">
                <label for="password" class="form-label">Password</label>
                <div class="input-group">
                    <input type="password" class="form-control" id="password" name="password"
                           data-password-strength placeholder="Create a strong password"
                           minlength="8" maxlength="128" autocomplete="new-password" required>
                    <button class="btn btn-toggle-pw" type="button" data-toggle-password="password"
                            aria-label="Show password">
                        <i class="bi bi-eye"></i>
                    </button>
                </div>
                <div class="strength-meter">
                    <div class="strength-meter-fill" id="passwordStrengthFill"></div>
                </div>
                <div class="form-text text-muted" id="passwordStrengthText">
                    Min 8 chars, upper, lower, number &amp; special char
                </div>
            </div>

            <div class="mb-4">
                <label for="confirmPassword" class="form-label">Confirm Password</label>
                <div class="input-group">
                    <input type="password" class="form-control" id="confirmPassword" name="confirmPassword"
                           placeholder="Re-enter your password" minlength="8" maxlength="128"
                           autocomplete="new-password" required>
                    <button class="btn btn-toggle-pw" type="button" data-toggle-password="confirmPassword"
                            aria-label="Show password">
                        <i class="bi bi-eye"></i>
                    </button>
                </div>
            </div>

            <button type="submit" class="btn btn-primary-secure w-100">
                <i class="bi bi-shield-plus me-1"></i> Register Account
            </button>
        </form>

        <hr class="my-4">
        <p class="text-center small text-muted mb-0">
            Already have an account?
            <a href="${pageContext.request.contextPath}/login" class="fw-semibold text-decoration-none">
                Sign in here
            </a>
        </p>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

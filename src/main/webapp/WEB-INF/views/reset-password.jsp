<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Reset Password" scope="request"/>
<c:set var="bodyClass" value="auth-bg" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<main class="auth-wrapper">
    <div class="auth-card">
        <div class="d-flex align-items-center gap-2 text-primary fw-semibold small mb-2">
            <i class="bi bi-shield-lock"></i> SET NEW PASSWORD
        </div>
        <h1 class="auth-title">Create a new password</h1>
        <p class="auth-subtitle">Choose a strong password that you haven't used before.</p>

        <c:if test="${not empty error}">
            <div class="alert alert-danger d-flex align-items-center gap-2 small" role="alert">
                <i class="bi bi-exclamation-triangle-fill"></i>
                <span><c:out value="${error}"/></span>
            </div>
        </c:if>

        <c:choose>
            <c:when test="${tokenInvalid == true}">
                <a href="${pageContext.request.contextPath}/forgot-password" class="btn btn-primary-secure w-100">
                    Request a New Reset Link
                </a>
            </c:when>
            <c:otherwise>
                <form method="post" action="${pageContext.request.contextPath}/reset-password">
                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                    <input type="hidden" name="token" value="<c:out value='${token}'/>">

                    <div class="mb-3">
                        <label for="newPassword" class="form-label">New Password</label>
                        <div class="input-group">
                            <input type="password" class="form-control" id="newPassword" name="newPassword"
                                   data-password-strength minlength="8" maxlength="128"
                                   autocomplete="new-password" required autofocus>
                            <button class="btn btn-toggle-pw" type="button" data-toggle-password="newPassword"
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
                        <label for="confirmPassword" class="form-label">Confirm New Password</label>
                        <div class="input-group">
                            <input type="password" class="form-control" id="confirmPassword" name="confirmPassword"
                                   minlength="8" maxlength="128" autocomplete="new-password" required>
                            <button class="btn btn-toggle-pw" type="button" data-toggle-password="confirmPassword"
                                    aria-label="Show password">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                    </div>

                    <button type="submit" class="btn btn-primary-secure w-100">
                        <i class="bi bi-check2-circle me-1"></i> Update Password
                    </button>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

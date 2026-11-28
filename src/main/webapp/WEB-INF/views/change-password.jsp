<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Change Password" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<main class="container py-4 py-lg-5 flex-grow-1">
    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-5">
            <div class="dash-card p-4">
                <div class="d-flex align-items-center gap-2 text-primary fw-semibold small mb-2">
                    <i class="bi bi-key-fill"></i> CREDENTIAL MANAGEMENT
                </div>
                <h1 class="h4 fw-bold mb-1">Change Password</h1>
                <p class="text-muted small mb-4">
                    Updating your password will also revoke any persistent Remember-Me tokens.
                </p>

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

                <form method="post" action="${pageContext.request.contextPath}/change-password">
                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">

                    <div class="mb-3">
                        <label for="currentPassword" class="form-label">Current Password</label>
                        <div class="input-group">
                            <input type="password" class="form-control" id="currentPassword" name="currentPassword"
                                   autocomplete="current-password" required autofocus>
                            <button class="btn btn-toggle-pw" type="button" data-toggle-password="currentPassword"
                                    aria-label="Show password">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="newPassword" class="form-label">New Password</label>
                        <div class="input-group">
                            <input type="password" class="form-control" id="newPassword" name="newPassword"
                                   data-password-strength minlength="8" maxlength="128"
                                   autocomplete="new-password" required>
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

                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-primary-secure flex-grow-1">
                            Update Password
                        </button>
                        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline-secondary">
                            Back
                        </a>
                    </div>
                </form>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

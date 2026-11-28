<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Security Dashboard" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<main class="container py-4 py-lg-5 flex-grow-1">
    <div class="dash-hero mb-4">
        <div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-3">
            <div>
                <div class="text-info small fw-semibold mb-1">
                    <i class="bi bi-shield-check me-1"></i> AUTHENTICATED SESSION ACTIVE
                </div>
                <h1 class="h3 fw-bold mb-1">Welcome, <c:out value="${user.fullName}"/></h1>
                <p class="mb-0 text-white-50 small">
                    Manage your account credentials, two-factor security, and session protections.
                </p>
            </div>
            <div class="d-flex gap-2 flex-wrap">
                <a href="${pageContext.request.contextPath}/change-password" class="btn btn-light btn-sm fw-semibold px-3">
                    <i class="bi bi-key me-1"></i> Change Password
                </a>
                <a href="${pageContext.request.contextPath}/security-2fa" class="btn btn-outline-info btn-sm fw-semibold px-3">
                    <i class="bi bi-phone-vibrate me-1"></i>
                    <c:choose>
                        <c:when test="${user.totpEnabled}">Manage 2FA</c:when>
                        <c:otherwise>Enable 2FA</c:otherwise>
                    </c:choose>
                </a>
            </div>
        </div>
    </div>

    <div class="row g-4">
        <div class="col-lg-6">
            <div class="dash-card">
                <div class="d-flex align-items-center justify-content-between mb-3">
                    <h2 class="h5 fw-bold mb-0"><i class="bi bi-person-circle text-primary me-2"></i>Account Profile</h2>
                    <span class="security-badge badge-secure"><i class="bi bi-check-circle-fill"></i> Active</span>
                </div>

                <div class="info-row">
                    <span class="info-label">Full Name</span>
                    <span class="info-value"><c:out value="${user.fullName}"/></span>
                </div>
                <div class="info-row">
                    <span class="info-label">Username</span>
                    <span class="info-value">@<c:out value="${user.username}"/></span>
                </div>
                <div class="info-row">
                    <span class="info-label">Email Address</span>
                    <span class="info-value"><c:out value="${user.email}"/></span>
                </div>
                <div class="info-row">
                    <span class="info-label">Account Created</span>
                    <span class="info-value">
                        <fmt:formatDate value="${user.createdAt}" pattern="dd MMM yyyy, HH:mm"/> UTC
                    </span>
                </div>
                <div class="info-row">
                    <span class="info-label">Last Login</span>
                    <span class="info-value">
                        <c:choose>
                            <c:when test="${user.lastLoginAt != null}">
                                <fmt:formatDate value="${user.lastLoginAt}" pattern="dd MMM yyyy, HH:mm"/> UTC
                            </c:when>
                            <c:otherwise>First session</c:otherwise>
                        </c:choose>
                    </span>
                </div>
            </div>
        </div>

        <div class="col-lg-6">
            <div class="dash-card">
                <div class="d-flex align-items-center justify-content-between mb-3">
                    <h2 class="h5 fw-bold mb-0"><i class="bi bi-shield-lock text-primary me-2"></i>Security Status</h2>
                    <c:choose>
                        <c:when test="${user.totpEnabled}">
                            <span class="security-badge badge-secure"><i class="bi bi-shield-fill-check"></i> High Protection</span>
                        </c:when>
                        <c:otherwise>
                            <span class="security-badge badge-warn"><i class="bi bi-exclamation-circle-fill"></i> 2FA Recommended</span>
                        </c:otherwise>
                    </c:choose>
                </div>

                <div class="info-row">
                    <span class="info-label">Password Hashing</span>
                    <span class="info-value text-success">BCrypt (Cost Factor 12)</span>
                </div>
                <div class="info-row">
                    <span class="info-label">Two-Factor Auth (TOTP)</span>
                    <span class="info-value">
                        <c:choose>
                            <c:when test="${user.totpEnabled}">
                                <span class="text-success"><i class="bi bi-check-circle-fill me-1"></i>Enabled</span>
                            </c:when>
                            <c:otherwise>
                                <span class="text-warning"><i class="bi bi-dash-circle-fill me-1"></i>Not Enabled</span>
                            </c:otherwise>
                        </c:choose>
                    </span>
                </div>
                <div class="info-row">
                    <span class="info-label">SQL Injection Defense</span>
                    <span class="info-value text-success">Parameterized PreparedStatements</span>
                </div>
                <div class="info-row">
                    <span class="info-label">CSRF &amp; Session Defense</span>
                    <span class="info-value text-success">Synchronizer Token + ID Rotation</span>
                </div>
                <div class="info-row">
                    <span class="info-label">Session Actions</span>
                    <span class="info-value">
                        <form method="post" action="${pageContext.request.contextPath}/logout" class="d-inline">
                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <button type="submit" class="btn btn-outline-danger btn-sm">
                                <i class="bi bi-box-arrow-right me-1"></i> End Session
                            </button>
                        </form>
                    </span>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

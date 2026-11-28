<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${pageTitle != null ? pageTitle : 'SecureAuth'}"/> | Thiranex Secure Login</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body class="${bodyClass != null ? bodyClass : ''}">
<nav class="navbar navbar-expand-lg navbar-dark navbar-secure">
    <div class="container">
        <a class="brand-mark" href="${pageContext.request.contextPath}/">
            <span class="brand-icon"><i class="bi bi-shield-lock-fill"></i></span>
            <span>Thiranex <span class="text-info fw-semibold">SecureAuth</span></span>
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav"
                aria-controls="mainNav" aria-expanded="false" aria-label="Toggle navigation">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse justify-content-end" id="mainNav">
            <ul class="navbar-nav align-items-lg-center gap-lg-2 mt-2 mt-lg-0">
                <c:choose>
                    <c:when test="${sessionScope.authenticatedUser != null}">
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/dashboard">
                                <i class="bi bi-speedometer2 me-1"></i>Dashboard
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/change-password">
                                <i class="bi bi-key me-1"></i>Password
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/security-2fa">
                                <i class="bi bi-phone-vibrate me-1"></i>2FA Security
                            </a>
                        </li>
                        <li class="nav-item ms-lg-2">
                            <form method="post" action="${pageContext.request.contextPath}/logout" class="d-inline">
                                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <button type="submit" class="btn btn-outline-light btn-sm px-3">
                                    <i class="bi bi-box-arrow-right me-1"></i>Logout
                                </button>
                            </form>
                        </li>
                    </c:when>
                    <c:otherwise>
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/login">Sign In</a>
                        </li>
                        <li class="nav-item">
                            <a class="btn btn-primary btn-sm px-3 ms-lg-1" href="${pageContext.request.contextPath}/register">
                                Create Account
                            </a>
                        </li>
                    </c:otherwise>
                </c:choose>
            </ul>
        </div>
    </div>
</nav>

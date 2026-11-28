<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Request Error" scope="request"/>
<c:set var="bodyClass" value="auth-bg" scope="request"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>

<main class="auth-wrapper">
    <div class="auth-card text-center">
        <div class="text-danger fs-1 mb-2"><i class="bi bi-shield-exclamation"></i></div>
        <h1 class="auth-title">
            <c:out value="${errorTitle != null ? errorTitle : 'Something went wrong'}"/>
        </h1>
        <p class="auth-subtitle mb-4">
            <c:out value="${errorMessage != null ? errorMessage : 'An unexpected error occurred while processing your request.'}"/>
        </p>
        <a href="${pageContext.request.contextPath}/" class="btn btn-primary-secure w-100">
            Return Home
        </a>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

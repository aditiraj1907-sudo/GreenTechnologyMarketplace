<c:set var="pageTitle" value="Login"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="auth-wrap">
    <h1>Welcome Back</h1>

    <form action="${ctx}/login" method="post" class="order-form">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

        <label for="email">Email:</label>
        <input type="email" id="email" name="email" value="<c:out value='${email}'/>" required autofocus>

        <label for="password">Password:</label>
        <input type="password" id="password" name="password" required>

        <button type="submit">Login</button>
    </form>

    <p class="center muted">New here? <a href="${ctx}/register">Create an account</a></p>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

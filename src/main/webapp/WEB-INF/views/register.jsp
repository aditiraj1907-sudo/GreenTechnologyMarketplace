<c:set var="pageTitle" value="Create Account"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="auth-wrap">
    <h1>Create Account</h1>

    <form action="${ctx}/register" method="post" class="order-form">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

        <label for="name">Name:</label>
        <input type="text" id="name" name="name" value="<c:out value='${name}'/>" maxlength="100" required>

        <label for="email">Email:</label>
        <input type="email" id="email" name="email" value="<c:out value='${email}'/>" maxlength="100" required>

        <label for="password">Password (min. 6 characters):</label>
        <input type="password" id="password" name="password" minlength="6" required>

        <label for="role">I want to:</label>
        <select id="role" name="role" required>
            <option value="customer" ${role == 'customer' || empty role ? 'selected' : ''}>Buy products (Customer)</option>
            <option value="vendor" ${role == 'vendor' ? 'selected' : ''}>Sell products (Vendor)</option>
        </select>

        <button type="submit">Create Account</button>
    </form>

    <p class="center muted">Already registered? <a href="${ctx}/login">Login</a></p>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

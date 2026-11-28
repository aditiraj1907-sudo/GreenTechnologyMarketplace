<c:set var="pageTitle" value="My Profile"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<c:choose>
    <c:when test="${sessionScope.userRole == 'admin'}"><%@ include file="/WEB-INF/views/layout/admin-nav.jspf" %></c:when>
    <c:when test="${sessionScope.userRole == 'vendor'}"><%@ include file="/WEB-INF/views/layout/vendor-nav.jspf" %></c:when>
    <c:otherwise><%@ include file="/WEB-INF/views/layout/customer-nav.jspf" %></c:otherwise>
</c:choose>

<h1>My Profile</h1>

<form action="${ctx}/${sessionScope.userRole}/profile" method="post" class="order-form wide">
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

    <label for="name">Name:</label>
    <input type="text" id="name" name="name" value="<c:out value='${profileUser.name}'/>" maxlength="100" required>

    <label for="email">Email:</label>
    <input type="email" id="email" name="email" value="<c:out value='${profileUser.email}'/>" maxlength="100" required>

    <label for="phone">Phone:</label>
    <input type="text" id="phone" name="phone" value="<c:out value='${profileUser.phone}'/>" maxlength="20">

    <label for="address">Address:</label>
    <textarea id="address" name="address" rows="3" maxlength="255"><c:out value="${profileUser.address}"/></textarea>

    <label>Role:</label>
    <input type="text" value="<c:out value='${profileUser.role}'/>" readonly>

    <h2>Change password <span class="muted small">(optional)</span></h2>

    <label for="currentPassword">Current password:</label>
    <input type="password" id="currentPassword" name="currentPassword" autocomplete="current-password">

    <label for="newPassword">New password (min. 6 characters):</label>
    <input type="password" id="newPassword" name="newPassword" minlength="6" autocomplete="new-password">

    <label for="confirmPassword">Confirm new password:</label>
    <input type="password" id="confirmPassword" name="confirmPassword" autocomplete="new-password">

    <button type="submit">Save changes</button>
</form>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

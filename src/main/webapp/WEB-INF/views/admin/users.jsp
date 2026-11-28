<c:set var="pageTitle" value="User Management"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/admin-nav.jspf" %>

<h1>User Management</h1>

<form action="${ctx}/admin/users/save" method="post" class="order-form wide">
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
    <input type="hidden" name="id" value="${empty editUser ? 0 : editUser.id}">

    <h2>
        <c:choose>
            <c:when test="${empty editUser}">Create a new user</c:when>
            <c:otherwise>Edit user #${editUser.id}</c:otherwise>
        </c:choose>
    </h2>

    <label for="name">Name:</label>
    <input type="text" id="name" name="name" value="<c:out value='${editUser.name}'/>" maxlength="100" required>

    <label for="email">Email:</label>
    <input type="email" id="email" name="email" value="<c:out value='${editUser.email}'/>" maxlength="100" required>

    <label for="role">Role:</label>
    <select id="role" name="role" required>
        <option value="customer" ${editUser.role == 'customer' ? 'selected' : ''}>Customer</option>
        <option value="vendor" ${editUser.role == 'vendor' ? 'selected' : ''}>Vendor</option>
        <option value="admin" ${editUser.role == 'admin' ? 'selected' : ''}>Admin</option>
    </select>

    <label for="phone">Phone:</label>
    <input type="text" id="phone" name="phone" value="<c:out value='${editUser.phone}'/>" maxlength="20">

    <label for="address">Address:</label>
    <input type="text" id="address" name="address" value="<c:out value='${editUser.address}'/>" maxlength="255">

    <label for="password">Password ${empty editUser ? '(min. 6 characters)' : '(leave blank to keep the current one)'}:</label>
    <input type="password" id="password" name="password" minlength="6" autocomplete="new-password" ${empty editUser ? 'required' : ''}>

    <div class="form-actions">
        <button type="submit">${empty editUser ? 'Create User' : 'Save Changes'}</button>
        <c:if test="${not empty editUser}"><a class="btn btn-outline" href="${ctx}/admin/users">Cancel</a></c:if>
    </div>
</form>

<section class="section">
    <h2 class="section-title">All users (${fn:length(users)})</h2>
    <div class="table-wrap">
    <table class="data-table">
        <thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>Phone</th><th>Joined</th><th>Actions</th></tr></thead>
        <tbody>
        <c:forEach var="u" items="${users}">
            <tr>
                <td>${u.id}</td>
                <td><c:out value="${u.name}"/></td>
                <td><c:out value="${u.email}"/></td>
                <td><span class="badge badge-role-${u.role}"><c:out value="${u.role}"/></span></td>
                <td><c:out value="${u.phone}"/></td>
                <td><fmt:formatDate value="${u.createdAt}" pattern="dd MMM yyyy"/></td>
                <td class="actions">
                    <a class="btn btn-outline btn-small" href="${ctx}/admin/users?edit=${u.id}">Edit</a>
                    <c:if test="${u.id != sessionScope.userId}">
                        <form action="${ctx}/admin/users/delete" method="post" class="inline-form"
                              onsubmit="return confirm('Delete this user?');">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${u.id}">
                            <button type="submit" class="btn btn-danger btn-small">Delete</button>
                        </form>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
    </div>
</section>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

<c:set var="pageTitle" value="Product Listings"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/admin-nav.jspf" %>

<h1>Product Listings Management</h1>

<div class="chips">
    <a class="chip ${empty statusFilter ? 'active' : ''}" href="${ctx}/admin/products">All</a>
    <a class="chip ${statusFilter == 'pending' ? 'active' : ''}" href="${ctx}/admin/products?status=pending">Pending</a>
    <a class="chip ${statusFilter == 'approved' ? 'active' : ''}" href="${ctx}/admin/products?status=approved">Approved</a>
    <a class="chip ${statusFilter == 'rejected' ? 'active' : ''}" href="${ctx}/admin/products?status=rejected">Rejected</a>
</div>

<c:choose>
    <c:when test="${empty products}">
        <p class="empty">No products found for this filter.</p>
    </c:when>
    <c:otherwise>
        <c:set var="back" value="/admin/products${empty statusFilter ? '' : '?status='.concat(statusFilter)}"/>
        <div class="table-wrap">
        <table class="data-table">
            <thead>
                <tr><th>ID</th><th>Name</th><th>Vendor</th><th>Category</th><th>Price</th>
                    <th>Stock</th><th>Status</th><th>Actions</th></tr>
            </thead>
            <tbody>
            <c:forEach var="p" items="${products}">
                <tr>
                    <td>${p.id}</td>
                    <td><a href="${ctx}/product?id=${p.id}"><c:out value="${p.name}"/></a></td>
                    <td><c:out value="${p.vendorName}"/></td>
                    <td><c:out value="${p.category}"/></td>
                    <td><c:out value="${cur}"/><fmt:formatNumber value="${p.price}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td>${p.stock}</td>
                    <td><span class="badge badge-${p.status}"><c:out value="${p.status}"/></span></td>
                    <td class="actions">
                        <form action="${ctx}/admin/products/status" method="post" class="inline-form">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="productId" value="${p.id}">
                            <input type="hidden" name="returnTo" value="${back}">
                            <c:if test="${p.status != 'approved'}">
                                <button type="submit" name="status" value="approved" class="btn btn-primary btn-small">✓ Approve</button>
                            </c:if>
                            <c:if test="${p.status != 'rejected'}">
                                <button type="submit" name="status" value="rejected" class="btn btn-danger btn-small">✕ Reject</button>
                            </c:if>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

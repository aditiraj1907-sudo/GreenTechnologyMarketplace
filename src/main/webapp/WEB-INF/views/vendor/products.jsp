<c:set var="pageTitle" value="My Products"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/vendor-nav.jspf" %>

<div class="section-head">
    <h1>My Products</h1>
    <a class="btn btn-primary" href="${ctx}/vendor/products/new">+ Add Product</a>
</div>

<c:choose>
    <c:when test="${empty products}">
        <p class="empty">You have not listed any products yet.
            <a href="${ctx}/vendor/products/new">List your first green product</a></p>
    </c:when>
    <c:otherwise>
        <div class="table-wrap">
        <table class="data-table">
            <thead>
                <tr><th>ID</th><th>Name</th><th>Category</th><th>Price</th><th>Stock</th>
                    <th>Rating</th><th>Status</th><th>Actions</th></tr>
            </thead>
            <tbody>
            <c:forEach var="p" items="${products}">
                <tr>
                    <td>${p.id}</td>
                    <td><a href="${ctx}/product?id=${p.id}"><c:out value="${p.name}"/></a></td>
                    <td><c:out value="${p.category}"/></td>
                    <td><c:out value="${cur}"/><fmt:formatNumber value="${p.price}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td>${p.stock}</td>
                    <td>
                        <c:choose>
                            <c:when test="${p.reviewCount > 0}"><span class="stars">★</span> <fmt:formatNumber value="${p.avgRating}" minFractionDigits="1" maxFractionDigits="1"/> (${p.reviewCount})</c:when>
                            <c:otherwise><span class="muted">-</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td><span class="badge badge-${p.status}"><c:out value="${p.status}"/></span></td>
                    <td class="actions">
                        <a class="btn btn-outline btn-small" href="${ctx}/vendor/products/edit?id=${p.id}">Edit</a>
                        <form action="${ctx}/vendor/products/delete" method="post" class="inline-form"
                              onsubmit="return confirm('Delete this product?');">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${p.id}">
                            <button type="submit" class="btn btn-danger btn-small">Delete</button>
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

<c:set var="pageTitle" value="Products"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<h1>Green Technology Products</h1>

<form action="${ctx}/products" method="get" class="filters">
    <input type="text" name="q" value="<c:out value='${q}'/>" placeholder="Search products...">

    <select name="category">
        <option value="">All categories</option>
        <c:forEach var="cat" items="${categories}">
            <option value="<c:out value='${cat}'/>" ${cat == category ? 'selected' : ''}><c:out value="${cat}"/></option>
        </c:forEach>
    </select>

    <select name="sort">
        <option value="" ${empty sort ? 'selected' : ''}>Newest first</option>
        <option value="price_asc" ${sort == 'price_asc' ? 'selected' : ''}>Price: low to high</option>
        <option value="price_desc" ${sort == 'price_desc' ? 'selected' : ''}>Price: high to low</option>
        <option value="rating" ${sort == 'rating' ? 'selected' : ''}>Top rated</option>
    </select>

    <button type="submit">Search</button>
    <c:if test="${not empty q or not empty category or not empty sort}">
        <a class="btn btn-outline" href="${ctx}/products">Clear</a>
    </c:if>
</form>

<c:choose>
    <c:when test="${empty products}">
        <p class="empty">No products found. Try a different search or category.</p>
    </c:when>
    <c:otherwise>
        <p class="muted">${fn:length(products)} product(s) found</p>
        <c:url var="returnTo" value="/products">
            <c:param name="q" value="${q}"/>
            <c:param name="category" value="${category}"/>
            <c:param name="sort" value="${sort}"/>
        </c:url>
        <%-- returnTo must be an application path (without the context path) --%>
        <c:set var="returnTo" value="${fn:substringAfter(returnTo, ctx)}"/>
        <div class="products-container">
            <c:forEach var="product" items="${products}">
                <%@ include file="/WEB-INF/views/layout/product-card.jspf" %>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

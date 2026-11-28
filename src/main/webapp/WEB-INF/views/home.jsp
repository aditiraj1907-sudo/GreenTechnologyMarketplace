<c:set var="pageTitle" value="Home"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<section class="hero">
    <h1><c:out value="${siteName}"/></h1>
    <p><c:out value="${empty settings.tagline ? 'Shop Smart. Live Green. Build a Better Future.' : settings.tagline}"/></p>
    <p>
        Discover eco-friendly products and take a small step
        towards a greener Earth.
    </p>
    <div class="hero-buttons">
        <a href="${ctx}/products">Explore Products</a>
        <c:choose>
            <c:when test="${empty sessionScope.userId}">
                <a href="${ctx}/login">Login</a>
                <a href="${ctx}/register">Create Account</a>
            </c:when>
            <c:otherwise>
                <a href="${ctx}/${sessionScope.userRole}/dashboard">My Dashboard</a>
            </c:otherwise>
        </c:choose>
    </div>
</section>

<c:if test="${not empty categories}">
    <section class="section">
        <h2 class="section-title">Shop by category</h2>
        <div class="chips">
            <c:forEach var="cat" items="${categories}">
                <a class="chip" href="${ctx}/products?category=<c:out value='${cat}'/>"><c:out value="${cat}"/></a>
            </c:forEach>
        </div>
    </section>
</c:if>

<section class="section">
    <h2 class="section-title">Newest green products</h2>
    <c:choose>
        <c:when test="${empty featured}">
            <p class="empty">No products have been published yet. Please check back soon.</p>
        </c:when>
        <c:otherwise>
            <c:set var="returnTo" value="/home"/>
            <div class="products-container">
                <c:forEach var="product" items="${featured}">
                    <%@ include file="/WEB-INF/views/layout/product-card.jspf" %>
                </c:forEach>
            </div>
            <p class="center"><a class="btn btn-outline" href="${ctx}/products">View all products</a></p>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

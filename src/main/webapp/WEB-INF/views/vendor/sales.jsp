<c:set var="pageTitle" value="Sales Reports"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/vendor-nav.jspf" %>

<h1>Sales Reports</h1>

<div class="stat-grid">
    <div class="stat-card"><span class="stat-num"><c:out value="${cur}"/><fmt:formatNumber value="${stats.revenue}" minFractionDigits="2" maxFractionDigits="2"/></span><span class="stat-label">Total revenue</span></div>
    <div class="stat-card"><span class="stat-num">${stats.units}</span><span class="stat-label">Units sold</span></div>
    <div class="stat-card"><span class="stat-num">${stats.orders}</span><span class="stat-label">Orders received</span></div>
</div>
<p class="muted small">Cancelled orders are not counted in revenue or units sold.</p>

<section class="section">
    <h2 class="section-title">Performance by product</h2>
    <c:choose>
        <c:when test="${empty sales}">
            <p class="empty">You have no products yet.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
            <table class="data-table">
                <thead><tr><th>Product</th><th>Orders</th><th>Units sold</th><th>Revenue</th><th class="bar-col">Share of best seller</th></tr></thead>
                <tbody>
                <c:forEach var="row" items="${sales}">
                    <tr>
                        <td><c:out value="${row.productName}"/></td>
                        <td>${row.ordersCount}</td>
                        <td>${row.unitsSold}</td>
                        <td><c:out value="${cur}"/><fmt:formatNumber value="${row.revenue}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td class="bar-col">
                            <div class="bar"><div class="bar-fill" style="width: ${maxRevenue > 0 ? row.revenue / maxRevenue * 100 : 0}%"></div></div>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

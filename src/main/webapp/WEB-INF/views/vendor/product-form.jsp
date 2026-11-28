<c:set var="pageTitle" value="${empty product ? 'Add Product' : 'Edit Product'}"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/vendor-nav.jspf" %>

<h1>${empty product ? 'Add Green Technology Product' : 'Edit Product'}</h1>

<form action="${ctx}/vendor/products/save" method="post" class="order-form wide">
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
    <input type="hidden" name="id" value="${empty product ? 0 : product.id}">

    <label for="name">Product Name:</label>
    <input type="text" id="name" name="name" value="<c:out value='${product.name}'/>" maxlength="100" required>

    <label for="description">Description:</label>
    <textarea id="description" name="description" rows="5" maxlength="5000" required><c:out value="${product.description}"/></textarea>

    <label for="price">Price (<c:out value="${cur}"/>):</label>
    <input type="number" id="price" name="price" step="0.01" min="0"
           value="${empty product ? '' : product.price}" required>

    <label for="category">Category:</label>
    <input type="text" id="category" name="category" list="category-list"
           value="<c:out value='${product.category}'/>" maxlength="50" required>
    <datalist id="category-list">
        <option value="Solar Energy">
        <option value="Water Saving">
        <option value="Recycling">
        <option value="Energy Efficiency">
        <option value="Sustainable Living">
        <option value="Electric Mobility">
    </datalist>

    <label for="stock">Stock quantity:</label>
    <input type="number" id="stock" name="stock" min="0"
           value="${empty product ? 10 : product.stock}" required>

    <c:if test="${not empty product}">
        <p class="muted small">Current status: <span class="badge badge-${product.status}"><c:out value="${product.status}"/></span>.
            Changing the name, description, category or price sends the product for approval again.</p>
    </c:if>

    <div class="form-actions">
        <button type="submit">${empty product ? 'Submit Product' : 'Save Changes'}</button>
        <a class="btn btn-outline" href="${ctx}/vendor/products">Cancel</a>
    </div>
</form>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

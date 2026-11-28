<c:set var="pageTitle" value="System Settings"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/admin-nav.jspf" %>

<h1>System Settings</h1>

<form action="${ctx}/admin/settings" method="post" class="order-form wide">
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

    <label for="site_name">Site name:</label>
    <input type="text" id="site_name" name="site_name" value="<c:out value='${settings.site_name}'/>" maxlength="100" required>

    <label for="tagline">Tagline:</label>
    <input type="text" id="tagline" name="tagline" value="<c:out value='${settings.tagline}'/>" maxlength="200">

    <label for="support_email">Support e-mail:</label>
    <input type="email" id="support_email" name="support_email" value="<c:out value='${settings.support_email}'/>" maxlength="100" required>

    <label for="currency_symbol">Currency symbol:</label>
    <input type="text" id="currency_symbol" name="currency_symbol" value="<c:out value='${settings.currency_symbol}'/>" maxlength="5" required>

    <label class="check">
        <input type="checkbox" name="allow_registration" ${settings.allow_registration == 'true' ? 'checked' : ''}>
        Allow new users to register
    </label>

    <label class="check">
        <input type="checkbox" name="auto_approve_products" ${settings.auto_approve_products == 'true' ? 'checked' : ''}>
        Publish vendor products immediately (skip admin approval)
    </label>

    <button type="submit">Save settings</button>
</form>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

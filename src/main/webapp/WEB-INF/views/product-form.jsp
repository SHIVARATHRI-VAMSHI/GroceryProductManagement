<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Grocery Product Management</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <div class="layout">
            <%@ include file="sidebar.jspf" %>
            <main class="main-content">

                <header class="topbar">
                    <div><p class="eyebrow">Inventory details</p><h1>${edit ? 'Edit product' : 'Add a product'}</h1><p class="muted">Enter all five product details below.</p></div>
                    <a class="btn-secondary" href="${pageContext.request.contextPath}/products/list">Back to products</a>
                </header>
                <section class="content-card form-card">
                    <c:if test="${not empty error}"><div class="notice error" role="alert"><c:out value="${error}"/></div></c:if>
                    <form method="post" action="${pageContext.request.contextPath}/products/${edit ? 'update' : 'create'}">
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <c:if test="${edit}"><input type="hidden" name="id" value="<c:out value='${submitted ? param.id : product.id}'/>"></c:if>
                        <label for="name">Product name</label>
                        <input id="name" name="name" required maxlength="100" placeholder="e.g. Organic milk - 1 litre" value="<c:out value='${submitted ? param.name : product.name}'/>">
                        <label for="category">Category</label>
                        <input id="category" name="category" list="categories" required maxlength="60" value="<c:out value='${submitted ? param.category : product.category}'/>">
                        <datalist id="categories"><option value="Dairy"/><option value="Fruits"/><option value="Vegetables"/><option value="Grains &amp; Pulses"/><option value="Bakery"/><option value="Beverages"/><option value="Spices"/><option value="Snacks"/></datalist>
                        <div class="form-grid">
                            <div><label for="price">Price per unit (₹)</label><input type="number" id="price" name="price" required min="0" max="99999999.99" step="0.01" value="<c:out value='${submitted ? param.price : product.price}'/>"></div>
                            <div><label for="quantity">Quantity (units / packs)</label><input type="number" id="quantity" name="quantity" required min="0" max="1000000" step="1" value="<c:out value='${submitted ? param.quantity : product.quantity}'/>"></div>
                        </div>
                        <label for="expiryDate">Expiry date</label>
                        <input type="date" id="expiryDate" name="expiryDate" required min="1000-01-01" max="9999-12-31" value="<c:out value='${submitted ? param.expiryDate : product.expiryDate}'/>">
                        <p class="hint">Past dates are accepted so you can track expired stock.</p>
                        <button class="btn-primary" type="submit">${edit ? 'Save changes' : 'Add product'}</button>
                        <a class="btn-secondary" href="${pageContext.request.contextPath}/products/list">Cancel</a>
                    </form>
                </section>

            </main>
        </div>
    </body>
</html>

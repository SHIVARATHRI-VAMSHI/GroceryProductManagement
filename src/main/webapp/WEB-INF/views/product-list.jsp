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
                    <div><p class="eyebrow">Grocery inventory</p><h1>All products</h1><p class="muted">Browse product details and stock availability.</p></div>
                    <c:if test="${sessionScope.role eq 'ADMIN'}"><a class="btn-primary" href="${pageContext.request.contextPath}/products/new">+ Add product</a></c:if>
                </header>
                <c:if test="${not empty success}"><div class="notice success" role="status"><c:out value="${success}"/></div></c:if>
                <section class="content-card">
                    <form class="filter-bar" method="get" action="${pageContext.request.contextPath}/products/list">
                        <label for="q">Search products</label>
                        <input id="q" name="q" value="<c:out value='${param.q}'/>" placeholder="Product name or category">
                        <button class="btn-primary" type="submit">Search</button>
                        <a class="btn-secondary" href="${pageContext.request.contextPath}/products/list">Clear</a>
                    </form>
                    <div class="table-wrap">
                        <table>
                            <thead><tr><th>ID</th><th>Product name</th><th>Category</th><th>Price / unit</th><th>Quantity</th><th>Expiry date</th><th>Status</th><c:if test="${sessionScope.role eq 'ADMIN'}"><th>Actions</th></c:if></tr></thead>
                            <tbody>
                                <c:forEach items="${products}" var="p">
                                    <tr>
                                        <td>${p.id}</td><td><c:out value="${p.name}"/></td><td><c:out value="${p.category}"/></td>
                                        <td>₹<fmt:formatNumber value="${p.price}" minFractionDigits="2" maxFractionDigits="2"/></td>
                                        <td>${p.quantity}<c:if test="${p.quantity le 5}"><span class="low-stock">Low stock</span></c:if></td>
                                        <td>${p.expiryDate}</td><td><span class="status ${p.expired ? 'EXPIRED' : p.status eq 'Fresh' ? 'FRESH' : 'SOON'}">${p.status}</span></td>
                                        <c:if test="${sessionScope.role eq 'ADMIN'}">
                                            <td><div class="actions">
                                                <a class="btn-secondary" href="${pageContext.request.contextPath}/products/edit?id=${p.id}">Edit</a>
                                                <form method="post" action="${pageContext.request.contextPath}/products/delete" onsubmit="return confirm('Delete this product permanently?');">
                                                    <input type="hidden" name="csrf" value="${sessionScope.csrf}"><input type="hidden" name="id" value="${p.id}">
                                                    <button class="btn-danger" type="submit">Delete</button>
                                                </form>
                                            </div></td>
                                        </c:if>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty products}"><tr><td colspan="${sessionScope.role eq 'ADMIN' ? 8 : 7}" class="empty">No products found. Try another search<c:if test="${sessionScope.role eq 'ADMIN'}"> or add a product</c:if>.</td></tr></c:if>
                            </tbody>
                        </table>
                    </div>
                    <p class="hint">${total} products shown. Expiring soon includes today and the next 7 days.</p>
                </section>

            </main>
        </div>
    </body>
</html>

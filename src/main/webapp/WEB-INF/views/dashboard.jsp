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
                    <div>
                        <p class="eyebrow">Inventory overview</p>
                        <h1>Welcome, <c:out value="${sessionScope.fullname}"/></h1>
                        <p class="muted">Track grocery stock, prices and expiry dates.</p>
                    </div>
                    <c:if test="${sessionScope.role eq 'ADMIN'}">
                        <a class="btn-primary" href="${pageContext.request.contextPath}/products/new">+ Add product</a>
                    </c:if>
                </header>
                <div class="stats-grid">
                    <div class="stat-card"><span>Total products</span><strong>${total}</strong></div>
                    <div class="stat-card"><span>Units in stock</span><strong>${units}</strong></div>
                    <div class="stat-card"><span>Expired products</span><strong class="red">${expired}</strong></div>
                    <div class="stat-card"><span>Low-stock products</span><strong class="amber">${lowStock}</strong></div>
                    <c:if test="${sessionScope.role eq 'ADMIN'}">
                        <div class="stat-card"><span>Registered users</span><strong>${totalUsers}</strong></div>
                    </c:if>
                </div>
                <div class="content-card">
                    <h2>Total inventory value</h2>
                    <p class="inventory-value">₹<fmt:formatNumber value="${stockValue}" minFractionDigits="2" maxFractionDigits="2"/></p>
                    <p class="muted">Includes all stored products, including expired stock. Low stock means 5 units or fewer.</p>
                    <a class="btn-primary" href="${pageContext.request.contextPath}/products/list">View products</a>
                </div>

            </main>
        </div>
    </body>
</html>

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

                <section class="content-card">
                    <h1>Unable to complete the request</h1>
                    <p class="notice error" role="alert"><c:out value="${error}"/></p>
                    <a class="btn-primary" href="${pageContext.request.contextPath}/products/list">Back to products</a>
                </section>

            </main>
        </div>
    </body>
</html>

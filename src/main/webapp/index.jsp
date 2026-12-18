<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String destination = session.getAttribute("userId") == null
            ? "/login.jsp" : "/products/dashboard";
    response.sendRedirect(request.getContextPath() + destination);
%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    // Legacy page: the departments list lives under /admin/departments now.
    response.sendRedirect(request.getContextPath() + "/admin/departments");
%>

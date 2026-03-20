<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Thank you</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    </head>
    <body>
        <%@include file="../navbar.jspf" %>

        <div class="container mt-5" style="max-width: 800px;">
            <div class="card shadow-sm rounded-4">
                <div class="card-header bg-success text-white rounded-top-4">
                    <h3 class="mb-0">Thank you for your order!</h3>
                </div>
                <div class="card-body">
                    <p class="mb-2">
                        Your order has been recorded successfully.
                    </p>
                    <p class="mb-4">
                        Order ID: <b>${param.orderId}</b>
                    </p>

                    <div class="d-flex flex-wrap gap-2">
                        <a class="btn btn-primary" href="${pageContext.request.contextPath}/MainController?action=product-list">
                            Continue shopping
                        </a>
                        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/MainController?action=view-cart">
                            Back to cart
                        </a>
                        <a class="btn btn-outline-dark" href="${pageContext.request.contextPath}/index.jsp">
                            Home
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </body>
</html>


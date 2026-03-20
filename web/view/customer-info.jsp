<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Customer information</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    </head>
    <body>
        <%@include file="../navbar.jspf" %>

        <div class="container mt-4">
            <div class="row justify-content-center">
                <div class="col-md-7 col-lg-6">
                    <div class="card shadow-sm rounded-4">
                        <div class="card-header bg-primary text-white rounded-top-4">
                            <h4 class="mb-0">Enter your information</h4>
                        </div>
                        <div class="card-body">
                            <p class="text-muted mb-3">
                                To add products to cart, please provide your contact information.
                            </p>

                            <c:if test="${not empty requestScope.error}">
                                <div class="alert alert-danger">${requestScope.error}</div>
                            </c:if>

                            <form method="post" action="${pageContext.request.contextPath}/customer_info">
                                <input type="hidden" name="nextAction" value="${param.nextAction}">
                                <input type="hidden" name="id" value="${param.id}">

                                <div class="mb-3">
                                    <label class="form-label">Full name</label>
                                    <input class="form-control" name="fullName" value="${param.fullName}" required>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Phone</label>
                                    <input class="form-control" name="phone" value="${param.phone}" required>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Address</label>
                                    <textarea class="form-control" name="address" rows="3" required>${param.address}</textarea>
                                </div>

                                <div class="d-flex justify-content-end gap-2">
                                    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/MainController?action=product-list">Cancel</a>
                                    <button class="btn btn-primary" type="submit">Continue</button>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </body>
</html>


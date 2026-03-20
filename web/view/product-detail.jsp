<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Product Detail</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    </head>
    <body>
        <%@include file="../navbar.jspf" %>

        <div class="container mt-4">
            <c:choose>
                <c:when test="${empty requestScope.product}">
                    <div class="alert alert-warning text-center">
                        Product not found.
                    </div>
                    <div class="text-center">
                        <a href="${pageContext.request.contextPath}/MainController?action=product-list" class="btn btn-secondary">
                            Back to products
                        </a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="row g-4">
                        <div class="col-md-5">
                            <div class="card shadow-sm">
                                <img class="img-fluid"
                                     src="${pageContext.request.contextPath}${product.productImage}"
                                     alt="${product.productName}">
                            </div>
                        </div>
                        <div class="col-md-7">
                            <div class="card shadow-sm">
                                <div class="card-body">
                                    <h3 class="card-title mb-3">${product.productName}</h3>

                                    <div class="mb-2">
                                        <span class="badge bg-secondary">ID</span>
                                        <span class="ms-2">${product.productId}</span>
                                    </div>

                                    <div class="mb-2">
                                        <span class="badge bg-info text-dark">Category</span>
                                        <span class="ms-2">${product.typeId.categoryName}</span>
                                    </div>

                                    <div class="mb-2">
                                        <span class="badge bg-success">Price</span>
                                        <span class="ms-2 fw-bold">${product.price}</span>
                                        <c:if test="${product.discount > 0}">
                                            <span class="ms-2 badge bg-warning text-dark">Discount ${product.discount}%</span>
                                        </c:if>
                                    </div>

                                    <div class="mb-3">
                                        <span class="badge bg-light text-dark">Posted</span>
                                        <span class="ms-2">${product.postedDate}</span>
                                    </div>

                                    <p class="mb-4">${product.brief}</p>

                                    <div class="d-flex gap-2">
                                        <a class="btn btn-warning"
                                           href="${pageContext.request.contextPath}/MainController?action=add-to-cart&id=${product.productId}">
                                            Add to cart
                                        </a>
                                        <a class="btn btn-secondary"
                                           href="${pageContext.request.contextPath}/MainController?action=product-list">
                                            Back
                                        </a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </body>
</html>


<%-- 
    Document   : list-product
    Created on : Jan 28, 2026
    Author     : Gigabyte
--%>


<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<!DOCTYPE html>

<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>List of Product</title>
        <!-- Bootstrap 5 -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

    </head>

    <body>

        <%@include file="../navbar.jspf" %>

        <div class="container mt-4">
            <div class="card shadow-sm rounded-4">
                <div class="card-header bg-primary text-white rounded-top-4">
                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                        <h1 class="mb-0">List of Product</h1>
                        <c:if test="${not empty sessionScope.account && sessionScope.account.roleInSystem == 1 && requestScope.adminView}">
                            <a class="btn btn-light btn-sm"
                               href="${pageContext.request.contextPath}/MainController?action=product-add">
                                Add product
                            </a>
                        </c:if>
                    </div>
                </div>

                <div class="card-body">
                    <div class="row g-2 align-items-end">
                        <div class="col-12">
                            <div class="d-flex flex-wrap align-items-center gap-2">
                                <span class="badge bg-dark">User segment</span>
                                <span class="text-muted">${empty sessionScope.userSegment ? "Unknown" : sessionScope.userSegment}</span>
                            </div>
                        </div>
                        <div class="col-md-4">
                            <form action="${pageContext.request.contextPath}/MainController" method="get" class="d-flex gap-2">
                                <input type="hidden" name="action" value="product-search">
                                <input class="form-control" name="keyword" placeholder="Search by name" value="${param.keyword}">
                                <button class="btn btn-outline-primary">Search</button>
                            </form>
                        </div>

                        <div class="col-md-3">
                            <form action="${pageContext.request.contextPath}/product" method="get" class="d-flex gap-2">
                                <input type="hidden" name="action" value="filter-category">
                                <select class="form-select" name="categoryName">
                                    <option value="">All categories</option>
                                    <c:forEach items="${requestScope.categories}" var="c">
                                        <option value="${c.categoryName}" <c:if test="${param.categoryName == c.categoryName}">selected</c:if>>
                                            ${c.categoryName}
                                        </option>
                                    </c:forEach>
                                </select>
                                <button class="btn btn-outline-primary">Filter</button>
                            </form>
                        </div>

                        <div class="col-md-3">
                            <form action="${pageContext.request.contextPath}/product" method="get" class="d-flex gap-2">
                                <input type="hidden" name="action" value="filter-price">
                                <input class="form-control" type="number" name="min" placeholder="Min" min="0" value="${param.min}">
                                <input class="form-control" type="number" name="max" placeholder="Max" min="0" value="${param.max}">
                                <button class="btn btn-outline-primary">Go</button>
                            </form>
                        </div>

                        <div class="col-md-2">
                            <div class="dropdown w-100">
                                <button class="btn btn-outline-secondary dropdown-toggle w-100" data-bs-toggle="dropdown">
                                    Discount
                                </button>
                                <ul class="dropdown-menu dropdown-menu-end">
                                    <li>
                                        <a class="dropdown-item" href="${pageContext.request.contextPath}/MainController?action=product-list">
                                            All
                                        </a>
                                    </li>
                                    <li>
                                        <a class="dropdown-item" href="${pageContext.request.contextPath}/product?action=filter-discount&mode=on">
                                            Has discount
                                        </a>
                                    </li>
                                    <li>
                                        <a class="dropdown-item" href="${pageContext.request.contextPath}/product?action=filter-discount&mode=off">
                                            No discount
                                        </a>
                                    </li>
                                </ul>
                            </div>
                        </div>

                        <div class="col-md-2">
                            <div class="dropdown w-100">
                                <button class="btn btn-outline-secondary dropdown-toggle w-100" data-bs-toggle="dropdown">
                                    Sort price
                                </button>
                                <ul class="dropdown-menu dropdown-menu-end">
                                    <li><a class="dropdown-item" href="${pageContext.request.contextPath}/product?action=sort-price&dir=asc">Low → High</a></li>
                                    <li><a class="dropdown-item" href="${pageContext.request.contextPath}/product?action=sort-price&dir=desc">High → Low</a></li>
                                </ul>
                            </div>
                        </div>
                    </div>
                </div>

                <c:if test="${not empty requestScope.viewedProducts}">
                    <div class="px-3 pb-3">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <h5 class="mb-0">Recently viewed</h5>
                            <span class="text-muted small">Max 10</span>
                        </div>
                        <div class="row g-3">
                            <c:forEach var="vp" items="${requestScope.viewedProducts}">
                                <div class="col-12 col-sm-6 col-lg-4 col-xl-3">
                                    <div class="card h-100 shadow-sm">
                                        <a href="${pageContext.request.contextPath}/MainController?action=product-detail&id=${vp.productId}">
                                            <img class="card-img-top"
                                                 src="${pageContext.request.contextPath}${vp.productImage}"
                                                 alt="${vp.productName}"
                                                 style="object-fit:cover;max-height:160px;">
                                        </a>
                                        <div class="card-body">
                                            <div class="fw-semibold text-truncate" title="${vp.productName}">
                                                <a class="text-decoration-none"
                                                   href="${pageContext.request.contextPath}/MainController?action=product-detail&id=${vp.productId}">
                                                    ${vp.productName}
                                                </a>
                                            </div>
                                            <div class="text-muted small">Price: ${vp.price}</div>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </c:if>

                <div class="table-responsive">
                    <table class="table table-bordered table-hover align-middle text-center mb-0">

                        <thead class="table-light">
                            <tr>
                                <th>ProductId</th>
                                <th>ProductName</th>
                                <th>ProductImage</th>
                                <th>Brief</th>
                                <th>PostedDate</th>
                                <th>TypeId</th>
                                <th>Account</th>
                                <th>Unit</th>
                                <th>Price</th>
                                <th>Discount</th>
                                <th style="min-width:220px;">Tools</th>
                            </tr>
                        </thead>

                        <tbody>

                            <c:forEach var="p" items="${requestScope.listPro}">

                                <tr>

                                    <td>${p.productId}</td>

                                    <td class="text-start">
                                        <a href="${pageContext.request.contextPath}/MainController?action=product-detail&id=${p.productId}">
                                            ${p.productName}
                                        </a>
                                    </td>

                                    <td>
                                        <img class="img-thumbnail"
                                             src="${pageContext.request.contextPath}${p.productImage}"
                                             style="max-width:140px;height:auto;"
                                             alt="${p.productName}">
                                    </td>

                                    <td class="text-start">
                                        ${p.brief}
                                    </td>

                                    <td>${p.postedDate}</td>

                                    <td>${p.typeId.typeId}</td>

                                    <td>${p.account.account}</td>

                                    <td>${p.unit}</td>

                                    <td>${p.price}</td>

                                    <td>${p.discount}</td>

                                    <td>

                                        <div class="d-flex justify-content-center gap-2">

                                            <a href="${pageContext.request.contextPath}/MainController?action=product-detail&id=${p.productId}"
                                               class="btn btn-outline-secondary btn-sm">
                                                Detail
                                            </a>

                                            <c:url var="urlCart"
                                                   value="MainController?action=add-to-cart&id=${p.productId}" />

                                            <a href="${urlCart}"
                                               class="btn btn-warning btn-sm">
                                                Add Cart
                                            </a>

                                            <c:if test="${not empty sessionScope.account && sessionScope.account.roleInSystem == 1 && requestScope.adminView}">
                                                <c:url var="urlUpdate"
                                                       value="MainController?action=product-upd&productId=${p.productId}" />
                                                <a href="${urlUpdate}" class="btn btn-success btn-sm">Update</a>

                                                <c:url var="urlDelete"
                                                       value="MainController?action=product-del&productId=${p.productId}" />
                                                <a href="${urlDelete}"
                                                   class="btn btn-danger btn-sm"
                                                   onclick="return confirm('Are you sure to delete this product?')">
                                                    Delete
                                                </a>
                                            </c:if>

                                        </div>

                                    </td>

                                </tr>

                            </c:forEach>


                            <c:if test="${empty requestScope.listPro}">
                                <tr>
                                    <td colspan="11" class="text-muted py-4">
                                        No products found.
                                    </td>
                                </tr>
                            </c:if>

                        </tbody>

                    </table>
                </div>

            </div>

        </div>

    </body>
</html>

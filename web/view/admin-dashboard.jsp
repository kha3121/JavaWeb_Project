<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Admin dashboard</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    </head>
    <body>
        <%@include file="../navbar.jspf" %>

        <div class="container mt-4">
            <div class="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
                <h2 class="mb-0">Admin dashboard</h2>
                <div class="text-muted">
                    Total orders: <b>${requestScope.totalOrders}</b>
                </div>
            </div>

            <div class="row g-3">
                <div class="col-lg-6">
                    <div class="card shadow-sm h-100">
                        <div class="card-header bg-dark text-white">
                            Top viewed products
                        </div>
                        <div class="table-responsive">
                            <table class="table table-striped mb-0">
                                <thead>
                                    <tr>
                                        <th>Product</th>
                                        <th class="text-end">Views</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${requestScope.topViewed}" var="row">
                                        <c:set var="p" value="${row[0]}"/>
                                        <tr>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${empty p}">
                                                        <span class="text-muted">Unknown product</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        ${p.productName} <span class="text-muted">(${p.productId})</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end">${row[1]}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty requestScope.topViewed}">
                                        <tr><td colspan="2" class="text-muted">No data yet.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <div class="col-lg-6">
                    <div class="card shadow-sm h-100">
                        <div class="card-header bg-dark text-white">
                            Top ordered products
                        </div>
                        <div class="table-responsive">
                            <table class="table table-striped mb-0">
                                <thead>
                                    <tr>
                                        <th>Product</th>
                                        <th class="text-end">Quantity</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${requestScope.topOrdered}" var="row">
                                        <c:set var="p" value="${row[0]}"/>
                                        <tr>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${empty p}">
                                                        <span class="text-muted">Unknown product</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        ${p.productName} <span class="text-muted">(${p.productId})</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end">${row[1]}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty requestScope.topOrdered}">
                                        <tr><td colspan="2" class="text-muted">No data yet.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <div class="col-12">
                    <div class="card shadow-sm">
                        <div class="card-header bg-primary text-white">
                            Orders by segment
                        </div>
                        <div class="table-responsive">
                            <table class="table table-bordered mb-0">
                                <thead>
                                    <tr>
                                        <th>Segment</th>
                                        <th class="text-end">Orders</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${requestScope.ordersBySegment}" var="row">
                                        <tr>
                                            <td>${row[0]}</td>
                                            <td class="text-end">${row[1]}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty requestScope.ordersBySegment}">
                                        <tr><td colspan="2" class="text-muted">No data yet.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </body>
</html>



<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<!DOCTYPE html>
<html>

    <head>

        <title>Shopping Cart</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    </head>

    <body>

        <%@include file="../navbar.jspf" %>

        <div class="container mt-4">

            <h2 class="text-center mb-4">Shopping Cart</h2>

            <c:choose>

                <c:when test="${not empty sessionScope.cart}">

                    <table class="table table-bordered text-center align-middle">

                        <tr>

                            <th>Product</th>
                            <th>Price</th>
                            <th>Quantity</th>
                            <th>Total</th>
                            <th>Action</th>

                        </tr>

                        <c:forEach var="item" items="${sessionScope.cart.items}">

                            <tr>

                                <td>${item.product.productName}</td>

                                <td>
                                    <fmt:formatNumber value="${item.product.price}" type="number" groupingUsed="true" maxFractionDigits="0"/>
                                </td>

                                <td>

                                    <form action="${pageContext.request.contextPath}/MainController" method="get"
                                          class="d-flex justify-content-center">

                                        <input type="hidden" name="action" value="update-cart">

                                        <input type="hidden" name="id" value="${item.product.productId}">

                                        <input type="number"
                                               name="quantity"
                                               value="${item.quantity}"
                                               min="1"
                                               class="form-control w-50 me-2">

                                        <button class="btn btn-primary btn-sm">
                                            Update
                                        </button>

                                    </form>

                                </td>

                                <td>

                                    <fmt:formatNumber value="${item.product.price * item.quantity}" type="number" groupingUsed="true" maxFractionDigits="0"/>

                                </td>

                                <td>

                                    <a href="${pageContext.request.contextPath}/MainController?action=remove-cart&id=${item.product.productId}"
                                       class="btn btn-danger btn-sm">

                                        Remove

                                    </a>

                                </td>

                            </tr>

                        </c:forEach>

                    </table>

                    <h3 class="text-end">

                        Total Price :

                        <span class="text-danger">

                            <fmt:formatNumber value="${sessionScope.cart.totalPrice}" type="number" groupingUsed="true" maxFractionDigits="0"/>

                        </span>

                    </h3>

                    <div class="d-flex justify-content-end mt-3">
                        <form method="post" action="${pageContext.request.contextPath}/checkout">
                            <button class="btn btn-success">
                                Checkout
                            </button>
                        </form>
                    </div>

                </c:when>

                <c:otherwise>

                    <div class="alert alert-warning text-center">

                        Your cart is empty.

                    </div>

                </c:otherwise>

            </c:choose>

        </div>

    </body>

</html>


<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <title>Login</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

        <style>
            body {
                background: linear-gradient(120deg, #36b9cc, #858796);
                min-height: 100vh;
            }

            .login-box {
                width: 400px;
                background: white;
                padding: 40px;
                border-radius: 15px;
            }
        </style>
    </head>

    <body class="d-flex justify-content-center align-items-center">

        <div class="login-box shadow-lg">

            <h3 class="text-center mb-4">Login</h3>

            <c:if test="${not empty error}">
                <div class="alert alert-danger text-center">
                    ${error}
                </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/login" method="post">
                <c:if test="${not empty requestScope.nextAction || not empty param.nextAction}">
                    <input type="hidden" name="nextAction" value="${not empty requestScope.nextAction ? requestScope.nextAction : param.nextAction}">
                </c:if>

                <div class="mb-3">
                    <label>Username</label>
                    <input type="text" name="account" class="form-control"/>
                </div>

                <div class="mb-3">
                    <label>Password</label>
                    <input type="password" name="pass" class="form-control"/>
                </div>

                <button type="submit" class="btn btn-primary">
                    Login
                </button>

            </form>

        </div>

    </body>
</html>
<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <title>Product Store</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

        <style>
            body {
                margin: 0;
                background: linear-gradient(120deg, #4e73df, #1cc88a, #f6c23e);
                background-size: 300% 300%;
                animation: gradientMove 8s ease infinite;
                color: white;
            }

            @keyframes gradientMove {
                0% {
                    background-position: 0% 50%;
                }
                50% {
                    background-position: 100% 50%;
                }
                100% {
                    background-position: 0% 50%;
                }
            }

            .hero {
                min-height: 100vh;
            }

            .cta-btn {
                padding: 12px 40px;
                border-radius: 40px;
                font-size: 18px;
                font-weight: 600;
                transition: 0.3s;
            }

            .cta-btn:hover {
                transform: scale(1.05);
            }
        </style>
    </head>

    <body>

        <div class="container hero d-flex flex-column justify-content-center align-items-center text-center position-relative">

            <div class="position-absolute top-0 end-0 p-3">
                <%
                    model.Account acc = (model.Account) session.getAttribute("account");
                    boolean isAdmin = (acc != null && acc.getRoleInSystem() == 1);
                %>
                <a href="<%= request.getContextPath() %>/login?nextAction=account-list"
                   class="btn btn-outline-light btn-sm">
                    Go to admin
                </a>
            </div>

            <h1 class="display-3 fw-bold mb-4">Welcome To Product Store</h1>

            <a href="<%= request.getContextPath() %>/MainController?action=product-list"
               class="btn btn-light text-dark cta-btn shadow-lg">
                View products
            </a>

        </div>

    </body>
</html>
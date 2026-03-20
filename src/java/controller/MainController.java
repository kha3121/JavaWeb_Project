
package controller;

import dao.DAOProduct;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Account;
import model.Cart;
import model.CustomerInfo;
import model.Product;

@WebServlet(name = "MainController", urlPatterns = {"/MainController"})
public class MainController extends HttpServlet {
    private boolean hasCustomerOrAccount(HttpSession session) {
        if (session == null) return false;
        if (session.getAttribute("account") != null) return true;
        return session.getAttribute(CustomerInfoController.SESSION_CUSTOMER) instanceof CustomerInfo;
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");

        String url = "/view/login.jsp";
        String action = request.getParameter("action");

        if (action == null) {
            action = "product-list";
        }

        action = action.toLowerCase();

        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("account");

        /*
        1 = admin
        others = staff
        staff bị chặn add/update/delete
        */
        if (acc != null && acc.getRoleInSystem() != 1) {

            if (action.equals("product-add")
                    || action.equals("product-upd")
                    || action.equals("product-del")
                    || action.equals("account-add")
                    || action.equals("account-upd")
                    || action.equals("account-del")
                    || action.equals("category-add")
                    || action.equals("category-upd")
                    || action.equals("category-del")) {

                response.sendRedirect("MainController?action=product-list");
                return;
            }
        }

        DAOProduct dao = new DAOProduct();

        switch (action) {

            case "index":
                url = "index.jsp";
                break;

            // LOGIN
            case "login":
                url = "/view/login.jsp";
                break;

            case "logout":
                url = "logout";
                break;

            // ACCOUNT
            case "account-add":
                if (acc != null) url = "add_account";
                break;

            case "account-upd":
                if (acc != null) url = "update_account";
                break;

            case "account-del":
                if (acc != null) url = "delete_account";
                break;

            case "account-list":
                if (acc != null) url = "account";
                break;

            // CATEGORY
            case "category-add":
                if (acc != null) url = "add_category";
                break;

            case "category-list":
                if (acc != null) url = "category";
                break;

            case "category-upd":
                if (acc != null) url = "update_category";
                break;

            case "category-del":
                if (acc != null) url = "delete_category";
                break;

            // PRODUCT
            case "product-add":
                if (acc != null) url = "add_product";
                break;

            case "product-upd":
                if (acc != null) url = "update_product";
                break;

            case "product-del":
                if (acc != null) url = "delete_product";
                break;

            case "product-list":
                url = "product";
                break;

            // SEARCH
            case "product-search":
                String keyword = request.getParameter("keyword");
                String keywordEncoded = "";
                if (keyword != null) {
                    try {
                        keywordEncoded = java.net.URLEncoder.encode(keyword, "UTF-8");
                    } catch (java.io.UnsupportedEncodingException e) {
                        keywordEncoded = keyword;
                    }
                }
                response.sendRedirect("product?action=product-search&keyword=" + keywordEncoded);
                return;

            case "filter-discount":
                String mode = request.getParameter("mode"); // on/off
                String modeEncoded = "";
                if (mode != null) {
                    try {
                        modeEncoded = java.net.URLEncoder.encode(mode, "UTF-8");
                    } catch (java.io.UnsupportedEncodingException e) {
                        modeEncoded = mode;
                    }
                }
                response.sendRedirect("product?action=filter-discount&mode=" + modeEncoded);
                return;

            case "sort-price":
                String dir = request.getParameter("dir"); // asc/desc
                String dirEncoded = "";
                if (dir != null) {
                    try {
                        dirEncoded = java.net.URLEncoder.encode(dir, "UTF-8");
                    } catch (java.io.UnsupportedEncodingException e) {
                        dirEncoded = dir;
                    }
                }
                response.sendRedirect("product?action=sort-price&dir=" + dirEncoded);
                return;

            // PRODUCT DETAIL (public)
            case "product-detail":
                String detailId = request.getParameter("id");
                String detailIdEncoded = "";
                if (detailId != null) {
                    try {
                        detailIdEncoded = java.net.URLEncoder.encode(detailId, "UTF-8");
                    } catch (java.io.UnsupportedEncodingException e) {
                        detailIdEncoded = detailId;
                    }
                }
                response.sendRedirect("product?action=product-detail&id=" + detailIdEncoded);
                return;

            // ADD TO CART
            case "add-to-cart":
                if (!hasCustomerOrAccount(session)) {
                    String idNeed = request.getParameter("id");
                    String next = "add-to-cart";
                    String redirect = request.getContextPath() + "/customer_info?nextAction=" + java.net.URLEncoder.encode(next, "UTF-8");
                    if (idNeed != null && !idNeed.trim().isEmpty()) {
                        redirect += "&id=" + java.net.URLEncoder.encode(idNeed, "UTF-8");
                    }
                    response.sendRedirect(redirect);
                    return;
                }

                String id = request.getParameter("id");
                Product p = dao.searchById(id);

                Cart cart = (Cart) session.getAttribute("cart");

                if (cart == null) {
                    cart = new Cart();
                }

                cart.addProduct(p);
                session.setAttribute("cart", cart);

                response.sendRedirect("MainController?action=view-cart");
                return;

            // VIEW CART
            case "view-cart":
                if (!hasCustomerOrAccount(session)) {
                    response.sendRedirect(request.getContextPath() + "/customer_info?nextAction=view-cart");
                    return;
                }
                url = "/view/cart.jsp";
                break;

            // REMOVE CART
            case "remove-cart":
                if (!hasCustomerOrAccount(session)) {
                    response.sendRedirect(request.getContextPath() + "/customer_info?nextAction=view-cart");
                    return;
                }

                String removeId = request.getParameter("id");
                Cart cartRemove = (Cart) session.getAttribute("cart");

                if (cartRemove != null) {
                    cartRemove.removeProduct(removeId);
                }

                response.sendRedirect("MainController?action=view-cart");
                return;

            // UPDATE CART
            case "update-cart":
                if (!hasCustomerOrAccount(session)) {
                    response.sendRedirect(request.getContextPath() + "/customer_info?nextAction=view-cart");
                    return;
                }

                String updateId = request.getParameter("id");
                int quantity = 1;

                try {
                    quantity = Integer.parseInt(request.getParameter("quantity"));
                } catch (Exception e) {
                }

                Cart cartUpdate = (Cart) session.getAttribute("cart");

                if (cartUpdate != null) {
                    cartUpdate.updateQuantity(updateId, quantity);
                }

                response.sendRedirect("MainController?action=view-cart");
                return;

            default:
                url = "index.jsp";
                break;
        }

        request.getRequestDispatcher(url).forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Main Controller";
    }
}


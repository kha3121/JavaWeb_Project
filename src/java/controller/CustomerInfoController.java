package controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.CustomerInfo;

public class CustomerInfoController extends HttpServlet {

    public static final String SESSION_CUSTOMER = "customer";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/view/customer-info.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String fullName = request.getParameter("fullName");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");

        if (fullName == null || fullName.trim().isEmpty()
                || phone == null || phone.trim().isEmpty()
                || address == null || address.trim().isEmpty()) {
            request.setAttribute("error", "Please fill in full name, phone, and address.");
            request.getRequestDispatcher("/view/customer-info.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute(SESSION_CUSTOMER, new CustomerInfo(fullName.trim(), phone.trim(), address.trim()));

        String nextAction = request.getParameter("nextAction");
        String id = request.getParameter("id");

        if (nextAction == null || nextAction.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/MainController?action=view-cart");
            return;
        }

        String redirect = request.getContextPath() + "/MainController?action=" + java.net.URLEncoder.encode(nextAction, "UTF-8");
        if (id != null && !id.trim().isEmpty()) {
            redirect += "&id=" + java.net.URLEncoder.encode(id, "UTF-8");
        }
        response.sendRedirect(redirect);
    }
}


package controller;

import dao.DAOAnalytics;
import dao.DAOProduct;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Account;
import model.Product;

public class AdminDashboardController extends HttpServlet {

    private boolean isAdmin(Account acc) {
        return acc != null && acc.getRoleInSystem() == 1;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Account acc = (session == null) ? null : (Account) session.getAttribute("account");
        if (!isAdmin(acc)) {
            response.sendRedirect(request.getContextPath() + "/login?nextAction=admin-dashboard");
            return;
        }

        DAOAnalytics analytics = new DAOAnalytics();
        DAOProduct daoProduct = new DAOProduct();

        List<Object[]> topViewedRaw = analytics.topViewed(10);
        List<Object[]> topOrderedRaw = analytics.topOrdered(10);
        List<Object[]> segmentRaw = analytics.ordersBySegment();

        request.setAttribute("totalOrders", analytics.totalOrders());
        request.setAttribute("topViewed", attachProducts(topViewedRaw, daoProduct));
        request.setAttribute("topOrdered", attachProducts(topOrderedRaw, daoProduct));
        request.setAttribute("ordersBySegment", segmentRaw);

        request.getRequestDispatcher("/view/admin-dashboard.jsp").forward(request, response);
    }

    private List<Object[]> attachProducts(List<Object[]> raw, DAOProduct dao) {
        List<Object[]> out = new ArrayList<>();
        if (raw == null) return out;
        for (Object[] r : raw) {
            if (r == null || r.length < 2) continue;
            String productId = String.valueOf(r[0]);
            int count = (r[1] instanceof Number) ? ((Number) r[1]).intValue() : 0;
            Product p = dao.searchById(productId);
            out.add(new Object[]{p, count});
        }
        return out;
    }
}


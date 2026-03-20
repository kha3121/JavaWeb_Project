package filter;

import java.io.IOException;
import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
            FilterChain chain) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);

        String uri = req.getRequestURI();
        if (uri != null && (uri.endsWith("/login") || uri.endsWith("/logout") || uri.endsWith("/index.jsp"))) {
            chain.doFilter(request, response);
            return;
        }

        // Public actions under MainController
        String action = req.getParameter("action");
        if (uri != null && uri.endsWith("/MainController")) {
            if (action == null) {
                chain.doFilter(request, response);
                return;
            }

            String a = action.toLowerCase();
            if (a.equals("login")
                    || a.equals("logout")
                    || a.equals("product-list")
                    || a.equals("product-search")
                    || a.equals("product-detail")
                    || a.equals("filter-category")
                    || a.equals("filter-price")
                    || a.equals("filter-discount")
                    || a.equals("sort-price")
                    || a.equals("view-cart")
                    || a.equals("add-to-cart")
                    || a.equals("update-cart")
                    || a.equals("remove-cart")
                    || a.equals("index")) {
                chain.doFilter(request, response);
                return;
            }
        }

        if (session == null || session.getAttribute("account") == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        chain.doFilter(request, response);
    }
}
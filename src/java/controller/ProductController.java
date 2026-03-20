package controller;

import dao.DAOCategory;
import dao.DAOAnalytics;
import dao.DAOProduct;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import model.Account;
import model.Category;
import model.Product;
import utils.UserSegmentation;

public class ProductController extends HttpServlet {

    private static final int VIEWED_MAX = 10;
    private static final String COOKIE_VIEWED = "viewedProductIds";

    @SuppressWarnings("unchecked")
    private void recordViewed(HttpSession session, Product p) {
        if (session == null || p == null || p.getProductId() == null) {
            return;
        }
        List<String> viewed = (List<String>) session.getAttribute("viewedProductIds");
        if (viewed == null) {
            viewed = new ArrayList<>();
        }
        viewed.remove(p.getProductId());
        viewed.add(0, p.getProductId());
        while (viewed.size() > VIEWED_MAX) {
            viewed.remove(viewed.size() - 1);
        }
        session.setAttribute("viewedProductIds", viewed);
    }

    private List<String> readViewedIdsFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return new ArrayList<>();
        }
        for (Cookie c : cookies) {
            if (c != null && COOKIE_VIEWED.equals(c.getName())) {
                String raw = c.getValue();
                if (raw == null || raw.trim().isEmpty()) {
                    return new ArrayList<>();
                }
                String[] parts = raw.split("\\|");
                List<String> ids = new ArrayList<>();
                for (String part : parts) {
                    if (part == null) {
                        continue;
                    }
                    String id;
                    try {
                        id = java.net.URLDecoder.decode(part, "UTF-8");
                    } catch (Exception e) {
                        id = part;
                    }
                    if (!id.trim().isEmpty() && !ids.contains(id)) {
                        ids.add(id);
                    }
                    if (ids.size() >= VIEWED_MAX) {
                        break;
                    }
                }
                return ids;
            }
        }
        return new ArrayList<>();
    }

    @SuppressWarnings("unchecked")
    private void writeViewedCookieFromSession(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        Object v = session.getAttribute("viewedProductIds");
        if (!(v instanceof List)) {
            return;
        }
        List<String> viewed = (List<String>) v;
        if (viewed == null || viewed.isEmpty()) {
            Cookie ck = new Cookie(COOKIE_VIEWED, "");
            String path = request.getContextPath();
            ck.setPath((path == null || path.isEmpty()) ? "/" : path);
            ck.setMaxAge(0);
            response.addCookie(ck);
            return;
        }

        StringJoiner sj = new StringJoiner("|");
        int count = 0;
        for (String id : viewed) {
            if (id == null || id.trim().isEmpty()) {
                continue;
            }
            try {
                sj.add(java.net.URLEncoder.encode(id, "UTF-8"));
            } catch (Exception e) {
                sj.add(id);
            }
            count++;
            if (count >= VIEWED_MAX) {
                break;
            }
        }
        Cookie ck = new Cookie(COOKIE_VIEWED, sj.toString());
        String path = request.getContextPath();
        ck.setPath((path == null || path.isEmpty()) ? "/" : path);
        ck.setMaxAge(7 * 24 * 60 * 60); // 7 days
        response.addCookie(ck);
    }

    @SuppressWarnings("unchecked")
    private void attachUserContext(HttpServletRequest request, DAOProduct dao) {
        HttpSession session = request.getSession(true);

        List<String> viewedIds = (List<String>) session.getAttribute("viewedProductIds");
        if (viewedIds == null || viewedIds.isEmpty()) {
            viewedIds = readViewedIdsFromCookie(request);
            if (!viewedIds.isEmpty()) {
                session.setAttribute("viewedProductIds", viewedIds);
            }
        }
        if (viewedIds == null || viewedIds.isEmpty()) {
            session.setAttribute("userSegment", "Unknown");
            request.setAttribute("viewedProducts", new ArrayList<Product>());
            return;
        }

        List<Product> viewedProducts = new ArrayList<>();
        for (String id : viewedIds) {
            Product p = dao.searchById(id);
            if (p != null) {
                viewedProducts.add(p);
            }
        }

        String segment = UserSegmentation.segmentFromViewed(viewedProducts);
        session.setAttribute("userSegment", segment);
        request.setAttribute("viewedProducts", viewedProducts);
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String action = request.getParameter("action");
        boolean adminView = "1".equals(request.getParameter("adminView"));
        request.setAttribute("adminView", adminView);
        DAOProduct dao = new DAOProduct();
        List<Category> categoriesRaw = new DAOCategory().listAll();
        // UI guard: avoid duplicated category names if DB has duplicates
        Map<String, Category> uniqByName = new LinkedHashMap<>();
        for (Category c : categoriesRaw) {
            if (c == null || c.getCategoryName() == null) {
                continue;
            }
            String key = c.getCategoryName().trim().toLowerCase();
            if (!uniqByName.containsKey(key)) {
                uniqByName.put(key, c);
            }
        }
        request.setAttribute("categories", new ArrayList<>(uniqByName.values()));
        attachUserContext(request, dao);

        // nếu không có action -> list product
        if (action == null) {
            List<Product> listPro = dao.listAll();
            request.setAttribute("listPro", listPro);
            request.getRequestDispatcher("/view/list-product.jsp").forward(request, response);
            return;
        }

        switch (action) {

            // =============================
            // LIST PRODUCT
            // =============================
            case "product-list":

                List<Product> listPro = dao.listAll();
                request.setAttribute("listPro", listPro);
                request.getRequestDispatcher("/view/list-product.jsp").forward(request, response);

                break;

            // =============================
            // SEARCH PRODUCT
            // =============================
            case "product-search":

                String keyword = request.getParameter("keyword");

                List<Product> listSearch = dao.searchByName(keyword);

                request.setAttribute("listPro", listSearch);
                request.getRequestDispatcher("/view/list-product.jsp").forward(request, response);

                break;

            // =============================
            // FILTER CATEGORY
            // =============================
            case "filter-category":

                String categoryName = request.getParameter("categoryName");
                if (categoryName == null || categoryName.trim().isEmpty()) {
                    List<Product> listAll = dao.listAll();
                    request.setAttribute("listPro", listAll);
                } else {
                    List<Product> listCate = dao.filterByCategoryName(categoryName);
                    request.setAttribute("listPro", listCate);
                }
                request.getRequestDispatcher("/view/list-product.jsp").forward(request, response);

                break;

            // =============================
            // FILTER PRICE
            // =============================
            case "filter-price":

                int min = Integer.parseInt(request.getParameter("min"));
                int max = Integer.parseInt(request.getParameter("max"));

                List<Product> listPrice = dao.filterByPrice(min, max);

                request.setAttribute("listPro", listPrice);
                request.getRequestDispatcher("/view/list-product.jsp").forward(request, response);

                break;

            // =============================
            // FILTER DISCOUNT
            // =============================
            case "filter-discount":
                String mode = request.getParameter("mode"); // on/off
                boolean hasDiscount = !"off".equalsIgnoreCase(mode);
                List<Product> listDiscount = dao.filterByDiscount(hasDiscount);
                request.setAttribute("listPro", listDiscount);
                request.getRequestDispatcher("/view/list-product.jsp").forward(request, response);
                break;

            // =============================
            // SORT PRICE
            // =============================
            case "sort-price":
                String dir = request.getParameter("dir"); // asc/desc
                boolean asc = !"desc".equalsIgnoreCase(dir);
                List<Product> listSorted = dao.sortByPrice(asc);
                request.setAttribute("listPro", listSorted);
                request.getRequestDispatcher("/view/list-product.jsp").forward(request, response);
                break;

            // =============================
            // PRODUCT DETAIL
            // =============================
            case "product-detail":
                String id = request.getParameter("id");
                Product p = dao.searchById(id);
                if (p == null) {
                    response.sendRedirect("MainController?action=product-list");
                    return;
                }
                HttpSession session = request.getSession();
                recordViewed(session, p);
                writeViewedCookieFromSession(request, response);
                attachUserContext(request, dao);
                String viewerKey = (session.getAttribute("account") != null)
                        ? ((model.Account) session.getAttribute("account")).getAccount()
                        : session.getId();
                new DAOAnalytics().recordProductView(id, viewerKey);
                request.setAttribute("product", p);
                request.getRequestDispatcher("/view/product-detail.jsp").forward(request, response);
                break;

            default:

                List<Product> list = dao.listAll();
                request.setAttribute("listPro", list);
                request.getRequestDispatcher("/view/list-product.jsp").forward(request, response);
        }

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
        return "Product Controller";
    }

}

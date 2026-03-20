package controller;

import dao.ConnectDB;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Account;
import model.Cart;
import model.CartItem;
import model.CustomerInfo;

public class CheckoutController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/MainController?action=view-cart");
            return;
        }

        Account acc = (Account) session.getAttribute("account");
        CustomerInfo customer = (CustomerInfo) session.getAttribute(CustomerInfoController.SESSION_CUSTOMER);
        if (acc == null && customer == null) {
            response.sendRedirect(request.getContextPath() + "/customer_info?nextAction=view-cart");
            return;
        }

        String fullName = (acc != null) ? (acc.getFirstName() + " " + acc.getLastName()) : customer.getFullName();
        String phone = (acc != null) ? (acc.getPhone() == null ? "" : acc.getPhone()) : customer.getPhone();
        String address = (acc != null) ? "Admin/Staff" : customer.getAddress();
        String segment = (String) session.getAttribute("userSegment");
        if (segment == null) segment = "Unknown";

        Connection con = null;
        try {
            con = ConnectDB.getConnection();
            con.setAutoCommit(false);

            // ensure schema (same DDL as analytics, but kept local to avoid dependency)
            PreparedStatement ddl1 = con.prepareStatement(
                    "IF OBJECT_ID('dbo.orders','U') IS NULL\n"
                    + "BEGIN\n"
                    + "  CREATE TABLE dbo.orders(\n"
                    + "    orderId INT IDENTITY(1,1) PRIMARY KEY,\n"
                    + "    fullName NVARCHAR(100) NOT NULL,\n"
                    + "    phone NVARCHAR(20) NOT NULL,\n"
                    + "    address NVARCHAR(300) NOT NULL,\n"
                    + "    segment NVARCHAR(30) NULL,\n"
                    + "    createdAt DATETIME NOT NULL DEFAULT GETDATE(),\n"
                    + "    total BIGINT NOT NULL DEFAULT 0\n"
                    + "  );\n"
                    + "END"
            );
            ddl1.executeUpdate();
            PreparedStatement ddl2 = con.prepareStatement(
                    "IF OBJECT_ID('dbo.order_items','U') IS NULL\n"
                    + "BEGIN\n"
                    + "  CREATE TABLE dbo.order_items(\n"
                    + "    orderItemId INT IDENTITY(1,1) PRIMARY KEY,\n"
                    + "    orderId INT NOT NULL,\n"
                    + "    productId VARCHAR(10) NOT NULL,\n"
                    + "    quantity INT NOT NULL,\n"
                    + "    unitPrice INT NOT NULL,\n"
                    + "    CONSTRAINT FK_order_items_orders FOREIGN KEY(orderId) REFERENCES dbo.orders(orderId) ON DELETE CASCADE,\n"
                    + "    CONSTRAINT FK_order_items_products FOREIGN KEY(productId) REFERENCES dbo.products(productId)\n"
                    + "  );\n"
                    + "END"
            );
            ddl2.executeUpdate();

            long total = 0;
            for (CartItem item : cart.getItems()) {
                total += (long) item.getProduct().getPrice() * (long) item.getQuantity();
            }

            PreparedStatement psOrder = con.prepareStatement(
                    "INSERT INTO dbo.orders(fullName, phone, address, segment, total) VALUES(?,?,?,?,?)",
                    PreparedStatement.RETURN_GENERATED_KEYS
            );
            psOrder.setString(1, fullName);
            psOrder.setString(2, phone);
            psOrder.setString(3, address);
            psOrder.setString(4, segment);
            psOrder.setLong(5, total);
            psOrder.executeUpdate();

            int orderId = -1;
            ResultSet keys = psOrder.getGeneratedKeys();
            if (keys.next()) {
                orderId = keys.getInt(1);
            }
            if (orderId <= 0) {
                throw new RuntimeException("Cannot create order");
            }

            PreparedStatement psItem = con.prepareStatement(
                    "INSERT INTO dbo.order_items(orderId, productId, quantity, unitPrice) VALUES(?,?,?,?)"
            );
            for (CartItem item : cart.getItems()) {
                psItem.setInt(1, orderId);
                psItem.setString(2, item.getProduct().getProductId());
                psItem.setInt(3, item.getQuantity());
                psItem.setInt(4, item.getProduct().getPrice());
                psItem.addBatch();
            }
            psItem.executeBatch();

            con.commit();

            session.removeAttribute("cart");
            response.sendRedirect(request.getContextPath() + "/view/thank-you.jsp?orderId=" + orderId);
        } catch (Exception e) {
            try {
                if (con != null) con.rollback();
            } catch (Exception ex) {
                // ignore
            }
            response.sendRedirect(request.getContextPath() + "/MainController?action=view-cart");
        } finally {
            try {
                if (con != null) con.close();
            } catch (Exception e) {
                // ignore
            }
        }
    }
}


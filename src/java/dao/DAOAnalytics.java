package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DAOAnalytics {

    private static volatile boolean schemaReady = false;

    private void ensureSchema() {
        if (schemaReady) {
            return;
        }
        synchronized (DAOAnalytics.class) {
            if (schemaReady) {
                return;
            }
            try {
                Connection con = ConnectDB.getConnection();
                Statement st = con.createStatement();

                st.executeUpdate(
                        "IF OBJECT_ID('dbo.product_views','U') IS NULL\n"
                        + "BEGIN\n"
                        + "  CREATE TABLE dbo.product_views(\n"
                        + "    viewId INT IDENTITY(1,1) PRIMARY KEY,\n"
                        + "    productId VARCHAR(10) NOT NULL,\n"
                        + "    viewerKey NVARCHAR(100) NULL,\n"
                        + "    viewedAt DATETIME NOT NULL DEFAULT GETDATE(),\n"
                        + "    CONSTRAINT FK_product_views_products FOREIGN KEY(productId) REFERENCES dbo.products(productId)\n"
                        + "  );\n"
                        + "END"
                );

                st.executeUpdate(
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

                st.executeUpdate(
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

                st.close();
                con.close();
            } catch (Exception e) {
                // ignore; tables may already exist or DB permissions limited
            }
            schemaReady = true;
        }
    }

    public void recordProductView(String productId, String viewerKey) {
        ensureSchema();
        try {
            Connection con = ConnectDB.getConnection();
            String sql = "INSERT INTO dbo.product_views(productId, viewerKey) VALUES(?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, productId);
            ps.setString(2, viewerKey);
            ps.executeUpdate();
            con.close();
        } catch (Exception e) {
            // ignore
        }
    }

    public List<Object[]> topViewed(int limit) {
        ensureSchema();
        List<Object[]> rows = new ArrayList<>();
        try {
            Connection con = ConnectDB.getConnection();
            String sql = "SELECT TOP " + limit + " productId, COUNT(*) AS views "
                    + "FROM dbo.product_views "
                    + "GROUP BY productId "
                    + "ORDER BY views DESC";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rows.add(new Object[]{rs.getString("productId"), rs.getInt("views")});
            }
            con.close();
        } catch (Exception e) {
            // ignore
        }
        return rows;
    }

    public List<Object[]> topOrdered(int limit) {
        ensureSchema();
        List<Object[]> rows = new ArrayList<>();
        try {
            Connection con = ConnectDB.getConnection();
            String sql = "SELECT TOP " + limit + " productId, SUM(quantity) AS qty "
                    + "FROM dbo.order_items "
                    + "GROUP BY productId "
                    + "ORDER BY qty DESC";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rows.add(new Object[]{rs.getString("productId"), rs.getInt("qty")});
            }
            con.close();
        } catch (Exception e) {
            // ignore
        }
        return rows;
    }

    public List<Object[]> ordersBySegment() {
        ensureSchema();
        List<Object[]> rows = new ArrayList<>();
        try {
            Connection con = ConnectDB.getConnection();
            String sql = "SELECT ISNULL(segment,'Unknown') AS segment, COUNT(*) AS orders "
                    + "FROM dbo.orders "
                    + "GROUP BY ISNULL(segment,'Unknown') "
                    + "ORDER BY orders DESC";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rows.add(new Object[]{rs.getString("segment"), rs.getInt("orders")});
            }
            con.close();
        } catch (Exception e) {
            // ignore
        }
        return rows;
    }

    public int totalOrders() {
        ensureSchema();
        int n = 0;
        try {
            Connection con = ConnectDB.getConnection();
            String sql = "SELECT COUNT(*) AS c FROM dbo.orders";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                n = rs.getInt("c");
            }
            con.close();
        } catch (Exception e) {
            // ignore
        }
        return n;
    }
}


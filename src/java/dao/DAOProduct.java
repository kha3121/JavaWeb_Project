package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Account;
import model.Category;
import model.Product;

public class DAOProduct implements Accessible<Product> {

    @Override
    public int insert(Product obj) {

        int result = 0;

        try {

            Connection con = ConnectDB.getConnection();

            String sql = "INSERT INTO products VALUES(?,?,?,?,?,?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, obj.getProductId());
            ps.setString(2, obj.getProductName());
            ps.setString(3, obj.getProductImage());
            ps.setString(4, obj.getBrief());
            ps.setDate(5, obj.getPostedDate());
            ps.setInt(6, obj.getTypeId().getTypeId());
            ps.setString(7, obj.getAccount().getAccount());
            ps.setString(8, obj.getUnit());
            ps.setInt(9, obj.getPrice());
            ps.setInt(10, obj.getDiscount());

            result = ps.executeUpdate();

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    @Override
    public List<Product> listAll() {

        List<Product> list = new ArrayList<>();

        try {

            Connection con = ConnectDB.getConnection();

            String sql = "SELECT * FROM products";

            PreparedStatement ps = con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Category c = new DAOCategory().searchById(rs.getString("typeId"));
                Account a = new DAOAccount().searchById(rs.getString("account"));

                Product p = new Product(
                        rs.getString("productId"),
                        rs.getString("productName"),
                        rs.getString("productImage"),
                        rs.getString("brief"),
                        rs.getDate("postedDate"),
                        c,
                        a,
                        rs.getString("unit"),
                        rs.getInt("price"),
                        rs.getInt("discount")
                );

                list.add(p);
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    @Override
    public int update(Product obj) {

        int result = 0;

        try {

            Connection con = ConnectDB.getConnection();

            String sql = "UPDATE products SET "
                    + "productName=?,"
                    + "productImage=?,"
                    + "brief=?,"
                    + "postedDate=?,"
                    + "typeId=?,"
                    + "account=?,"
                    + "unit=?,"
                    + "price=?,"
                    + "discount=? "
                    + "WHERE productId=?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, obj.getProductName());
            ps.setString(2, obj.getProductImage());
            ps.setString(3, obj.getBrief());
            ps.setDate(4, obj.getPostedDate());
            ps.setInt(5, obj.getTypeId().getTypeId());
            ps.setString(6, obj.getAccount().getAccount());
            ps.setString(7, obj.getUnit());
            ps.setInt(8, obj.getPrice());
            ps.setInt(9, obj.getDiscount());
            ps.setString(10, obj.getProductId());

            result = ps.executeUpdate();

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    @Override
    public int delete(Product obj) {

        int result = 0;

        try {

            Connection con = ConnectDB.getConnection();

            String sql = "DELETE FROM products WHERE productId=?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, obj.getProductId());

            result = ps.executeUpdate();

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    @Override
    public Product searchById(String id) {

        Product p = null;

        try {

            Connection con = ConnectDB.getConnection();

            String sql = "SELECT * FROM products WHERE productId=?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                Category c = new DAOCategory().searchById(rs.getString("typeId"));
                Account a = new DAOAccount().searchById(rs.getString("account"));

                p = new Product(
                        rs.getString("productId"),
                        rs.getString("productName"),
                        rs.getString("productImage"),
                        rs.getString("brief"),
                        rs.getDate("postedDate"),
                        c,
                        a,
                        rs.getString("unit"),
                        rs.getInt("price"),
                        rs.getInt("discount")
                );
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return p;
    }

    public List<Product> searchByName(String name) {

        List<Product> list = new ArrayList<>();

        try {

            Connection con = ConnectDB.getConnection();

            String sql = "SELECT * FROM products WHERE productName LIKE ?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, "%" + name + "%");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Category c = new DAOCategory().searchById(rs.getString("typeId"));
                Account a = new DAOAccount().searchById(rs.getString("account"));

                Product p = new Product(
                        rs.getString("productId"),
                        rs.getString("productName"),
                        rs.getString("productImage"),
                        rs.getString("brief"),
                        rs.getDate("postedDate"),
                        c,
                        a,
                        rs.getString("unit"),
                        rs.getInt("price"),
                        rs.getInt("discount")
                );

                list.add(p);
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<Product> filterByCategory(String typeId) {

        List<Product> list = new ArrayList<>();

        try {

            Connection con = ConnectDB.getConnection();

            String sql = "SELECT * FROM products WHERE typeId=?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, typeId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Category c = new DAOCategory().searchById(rs.getString("typeId"));
                Account a = new DAOAccount().searchById(rs.getString("account"));

                Product p = new Product(
                        rs.getString("productId"),
                        rs.getString("productName"),
                        rs.getString("productImage"),
                        rs.getString("brief"),
                        rs.getDate("postedDate"),
                        c,
                        a,
                        rs.getString("unit"),
                        rs.getInt("price"),
                        rs.getInt("discount")
                );

                list.add(p);
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<Product> filterByCategoryName(String categoryName) {
        List<Product> list = new ArrayList<>();
        try {
            Connection con = ConnectDB.getConnection();
            String sql = "SELECT p.* "
                    + "FROM products p "
                    + "JOIN categories c ON p.typeId = c.typeId "
                    + "WHERE c.categoryName = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, categoryName);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Category c = new DAOCategory().searchById(rs.getString("typeId"));
                Account a = new DAOAccount().searchById(rs.getString("account"));
                Product p = new Product(
                        rs.getString("productId"),
                        rs.getString("productName"),
                        rs.getString("productImage"),
                        rs.getString("brief"),
                        rs.getDate("postedDate"),
                        c,
                        a,
                        rs.getString("unit"),
                        rs.getInt("price"),
                        rs.getInt("discount")
                );
                list.add(p);
            }
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Product> filterByPrice(int min, int max) {

        List<Product> list = new ArrayList<>();

        try {

            Connection con = ConnectDB.getConnection();

            String sql = "SELECT * FROM products WHERE price BETWEEN ? AND ?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, min);
            ps.setInt(2, max);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Category c = new DAOCategory().searchById(rs.getString("typeId"));
                Account a = new DAOAccount().searchById(rs.getString("account"));

                Product p = new Product(
                        rs.getString("productId"),
                        rs.getString("productName"),
                        rs.getString("productImage"),
                        rs.getString("brief"),
                        rs.getDate("postedDate"),
                        c,
                        a,
                        rs.getString("unit"),
                        rs.getInt("price"),
                        rs.getInt("discount")
                );

                list.add(p);
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<Product> filterByDiscount(boolean hasDiscount) {
        List<Product> list = new ArrayList<>();
        try {
            Connection con = ConnectDB.getConnection();
            String sql = hasDiscount
                    ? "SELECT * FROM products WHERE discount > 0"
                    : "SELECT * FROM products WHERE discount = 0";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Category c = new DAOCategory().searchById(rs.getString("typeId"));
                Account a = new DAOAccount().searchById(rs.getString("account"));
                Product p = new Product(
                        rs.getString("productId"),
                        rs.getString("productName"),
                        rs.getString("productImage"),
                        rs.getString("brief"),
                        rs.getDate("postedDate"),
                        c,
                        a,
                        rs.getString("unit"),
                        rs.getInt("price"),
                        rs.getInt("discount")
                );
                list.add(p);
            }
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Product> sortByPrice(boolean asc) {
        List<Product> list = new ArrayList<>();
        try {
            Connection con = ConnectDB.getConnection();
            String sql = "SELECT * FROM products ORDER BY price " + (asc ? "ASC" : "DESC");
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Category c = new DAOCategory().searchById(rs.getString("typeId"));
                Account a = new DAOAccount().searchById(rs.getString("account"));
                Product p = new Product(
                        rs.getString("productId"),
                        rs.getString("productName"),
                        rs.getString("productImage"),
                        rs.getString("brief"),
                        rs.getDate("postedDate"),
                        c,
                        a,
                        rs.getString("unit"),
                        rs.getInt("price"),
                        rs.getInt("discount")
                );
                list.add(p);
            }
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}

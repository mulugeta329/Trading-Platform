package com.trading.modules;

import com.google.gson.Gson;
import com.trading.database.DatabaseConfig;
import com.trading.models.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductModule {
    private final Gson gson = new Gson();

    public String getAllProducts() {
        try {
            List<Product> products = new ArrayList<>();
            Connection conn = DatabaseConfig.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM products ORDER BY id DESC");

            while (rs.next()) {
                products.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("seller_id")
                ));
            }
            conn.close();
            return gson.toJson(products);
        } catch (SQLException e) {
            return "[]";
        }
    }

    public Product getProductById(int productId) throws SQLException {
        Connection conn = DatabaseConfig.getConnection();
        PreparedStatement stmt = conn.prepareStatement("SELECT * FROM products WHERE id = ?");
        stmt.setInt(1, productId);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            Product product = new Product(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("seller_id")
            );
            conn.close();
            return product;
        }
        conn.close();
        return null;
    }
}
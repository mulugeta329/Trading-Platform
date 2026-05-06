package com.trading.modules;

import com.google.gson.Gson;
import com.trading.database.DatabaseConfig;
import com.trading.models.Product;
import java.sql.*;
import java.util.Map;
import java.util.HashMap;

public class OrderModule {
    private final ProductModule productModule;
    private final Gson gson;

    public OrderModule(ProductModule productModule, Object userModule) {
        this.productModule = productModule;
        this.gson = new Gson();
    }

    public String placeOrder(String requestBody) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Double> data = gson.fromJson(requestBody, Map.class);
            int buyerId = data.get("buyerId").intValue();
            int productId = data.get("productId").intValue();

            // EVIDENCE: MODULE INTERACTION - OrderModule calls ProductModule
            System.out.println("\n========== MODULE INTERACTION ==========");
            System.out.println("OrderModule → ProductModule.getProductById(" + productId + ")");
            Product product = productModule.getProductById(productId);

            if (product == null) {
                return "{\"error\":\"Product not found\"}";
            }
            System.out.println("✅ Product found: " + product.name);

            System.out.println("OrderModule → Saving to database...");
            Connection conn = DatabaseConfig.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO orders (buyer_id, product_id, status) VALUES (?, ?, 'COMPLETED')"
            );
            stmt.setInt(1, buyerId);
            stmt.setInt(2, productId);
            stmt.executeUpdate();
            conn.close();
            System.out.println("✅ Order saved!");
            System.out.println("========================================\n");

            Map<String, Object> result = new HashMap<>();
            result.put("message", "Order placed successfully!");
            result.put("product", product.name);
            result.put("total", product.price);
            return gson.toJson(result);

        } catch (SQLException e) {
            return "{\"error\":\"Database error\"}";
        }
    }
}
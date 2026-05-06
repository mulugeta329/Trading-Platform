package com.trading;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.trading.modules.ProductModule;
import com.trading.modules.OrderModule;
import com.trading.database.DatabaseConfig;
import com.google.gson.Gson;
import java.net.InetSocketAddress;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.Map;
import java.util.HashMap;

public class SimpleServer {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8081), 0);

        ProductModule productModule = new ProductModule();
        OrderModule orderModule = new OrderModule(productModule, null);
        Gson gson = new Gson();

        // GET /api/products - View all products
        server.createContext("/api/products", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) {
                try {
                    if ("GET".equals(exchange.getRequestMethod())) {
                        String response = productModule.getAllProducts();
                        exchange.getResponseHeaders().set("Content-Type", "application/json");
                        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                        exchange.sendResponseHeaders(200, response.getBytes().length);
                        OutputStream os = exchange.getResponseBody();
                        os.write(response.getBytes());
                        os.close();
                        System.out.println("✅ GET /api/products");
                    }
                    else if ("POST".equals(exchange.getRequestMethod())) {
                        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                        @SuppressWarnings("unchecked")
                        Map<String, Object> data = gson.fromJson(body, Map.class);
                        String name = (String) data.get("name");
                        double price = ((Number) data.get("price")).doubleValue();
                        int sellerId = ((Number) data.get("sellerId")).intValue();

                        Connection conn = DatabaseConfig.getConnection();
                        PreparedStatement stmt = conn.prepareStatement(
                                "INSERT INTO products (name, price, seller_id) VALUES (?, ?, ?)",
                                Statement.RETURN_GENERATED_KEYS
                        );
                        stmt.setString(1, name);
                        stmt.setDouble(2, price);
                        stmt.setInt(3, sellerId);
                        stmt.executeUpdate();
                        conn.close();

                        Map<String, Object> response = new HashMap<>();
                        response.put("message", "Product listed successfully!");
                        response.put("id", 0);
                        String jsonResponse = gson.toJson(response);
                        exchange.getResponseHeaders().set("Content-Type", "application/json");
                        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                        exchange.sendResponseHeaders(201, jsonResponse.getBytes().length);
                        OutputStream os = exchange.getResponseBody();
                        os.write(jsonResponse.getBytes());
                        os.close();
                        System.out.println("✅ POST /api/products - New product listed");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        // POST /api/orders - Buy a product
        server.createContext("/api/orders", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) {
                try {
                    if ("POST".equals(exchange.getRequestMethod())) {
                        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                        System.out.println("📦 Received: " + body);

                        String response = orderModule.placeOrder(body);
                        exchange.getResponseHeaders().set("Content-Type", "application/json");
                        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                        exchange.sendResponseHeaders(200, response.getBytes().length);
                        OutputStream os = exchange.getResponseBody();
                        os.write(response.getBytes());
                        os.close();
                        System.out.println("✅ POST /api/orders");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        server.setExecutor(null);
        server.start();

        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║   🚀 SERVER RUNNING ON PORT 8081           ║");
        System.out.println("╠════════════════════════════════════════════╣");
        System.out.println("║   GET  /api/products  - View products     ║");
        System.out.println("║   POST /api/products - Sell product       ║");
        System.out.println("║   POST /api/orders   - Buy product        ║");
        System.out.println("╚════════════════════════════════════════════╝\n");
    }
}
package com.trading.modules;

import com.trading.database.DatabaseConfig;
import com.trading.models.User;
import java.sql.*;

public class UserModule {

    public User getUserById(int id) throws SQLException {
        Connection conn = DatabaseConfig.getConnection();
        PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE id = ?");
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            User u = new User(rs.getInt("id"), rs.getString("name"), rs.getString("email"));
            conn.close();
            return u;
        }
        conn.close();
        return null;
    }
}

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DBConnect {
    private static final String DB_HOST_URL = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/shopping_mall?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "1234";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            initializeDatabase();
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. Please add the connector jar to the classpath.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Error initializing database:");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private static void initializeDatabase() throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_HOST_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS shopping_mall");
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement()) {

            // users table with UNIQUE constraint on username and admin flag
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "username VARCHAR(50) UNIQUE,"
                    + "password VARCHAR(50),"
                    + "is_admin BOOLEAN DEFAULT false"
                    + ")");

            // Ensure required columns exist by querying INFORMATION_SCHEMA and adding if missing
            try (Connection checkConn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                 Statement checkStmt = checkConn.createStatement()) {

                // helper lambda equivalent: check and add column
                java.util.Map<String, String> requiredColumns = new java.util.HashMap<>();
                requiredColumns.put("users.is_admin", "ALTER TABLE users ADD COLUMN is_admin BOOLEAN DEFAULT false");
                requiredColumns.put("shops.shop_owner_id", "ALTER TABLE shops ADD COLUMN shop_owner_id INT");
                requiredColumns.put("shops.description", "ALTER TABLE shops ADD COLUMN description TEXT");
                requiredColumns.put("products.description", "ALTER TABLE products ADD COLUMN description TEXT");
                requiredColumns.put("products.category", "ALTER TABLE products ADD COLUMN category VARCHAR(50)");
                requiredColumns.put("bills.shop_id", "ALTER TABLE bills ADD COLUMN shop_id INT");

                for (java.util.Map.Entry<String, String> entry : requiredColumns.entrySet()) {
                    String[] parts = entry.getKey().split("\\.");
                    String table = parts[0];
                    String column = parts[1];

                    String q = "SELECT COUNT(*) AS cnt FROM INFORMATION_SCHEMA.COLUMNS " +
                               "WHERE TABLE_SCHEMA = 'shopping_mall' AND TABLE_NAME = '" + table + "' " +
                               "AND COLUMN_NAME = '" + column + "'";
                    try (ResultSet rs = checkStmt.executeQuery(q)) {
                        if (rs.next()) {
                            int cnt = rs.getInt("cnt");
                            if (cnt == 0) {
                                try {
                                    checkStmt.executeUpdate(entry.getValue());
                                } catch (SQLException ex) {
                                    // ignore individual failures but continue
                                }
                            }
                        }
                    }
                }
            }

            // Recreate admin account to ensure proper setup
            try {
                // First try to delete if exists
                stmt.executeUpdate("DELETE FROM users WHERE username='admin'");
            } catch (SQLException ignore) {}

            // Then create fresh admin account
            stmt.executeUpdate("INSERT INTO users (username, password, is_admin) VALUES ('admin', 'admin123', true)");

            // Create shop_owners table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS shop_owners ("
                    + "user_id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "username VARCHAR(50) UNIQUE,"
                    + "password VARCHAR(50),"
                    + "email VARCHAR(100),"
                    + "phone VARCHAR(15)"
                    + ")");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS shops ("
                    + "shop_id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "shop_name VARCHAR(100),"
                    + "description TEXT,"
                    + "shop_owner_id INT,"
                    + "FOREIGN KEY (shop_owner_id) REFERENCES shop_owners(user_id) ON DELETE CASCADE"
                    + ")");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS products ("
                    + "product_id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "product_name VARCHAR(100),"
                    + "description TEXT,"
                    + "price DECIMAL(10,2),"
                    + "quantity INT,"
                    + "shop_id INT,"
                    + "category VARCHAR(50),"
                    + "FOREIGN KEY (shop_id) REFERENCES shops(shop_id) ON DELETE CASCADE"
                    + ")");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS bills ("
                    + "bill_id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "customer_name VARCHAR(100),"
                    + "total_amount DECIMAL(10,2),"
                    + "bill_date DATETIME DEFAULT CURRENT_TIMESTAMP,"
                    + "shop_id INT,"
                    + "FOREIGN KEY (shop_id) REFERENCES shops(shop_id) ON DELETE SET NULL"
                    + ")");

            // Create bill_items table to track individual items in bills
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS bill_items ("
                    + "item_id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "bill_id INT,"
                    + "product_id INT,"
                    + "quantity INT,"
                    + "price_per_unit DECIMAL(10,2),"
                    + "total_price DECIMAL(10,2),"
                    + "FOREIGN KEY (bill_id) REFERENCES bills(bill_id) ON DELETE CASCADE,"
                    + "FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE SET NULL"
                    + ")");

            // Ensure important columns added to existing tables (for older DBs)
            try {
                stmt.executeUpdate("ALTER TABLE shops ADD COLUMN IF NOT EXISTS shop_owner_id INT");
            } catch (SQLException ignore) {
                try { stmt.executeUpdate("ALTER TABLE shops ADD COLUMN shop_owner_id INT"); } catch (SQLException ex) {}
            }

            try {
                stmt.executeUpdate("ALTER TABLE shops ADD COLUMN IF NOT EXISTS description TEXT");
            } catch (SQLException ignore) {
                try { stmt.executeUpdate("ALTER TABLE shops ADD COLUMN description TEXT"); } catch (SQLException ex) {}
            }

            try {
                stmt.executeUpdate("ALTER TABLE products ADD COLUMN IF NOT EXISTS description TEXT");
            } catch (SQLException ignore) {
                try { stmt.executeUpdate("ALTER TABLE products ADD COLUMN description TEXT"); } catch (SQLException ex) {}
            }

            try {
                stmt.executeUpdate("ALTER TABLE products ADD COLUMN IF NOT EXISTS category VARCHAR(50)");
            } catch (SQLException ignore) {
                try { stmt.executeUpdate("ALTER TABLE products ADD COLUMN category VARCHAR(50)"); } catch (SQLException ex) {}
            }

            try {
                stmt.executeUpdate("ALTER TABLE bills ADD COLUMN IF NOT EXISTS shop_id INT");
            } catch (SQLException ignore) {
                try { stmt.executeUpdate("ALTER TABLE bills ADD COLUMN shop_id INT"); } catch (SQLException ex) {}
            }
        }
    }
}

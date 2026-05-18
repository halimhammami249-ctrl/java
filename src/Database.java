import java.sql.*;

public class Database {

    private static final String URL =
            "jdbc:mysql://localhost:3306/chatapp";

    private static final String USER = "root";

    private static final String PASSWORD = "";

    public static Connection connect() throws Exception {

        Class.forName("com.mysql.cj.jdbc.Driver");

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }
}
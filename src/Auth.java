import java.sql.*;

public class Auth {

    // ================= REGISTER =================
    public static boolean register(
            String username,
            String password
    ) {

        try {

            Connection con =
                    Database.connect();

            String sql =
                    "INSERT INTO users(username, password) VALUES (?, ?)";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, username);
            ps.setString(2, password);

            ps.executeUpdate();

            con.close();

            return true;

        } catch (Exception e) {
            return false;
        }
    }

    // ================= LOGIN =================
    public static boolean login(
            String username,
            String password
    ) {

        try {

            Connection con =
                    Database.connect();

            String sql =
                    "SELECT * FROM users " +
                    "WHERE username=? AND password=?";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs =
                    ps.executeQuery();

            boolean exists = rs.next();

            con.close();

            return exists;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
package sports;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Util {
   
    String url = "jdbc:mysql://localhost:3306/SportsProject";
    String username = "root";
    String password = "C@pricorn_06";

    public Connection connectDb() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {

        private final Connection conn;


    public UserRepository(Connection conn) {
            this.conn = conn;
        }

    public List<User> loadAllUsers(){
        String sql2 = "SELECT id, name FROM users";
        List<User>  userList = new ArrayList<>();
        try(
                Statement stmt2 = conn.createStatement();
                ResultSet rsUsers = stmt2.executeQuery(sql2);
        )
        {
            while (rsUsers.next()) {
            User user = new User(rsUsers.getString("name"), rsUsers.getInt("id"));
              userList.add(user);
            }
        }

        catch (SQLException e) {
            e.printStackTrace();
        }
        return userList;
    }


    public void addUserToDatabase(String name) throws SQLException {
        String sql = "INSERT INTO users(name) VALUES (?)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, name);
        stmt.executeUpdate();

    }

    public User addUserToDatabase(User user) throws SQLException {

        String checkSql = "SELECT COUNT(*) FROM users WHERE name = ?";
        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
        checkStmt.setString(1, user.returnName());
        ResultSet rs = checkStmt.executeQuery();
        rs.next();
        int count = rs.getInt(1);

        if (count > 0) {
            return null;
        }

        String sql = "INSERT INTO users(name) VALUES (?)";
        PreparedStatement stmt = conn.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS);
        stmt.setString(1, user.returnName());
        stmt.executeUpdate();
        ResultSet keys = stmt.getGeneratedKeys();

        if (keys.next()) {
            user.setUserID(keys.getInt(1));
        }
        return user;
    }

    public boolean deleteUserFromDatabase(int id) throws SQLException {
    String sql = "DELETE FROM users WHERE id = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, id);
        int rows = stmt.executeUpdate();
        if(rows > 0) {

            return true;
        }
        return false;
    }

    public boolean updateUserInDatabase(User user) throws SQLException {
        String sql = "UPDATE users SET name = ? WHERE id = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, user.name);
        stmt.setInt(2,user.returnID()); ;
        int rows = stmt.executeUpdate();
        if(rows > 0) {
            return true;
        }
        return false;
    }

    public User findUserById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();
        if(rs.next()) {
            User user = new User(rs.getString("name"), rs.getInt("id"));
            return user;
        }
        return null;
    }

    public User findUserByName(String name) throws SQLException {
        String sql = "SELECT * FROM users WHERE name = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, name);
        ResultSet rs = stmt.executeQuery();
        if(rs.next()) {
            User user = new User(rs.getString("name"), rs.getInt("id"));
            return user;
        }
            return null;
    }


}

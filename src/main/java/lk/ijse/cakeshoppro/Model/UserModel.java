package lk.ijse.cakeshoppro.Model;

import lk.ijse.cakeshoppro.util.CrudUtil;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserModel {

    public boolean checkLogin(String userName, String password) throws SQLException {
        String sql = "SELECT * FROM UserAccount WHERE userName = ? AND password = ?";

        ResultSet rst = CrudUtil.execute(sql, userName, password);

        return rst.next();
    }
}
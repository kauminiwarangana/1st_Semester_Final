
package lk.ijse.cakeshoppro.Model;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.cakeshoppro.DTO.CustomerDTO;
import lk.ijse.cakeshoppro.util.CrudUtil;

public class CustomerModel {


    public List<CustomerDTO> getCustomers() throws SQLException {
        ResultSet rs = (ResultSet)CrudUtil.execute("SELECT * FROM Customer WHERE status='active'", new Object[0]);
        List<CustomerDTO> list = new ArrayList();

        while(rs.next()) {
            list.add(new CustomerDTO(
                    rs.getString("customerId"),
                    rs.getString("customerName"),
                    rs.getString("customerAddress"),
                    rs.getString("customerPhone"),
                    rs.getString("customerEmail")));
        }

        return list;
    }

    public boolean saveCustomer(CustomerDTO customerDTO) throws SQLException {
        boolean result = (Boolean)CrudUtil.execute("INSERT INTO Customer (customerName, customerAddress, customerPhone, customerEmail, status) VALUES (?,?,?,?,?)", new Object[]{customerDTO.getCustomerName(), customerDTO.getCustomerAddress(), customerDTO.getCustomerPhone(), customerDTO.getCustomerEmail(), "Active"});
        return result;
    }

    public boolean deleteCustomer(String id) throws SQLException {
        return (Boolean)CrudUtil.execute("UPDATE Customer SET status='Inactive' WHERE customerId=?", new Object[]{id});
    }

    public boolean updateCustomer(CustomerDTO customerDTO) throws SQLException {
        boolean result = (Boolean)CrudUtil.execute("UPDATE Customer SET customerName=?, customerAddress=?, customerPhone=? , customerEmail=? WHERE customerId=?", new Object[]{customerDTO.getCustomerName(), customerDTO.getCustomerAddress(), customerDTO.getCustomerPhone(), customerDTO.getCustomerEmail(), customerDTO.getCustomerId()});
        return result;
    }

    public static CustomerDTO searchCustomer(String customerId) throws SQLException {
        String sql = "SELECT * FROM Customer WHERE customerId = ?";
        ResultSet rst = CrudUtil.execute(sql, customerId);

        if (rst.next()) {
            return new CustomerDTO(
                    rst.getString(1),
                    rst.getString(2),
                    rst.getString(3),
                    rst.getString(4),
                    rst.getString(5)
            );
        }
        return null;
    }

    public String getNextCustId()throws SQLException, ClassNotFoundException{
        String sql = "SELECT customerId FROM Customer ORDER BY customerId DESC LIMIT 1 ";

        ResultSet rst = CrudUtil.execute(sql);

        String newId = "1";

        if(rst.next()){
            String lastId = rst.getString("customerId");

            String numPart = lastId.substring(1);

            int num = Integer.parseInt(numPart) + 1;

            numPart = String.format("%03d", num);

            newId = "" + numPart;

        }

        return newId;
    }
}

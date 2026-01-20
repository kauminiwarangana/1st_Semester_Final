package lk.ijse.cakeshoppro.Model;

import lk.ijse.cakeshoppro.DTO.CustomerDTO;
import lk.ijse.cakeshoppro.DTO.ItemDTO;
import lk.ijse.cakeshoppro.DTO.PaymentDTO;
import lk.ijse.cakeshoppro.util.CrudUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemModel {

    public boolean deleteItem(String id) throws SQLException {
        boolean result =
                CrudUtil.execute(
                        "DELETE FROM Item WHERE itemId=?",
                        id
                );

        return result;
    }

    public List<ItemDTO> getItem() throws SQLException {
        ResultSet rst = CrudUtil.execute("SELECT * FROM Item");
        ArrayList<ItemDTO> itemList = new ArrayList<>();

        while (rst.next()) {
            ItemDTO itemDTO = new ItemDTO(
                   rst.getInt(1),
                    rst.getString(2),
                    rst.getDouble(3),
                    rst.getInt(4)

            );
            itemList.add(itemDTO);
        }
        return itemList;
    }

    public boolean updateItem(ItemDTO itemDTO) throws SQLException {
        boolean result =
                CrudUtil.execute(
                        "UPDATE Item SET itemName=?, price=?, qty=? WHERE itemId=?",
                        itemDTO.getItemName(),
                        itemDTO.getPrice(),
                        itemDTO.getQty(),
                        itemDTO.getItemId()
                );

        return result;
    }

    public boolean saveItem(ItemDTO itemDTO) throws SQLException {
        boolean result =
                CrudUtil.execute(
                        "INSERT INTO Item (itemName, price, qty) values (?,?,?)",
                        itemDTO.getItemName(),
                        itemDTO.getPrice(),
                        itemDTO.getQty()
                );

        return result;
    }

    public ItemDTO searchItem(String id) throws SQLException {

        ResultSet rs =
                CrudUtil.execute(
                        "SELECT * FROM Item WHERE itemId=?",
                        id
                );

        if(rs.next()) {
            int itemId = rs.getInt("itemId");
            String itemName = rs.getString("itemName");
            double price = rs.getDouble("price");
            int qty = rs.getInt("qty");

            return new ItemDTO(itemId, itemName, price,qty);
        }

        return null;
    }

    public String getNextItemId()throws SQLException, ClassNotFoundException{
        String sql = "SELECT itemId FROM Item ORDER BY itemId DESC LIMIT 1 ";

        ResultSet rst = CrudUtil.execute(sql);

        String newId = "1";

        if(rst.next()){
            String lastId = rst.getString("itemId");

            String numPart = lastId.substring(1);

            int num = Integer.parseInt(numPart) + 1;

            numPart = String.format("%03d", num);

            newId = "" + numPart;

        }

        return newId;
    }
}

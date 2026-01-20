package lk.ijse.cakeshoppro.DTO.TM;


public class ItemStockTM {
    private String itemId;
    private String itemName;
    private int qty;

    public ItemStockTM() {
    }

    public ItemStockTM(String itemName, int qty) {
        this.itemName = itemName;
        this.qty = qty;
    }

    public ItemStockTM(String itemId, String itemName, int qty) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.qty = qty;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    @Override
    public String toString() {
        return "ItemStockTM{" +
                "itemId='" + itemId + '\'' +
                ", itemName='" + itemName + '\'' +
                ", qty=" + qty +
                '}';
    }
}
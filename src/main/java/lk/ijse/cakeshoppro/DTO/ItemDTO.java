package lk.ijse.cakeshoppro.DTO;

public class ItemDTO {
    private int itemId;
    private String itemName;
    private double price;
    private int qty;

    public ItemDTO() {
    }

    public ItemDTO(String name, double price, int qty) {
        this.itemName = name;
        this.price = price;
        this.qty = qty;
    }

    public ItemDTO(int item_id, String name, double price, int qty) {
        this.itemId = item_id;
        this.itemName = name;
        this.price = price;
        this.qty = qty;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    @Override
    public String toString() {
        return "ItemDTO{" +
                "item_id=" + itemId +
                ", name='" + itemName + '\'' +
                ", price='" + price + '\'' +
                ", qty=" + qty +
                '}';
    }
}

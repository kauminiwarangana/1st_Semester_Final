package lk.ijse.cakeshoppro.DTO.TM;

public class OrderDetailTM {
        private int orderId;
        private String itemId;
        private String name;
        private int qty;
        private double price;
        private double total;


        public OrderDetailTM() {
        }

        public OrderDetailTM(String itemId, String name, int qty, double price, double total) {
            this.itemId = itemId;
            this.name = name;
            this.qty = qty;
            this.price = price;
            this.total = total;
        }

        public OrderDetailTM(int orderId, String itemId, String name, int qty, double price, double total) {
            this.orderId = orderId;
            this.itemId = itemId;
            this.name = name;
            this.qty = qty;
            this.price = price;
            this.total = total;
        }

        public int getOrderId() {
            return orderId;
        }

        public void setOrderId(int orderId) {
            this.orderId = orderId;
        }

        public String getItemId() {
            return itemId;
        }

        public void setItemId(String itemId) {
            this.itemId = itemId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getQty() {
            return qty;
        }

        public void setQty(int qty) {
            this.qty = qty;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public double getTotal() {
            return total;
        }

        public void setTotal(double total) {
            this.total = total;
        }

        @Override
        public String toString() {
            return "OrderDetailDTO{" +
                    "orderId=" + orderId +
                    ", itemId='" + itemId + '\'' +
                    ", name='" + name + '\'' +
                    ", qty=" + qty +
                    ", price=" + price +
                    ", total=" + total +
                    '}';
        }
    }





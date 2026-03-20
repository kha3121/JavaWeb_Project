package model;

import java.util.ArrayList;
import java.util.List;

public class Cart {

    private List<CartItem> items = new ArrayList<>();

    public List<CartItem> getItems() {
        return items;
    }

    // ADD PRODUCT
    public void addProduct(Product p) {

        for (CartItem item : items) {

            if (item.getProduct().getProductId().equals(p.getProductId())) {

                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }

        items.add(new CartItem(p, 1));
    }

    // REMOVE PRODUCT
    public void removeProduct(String id) {

        items.removeIf(item -> item.getProduct().getProductId().equals(id));
    }

    // UPDATE QUANTITY
    public void updateQuantity(String id, int quantity) {

        for (CartItem item : items) {

            if (item.getProduct().getProductId().equals(id)) {

                item.setQuantity(quantity);

                if (item.getQuantity() <= 0) {
                    removeProduct(id);
                }

                return;
            }
        }
    }

    // TOTAL PRICE
    public double getTotalPrice() {

        double total = 0;

        for (CartItem item : items) {

            total += item.getProduct().getPrice() * item.getQuantity();
        }

        return total;
    }

}

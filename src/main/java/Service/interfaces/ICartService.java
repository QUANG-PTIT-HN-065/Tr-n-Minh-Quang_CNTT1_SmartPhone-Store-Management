package Service.interfaces;

import Models.CartItem;
import Models.Product;

import java.util.List;

public interface ICartService {
    void add(int userId, Product p, int quantity);
    List<CartItem> getCart(int userId);
    void remove(int userId, int productId);
    void clear(int userId);
}
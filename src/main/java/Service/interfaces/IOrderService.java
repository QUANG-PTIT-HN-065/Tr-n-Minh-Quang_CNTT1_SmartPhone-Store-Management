package Service.interfaces;

import Models.Order;
import Models.OrderDetail;
import Models.User;

import java.util.List;

public interface IOrderService {
    void checkout(User user, String couponCode);
    List<Order> getOrdersByUser(int userId);
    List<OrderDetail> getOrderDetails(int orderId);
    void cancelOrder(int orderId);
    List<Order> getAllOrders();
    List<Order> getOrdersByStatus(String status);
    void updateStatus(int orderId, String status);
    Order getOrderById(int id);
}
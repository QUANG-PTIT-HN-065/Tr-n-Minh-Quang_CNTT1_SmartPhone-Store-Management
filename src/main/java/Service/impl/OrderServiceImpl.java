package Service.impl;

import Models.CartItem;
import Models.Order;
import Models.OrderDetail;
import Models.User;
import Service.interfaces.IOrderService;
import Ulity.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderServiceImpl implements IOrderService {

    private final CartServiceImpl cartService = new CartServiceImpl();

    @Override
    public void checkout(User user, String couponCode) {
        List<CartItem> cart = cartService.getCart(user.getId());

        if (cart.isEmpty()) {
            System.out.println("Gio hang rong!");
            return;
        }

        try (Connection conn = DBConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);

            double total = 0;

            // kiểm tra số lượng tồn kho và flash sale
            for (CartItem item : cart) {

                // check số lượng
                PreparedStatement psStock = conn.prepareStatement(
                        "select stock from products where id=?"
                );
                psStock.setInt(1, item.getProductId());
                ResultSet rsStock = psStock.executeQuery();

                if (!rsStock.next() || rsStock.getInt("stock") < item.getQuantity()) {
                    conn.rollback();
                    System.out.println("San pham het hang: " + item.getProductName());
                    return;
                }

                double price = item.getPrice();
                try {
                    // check flash sale
                    PreparedStatement psSale = conn.prepareStatement("""
                                select discount_percent from flash_sales
                                where product_id=? 
                                and start_time <= now() 
                                and end_time >= now()
                        """);
                    psSale.setInt(1, item.getProductId());
                    ResultSet rsSale = psSale.executeQuery();

                    if (rsSale.next()) {
                        double discount = rsSale.getDouble("discount_percent");
                        price = price * (1 - discount / 100);
                    }


                } catch (Exception e) {
                    // nếu không có thì bỏ qua
                }
                total += price * item.getQuantity();
            }

            // áp mã giảm giá
            if (couponCode != null && !couponCode.isEmpty()) {
                try {
                    PreparedStatement psCoupon = conn.prepareStatement(
                            "select * from coupons where code=? and used=false and expired_date > now()"
                    );
                    psCoupon.setString(1, couponCode);
                    ResultSet rsCoupon = psCoupon.executeQuery();

                    if (rsCoupon.next()) {
                        double percent = rsCoupon.getDouble("discount_percent");
                        double min = rsCoupon.getDouble("min_order_value");

                        if (total >= min) {
                            total = total * (1 - percent / 100);

                            PreparedStatement psUpdate = conn.prepareStatement(
                                    "update coupons set used=true where id=?"
                            );
                            psUpdate.setInt(1, rsCoupon.getInt("id"));
                            psUpdate.executeUpdate();

                            System.out.println("Ap dung coupon thanh cong!");
                        } else {
                            System.out.println("Don chua du dieu kien dung coupon!");
                        }
                    } else {
                        System.out.println("Coupon khong hop le!");
                    }
                } catch (Exception e) {
                    if (!DBConnection.isMissingTableError(e)) {
                        throw e;
                    }
                }
            }

            // tao order
            PreparedStatement psOrder = conn.prepareStatement(
                    "insert into orders(user_id,total_price,status,created_at) values (?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS
            );

            psOrder.setInt(1, user.getId());
            psOrder.setDouble(2, total);
            psOrder.setString(3, "PENDING");
            psOrder.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            psOrder.executeUpdate();

            ResultSet rsKey = psOrder.getGeneratedKeys();
            rsKey.next();
            int orderId = rsKey.getInt(1);

            //
            for (CartItem item : cart) {
                double price = item.getPrice();
                try {


                    PreparedStatement psSale = conn.prepareStatement("""
                                    select discount_percent from flash_sales
                                    where product_id=? 
                                    and start_time <= now() 
                                    and end_time >= now()
                            """);
                    psSale.setInt(1, item.getProductId());
                    ResultSet rsSale = psSale.executeQuery();

                    if (rsSale.next()) {
                        double discount = rsSale.getDouble("discount_percent");
                        price = price * (1 - discount / 100);
                    }
                } catch (Exception e) {
                    // chưa có thì bỏ qua
                };

                PreparedStatement psDetail = conn.prepareStatement(
                        "insert into order_details(order_id,product_id,price,quantity) values (?,?,?,?)"
                );
                psDetail.setInt(1, orderId);
                psDetail.setInt(2, item.getProductId());
                psDetail.setDouble(3, price);
                psDetail.setInt(4, item.getQuantity());
                psDetail.executeUpdate();

                PreparedStatement psUpdateStock = conn.prepareStatement(
                        "update products set stock = stock - ? where id=?"
                );
                psUpdateStock.setInt(1, item.getQuantity());
                psUpdateStock.setInt(2, item.getProductId());
                psUpdateStock.executeUpdate();
            }

            cartService.clear(user.getId());

            conn.commit();
            System.out.println("Dat hang thanh cong!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // case 5
    @Override
    public List<Order> getOrdersByUser(int userId) {
        List<Order> list = new ArrayList<>();

        String sql = "select * from orders where user_id=? order by created_at desc";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Order o = new Order();
                o.setId(rs.getInt("id"));
                o.setUserId(rs.getInt("user_id"));
                o.setTotalPrice(rs.getDouble("total_price"));
                o.setStatus(Order.OrderStatus.valueOf(rs.getString("status").toUpperCase()));
                o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                list.add(o);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    @Override
    public List<OrderDetail> getOrderDetails(int orderId) {
        List<OrderDetail> list = new ArrayList<>();

        String sql = """
        select od.*, p.name 
        from order_details od
        join products p on od.product_id = p.id
        where od.order_id=?
    """;

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                OrderDetail d = new OrderDetail();
                d.setId(rs.getInt("id"));
                d.setOrderId(orderId);
                d.setProductId(rs.getInt("product_id"));
                d.setPrice(rs.getDouble("price"));
                d.setQuantity(rs.getInt("quantity"));
                list.add(d);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    @Override
    public void cancelOrder(int orderId) {
        try (Connection conn = DBConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);

            // check status
            PreparedStatement psCheck = conn.prepareStatement(
                    "select status from orders where id=?"
            );
            psCheck.setInt(1, orderId);
            ResultSet rs = psCheck.executeQuery();

            if (!rs.next()) {
                System.out.println("Khong tim thay don!");
                conn.rollback();
                return;
            }

            String status = rs.getString("status");

            if (status.equals("DELIVERED") || status.equals("CANCELLED")) {
                System.out.println("Don nay khong the huy!");
                return;
            }

            // hoàn lại stock
            PreparedStatement psDetail = conn.prepareStatement(
                    "select product_id, quantity from order_details where order_id=?"
            );
            psDetail.setInt(1, orderId);
            ResultSet rsDetail = psDetail.executeQuery();

            while (rsDetail.next()) {
                PreparedStatement psUpdate = conn.prepareStatement(
                        "update products set stock = stock + ? where id=?"
                );
                psUpdate.setInt(1, rsDetail.getInt("quantity"));
                psUpdate.setInt(2, rsDetail.getInt("product_id"));
                psUpdate.executeUpdate();
            }

            // update status
            PreparedStatement psUpdateOrder = conn.prepareStatement(
                    "update orders set status='CANCELLED' where id=?"
            );
            psUpdateOrder.setInt(1, orderId);
            int rows = psUpdateOrder.executeUpdate();

            if (rows == 0) {
                System.out.println("Khong the huy don!");
                conn.rollback();
                return;
            }
            conn.commit();
            System.out.println("Huy don thanh cong!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Admin xem tất cả đơn hàng và câ nhật trạng thái
    @Override
    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "select * from orders order by created_at desc";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Order o = new Order();
                o.setId(rs.getInt("id"));
                o.setUserId(rs.getInt("user_id"));
                o.setTotalPrice(rs.getDouble("total_price"));
                o.setStatus(Order.OrderStatus.valueOf(rs.getString("status").toUpperCase()));
                o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                list.add(o);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Order> getOrdersByStatus(String status) {
        List<Order> list = new ArrayList<>();
        String sql = "select * from orders where status=? order by created_at desc";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.toUpperCase());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Order o = new Order();
                o.setId(rs.getInt("id"));
                o.setUserId(rs.getInt("user_id"));
                o.setTotalPrice(rs.getDouble("total_price"));
                o.setStatus(Order.OrderStatus.valueOf(rs.getString("status").toUpperCase()));
                o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                list.add(o);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void updateStatus(int orderId, String status) {
        try (Connection conn = DBConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            PreparedStatement psCheck = conn.prepareStatement(
                    "select status from orders where id=?"
            );
            psCheck.setInt(1, orderId);
            ResultSet rsCheck = psCheck.executeQuery();

            if (!rsCheck.next()) {
                System.out.println("Khong tim thay don!");
                return;
            }

            String currentStatus = rsCheck.getString("status").toUpperCase();

            //nếu đã DELIVERED hoặc CANCELLED thì không cho update
            if (currentStatus.equals("DELIVERED") || currentStatus.equals("CANCELLED")) {
                System.out.println("Khong the cap nhat don nay!");
                return;
            }

            //  nếu chuyển sang CANCELLED hoàn lại stock
            if (status.equalsIgnoreCase("CANCELLED")) {
                PreparedStatement psDetail = conn.prepareStatement(
                        "select product_id, quantity from order_details where order_id=?"
                );
                psDetail.setInt(1, orderId);
                ResultSet rs = psDetail.executeQuery();

                while (rs.next()) {
                    PreparedStatement psUpdate = conn.prepareStatement(
                            "update products set stock = stock + ? where id=?"
                    );
                    psUpdate.setInt(1, rs.getInt("quantity"));
                    psUpdate.setInt(2, rs.getInt("product_id"));
                    psUpdate.executeUpdate();
                }
            }

            PreparedStatement psUpdate = conn.prepareStatement(
                    "update orders set status=? where id=?"
            );
            psUpdate.setString(1, status.toUpperCase());
            psUpdate.setInt(2, orderId);
            psUpdate.executeUpdate();

            conn.commit();
            System.out.println("Cap nhat thanh cong!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public Order getOrderById(int id) {
        String sql = "select * from orders where id=?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Order o = new Order();
                o.setId(rs.getInt("id"));
                o.setUserId(rs.getInt("user_id"));
                o.setTotalPrice(rs.getDouble("total_price"));
                o.setStatus(Order.OrderStatus.valueOf(rs.getString("status").toUpperCase()));
                return o;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}

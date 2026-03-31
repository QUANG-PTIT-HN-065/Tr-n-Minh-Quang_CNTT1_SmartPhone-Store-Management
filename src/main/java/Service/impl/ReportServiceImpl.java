package Service.impl;

import Models.ProductSalesReport;
import Service.interfaces.IReportService;
import Ulity.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ReportServiceImpl implements IReportService {
    @Override
    public double getTotalRevenue() {
        String sql = """
                select coalesce(sum(total_price), 0) as total_revenue
                from orders
                where status <> 'CANCELLED'
                """;

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble("total_revenue");
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the thong ke doanh thu", e);
        }

        return 0;
    }

    @Override
    public List<ProductSalesReport> getTop5BestSellingProducts() {
        List<ProductSalesReport> list = new ArrayList<>();
        String sql = """
                select p.id as product_id,
                       p.name as product_name,
                       coalesce(sum(od.quantity), 0) as total_quantity,
                       coalesce(sum(od.quantity * od.price), 0) as total_revenue
                from order_details od
                join products p on p.id = od.product_id
                join orders o on o.id = od.order_id
                where o.status <> 'CANCELLED'
                group by p.id, p.name
                order by total_quantity desc, total_revenue desc
                limit 5
                """;

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ProductSalesReport report = new ProductSalesReport();
                report.setProductId(rs.getInt("product_id"));
                report.setProductName(rs.getString("product_name"));
                report.setTotalQuantity(rs.getInt("total_quantity"));
                report.setTotalRevenue(rs.getDouble("total_revenue"));
                list.add(report);
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the thong ke top san pham", e);
        }

        return list;
    }
}

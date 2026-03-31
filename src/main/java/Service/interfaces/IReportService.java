package Service.interfaces;

import Models.ProductSalesReport;

import java.util.List;

public interface IReportService {
    double getTotalRevenue();
    List<ProductSalesReport> getTop5BestSellingProducts();
}

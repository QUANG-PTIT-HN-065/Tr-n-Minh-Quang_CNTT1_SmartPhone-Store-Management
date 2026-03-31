package Presentation;

import Models.ProductSalesReport;
import Service.impl.ReportServiceImpl;
import Service.interfaces.IReportService;

import java.util.List;

public class ReportMenu {

    private static final IReportService reportService = new ReportServiceImpl();

    public static void show() {
        try {
            double totalRevenue = reportService.getTotalRevenue();
            List<ProductSalesReport> topProducts = reportService.getTop5BestSellingProducts();

            String totalRevenueStr = String.format("%,.0f", totalRevenue).replace(",", ".") + " VND";
            System.out.println("\n===== BAO CAO DOANH THU =====");
            System.out.println("Tong doanh thu: " + totalRevenueStr);

            if (topProducts.isEmpty()) {
                System.out.println("Chua co du lieu top san pham.");
                return;
            }

            System.out.println("\n===== TOP 5 SAN PHAM BAN CHAY =====");
            System.out.println("--------------------------------------------------------------------------------");
            System.out.printf("| %-10s | %-25s | %-12s | %-18s |\n",
                    "Product ID", "Ten san pham", "Tong SL", "Doanh thu");
            System.out.println("--------------------------------------------------------------------------------");

            for (ProductSalesReport report : topProducts) {
                String revenue = String.format("%,.0f", report.getTotalRevenue()).replace(",", ".") + " VND";
                System.out.printf("| %-10d | %-25s | %-12d | %-18s |\n",
                        report.getProductId(),
                        report.getProductName(),
                        report.getTotalQuantity(),
                        revenue);
            }

            System.out.println("--------------------------------------------------------------------------------");
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }
}

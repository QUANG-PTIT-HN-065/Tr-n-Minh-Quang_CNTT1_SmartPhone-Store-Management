package Service.impl;

import Dao.impl.FlashSaleDAO;
import Dao.impl.ProductDAO;
import Dao.interfaces.IFlashSaleDAO;
import Dao.interfaces.IProductDAO;
import Models.FlashSale;
import Models.Product;
import Service.interfaces.IFlashSaleService;
import Ulity.DBConnection;
import Ulity.Validator;

import java.util.Collections;
import java.util.List;

public class FlashSaleServiceImpl implements IFlashSaleService {

    private final IFlashSaleDAO flashSaleDAO = new FlashSaleDAO();
    private final IProductDAO productDAO = new ProductDAO();

    @Override
    public boolean create(FlashSale flashSale) {
        validateFlashSale(flashSale);

        Product product = productDAO.findById(flashSale.getProductId());
        if (product == null || !product.isStatus()) {
            throw new IllegalArgumentException("San pham khong ton tai hoac da bi an!");
        }

        FlashSale activeSale = flashSaleDAO.findActiveByProductId(flashSale.getProductId());
        if (activeSale != null) {
            throw new IllegalArgumentException("San pham nay dang co flash sale!");
        }

        flashSaleDAO.save(flashSale);
        return true;
    }

    @Override
    public List<FlashSale> findAll() {
        try {
            return flashSaleDAO.findAll();
        } catch (RuntimeException e) {
            if (DBConnection.isMissingTableError(e)) {
                return Collections.emptyList();
            }
            throw e;
        }
    }

    @Override
    public List<FlashSale> findActive() {
        try {
            return flashSaleDAO.findActive();
        } catch (RuntimeException e) {
            if (DBConnection.isMissingTableError(e)) {
                return Collections.emptyList();
            }
            throw e;
        }
    }

    @Override
    public FlashSale findActiveByProductId(int productId) {
        try {
            return flashSaleDAO.findActiveByProductId(productId);
        } catch (RuntimeException e) {
            if (DBConnection.isMissingTableError(e)) {
                return null;
            }
            throw e;
        }
    }

    private void validateFlashSale(FlashSale flashSale) {
        if (flashSale == null) {
            throw new IllegalArgumentException("Du lieu flash sale khong hop le!");
        }
        if (!Validator.isPositive(flashSale.getProductId())) {
            throw new IllegalArgumentException("ID san pham phai lon hon 0!");
        }
        if (!Validator.isPercentage(flashSale.getDiscountPercent())) {
            throw new IllegalArgumentException("Phan tram sale phai lon hon 0 va khong qua 100!");
        }
        if (!Validator.isFutureOrPresent(flashSale.getStartTime())) {
            throw new IllegalArgumentException("Thoi gian bat dau khong duoc nho hon thoi gian hien tai!");
        }
        if (!Validator.isAfter(flashSale.getStartTime(), flashSale.getEndTime())) {
            throw new IllegalArgumentException("Thoi gian ket thuc phai sau thoi gian bat dau!");
        }
    }
}

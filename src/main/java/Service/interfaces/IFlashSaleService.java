package Service.interfaces;

import Models.FlashSale;

import java.util.List;

public interface IFlashSaleService {
    boolean create(FlashSale flashSale);
    List<FlashSale> findAll();
    List<FlashSale> findActive();
    FlashSale findActiveByProductId(int productId);
}

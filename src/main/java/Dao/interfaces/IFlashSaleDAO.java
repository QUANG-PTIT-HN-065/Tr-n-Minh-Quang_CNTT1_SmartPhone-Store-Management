package Dao.interfaces;

import Models.FlashSale;

import java.util.List;

public interface IFlashSaleDAO {
    void save(FlashSale flashSale);
    List<FlashSale> findAll();
    List<FlashSale> findActive();
    FlashSale findActiveByProductId(int productId);
}

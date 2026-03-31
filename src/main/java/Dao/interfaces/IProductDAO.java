package Dao.interfaces;

import Models.Product;

import java.util.List;

public interface IProductDAO {
    List<Product> findAll();
    void save(Product p);
    void update(Product p);
    void delete(int id);
    Product findById(int id);
    List<Product> search(String name);
    Product findDuplicate(Product p);
}
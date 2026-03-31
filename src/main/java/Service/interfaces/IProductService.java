package Service.interfaces;

import Models.Product;

import java.util.List;

public interface IProductService {
    List<Product> findAll();
    void save(Product p);
    void update(Product p);
    void delete(int id);
    Product findById(int id);
    List<Product> search(String name);
//    List<Product> findAvailable();
    List<Product> searchByName(String name);
    List<Product> searchByPrice(double min, double max);
}

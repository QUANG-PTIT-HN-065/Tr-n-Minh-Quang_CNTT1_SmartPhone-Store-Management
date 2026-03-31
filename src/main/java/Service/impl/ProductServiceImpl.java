package Service.impl;

import Dao.impl.ProductDAO;
import Dao.interfaces.IProductDAO;
import Models.Product;
import Service.interfaces.IProductService;

import java.util.List;

public class ProductServiceImpl implements IProductService {

    private IProductDAO dao = new ProductDAO();

    @Override
    public List<Product> findAll() {
        return dao.findAll();
    }

    @Override
    public void save(Product p) {

        if (p.getPrice() <= 0) throw new RuntimeException("Giá > 0");
        if (p.getStock() <= 0) throw new RuntimeException("Số lượng > 0");
        Product existing = dao.findDuplicate(p);

        if (existing != null) {
            int newStock = existing.getStock() + p.getStock();
            existing.setStock(newStock);

            dao.update(existing);

            System.out.println("San pham da ton tai. Da tang so luong tuong ung!");
        } else {
            dao.save(p);
            System.out.println("Thêm sản phẩm mới thành công!");
        }
    }

    @Override
    public void update(Product p) {
        dao.update(p);
    }

    @Override
    public void delete(int id) {
        dao.delete(id);
    }

    @Override
    public Product findById(int id) {
        return dao.findById(id);
    }

    @Override
    public List<Product> search(String name) {
        return dao.search(name);
    }
//
//    @Override
//    public List<Product> findAvailable() {
//        return dao.findAll()
//                .stream()
//                .filter(p -> p.getStock() > 0)
//                .toList();
//    }

    @Override
    public List<Product> searchByName(String name) {
        return dao.search(name)
                .stream()
                .filter(p -> p.getStock() > 0)
                .toList();
    }

    @Override
    public List<Product> searchByPrice(double min, double max) {
        return dao.findAll()
                .stream()
                .filter(p -> p.getStock() > 0)
                .filter(p -> p.getPrice() >= min && p.getPrice() <= max)
                .toList();
    }
}

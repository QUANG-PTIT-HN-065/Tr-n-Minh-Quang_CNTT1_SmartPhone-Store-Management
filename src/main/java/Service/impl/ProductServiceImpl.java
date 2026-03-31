package Service.impl;

import Dao.impl.ProductDAO;
import Dao.interfaces.IProductDAO;
import Models.Product;
import Service.interfaces.IProductService;
import Ulity.Validator;

import java.util.List;

public class ProductServiceImpl implements IProductService {

    private final IProductDAO dao = new ProductDAO();

    @Override
    public List<Product> findAll() {
        return dao.findAll();
    }

    @Override
    public void save(Product p) {
        validateProduct(p);
        Product existing = dao.findDuplicate(p);

        if (existing != null) {
            int newStock = existing.getStock() + p.getStock();
            existing.setStock(newStock);

            dao.update(existing);
            System.out.println("San pham da ton tai. Da tang so luong tuong ung!");
            return;
        }

        dao.save(p);
        System.out.println("Them san pham moi thanh cong!");
    }

    @Override
    public void update(Product p) {
        validateProduct(p);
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

    private void validateProduct(Product p) {
        if (p == null) {
            throw new IllegalArgumentException("San pham khong hop le!");
        }
        if (!Validator.isNotBlank(p.getName())) {
            throw new IllegalArgumentException("Ten san pham khong duoc de trong!");
        }
        if (!Validator.isPositive(p.getCategoryId())) {
            throw new IllegalArgumentException("Danh muc khong hop le!");
        }
        if (!Validator.isNotBlank(p.getStorage())) {
            throw new IllegalArgumentException("Dung luong khong duoc de trong!");
        }
        if (!Validator.isNotBlank(p.getColor())) {
            throw new IllegalArgumentException("Mau sac khong duoc de trong!");
        }
        if (!Validator.isPositive(p.getPrice())) {
            throw new IllegalArgumentException("Gia phai lon hon 0!");
        }
        if (!Validator.isPositive(p.getStock())) {
            throw new IllegalArgumentException("So luong phai lon hon 0!");
        }
        if (!Validator.isNotBlank(p.getDescription())) {
            throw new IllegalArgumentException("Mo ta khong duoc de trong!");
        }
    }
}

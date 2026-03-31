package Service.interfaces;

import Models.Category;
import java.util.List;

public interface ICategoryService {
    List<Category> findAll();
    void save(Category c);
    void update(Category c);
    void delete(int id);
}
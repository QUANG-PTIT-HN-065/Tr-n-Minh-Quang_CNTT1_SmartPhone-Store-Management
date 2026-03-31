package Service.impl;

import Dao.interfaces.ICategoryDAO;
import Dao.impl.CategoryDAO;
import Models.Category;
import Service.interfaces.ICategoryService;

import java.util.List;

public class CategoryServiceImpl implements ICategoryService {

    private ICategoryDAO dao = new CategoryDAO();

    @Override
    public List<Category> findAll() {
        return dao.findAll();
    }

    @Override
    public void save(Category c) {
        if (c.getName() == null || c.getName().trim().isEmpty()) {
            throw new RuntimeException("Ten khong duoc trong");
        }
        dao.save(c);
    }

    @Override
    public void update(Category c) {
        dao.update(c);
    }

    @Override
    public void delete(int id) {
        dao.delete(id);
    }
}
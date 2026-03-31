package Dao.interfaces;

import Models.User;

public interface IUserDAO {
    User findByEmail(String email);
    User findByPhone(String phone);
    void save(User user);
}
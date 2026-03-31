package Service.impl;

import Dao.interfaces.IUserDAO;
import Dao.impl.UserDAO;
import Models.User;
import Service.interfaces.IAuthService;
import Ulity.BCryptUtil;

public class AuthServiceImpl implements IAuthService {

    private IUserDAO userDAO = new UserDAO();

    @Override
    public boolean register(User user) {
        if (userDAO.findByEmail(user.getEmail()) != null) {
            System.out.println("Email đã tồn tại!");
            return false;
        }
        if (userDAO.findByPhone(user.getPhone()) != null) {
            System.out.println("Số điện thoại đã tồn tại!");
            return false;
        }
        user.setPassword(BCryptUtil.hash(user.getPassword()));
        user.setRole(User.Role.CUSTOMER);

        userDAO.save(user);
        return true;
    }

    @Override
    public User login(String email, String password) {

        User user = userDAO.findByEmail(email);

        if (user == null) return null;
        if (BCryptUtil.check(password, user.getPassword())) {
            return user;
        }

        return null;
    }
}
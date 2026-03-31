package Service.interfaces;

import Models.User;

public interface IAuthService {
    boolean register(User user);
    User login(String email, String password);
}
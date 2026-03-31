import Dao.impl.UserDAO;
import Dao.interfaces.IUserDAO;
import Models.User;
import Ulity.BCryptUtil;

public class TestCreateAdmin {

    public static void main(String[] args) {

        IUserDAO userDAO = new UserDAO();

        if (userDAO.findByEmail("admin123@gmail.com") != null) {
            System.out.println("Admin đã tồn tại!");
            return;
        }

        // tạo admin
        User admin = new User();
        admin.setName("admin");
        admin.setEmail("admin123@gmail.com");
        admin.setPassword(BCryptUtil.hash("123456"));
        admin.setPhone("0123456789");
        admin.setAddress("Ha Noi");
        admin.setRole(User.Role.ADMIN);

        // lưu DB
        userDAO.save(admin);

        System.out.println("Tạo admin thành công!");
    }
}
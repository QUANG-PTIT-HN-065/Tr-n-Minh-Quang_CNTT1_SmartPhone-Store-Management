package Ulity;

import org.mindrot.jbcrypt.BCrypt;

public class BCryptUtil {

    // mã hóa password
    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public static boolean check(String password, String hashed) {
        return BCrypt.checkpw(password, hashed);
    }
}
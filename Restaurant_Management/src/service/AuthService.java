package service;

import dao.UserDAO;
import model.User;
import utils.PasswordUtil;

public class AuthService {
    UserDAO userDAO = new UserDAO();

    private String validateRegister(String username, String password, String fullName, String email) {
        if (username == null || username.trim().isEmpty()) {
            return "Username không được để trống";
        }

        if (password == null || password.trim().isEmpty()) {
            return "Password không được để trống";
        } else if (password.length() < 3) {
            return "Password phải >= 3 ký tự";
        }

        if (fullName == null || fullName.trim().isEmpty()) {
            return "Full name không được để trống";
        }

        if (email == null || email.trim().isEmpty()) {
            return "Email không được để trống";
        } else if (!email.contains("@")) {
            return "Email không hợp lệ";
        }

        if (userDAO.checkUsername(username)) {
            return "Username đã tồn tại";
        }

        if (userDAO.checkEmail(email)) {
            return "Email đã tồn tại";
        }

        return null;
    }

    private String validateLogin(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return "Username không được để trống";
        }

        if (password == null || password.trim().isEmpty()) {
            return "Password không được để trống";
        }

        return null;
    }

    public boolean register(String username, String password, String fullName, String email) {
        String error = validateRegister(username, password, fullName, email);
        if (error != null) {
            System.out.println(error);
            return false;
        }

        String hashed = PasswordUtil.hashPassword(password);
        userDAO.insertUser(username, hashed, fullName, email);

        System.out.println("Đăng ký thành công");
        return true;
    }

    public User login(String username, String password) {
        String error = validateLogin(username, password);
        if (error != null) {
            System.out.println(error);
            return null;
        }

        String hashed = PasswordUtil.hashPassword(password);
        return userDAO.login(username, hashed);
    }
}
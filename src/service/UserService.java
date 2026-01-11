package service;

import dao.UserDAO;
import exception.AuthenticationException;
import model.User;
import util.PasswordUtil;

import java.sql.SQLException;

public class UserService {

    private final UserDAO userDAO = new UserDAO();

    public void registerUser(int id, String username, String password, String role)
            throws SQLException {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }

        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }

        User existingUser = userDAO.findByUsername(username);
        if (existingUser != null) {
            throw new IllegalArgumentException("Username already exists");
        }

        String hashedPassword = PasswordUtil.hashPassword(password);

        User user = new User(id, username, hashedPassword, role);
        userDAO.createUser(user);
    }

    public User login(String username, String password)
            throws SQLException, AuthenticationException {

        User user = userDAO.findByUsername(username);

        if (user == null) {
            throw new AuthenticationException("Invalid username or password");
        }

        boolean passwordMatches =
                PasswordUtil.verifyPassword(password, user.getPasswordHash());

        if (!passwordMatches) {
            throw new AuthenticationException("Invalid username or password");
        }

        return user;
    }
}

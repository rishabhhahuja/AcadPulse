package com.acadpulse.service;

import com.acadpulse.dao.UserDAO;
import com.acadpulse.model.User;

/**
 * AuthService.java - Handles login / logout logic.
 *
 * WHY A SERVICE LAYER?
 * The DAO only knows SQL. The Service layer adds business
 * rules on top — like validation, caching the current user,
 * or checking permissions.
 *
 * CURRENT USER:
 * After login, the User object is stored in a static field
 * so any part of the app can call AuthService.getCurrentUser()
 * to know who is logged in.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    // Stores the logged-in user (shared across the app via static field)
    private static User currentUser = null;

    /**
     * Attempts to log in with the given credentials.
     * Returns the User if successful, null if login fails.
     *
     * @param username entered username
     * @param password entered password
     * @return User object on success, null on failure
     */
    public User login(String username, String password) {
        // Basic input validation
        if (username == null || username.trim().isEmpty()) return null;
        if (password == null || password.trim().isEmpty()) return null;

        User user = userDAO.authenticate(username.trim(), password.trim());
        if (user != null) {
            currentUser = user;
            System.out.println("[Auth] ✓ User logged in: " + user.getUsername() + " (" + user.getRole() + ")");
        }
        return user;
    }

    /**
     * Logs out the current user and clears session.
     */
    public void logout() {
        if (currentUser != null) {
            System.out.println("[Auth] User logged out: " + currentUser.getUsername());
        }
        currentUser = null;
    }

    /** Returns the currently logged-in user. Can be null if not logged in. */
    public static User getCurrentUser() {
        return currentUser;
    }

    /** Returns true if someone is logged in. */
    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}

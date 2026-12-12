
package com.studentmanagement.services;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.NoResultException;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

@Stateless
public class UserServiceBean {

    @PersistenceContext(unitName = "StudentManagementPU")
    private EntityManager em;

    public java.util.List<com.studentmanagement.entities.User> getAllUsers() {
        return em.createQuery(
            "SELECT u FROM User u ORDER BY u.username",
            com.studentmanagement.entities.User.class
        ).getResultList();
    }

    public com.studentmanagement.entities.User getUserById(int id) {
        return em.find(com.studentmanagement.entities.User.class, id);
    }

    public boolean usernameExists(String username) {
        Long count = em.createQuery(
            "SELECT COUNT(u) FROM User u " +
            "WHERE LOWER(u.username) = :username",
            Long.class
        ).setParameter("username", username.trim().toLowerCase())
         .getSingleResult();
        return count != null && count > 0;
    }

    public boolean emailExists(String email) {
        Long count = em.createQuery(
            "SELECT COUNT(u) FROM User u " +
            "WHERE LOWER(u.email) = :email",
            Long.class
        ).setParameter("email", email.trim().toLowerCase())
         .getSingleResult();
        return count != null && count > 0;
    }

    public void createUser(com.studentmanagement.entities.User user,
                           String password) {
        if (usernameExists(user.getUsername())) {
            throw new IllegalArgumentException(
                "Username already exists.");
        }
        if (emailExists(user.getEmail())) {
            throw new IllegalArgumentException(
                "Email already exists.");
        }
        user.setPasswordHash(hashPassword(password));
        em.persist(user);
    }

    // Update username / email / role; the password is changed
    // only when a new one is provided (blank keeps the old hash).
    public void updateUser(int id, String username, String email,
                           String role, String password) {
        com.studentmanagement.entities.User user = getUserById(id);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }
        if (!user.getUsername().equalsIgnoreCase(username.trim())
                && usernameExists(username)) {
            throw new IllegalArgumentException(
                "Username already exists.");
        }
        if (!user.getEmail().equalsIgnoreCase(email.trim())
                && emailExists(email)) {
            throw new IllegalArgumentException(
                "Email already exists.");
        }
        user.setUsername(username.trim());
        user.setEmail(email.trim());
        user.setRole(role);
        if (password != null && !password.trim().isEmpty()) {
            user.setPasswordHash(hashPassword(password));
        }
    }

    public void deleteUser(int id) {
        com.studentmanagement.entities.User user = getUserById(id);
        if (user != null) {
            em.remove(user);
        }
    }

    public String login(String username, String password) {

        if (username == null || password == null ||
            username.trim().isEmpty() || password.isEmpty()) {
            return null;
        }

        try {
            String sql = "SELECT Role FROM Users "
                       + "WHERE Username = ? "
                       + "AND Password_Hash = ?";

            String passwordHash = hashPassword(password);

            Object result = em.createNativeQuery(sql)
                    .setParameter(1, username.trim())
                    .setParameter(2, passwordHash)
                    .getSingleResult();

            return result.toString();

        } catch (NoResultException e) {
            return null;
        }
    }

    private String hashPassword(String password) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    password.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder hex = new StringBuilder();

            for (byte b : hash) {
                hex.append(String.format("%02x", b & 0xff));
            }

            return hex.toString();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Password hashing failed.", e
            );
        }
    }
}

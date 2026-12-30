
// ‏شرح الملف | File explanation: UserServiceBean - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

// Doctor requirement (Authentication): login checks username and
// SHA-256 password hash in the database; passwords are never stored
// in plain text. Logout invalidates the session.
package com.studentmanagement.services;

import jakarta.ejb.Stateless;
import jakarta.ejb.EJB;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.NoResultException;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.studentmanagement.entities.User;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class UserServiceBean {

    @EJB
    private GradeNotificationServiceBean notificationService;

    @PersistenceContext(unitName = "StudentManagementPU")
    private EntityManager em;

    public java.util.List<com.studentmanagement.entities.User> getAllUsers() {
        return em.createQuery(
            "SELECT u FROM User u ORDER BY u.username",
            com.studentmanagement.entities.User.class
        ).getResultList();
    }

    // Search users by ANYTHING shown on the page: ID,
    // username, email and role. The password hash is never
    // searched and never shown.
    public List<User> searchUsers(String query) {

        List<SearchQuery.Token> tokens = SearchQuery.tokens(query);
        if (tokens.isEmpty()) {
            return getAllUsers();
        }

        StringBuilder jpql = new StringBuilder(
            "SELECT u FROM User u WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();

        for (int i = 0; i < tokens.size(); i++) {
            SearchQuery.Token token = tokens.get(i);
            SearchQuery.bind(params, i, token);
            jpql.append(" AND (")
                .append(SearchQuery.anyLike(i,
                    "u.username", "u.email", "u.role"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"u.userId"}, null))
                .append(")");
        }
        jpql.append(" ORDER BY u.username");

        var typed = em.createQuery(jpql.toString(), User.class);
        SearchQuery.applyParams(typed, jpql.toString(), params);
        return typed.getResultList();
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
            notificationService.sendGradeNotification("User added: " + user.getUsername() + " (id " + user.getUserId() + ")");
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
            notificationService.sendGradeNotification("User updated: " + username + " (id " + id + ")");
    }

    public void deleteUser(int id) {
        com.studentmanagement.entities.User user = getUserById(id);
        if (user != null) {
            em.remove(user);
        }
            notificationService.sendGradeNotification("User deleted: " + (user != null ? user.getUsername() : "") + " (id " + id + ")");
    }

    public String login(String username, String password) {

        if (username == null || password == null ||
            username.trim().isEmpty() || password.isEmpty()) {
            return null;
        }

        try {
            // JPQL through EntityManager (no native SQL):
            // authentication is a normal entity query.
            String passwordHash = hashPassword(password);

            return em.createQuery(
                    "SELECT u.role FROM User u "
                    + "WHERE u.username = :username "
                    + "AND u.passwordHash = :passwordHash",
                    String.class)
                    .setParameter("username", username.trim())
                    .setParameter("passwordHash", passwordHash)
                    .getSingleResult();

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

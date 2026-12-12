package com.studentmanagement.controllers.admin;

import com.studentmanagement.controllers.FlashHelper;
import com.studentmanagement.controllers.Pagination;
import com.studentmanagement.controllers.ValidationUtil;
import com.studentmanagement.entities.User;
import com.studentmanagement.services.UserServiceBean;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Manage Users — Admin only (see the design document, User
 * Permissions Matrix: only the Admin manages system users).
 * List (with search by username or email), add, edit and
 * delete users. The logged-in admin cannot delete his own
 * account.
 */
@WebServlet("/admin/users")
public class UserServlet extends HttpServlet {

    @EJB
    private UserServiceBean userService;

    private boolean isAdmin(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null &&
            "Admin".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role"))
            );
    }

    private String currentUsername(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null
            : String.valueOf(session.getAttribute("username"));
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAdmin(request)) {
            response.sendRedirect(
                request.getContextPath() + "/login"
            );
            return;
        }

        String action = request.getParameter("action");

        if (action == null || action.equals("list")) {

            String q = request.getParameter("q");

            List<User> users = userService.getAllUsers();

            if (q != null && !q.trim().isEmpty()) {
                String needle = q.trim().toLowerCase();
                List<User> filtered = new ArrayList<>();
                for (User user : users) {
                    if ((user.getUsername() != null
                            && user.getUsername().toLowerCase()
                                .contains(needle))
                            || (user.getEmail() != null
                            && user.getEmail().toLowerCase()
                                .contains(needle))) {
                        filtered.add(user);
                    }
                }
                users = filtered;
            }

            request.setAttribute("users",
                Pagination.apply(request, users,
                    Pagination.base(request, "/admin/users", q)));
            request.setAttribute("q", q == null ? "" : q.trim());

            request.getRequestDispatcher(
                "/WEB-INF/admin/users/list.jsp"
            ).forward(request, response);

        } else if (action.equals("add")) {

            request.getRequestDispatcher(
                "/WEB-INF/admin/users/add.jsp"
            ).forward(request, response);

        } else if (action.equals("edit")) {

            int id = Integer.parseInt(request.getParameter("id"));

            User user = userService.getUserById(id);

            if (user == null) {
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND
                );
                return;
            }

            request.setAttribute("user", user);

            request.getRequestDispatcher(
                "/WEB-INF/admin/users/edit.jsp"
            ).forward(request, response);

        } else {
            response.sendError(
                HttpServletResponse.SC_NOT_FOUND
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        if (!isAdmin(request)) {
            response.sendRedirect(
                request.getContextPath() + "/login"
            );
            return;
        }

        String action = request.getParameter("action");
        String listUrl = request.getContextPath() + "/admin/users";

        try {
            if ("add".equals(action)) {

                String username = request.getParameter("username");
                String email = request.getParameter("email");
                String role = request.getParameter("role");
                String password = request.getParameter("password");

                if (username == null || username.trim().isEmpty()) {
                    throw new IllegalArgumentException(
                        "Username is required.");
                }

                if (!ValidationUtil.isValidEmail(email)) {
                    throw new IllegalArgumentException(
                        ValidationUtil.EMAIL_ERROR);
                }

                if (role == null
                        || (!"Admin".equalsIgnoreCase(role)
                        && !"Employee".equalsIgnoreCase(role))) {
                    throw new IllegalArgumentException(
                        "Please select a valid role (Admin or Employee).");
                }

                if (password == null || password.length() < 4) {
                    throw new IllegalArgumentException(
                        "Password must be at least 4 characters. "
                        + "— يجب أن تكون كلمة المرور 4 أحرف على الأقل.");
                }

                User user = new User();
                user.setUsername(username.trim());
                user.setEmail(email.trim());
                user.setRole("Admin".equalsIgnoreCase(role)
                    ? "Admin" : "Employee");

                userService.createUser(user, password);

                FlashHelper.setMessage(request,
                        "User added successfully.");

            } else if ("update".equals(action)) {

                int id = Integer.parseInt(
                    request.getParameter("userId")
                );

                String username = request.getParameter("username");
                String email = request.getParameter("email");
                String role = request.getParameter("role");
                String password = request.getParameter("password");

                if (username == null || username.trim().isEmpty()) {
                    throw new IllegalArgumentException(
                        "Username is required.");
                }

                if (!ValidationUtil.isValidEmail(email)) {
                    throw new IllegalArgumentException(
                        ValidationUtil.EMAIL_ERROR);
                }

                if (role == null
                        || (!"Admin".equalsIgnoreCase(role)
                        && !"Employee".equalsIgnoreCase(role))) {
                    throw new IllegalArgumentException(
                        "Please select a valid role (Admin or Employee).");
                }

                userService.updateUser(id, username, email,
                    "Admin".equalsIgnoreCase(role)
                        ? "Admin" : "Employee",
                    password);

                FlashHelper.setMessage(request,
                        "User updated successfully.");

            } else if ("delete".equals(action)) {

                int id = Integer.parseInt(
                    request.getParameter("userId")
                );

                User user = userService.getUserById(id);

                if (user == null) {
                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND
                    );
                    return;
                }

                String me = currentUsername(request);

                if (me != null
                        && me.equalsIgnoreCase(user.getUsername())) {
                    FlashHelper.setError(request,
                        "You cannot delete your own account while "
                        + "you are logged in with it. "
                        + "— لا يمكنك حذف حسابك وأنت مسجّل الدخول به.");
                } else {
                    userService.deleteUser(id);

                    FlashHelper.setMessage(request,
                            "User deleted successfully.");
                }

            } else {
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND
                );
                return;
            }
        } catch (NumberFormatException e) {
            FlashHelper.setError(request,
                    "Invalid number entered. "
                    + "Please check the form values.");
        } catch (IllegalArgumentException e) {
            FlashHelper.setError(request, e.getMessage());
        } catch (RuntimeException e) {
            FlashHelper.setError(request,
                    FlashHelper.validationOrFriendlyErrorMessage(e));
        }

        response.sendRedirect(listUrl);
    }
}

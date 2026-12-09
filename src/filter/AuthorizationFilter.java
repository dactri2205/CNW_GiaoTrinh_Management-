package filter;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.bean.User;

/**
 * Role-based access control filter for guest, USER, and ADMIN roles.
 */
@WebFilter("/*")
public class AuthorizationFilter implements Filter {

    private static final Set<String> USER_TEXTBOOK_ACTIONS = new HashSet<>(
            Arrays.asList("download", "create", "edit", "delete", "my"));
    private static final Set<String> ADMIN_TEXTBOOK_ACTIONS = new HashSet<>(
            Arrays.asList("adminList", "approve", "reject"));

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        String path = uri.substring(contextPath.length());

        if (isPublicResource(path)) {
            chain.doFilter(req, res);
            return;
        }

        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (requiresAdmin(path, request)) {
            if (currentUser == null) {
                response.sendRedirect(contextPath + "/login");
                return;
            }
            if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
                forwardForbidden(request, response);
                return;
            }
            chain.doFilter(req, res);
            return;
        }

        if (requiresLogin(path, request)) {
            if (currentUser == null) {
                response.sendRedirect(contextPath + "/login");
                return;
            }
            chain.doFilter(req, res);
            return;
        }

        chain.doFilter(req, res);
    }

    private boolean isPublicResource(String path) {
        return path.equals("/")
                || path.equals("/home")
                || path.equals("/index.jsp")
                || path.equals("/login")
                || path.equals("/register")
                || path.startsWith("/assets/");
    }

    private boolean requiresAdmin(String path, HttpServletRequest request) {
        if (path.startsWith("/categories") || path.startsWith("/users")) {
            return true;
        }
        if (path.equals("/textbooks")) {
            String action = request.getParameter("action");
            return action != null && ADMIN_TEXTBOOK_ACTIONS.contains(action);
        }
        return false;
    }

    private boolean requiresLogin(String path, HttpServletRequest request) {
        if (path.equals("/logout")
                || path.equals("/profile")
                || path.startsWith("/bookmarks")) {
            return true;
        }
        if (path.equals("/textbooks")) {
            String action = request.getParameter("action");
            return action != null && USER_TEXTBOOK_ACTIONS.contains(action);
        }
        return false;
    }

    private void forwardForbidden(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.getRequestDispatcher("/views/auth/403.jsp").forward(request, response);
    }

    @Override
    public void destroy() {
    }
}

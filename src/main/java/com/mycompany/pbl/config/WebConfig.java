package com.mycompany.pbl.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UserRole;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    public static final String SESSION_USER = "syncstayUser";

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuthInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns("/", "/splash", "/login", "/signup", "/owner/register", "/css/**", "/error", "/logout",
                        "/h2-console", "/h2-console/**", "/theme/toggle", "/api/location/**", "/favicon.ico");
    }

    static class AuthInterceptor implements HandlerInterceptor {

        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
            String path = request.getRequestURI();
            if (path.startsWith("/css")) {
                return true;
            }
            HttpSession session = request.getSession(false);
            SessionUser user = session != null ? (SessionUser) session.getAttribute(SESSION_USER) : null;

            if (user == null) {
                if (isPublic(path)) {
                    return true;
                }
                response.sendRedirect("/login");
                return false;
            }

            if (path.startsWith("/owner") && user.getRole() != UserRole.OWNER) {
                response.sendRedirect(redirectFor(user));
                return false;
            }
            if (path.startsWith("/super-admin") && user.getRole() != UserRole.SUPER_ADMIN) {
                response.sendRedirect(redirectFor(user));
                return false;
            }
            if (path.startsWith("/admin") && user.getRole() != UserRole.ADMIN && user.getRole() != UserRole.WARDEN) {
                response.sendRedirect(redirectFor(user));
                return false;
            }
            if (path.startsWith("/student") && user.getRole() != UserRole.STUDENT) {
                response.sendRedirect(redirectFor(user));
                return false;
            }
            return true;
        }

        private boolean isPublic(String path) {
            return path.equals("/") || path.equals("/splash") || path.equals("/login")
                    || path.equals("/signup") || path.equals("/owner/register") || path.startsWith("/error")
                    || path.startsWith("/h2-console");
        }

        private String redirectFor(SessionUser user) {
            return switch (user.getRole()) {
                case SUPER_ADMIN -> "/super-admin/dashboard";
                case OWNER -> "/owner/dashboard";
                case ADMIN, WARDEN -> "/admin/dashboard";
                case STUDENT -> "/student/home";
            };
        }
    }
}

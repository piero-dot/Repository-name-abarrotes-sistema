package com.abarrotes.sistema.config;

import com.abarrotes.sistema.model.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect("/login");
            return false;
        }
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario != null && "ADMIN".equalsIgnoreCase(usuario.getRol())) {
            return true;
        }
        response.sendRedirect("/acceso-denegado");
        return false;
    }
}

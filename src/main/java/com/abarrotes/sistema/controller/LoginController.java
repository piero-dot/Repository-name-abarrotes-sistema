package com.abarrotes.sistema.controller;

import com.abarrotes.sistema.model.Usuario;
import com.abarrotes.sistema.service.AutenticacionService;
import com.abarrotes.sistema.service.LoginAttemptService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Locale;
import java.util.Optional;

@Controller
public class LoginController {
    private final AutenticacionService autenticacionService;
    private final LoginAttemptService loginAttemptService;

    public LoginController(AutenticacionService autenticacionService, LoginAttemptService loginAttemptService) {
        this.autenticacionService = autenticacionService;
        this.loginAttemptService = loginAttemptService;
    }

    @GetMapping("/login")
    public String mostrarLogin(HttpSession session) {
        return session.getAttribute("usuarioLogueado") == null ? "login" : "redirect:/";
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam String username,
                                @RequestParam String password,
                                HttpServletRequest request,
                                Model model) {
        String clave = username.trim().toLowerCase(Locale.ROOT) + "|" + request.getRemoteAddr();
        if (loginAttemptService.estaBloqueado(clave)) {
            model.addAttribute("error", "Demasiados intentos. Espere cinco minutos e inténtelo nuevamente");
            model.addAttribute("username", username);
            return "login";
        }
        Optional<Usuario> usuario = autenticacionService.autenticar(username, password);
        if (usuario.isPresent()) {
            loginAttemptService.registrarExito(clave);
            request.changeSessionId();
            HttpSession session = request.getSession();
            session.setMaxInactiveInterval(20 * 60);
            session.setAttribute("usuarioLogueado", usuario.get());
            return "redirect:/";
        }
        loginAttemptService.registrarFallo(clave);
        model.addAttribute("error", "Usuario o contraseña incorrectos");
        model.addAttribute("username", username);
        return "login";
    }

    @GetMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }
}

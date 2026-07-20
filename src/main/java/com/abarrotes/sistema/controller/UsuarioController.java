package com.abarrotes.sistema.controller;

import com.abarrotes.sistema.dto.UsuarioForm;
import com.abarrotes.sistema.model.Usuario;
import com.abarrotes.sistema.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/usuarios")
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        return "usuarios";
    }

    @GetMapping("/usuarios/nuevo")
    public String nuevo(Model model) {
        UsuarioForm form = new UsuarioForm();
        form.setRol("EMPLEADO");
        model.addAttribute("usuarioForm", form);
        return "usuario-form";
    }

    @GetMapping("/usuarios/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("usuarioForm", usuarioService.obtenerFormulario(id));
        return "usuario-form";
    }

    @PostMapping("/usuarios/guardar")
    public String guardar(@Valid @ModelAttribute("usuarioForm") UsuarioForm form,
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "usuario-form";
        }
        try {
            usuarioService.guardar(form);
            redirectAttributes.addFlashAttribute("exito", "Usuario guardado correctamente");
            return "redirect:/usuarios";
        } catch (IllegalArgumentException e) {
            bindingResult.reject("usuario", e.getMessage());
            return "usuario-form";
        }
    }

    @PostMapping("/usuarios/desactivar/{id}")
    public String desactivar(@PathVariable Integer id, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Usuario actual = (Usuario) session.getAttribute("usuarioLogueado");
            usuarioService.desactivar(id, actual.getIdUsuario());
            redirectAttributes.addFlashAttribute("exito", "Usuario desactivado correctamente");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/usuarios/activar/{id}")
    public String activar(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        usuarioService.activar(id);
        redirectAttributes.addFlashAttribute("exito", "Usuario activado correctamente");
        return "redirect:/usuarios";
    }
}

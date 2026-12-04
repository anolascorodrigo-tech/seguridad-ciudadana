package com.seguridad.ciudadana.controller;

import com.seguridad.ciudadana.model.Incidencia;
import com.seguridad.ciudadana.service.IncidenciaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/incidencias")
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    public IncidenciaController(IncidenciaService incidenciaService) {
        this.incidenciaService = incidenciaService;
    }

    @GetMapping
    public String listarIncidencias(Model model) {
        model.addAttribute("incidencias", incidenciaService.listarTodas());
        return "incidencias/listar";
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(@RequestParam(value = "tipo", required = false) String tipo, Model model) {
        Incidencia inc = new Incidencia();
        if (tipo != null && !tipo.isBlank()) {
            inc.setTipo(tipo.trim());
        }
        model.addAttribute("incidencia", inc);
        return "incidencias/form";
    }

    @PostMapping("/guardar")
    public String guardarIncidencia(@Valid @ModelAttribute("incidencia") Incidencia incidencia, BindingResult result) {
        if (result.hasErrors()) {
            return "incidencias/form";
        }
        incidenciaService.guardar(incidencia);
        return "redirect:/incidencias";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarIncidenciaPost(@PathVariable Long id) {
        incidenciaService.eliminar(id);
        return "redirect:/incidencias";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarIncidenciaGet(@PathVariable Long id) {
        incidenciaService.eliminar(id);
        return "redirect:/incidencias";
    }
}

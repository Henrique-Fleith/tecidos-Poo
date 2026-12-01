package com.tecnotecido.controller;

import com.tecnotecido.model.Tecido;
import com.tecnotecido.service.TecidoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tecidos")
public class TecidoController {

    private final TecidoService tecidoService;

    public TecidoController(TecidoService tecidoService) {
        this.tecidoService = tecidoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("tecidos", tecidoService.listarTodos());
        return "tecidos";
    }

    @GetMapping("/novo")
    public String formularioNovo(Model model) {
        model.addAttribute("tecido", new Tecido());
        return "cadastrar-tecido";
    }

    @PostMapping
    public String cadastrar(@Valid @ModelAttribute("tecido") Tecido tecido,
                            BindingResult result,
                            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "cadastrar-tecido";
        }
        tecidoService.salvar(tecido);
        redirect.addFlashAttribute("sucesso", "Tecido cadastrado com sucesso!");
        return "redirect:/tecidos";
    }

    @GetMapping("/{id}/editar")
    public String formularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("tecido", tecidoService.buscarPorId(id));
        return "editar-tecido";
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id,
                            @Valid @ModelAttribute("tecido") Tecido tecido,
                            BindingResult result,
                            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            tecido.setId(id);
            return "editar-tecido";
        }
        tecidoService.atualizar(id, tecido);
        redirect.addFlashAttribute("sucesso", "Tecido atualizado com sucesso!");
        return "redirect:/tecidos";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        tecidoService.excluir(id);
        redirect.addFlashAttribute("sucesso", "Tecido excluído com sucesso!");
        return "redirect:/tecidos";
    }
}

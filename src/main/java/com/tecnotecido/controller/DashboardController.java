package com.tecnotecido.controller;

import com.tecnotecido.service.TecidoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final TecidoService tecidoService;

    public DashboardController(TecidoService tecidoService) {
        this.tecidoService = tecidoService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("totalTipos", tecidoService.totalTiposCadastrados());
        model.addAttribute("totalMetros", tecidoService.totalMetrosEmEstoque());
        model.addAttribute("estoqueBaixo", tecidoService.quantidadeComEstoqueBaixo());
        model.addAttribute("ultimos", tecidoService.ultimosCadastrados());
        return "dashboard";
    }
}

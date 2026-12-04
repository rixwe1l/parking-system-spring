package com.example.parkingsystem.controller;

import com.example.parkingsystem.entity.Client;
import com.example.parkingsystem.repository.ClientStatusRepository;
import com.example.parkingsystem.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/app")
public class AppClientController {

    private final ClientService clientService;
    private final ClientStatusRepository statusRepository;

    public AppClientController(ClientService clientService, ClientStatusRepository statusRepository) {
        this.clientService = clientService;
        this.statusRepository = statusRepository;
    }

    private Client resolveCurrentClient(Long clientId) {
        if (clientId != null) {
            return clientService.findById(clientId);
        }
        List<Client> all = clientService.findAll();
        return all.isEmpty() ? null : all.get(0);
    }

    // Ф1 — Регистрация клиента
    @GetMapping("/register")
    public String registerForm(Model model) {
        Client client = new Client();
        client.setPhone("+7");
        model.addAttribute("client", client);
        model.addAttribute("clients", clientService.findAll());
        return "app/register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute("client") Client client,
                                 BindingResult result,
                                 Model model) {
        if (result.hasErrors()) {
            model.addAttribute("clients", clientService.findAll());
            return "app/register";
        }
        if (client.getStatus() == null) {
            statusRepository.findByName("Обычный").ifPresent(client::setStatus);
        }
        Client saved = clientService.save(client);
        return "redirect:/app/home?clientId=" + saved.getId();
    }

    // Ф2 — Главная (карта парковки, статус, въезд/выезд, болларды)
    @GetMapping({"", "/", "/home"})
    public String home(@RequestParam(name = "clientId", required = false) Long clientId,
                       @RequestParam(name = "floor", defaultValue = "1") int floor,
                       Model model) {
        Client client = resolveCurrentClient(clientId);
        model.addAttribute("client", client);
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("floor", floor);
        model.addAttribute("activeTab", "home");
        return "app/home";
    }

    // Ф3 — Поддержка (без нижней панели, возврат назад)
    @GetMapping("/support")
    public String support(@RequestParam(name = "clientId", required = false) Long clientId,
                          Model model) {
        model.addAttribute("client", resolveCurrentClient(clientId));
        return "app/support";
    }

    // Ф4 + модальные Ф5/Ф6 — Персональный аккаунт (Профиль)
    @GetMapping("/profile")
    public String profile(@RequestParam(name = "clientId", required = false) Long clientId,
                          @RequestParam(name = "modal", required = false) String modal,
                          Model model) {
        Client client = resolveCurrentClient(clientId);
        model.addAttribute("client", client);
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("statuses", statusRepository.findAll());
        model.addAttribute("modal", modal); // "benefit" (Ф5) или "card" (Ф6)
        model.addAttribute("activeTab", "profile");
        return "app/profile";
    }

    // Сохранение льготы / статуса из модального окна Ф5
    @PostMapping("/profile/benefit")
    public String saveBenefit(@RequestParam Long clientId,
                              @RequestParam(required = false) String benefitType,
                              Model model) {
        Client client = clientService.findById(clientId);
        if (benefitType != null && !benefitType.isBlank()) {
            statusRepository.findByName(benefitType).ifPresent(client::setStatus);
            clientService.save(client);
        }
        return "redirect:/app/profile?clientId=" + clientId;
    }
}
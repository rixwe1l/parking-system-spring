package com.example.parkingsystem.controller;

import com.example.parkingsystem.entity.Client;
import com.example.parkingsystem.repository.ClientStatusRepository;
import com.example.parkingsystem.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import com.example.parkingsystem.service.ExcelReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.io.IOException;

@Controller
@RequestMapping("/clients")
public class ClientController {
    private final ClientService clientService;
    private final ClientStatusRepository statusRepository;
    private final ExcelReportService excelReportService;

    public ClientController(ClientService clientService,
                            ClientStatusRepository statusRepository,
                            ExcelReportService excelReportService) {
        this.clientService = clientService;
        this.statusRepository = statusRepository;
        this.excelReportService = excelReportService;
    }

    // Список/главная: по умолчанию режим админа, при ?role=client — витрина выбора профиля клиента
    @GetMapping
    public String list(@RequestParam(name = "role", defaultValue = "admin") String role,
                       @RequestParam(name = "phone", required = false) String phone,
                       Model model) {
        model.addAttribute("role", role);
        model.addAttribute("clients", clientService.findAll());

        if ("client".equalsIgnoreCase(role)) {
            Client selectedClient = null;
            if (phone != null && !phone.isBlank()) {
                selectedClient = clientService.findByPhone(phone.trim());
            } else if (!clientService.findAll().isEmpty()) {
                selectedClient = clientService.findAll().get(0);
            }
            model.addAttribute("selectedClient", selectedClient);
            return "clients/client-view";
        }

        return "clients/list";
    }

    // Вход/просмотр конкретного кабинета клиента
    @GetMapping("/portal")
    public String clientPortal(@RequestParam(name = "phone", required = false) String phone,
                               @RequestParam(name = "id", required = false) Long id,
                               Model model) {
        Client client;
        if (id != null) {
            client = clientService.findById(id);
        } else if (phone != null && !phone.isBlank()) {
            client = clientService.findByPhone(phone.trim());
        } else {
            client = clientService.findAll().stream()
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("В базе пока нет ни одного клиента"));
        }
        model.addAttribute("role", "client");
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("selectedClient", client);
        return "clients/client-view";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id,
                       @RequestParam(name = "role", defaultValue = "admin") String role,
                       Model model) {
        model.addAttribute("role", role);
        model.addAttribute("client", clientService.findById(id));
        return "clients/view";
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(name = "role", defaultValue = "admin") String role,
                             Model model) {
        Client client = new Client();
        client.setPhone("+7");
        model.addAttribute("role", role);
        model.addAttribute("client", client);
        model.addAttribute("statuses", statusRepository.findAll());
        return "clients/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id,
                           @RequestParam(name = "role", defaultValue = "admin") String role,
                           Model model) {
        model.addAttribute("role", role);
        model.addAttribute("client", clientService.findById(id));
        model.addAttribute("statuses", statusRepository.findAll());
        return "clients/form";
    }

    @PostMapping
    public String save(@RequestParam(name = "role", defaultValue = "admin") String role,
                       @Valid @ModelAttribute("client") Client client,
                       BindingResult result,
                       Model model) {
        if (result.hasErrors()) {
            model.addAttribute("role", role);
            model.addAttribute("statuses", statusRepository.findAll());
            return "clients/form";
        }
        clientService.save(client);
        return "client".equalsIgnoreCase(role)
                ? "redirect:/clients/portal?id=" + client.getId()
                : "redirect:/clients";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        clientService.deleteById(id);
        return "redirect:/clients";
    }
    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportToExcel() throws IOException {
        byte[] fileContent = excelReportService.generateClientsReport(clientService.findAll());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"clients_report.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(fileContent);
    }
}
package com.example.parkingsystem.service;

import com.example.parkingsystem.entity.Client;
import com.example.parkingsystem.repository.ClientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    public Client findById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Клиент не найден"));
    }

    public Client findByPhone(String phone) {
        return clientRepository.findByPhone(phone)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Клиент с таким номером не найден"));
    }

    @Transactional
    public Client save(Client client) {
        if (client.getId() != null) {
            Client existing = findById(client.getId());
            if (client.getRegisteredAt() == null) {
                client.setRegisteredAt(existing.getRegisteredAt());
            }
        }
        return clientRepository.save(client);
    }

    @Transactional
    public void deleteById(Long id) {
        clientRepository.deleteById(id);
    }
}
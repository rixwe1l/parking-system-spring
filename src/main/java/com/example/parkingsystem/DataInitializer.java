package com.example.parkingsystem;

import com.example.parkingsystem.entity.ClientStatus;
import com.example.parkingsystem.repository.ClientStatusRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ClientStatusRepository statusRepository;

    public DataInitializer(ClientStatusRepository statusRepository) {
        this.statusRepository = statusRepository;
    }

    @Override
    public void run(String... args) {
        if (statusRepository.count() == 0) {
            statusRepository.saveAll(List.of(
                    new ClientStatus("Обычный"),
                    new ClientStatus("Льготник"),
                    new ClientStatus("VIP"),
                    new ClientStatus("Абонемент"),
                    new ClientStatus("Чёрный список")
            ));
        }
    }
}
package com.example.parkingsystem.repository;

import com.example.parkingsystem.entity.ClientStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientStatusRepository extends JpaRepository<ClientStatus, Long> {
    Optional<ClientStatus> findByName(String name);
}
package com.mycompany.pbl.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mycompany.pbl.BuildingTransferRequest;

public interface BuildingTransferRequestJpaRepository extends JpaRepository<BuildingTransferRequest, String> {
}


package com.erk.erk_backend.repository;
import java.util.Optional;

import com.erk.erk_backend.entity.Repair;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepairRepository extends JpaRepository<Repair, Long> {
Optional<Repair> findByTrackingCodeIgnoreCase(String trackingCode);
}


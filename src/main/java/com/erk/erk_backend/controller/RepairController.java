
package com.erk.erk_backend.controller;

import com.erk.erk_backend.entity.Repair;
import com.erk.erk_backend.repository.RepairRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/api/repairs")

public class RepairController {

    private final RepairRepository repairRepository;

    public RepairController(RepairRepository repairRepository) {
        this.repairRepository = repairRepository;
    }

    // Register a new repair
    @PostMapping
    public Repair createRepair(@RequestBody Repair repair) {

        String trackingCode = "ERK-" +
                UUID.randomUUID().toString()
                .substring(0, 8).toUpperCase();

        repair.setTrackingCode(trackingCode);
        repair.setRepairStatus("Pending");
        repair.setRepairDate(java.time.LocalDateTime.now());

        return repairRepository.save(repair);
    }

    // Get all repairs
    @GetMapping
    public List<Repair> getAllRepairs() {
        return repairRepository.findAll();
    }

    // Track repair using tracking code
    @GetMapping("/track/{trackingCode}")
    public ResponseEntity<Repair> trackRepair(
            @PathVariable String trackingCode) {

        return repairRepository
                .findAll()
                .stream()
                .filter(repair -> repair.getTrackingCode()
                        .equalsIgnoreCase(trackingCode))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

@PutMapping("/{trackingCode}/status")
public ResponseEntity<Repair> updateRepairStatus(
        @PathVariable String trackingCode,
        @RequestBody java.util.Map<String, String> request) {

    String newStatus = request.get("status");

    if (newStatus == null ||
        !java.util.Arrays.asList("Pending", "In Progress", "Completed")
            .contains(newStatus)) {
        return ResponseEntity.badRequest().build();
    }

    return repairRepository
            .findByTrackingCodeIgnoreCase(trackingCode)
            .map(repair -> {
                repair.setRepairStatus(newStatus);
                return ResponseEntity.ok(repairRepository.save(repair));
            })
            .orElse(ResponseEntity.notFound().build());
}
// Edit repair details
@PutMapping("/{trackingCode}")
public ResponseEntity<Repair> editRepair(
        @PathVariable String trackingCode,
        @RequestBody Repair updatedRepair) {

    return repairRepository
            .findByTrackingCodeIgnoreCase(trackingCode)
            .map(repair -> {

                repair.setCustomerName(updatedRepair.getCustomerName());
                repair.setPhone(updatedRepair.getPhone());
                repair.setDeviceName(updatedRepair.getDeviceName());
                repair.setModel(updatedRepair.getModel());
               repair.setEmail(updatedRepair.getEmail());
                repair.setProblemDescription(updatedRepair.getProblemDescription());
                repair.setAddress(updatedRepair.getAddress());

                return ResponseEntity.ok(
                        repairRepository.save(repair)
                );
            })
            .orElse(ResponseEntity.notFound().build());
}
     // Delete repair using tracking code
// Delete repair using tracking code
@DeleteMapping("/{trackingCode}")
public ResponseEntity<String> deleteRepair(
        @PathVariable String trackingCode) {

    System.out.println("DELETE REQUEST RECEIVED: " + trackingCode);

    try {

        Repair repair = repairRepository
                .findByTrackingCodeIgnoreCase(trackingCode)
                .orElse(null);

        if (repair == null) {
            System.out.println("REPAIR NOT FOUND!");
            return ResponseEntity.notFound().build();
        }

        repairRepository.delete(repair);

        System.out.println("REPAIR DELETED: " + trackingCode);

        return ResponseEntity.ok("Repair deleted successfully");

    } catch (Exception e) {

        e.printStackTrace();

        return ResponseEntity.internalServerError()
                .body("Database error: " + e.getMessage());
    }
}
}

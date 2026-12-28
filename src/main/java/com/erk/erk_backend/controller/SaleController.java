
package com.erk.erk_backend.controller;

import com.erk.erk_backend.entity.Sale;
import com.erk.erk_backend.entity.Product;
import com.erk.erk_backend.repository.SaleRepository;
import com.erk.erk_backend.repository.ProductRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RestController
@RequestMapping("/api/sales")

public class SaleController {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;

    public SaleController(
            SaleRepository saleRepository,
            ProductRepository productRepository) {

        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
    }

    // REGISTER SALE AND REDUCE STOCK
    @PostMapping
    @Transactional
    public ResponseEntity<?> createSale(@RequestBody Sale sale) {

        if (sale.getProductId() == null ||
            sale.getQuantity() == null ||
            sale.getQuantity() <= 0) {

            return ResponseEntity.badRequest()
                    .body("Invalid product or quantity.");
        }

        Product product = productRepository
                .findById(sale.getProductId())
                .orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        if (product.getQuantity() == null ||
            product.getQuantity() < sale.getQuantity()) {

            return ResponseEntity.badRequest()
                    .body("Insufficient product stock.");
        }

        // Reduce stock
        product.setQuantity(
                product.getQuantity() - sale.getQuantity()
        );

        productRepository.save(product);

        // Save sale
        Sale savedSale = saleRepository.save(sale);

        return ResponseEntity.ok(savedSale);
    }

    // GET ALL SALES
    @GetMapping
    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }

    // GET SALES BY CUSTOMER
    @GetMapping("/customer/{customerId}")
    public List<Sale> getSalesByCustomer(
            @PathVariable Long customerId) {

        return saleRepository.findAll()
                .stream()
                .filter(sale ->
                        sale.getCustomerId() != null &&
                        sale.getCustomerId().equals(customerId))
                .toList();
    }

    // DELETE SALE AND RESTORE STOCK
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteSale(
            @PathVariable Long id) {

        Sale sale = saleRepository.findById(id)
                .orElse(null);

        if (sale == null) {
            return ResponseEntity.notFound().build();
        }

        Product product = productRepository
                .findById(sale.getProductId())
                .orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        // Restore product stock
        product.setQuantity(
                product.getQuantity() + sale.getQuantity()
        );

        productRepository.save(product);

        // Delete sale
        saleRepository.delete(sale);

        return ResponseEntity.noContent().build();
    }
}

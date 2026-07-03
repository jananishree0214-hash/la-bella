package com.labella.controller;

import com.labella.model.*;
import com.labella.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin
public class OrderController {

    @Autowired private OrderRepository repo;
    @Autowired private CustomerRepository custRepo;

    @GetMapping
    public List<Order> getAll() { return repo.findAllByOrderByCreatedAtDesc(); }

    @GetMapping("/{id}")
    public ResponseEntity<Order> get(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/status/{s}")
    public List<Order> byStatus(@PathVariable Order.OrderStatus s) { return repo.findByStatus(s); }

    @GetMapping("/today")
    public List<Order> today() { return repo.findByDeliveryDate(LocalDate.now()); }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> r) {
        Customer c = custRepo.findById(Long.parseLong(r.get("customerId").toString()))
            .orElseThrow(() -> new RuntimeException("Customer not found"));

        BigDecimal total   = new BigDecimal(r.get("totalAmount").toString());
        BigDecimal advance = new BigDecimal(r.getOrDefault("advanceAmount", "0").toString());
        String oid = "ORD" + String.format("%03d", repo.count() + 1);

        Order o = Order.builder()
            .orderId(oid).customer(c)
            .dressType(r.get("dressType").toString())
            .designType(r.get("designType").toString())
            .designDetails(r.getOrDefault("designDetails", "").toString())
            .status(Order.OrderStatus.IN_PROGRESS)
            .deliveryDate(LocalDate.parse(r.get("deliveryDate").toString()))
            .days(Integer.parseInt(r.getOrDefault("days", "7").toString()))
            .totalAmount(total).advanceAmount(advance)
            .balanceAmount(total.subtract(advance))
            .notes(r.getOrDefault("notes", "").toString())
            .build();

        return ResponseEntity.ok(repo.save(o));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> r) {
        return repo.findById(id).map(o -> {
            if (r.containsKey("status"))
                o.setStatus(Order.OrderStatus.valueOf(r.get("status").toString()));
            if (r.containsKey("dressType"))
                o.setDressType(r.get("dressType").toString());
            if (r.containsKey("deliveryDate"))
                o.setDeliveryDate(LocalDate.parse(r.get("deliveryDate").toString()));
            return ResponseEntity.ok(repo.save(o));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        repo.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Deleted"));
    }
}

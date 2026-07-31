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
import java.util.Optional;

// ─── MeasurementController ───────────────────────
@RestController
@RequestMapping("/api/measurements")
@CrossOrigin
class MeasurementController {
    @Autowired private MeasurementRepository repo;
    @Autowired private CustomerRepository custRepo;

    @GetMapping
    public List<Measurement> all() { return repo.findAll(); }

    @GetMapping("/customer/{cid}")
    public List<Measurement> byCustomer(@PathVariable Long cid) { return repo.findByCustomerId(cid); }

    @PostMapping
    public ResponseEntity<?> save(@RequestBody Map<String, Object> r) {
        Customer c = custRepo.findById(Long.parseLong(r.get("customerId").toString())).orElseThrow();
        Measurement m = Measurement.builder().customer(c)
            .outfitType(r.getOrDefault("outfitType", "Blouse").toString())
            .neck(d(r,"neck")).shoulder(d(r,"shoulder")).chest(d(r,"chest")).bust(d(r,"bust"))
            .waist(d(r,"waist")).hip(d(r,"hip")).armHole(d(r,"armHole"))
            .sleeveLength(d(r,"sleeveLength")).sleeveRound(d(r,"sleeveRound"))
            .blouseLength(d(r,"blouseLength")).backNeckDepth(d(r,"backNeckDepth"))
            .frontNeckDepth(d(r,"frontNeckDepth")).bottomLength(d(r,"bottomLength"))
            .notes(r.getOrDefault("notes", "").toString()).build();
        return ResponseEntity.ok(repo.save(m));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> r) {
        return repo.findById(id).map(m -> {
            m.setOutfitType(r.getOrDefault("outfitType","Blouse").toString());
            m.setNeck(d(r,"neck")); m.setShoulder(d(r,"shoulder")); m.setChest(d(r,"chest"));
            m.setBust(d(r,"bust")); m.setWaist(d(r,"waist")); m.setHip(d(r,"hip"));
            m.setArmHole(d(r,"armHole")); m.setSleeveLength(d(r,"sleeveLength"));
            m.setSleeveRound(d(r,"sleeveRound")); m.setBlouseLength(d(r,"blouseLength"));
            m.setBackNeckDepth(d(r,"backNeckDepth")); m.setFrontNeckDepth(d(r,"frontNeckDepth"));
            m.setBottomLength(d(r,"bottomLength")); m.setNotes(r.getOrDefault("notes","").toString());
            return ResponseEntity.ok(repo.save(m));
        }).orElse(ResponseEntity.notFound().build());
    }

    private Double d(Map<String,Object> r, String k) {
        try { return Double.parseDouble(r.getOrDefault(k,"0").toString()); }
        catch(Exception e) { return 0.0; }
    }
}

// ─── WorkerController ────────────────────────────
@RestController
@RequestMapping("/api/workers")
@CrossOrigin
class WorkerController {
    @Autowired private WorkerRepository repo;
    @Autowired private AttendanceRepository attRepo;

    @GetMapping  public List<Worker> getAll()              { return repo.findAll(); }
    @PostMapping public Worker create(@RequestBody Worker w){ return repo.save(w); }

    @PutMapping("/{id}")
    public ResponseEntity<Worker> update(@PathVariable Long id, @RequestBody Worker w) {
        return repo.findById(id).map(e -> {
            e.setName(w.getName()); e.setPhone(w.getPhone());
            e.setSalaryType(w.getSalaryType()); e.setAmount(w.getAmount());
            return ResponseEntity.ok(repo.save(e));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        repo.deleteById(id); return ResponseEntity.ok(Map.of("message","Deleted"));
    }

    @PostMapping("/attendance")
    public ResponseEntity<?> saveAtt(@RequestBody List<Map<String,Object>> list) {
        list.forEach(item -> {
            Worker w = repo.findById(Long.parseLong(item.get("workerId").toString())).orElse(null);
            if (w == null) return;
            attRepo.save(Attendance.builder()
                .worker(w)
                .date(LocalDate.parse(item.get("date").toString()))
                .present(Boolean.parseBoolean(item.get("present").toString()))
                .build());
        });
        return ResponseEntity.ok(Map.of("message","Attendance saved"));
    }

    @GetMapping("/attendance")
    public List<Attendance> getAtt(@RequestParam String date) {
        return attRepo.findByDate(LocalDate.parse(date));
    }

    @GetMapping("/attendance/history")
    public List<Attendance> attHistory() {
        return attRepo.findTop50ByOrderByDateDesc();
    }
}

// ─── ExpenseController ───────────────────────────
@RestController
@RequestMapping("/api/expenses")
@CrossOrigin
class ExpenseController {
    @Autowired private ExpenseRepository repo;

    @GetMapping           public List<Expense> getAll()    { return repo.findAllByOrderByDateDesc(); }
    @GetMapping("/recent") public List<Expense> recent()   { return repo.findTop5ByOrderByDateDesc(); }
    @PostMapping          public Expense create(@RequestBody Expense e) { return repo.save(e); }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        repo.deleteById(id); return ResponseEntity.ok(Map.of("message","Deleted"));
    }
}

// ─── PaymentController ───────────────────────────
@RestController
@RequestMapping("/api/payments")
@CrossOrigin
class PaymentController {
    @Autowired private PaymentRepository repo;
    @Autowired private OrderRepository orderRepo;

    @GetMapping("/order/{oid}")
    public List<Payment> byOrder(@PathVariable Long oid) { return repo.findByOrderId(oid); }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String,Object> r) {
        Order o = orderRepo.findById(Long.parseLong(r.get("orderId").toString())).orElseThrow();
        BigDecimal paid = new BigDecimal(r.get("paidAmount").toString());
        Payment p = Payment.builder().order(o).paidAmount(paid)
            .paymentMode(Payment.PaymentMode.valueOf(r.getOrDefault("paymentMode","CASH").toString()))
            .paymentDate(LocalDate.parse(r.get("paymentDate").toString()))
            .notes(r.getOrDefault("notes","").toString()).build();
        o.setAdvanceAmount(o.getAdvanceAmount().add(paid));
        o.setBalanceAmount(o.getBalanceAmount().subtract(paid));
        orderRepo.save(o);
        return ResponseEntity.ok(repo.save(p));
    }
}

// ─── DashboardController ─────────────────────────
@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin
class DashboardController {
    @Autowired private OrderRepository orderRepo;
    @Autowired private CustomerRepository custRepo;
    @Autowired private ExpenseRepository expRepo;
    @Autowired private PaymentRepository payRepo;

    @GetMapping("/stats")
    public ResponseEntity<?> stats() {
        BigDecimal income  = Optional.ofNullable(payRepo.sumAll()).orElse(BigDecimal.ZERO);
        BigDecimal expense = Optional.ofNullable(expRepo.sumAll()).orElse(BigDecimal.ZERO);
        return ResponseEntity.ok(Map.of(
            "totalOrders",     orderRepo.count(),
            "pendingOrders",   orderRepo.countByStatus(Order.OrderStatus.IN_PROGRESS)
                             + orderRepo.countByStatus(Order.OrderStatus.PENDING),
            "totalCustomers",  custRepo.count(),
            "totalIncome",     income,
            "totalExpense",    expense,
            "profit",          income.subtract(expense),
            "todayDeliveries", orderRepo.findByDeliveryDate(LocalDate.now()).size(),
            "pendingPayments", orderRepo.findByBalanceAmountGreaterThan(BigDecimal.ZERO).size()
        ));
    }

    @GetMapping("/report")
    public ResponseEntity<?> report(@RequestParam String from, @RequestParam String to) {
        LocalDate f = LocalDate.parse(from), t = LocalDate.parse(to);
        BigDecimal income  = Optional.ofNullable(payRepo.sumAll()).orElse(BigDecimal.ZERO);
        BigDecimal expense = Optional.ofNullable(expRepo.sumBetween(f,t)).orElse(BigDecimal.ZERO);
        return ResponseEntity.ok(Map.of(
            "income",   income,
            "expense",  expense,
            "profit",   income.subtract(expense),
            "expenses", expRepo.findByDateBetween(f,t)
        ));
    }
}

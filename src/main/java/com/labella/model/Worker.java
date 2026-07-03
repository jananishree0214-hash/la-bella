package com.labella.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "workers")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Worker {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
    private String phone;

    @Enumerated(EnumType.STRING)
    private SalaryType salaryType;

    private BigDecimal amount;
    private String notes;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum SalaryType { MONTHLY, DAILY, PER_WORK }
}

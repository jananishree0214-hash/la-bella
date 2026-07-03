package com.labella.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "measurements")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Measurement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    private String outfitType;
    private Double neck;
    private Double shoulder;
    private Double chest;
    private Double bust;
    private Double waist;
    private Double hip;
    private Double armHole;
    private Double sleeveLength;
    private Double sleeveRound;
    private Double blouseLength;
    private Double backNeckDepth;
    private Double frontNeckDepth;
    private Double bottomLength;
    private String notes;

    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    public void preUpdate() { this.updatedAt = LocalDateTime.now(); }
}

package com.example.departmentservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "stock_transactions")
public class StockTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;
    private Integer quantity;
    private LocalDateTime transactionDate;
    @ManyToOne
    @JoinColumn(name = "inventory_id")
    private inventorie inventory;
    public enum TransactionType {
        IMPORT, EXPORT
    }
}

package org.isak.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import java.time.LocalDate;
import java.util.List;

@Entity
public class BookkeepingTransaction extends PanacheEntity {
    public LocalDate transactionDate;
    public String supplierName;
    public String description;
    public Double totalAmount;
    public Double momsAmount;

    public String status; // PENDING, APPROVED, REJECTED
    public String aiReasoning;
    public String aiExplanation;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    public List<TransactionRow> rows;
}

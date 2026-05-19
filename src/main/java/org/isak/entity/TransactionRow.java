package org.isak.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

@Entity
public class TransactionRow extends PanacheEntity {
    public String accountNumber;
    public double amount;
    public String type; // DEBIT, CREDIT
}
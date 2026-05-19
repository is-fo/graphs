package org.isak.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.util.List;

import static jakarta.persistence.FetchType.*;

@Entity
public class AccountCache extends PanacheEntityBase {

    @Id
    public String id; // {year}_{code} t.ex. "2025_1240"

    public String code;
    @Column(name = "account_year")
    public int year;
    public String name;

    @Column(length = 2000)
    public String summary;

    @ElementCollection(fetch = EAGER)
    public List<Float> embedding;

    public boolean isValid = true;

    public static AccountCache findValidById(String id) {
        return find("id = ?1 and isValid = true", id).firstResult();
    }
}
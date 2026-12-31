package com.lynk.backend.model;

import jakarta.persistence.*;

@Entity @Table(name = "interests")
public class Interest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    @Column(nullable = false, unique = true, length = 80) private String name;
    @Column(nullable = false, length = 50) private String category;
    protected Interest() {}
    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
}

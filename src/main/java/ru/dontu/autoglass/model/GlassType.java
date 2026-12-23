package ru.dontu.autoglass.model;

import jakarta.persistence.*;

@Entity
@Table(name = "glass_types")
public class GlassType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80, unique = true)
    private String name;

    public Long getId() { return id; }
    public String getName() { return name; }
}

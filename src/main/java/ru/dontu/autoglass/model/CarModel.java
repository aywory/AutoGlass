package ru.dontu.autoglass.model;

import jakarta.persistence.*;

@Entity
@Table(name = "car_models")
public class CarModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 80, nullable = false)
    private String make;
    @Column(length = 100, nullable = false)
    private String model;
    @Column(length = 60, nullable = false)
    private String bodyType;
    private int yearFrom;
    private Integer yearTo;

    public Long getId() { return id; }

    public String label() {
        String years = yearTo == null ? "с " + yearFrom : yearFrom + "-" + yearTo;
        return make + " " + model + ", " + bodyType + ", " + years;
    }
}

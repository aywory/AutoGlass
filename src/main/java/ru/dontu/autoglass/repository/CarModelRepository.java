package ru.dontu.autoglass.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.dontu.autoglass.model.CarModel;

public interface CarModelRepository extends JpaRepository<CarModel, Long> {
}

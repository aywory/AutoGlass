package ru.dontu.autoglass.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.dontu.autoglass.model.Supplier;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
}

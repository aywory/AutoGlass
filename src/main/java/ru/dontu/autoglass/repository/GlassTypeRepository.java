package ru.dontu.autoglass.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.dontu.autoglass.model.GlassType;

public interface GlassTypeRepository extends JpaRepository<GlassType, Long> {
}

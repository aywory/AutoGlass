package ru.dontu.autoglass.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import ru.dontu.autoglass.model.GlassCard;

public interface GlassRepository extends JpaRepository<GlassCard, Long> {
    <T> List<T> findByNameContainingIgnoreCaseOrEuroCodeContainingIgnoreCaseOrderById(
        String name, String euroCode, Class<T> resultType);

    Optional<GlassCard> findByEuroCode(String euroCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from GlassCard g where g.id = :id")
    Optional<GlassCard> findForUpdate(@Param("id") long id);

    @Query(value = "select exists(select 1 from order_items where glass_id = :id)", nativeQuery = true)
    boolean isInOrder(@Param("id") long id);
}

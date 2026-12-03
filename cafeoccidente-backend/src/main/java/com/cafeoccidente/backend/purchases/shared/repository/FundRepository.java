package com.cafeoccidente.backend.purchases.shared.repository;

import com.cafeoccidente.backend.purchases.shared.entity.Fund;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FundRepository extends JpaRepository<Fund, Long> {

    List<Fund> findByActiveTrue();

    Optional<Fund> findByCode(String code);

    /** Publicar anuncios: dos envios del mismo fondo al tiempo se ponen en fila (3-dic, sin duplicados). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Fund f WHERE f.id = :id")
    Optional<Fund> findForUpdate(@Param("id") Long id);
}

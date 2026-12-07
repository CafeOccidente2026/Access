package com.cafeoccidente.backend.accounting.repository;

import com.cafeoccidente.backend.accounting.dto.AccountingBatchResponse;
import com.cafeoccidente.backend.accounting.entity.AccountingBatch;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AccountingBatchRepository extends JpaRepository<AccountingBatch, Long> {

    /** Los ultimos contabilizados, sin cargar los .zip. */
    @Query("""
            SELECT new com.cafeoccidente.backend.accounting.dto.AccountingBatchResponse(b.id, b.createdAt, u.username,
                b.purchases, b.planoLines, b.dsLines)
            FROM AccountingBatch b, User u WHERE u.id = b.createdByUserId ORDER BY b.id DESC LIMIT 20
            """)
    List<AccountingBatchResponse> findLatest();
}

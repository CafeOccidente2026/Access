package com.cafeoccidente.backend.accounting.repository;

import com.cafeoccidente.backend.accounting.entity.AgencyAccountingCode;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgencyAccountingCodeRepository extends JpaRepository<AgencyAccountingCode, Long> {
}

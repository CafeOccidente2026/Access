package com.cafeoccidente.backend.accounting.entity;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

/** Un contabilizado generado: quien, cuando, cuantas compras y lineas, y su .zip (se puede volver a bajar). */
@Entity
@Table(name = "contabilizaciones")
@Getter
@Setter
public class AccountingBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "creado_en", nullable = false)
    private Instant createdAt;

    @Column(name = "creado_por_usuario_id", nullable = false)
    private Long createdByUserId;

    @Column(name = "compras", nullable = false)
    private int purchases;

    @Column(name = "lineas_plano", nullable = false)
    private int planoLines;

    @Column(name = "lineas_ds", nullable = false)
    private int dsLines;

    @Basic(fetch = FetchType.LAZY)
    @Column(name = "archivo", nullable = false)
    private byte[] file;
}

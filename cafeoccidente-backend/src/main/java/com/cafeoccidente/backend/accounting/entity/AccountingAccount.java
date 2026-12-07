package com.cafeoccidente.backend.accounting.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.Setter;

/** Una linea de ArchPlano o ArchPlanoDS para un tipo de compra (RP, LF o CV): las cuentas del Access central. */
@Entity
@Table(name = "cuentas_contabilizado")
@Getter
@Setter
public class AccountingAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** PLANO o DS. */
    @Column(name = "archivo", nullable = false)
    private String file;

    /** RP, LF o CV. */
    @Column(name = "tipo", nullable = false)
    private String type;

    @Column(name = "secuencia", nullable = false)
    private Short sequence;

    /** De que valor de la compra sale la linea (AccountingConcept). */
    @Column(name = "concepto", nullable = false)
    private String concept;

    @Column(name = "descripcion", nullable = false)
    private String description;

    @Column(name = "cuenta", nullable = false)
    private String account;

    /** D o C (character(1) en la base). */
    @Column(name = "deb_cred", nullable = false)
    @JdbcTypeCode(SqlTypes.CHAR)
    private String debitCredit;

    @Column(name = "forma_de_pago", nullable = false)
    private String paymentForm;

    /** VENDEDOR o REGISTRO (quien registro la compra). */
    @Column(name = "cedula", nullable = false)
    private String idNumberSource;

    /** AGENCIA o CIUDAD (ciudad del tercero). */
    @Column(name = "centro_costo", nullable = false)
    private String costCenterSource;

    /** Lleva Cod_Prod, Linea, Grupo, Producto y Kilos_Netos (la linea del producto). */
    @Column(name = "con_producto", nullable = false)
    private boolean withProduct;
}

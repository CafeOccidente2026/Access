package com.cafeoccidente.backend.accounting.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.stream.Stream;
import lombok.Getter;
import lombok.Setter;

/** Codigos contables de una agencia (columnas CCosto a CodComp de COMPRAS en Access, constantes por punto). */
@Entity
@Table(name = "codigos_contables_agencia")
@Getter
@Setter
public class AgencyAccountingCode {

    @Id
    @Column(name = "agencia_id")
    private Long agencyId;

    /** La Agencia del archivo, como la escribe el central (PASTO SEDE, SOTOMAYOR...). */
    @Column(name = "nombre_plano")
    private String fileAgencyName;

    @Column(name = "ccosto")
    private Integer costCenter;

    @Column(name = "sccosto")
    private Integer subCostCenter;

    @Column(name = "cod_vend")
    private Integer sellerCode;

    @Column(name = "cod_ciudad")
    private Integer cityCode;

    @Column(name = "cod_bodega")
    private Integer warehouseCode;

    @Column(name = "tipo_comp")
    private String voucherType;

    @Column(name = "cod_comp")
    private Integer voucherCode;

    /** CodComp de ArchPlanoDS (macro ActualizaDS). */
    @Column(name = "cod_comp_ds")
    private Integer supportVoucherCode;

    /** Cuenta y descripcion de la Secuencia 6 de ArchPlano cuando no es la del tipo (Buesaco 2, Sec6BU2). */
    @Column(name = "cuenta_sec6")
    private String sequenceSixAccount;

    @Column(name = "descripcion_sec6")
    private String sequenceSixDescription;

    /** Sin todos sus codigos la agencia no se contabiliza (pedido del area, 7-dic). */
    public boolean isComplete() {
        return Stream.of(fileAgencyName, costCenter, subCostCenter, sellerCode, cityCode, warehouseCode, voucherType,
                voucherCode, supportVoucherCode).allMatch(v -> v != null && !(v instanceof String s && s.isBlank()));
    }
}

package com.cafeoccidente.backend.purchases.shared.entity;

import com.cafeoccidente.backend.common.exception.BusinessRuleException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Agencia/punto de compra (tambien la sede de un usuario - antes modelada por separado como
 * "Municipality", consolidada aqui porque son el mismo concepto de negocio).
 */
@Entity
@Table(name = "agencias")
@Getter
@Setter
public class Agency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nombre visible (ej: "Buesaco"). */
    @Column(name = "nombre", nullable = false, unique = true)
    private String name;

    /**
     * Valor exacto que Access escribe en el campo "agencia" de COMPRAS/Anuncios/RegControl
     * (ej: "BUESACO1 OCCIDENTE" para el punto de compra "Buesaco"). No siempre coincide con el
     * nombre visible.
     */
    @Column(name = "nombre_access", unique = true)
    private String accessAgencyValue;

    @Column(name = "activa", nullable = false)
    private boolean active = true;

    /**
     * 7-dic: iniciales del punto como en sus remisiones de Access (YA, PÑ, STM), no el prefijo DIAN del Registro de
     * Control (SDYA). V40 las toma de Access; el Administrador las cambia en Usuarios, seccion Agencias.
     */
    @Column(name = "prefijo_punto")
    private String pointPrefix;

    /** Remision (y su remesa) como en Access: prefijo del punto y 4 cifras (YA0611). */
    public String remissionNumber(int sequence) {
        return requirePointPrefix() + String.format("%04d", sequence);
    }

    /** Anuncio como lo guardan las compras y se ve en pantallas e informes: prefijo del punto y numero (YA4556). */
    public String announcementNumber(int number) {
        return requirePointPrefix() + number;
    }

    /** El consecutivo del anuncio guardado ("YA4556" o el viejo "SDYA-4556" -> 4556). */
    public static int announcementSequence(String announcementNumber) {
        return Integer.parseInt(announcementNumber.replaceAll("\\D", ""));
    }

    /** Sin prefijo no se numera nada: no se adivina (pedido del area, 7-dic). */
    public String requirePointPrefix() {
        if (pointPrefix == null || pointPrefix.isBlank()) {
            throw new BusinessRuleException("La agencia " + name + " no tiene prefijo del punto: el Administrador lo"
                    + " pone en Usuarios, sección Agencias.");
        }
        return pointPrefix;
    }
}

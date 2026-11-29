package com.cafeoccidente.backend.purchases.shared.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

/**
 * Codigo de producto (Cod_Prod) resultante de combinar el tipo especial de cafe
 * (Cuadro_combinado61 en el formulario Access original) con el Fondo (Cuadro_combinado37).
 */
@Entity
@Table(name = "productos")
@Getter
@Setter
public class ProductCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "especial", nullable = false)
    private String specialType;

    @ManyToOne
    @JoinColumn(name = "fondo_id", nullable = false)
    private Fund fund;

    @Column(name = "codigo", nullable = false, unique = true)
    private String code;

    /** "Nom" de Access (V28); NULL si el codigo no estaba en producto_migrar.csv. */
    @Column(name = "nombre")
    private String name;

    /** Codigo del producto de una compra; null si la compra no tiene (anulada de Access con Cod_Prod 0, V36). */
    public static String codeOf(ProductCode product) {
        return product == null ? null : product.getCode();
    }

    /** Nombre del producto de una compra; null si la compra no tiene producto (V36) o el producto no tiene nombre. */
    public static String nameOf(ProductCode product) {
        return product == null ? null : product.getName();
    }

    /** Q15: el Factor no puede superar el umbral de cafes especiales del Registro de Control (V14). */
    @Column(name = "aplica_umbral_especiales", nullable = false)
    private boolean appliesSpecialtyThreshold;
}

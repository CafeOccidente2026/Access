package com.cafeoccidente.backend.users.entity;

import com.cafeoccidente.backend.purchases.shared.entity.Agency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario", nullable = false, unique = true)
    private String username;

    /** Cedula del fiel de compra (RN-07.6); null en los usuarios creados antes de V7. */
    @Column(name = "cedula", unique = true)
    private String idNumber;

    @Column(name = "contrasena_hash", nullable = false)
    private String passwordHash;

    @Column(name = "activo", nullable = false)
    private boolean active = true;

    /** S6: sube al cambiar contrasena, rol o agencia, o al desactivar; los tokens con otra version no valen. */
    @Column(name = "version_token", nullable = false)
    private int tokenVersion;

    @ManyToOne
    @JoinColumn(name = "rol_id", nullable = false)
    private Role role;

    @ManyToOne
    @JoinColumn(name = "agencia_id", nullable = false)
    private Agency agency;

    /** Ultima agencia de trabajo que eligio el Administrador (RF-05.1); null si nunca eligio. */
    @ManyToOne
    @JoinColumn(name = "ultima_agencia_id")
    private Agency lastAgency;

    /** Agencias en que puede trabajar (V38, 3-dic); con varias escoge una al iniciar sesion. Incluye la asignada. */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "usuarios_agencias", joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "agencia_id"))
    private Set<Agency> allowedAgencies = new HashSet<>();

    /** Ids de las agencias permitidas; la asignada siempre esta. */
    public Set<Long> allowedAgencyIds() {
        Set<Long> ids = new TreeSet<>();
        allowedAgencies.forEach(a -> ids.add(a.getId()));
        ids.add(agency.getId());
        return ids;
    }
}

package com.bd.manageusers.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "conexion")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Conexion implements Persistable<ConexionId> {

    @EmbeddedId
    @NotNull
    @Valid
    private ConexionId id;

    @MapsId("idUsuario")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    @NotNull
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Usuario usuario;

    @Transient
    private boolean isNew = true;

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PostLoad
    @PostPersist
    void markNotNew() {
        this.isNew = false;
    }

    public Conexion(ConexionId id, Usuario usuario) {
        this.id = id;
        this.usuario = usuario;
        this.isNew = true;
    }
}

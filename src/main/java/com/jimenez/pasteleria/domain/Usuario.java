package com.jimenez.pasteleria.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "usuario")
public class Usuario implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @NotBlank(message = "El usuario es obligatorio.")
    @Column(name = "username", nullable = false, unique = true, length = 30)
    private String nombreUsuario;

    @NotBlank(message = "La contraseña es obligatoria.")
    @Column(name = "password", nullable = false, length = 100)
    private String clave;

    @NotBlank(message = "El nombre es obligatorio.")
    @Column(name = "nombre", nullable = false, length = 40)
    private String nombres;

    @NotBlank(message = "El apellido es obligatorio.")
    @Column(name = "apellidos", nullable = false, length = 60)
    private String apellido;

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "El correo no es válido.")
    @Column(name = "correo", nullable = false, unique = true, length = 75)
    private String correoElectronico;

    @Column(name = "activo", nullable = false)
    private boolean habilitado;

    @Column(name = "token_activacion", length = 64)
    private String tokenActivacion;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "usuario_rol",
            joinColumns = @JoinColumn(name = "id_usuario"),
            inverseJoinColumns = @JoinColumn(name = "id_rol")
    )
    private Set<Rol> rolesAsignados = new HashSet<>();
}

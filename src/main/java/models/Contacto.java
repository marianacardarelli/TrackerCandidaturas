package models;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "Contacto")
public class Contacto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_empresa")
    private Empresa empresa;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "email")
    private String email;

    @Column(name = "telefono")
    private String telefono;

    @Column(name = "puesto")
    private String puesto;

    @Column(name = "fecha_contacto")
    private LocalDate fechaContacto;

    @Column(name = "notas")
    private String notas;

    /** @return el nombre seguido del puesto, que es lo que muestran los desplegables */
    @Override
    public String toString() {
        return nombre + " (" + puesto + ")";
    }
}
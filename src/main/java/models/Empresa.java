package models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Entity
@Table(name = "Empresa")
public class Empresa {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;
    @Column(name = "nombre")
    private String nombre;
    @Column(name = "sector")
    private String sector;
    /** URL del sitio web (puede estar vacía). */
    @Column(name = "web")
    private String web;
    @Column(name = "fecha_registro")
    private LocalDate fechaRegistro;
    @OneToMany(mappedBy = "empresa")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Oferta> ofertas = new ArrayList<>();

    /** Personas de contacto de esta empresa. */
    @OneToMany(mappedBy = "empresa")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Contacto> contactos = new ArrayList<>();

    /**
     * Añade una oferta a la empresa y la enlaza con ella.
     *
     * @param oferta la oferta a añadir
     */
    public void addOferta(Oferta oferta) {
        ofertas.add(oferta);
        oferta.setEmpresa(this);
    }

    /**
     * Quita una oferta de la empresa.
     *
     * @param oferta la oferta a quitar
     */
    public void removeOferta(Oferta oferta) {
        ofertas.remove(oferta);
        oferta.setEmpresa(null);
    }

    /**
     * Añade un contacto a la empresa y lo enlaza con ella.
     *
     * @param contacto el contacto a añadir
     */
    public void addContacto(Contacto contacto) {
        contactos.add(contacto);
        contacto.setEmpresa(this);
    }

    /**
     * Quita un contacto de la empresa.
     *
     * @param contacto el contacto a quitar
     */
    public void removeContacto(Contacto contacto) {
        contactos.remove(contacto);
        contacto.setEmpresa(null);
    }


    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        return otro instanceof Empresa empresa && id != 0 && id == empresa.id;
    }

    /** @return código hash calculado a partir del ID, coherente con {@link #equals(Object)} */
    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

    /** @return el nombre, que es lo que muestran los desplegables */
    @Override
    public String toString() {
        return nombre;
    }
}
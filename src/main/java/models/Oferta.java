package models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;


@Data
@NoArgsConstructor
@Entity
@Table(name = "Oferta")
public class Oferta {

    public static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static final List<String> ESTADOS = List.of("pendiente", "entrevista", "rechazado", "aceptado");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_empresa")
    private Empresa empresa;

    @Column(name = "titulo")
    private String titulo;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "estado")
    private String estado;

    @Column(name = "fecha_postulacion")
    private LocalDate fechaPostulacion;

    @Column(name = "enlace")
    private String enlace;

    @Column(name = "salario")
    private Double salario;

    @OneToMany(mappedBy = "oferta", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Entrevista> entrevistas = new ArrayList<>();

    @OneToMany(mappedBy = "oferta", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Nota> notas = new ArrayList<>();

    /**
     * Añade una entrevista a la oferta y la enlaza con ella.
     *
     * @param entrevista la entrevista a añadir
     */
    public void addEntrevista(Entrevista entrevista) {
        entrevistas.add(entrevista);
        entrevista.setOferta(this);
    }

    /**
     * Quita una entrevista de la oferta.
     *
     * @param entrevista la entrevista a quitar
     */
    public void removeEntrevista(Entrevista entrevista) {
        entrevistas.remove(entrevista);
        entrevista.setOferta(null);
    }

    /**
     * Añade una nota a la oferta y la enlaza con ella.
     *
     * @param nota la nota a añadir
     */
    public void addNota(Nota nota) {
        notas.add(nota);
        nota.setOferta(this);
    }

    /**
     * Quita una nota de la oferta.
     *
     * @param nota la nota a quitar
     */
    public void removeNota(Nota nota) {
        notas.remove(nota);
        nota.setOferta(null);
    }

    /**
     * Atajo para las tablas, que no pueden leer {@code empresa.nombre} directamente.
     *
     * @return nombre de la empresa, o texto vacío si no tiene
     */
    public String getNombreEmpresa() {
        return empresa == null ? "" : empresa.getNombre();
    }

    /** @return texto con el formato "id | título | empresa | estado | fecha", que es lo que muestran los desplegables */
    @Override
    public String toString() {
        String fecha = fechaPostulacion == null ? "" : fechaPostulacion.format(FORMATO_FECHA);
        return id + " | " + titulo + " | " + getNombreEmpresa() + " | " + estado + " | " + fecha;
    }
}
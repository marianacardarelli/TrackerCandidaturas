package models;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;


@Data
@Entity
@Table(name = "Nota")
public class Nota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_oferta")
    private Oferta oferta;

    @Column(name = "contenido")
    private String contenido;

    @Column(name = "fecha")
    private LocalDate fecha;

    /** @return texto con el formato "fecha | contenido" */
    @Override
    public String toString() {
        String fechaTexto = fecha == null ? "" : fecha.format(Oferta.FORMATO_FECHA);
        return fechaTexto + " | " + contenido;
    }
}

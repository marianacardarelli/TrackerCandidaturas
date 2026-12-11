package models;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;


@Data
@Entity
@Table(name = "Entrevista")
public class Entrevista {

    public static final List<String> TIPOS = List.of("telefonica", "tecnica", "presencial", "online");

    public static final List<String> RESULTADOS = List.of("pendiente", "positivo", "negativo");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_oferta")
    private Oferta oferta;

    @Column(name = "fecha")
    private LocalDate fecha;

    @Column(name = "tipo")
    private String tipo;

    @Column(name = "notas")
    private String notas;

    @Column(name = "resultado")
    private String resultado;

    /** @return texto con el formato "fecha | tipo | resultado", que es lo que muestran los desplegables */
    @Override
    public String toString() {
        String fechaTexto = fecha == null ? "" : fecha.format(Oferta.FORMATO_FECHA);
        return fechaTexto + " | " + tipo + " | " + resultado;
    }
}
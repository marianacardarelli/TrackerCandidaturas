package models;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Una fila de las tablas de estadísticas: un nombre (empresa, estado o mes)
 * y su valor ya preparado para mostrarlo.
 */
@Data
@AllArgsConstructor
public class Estadistica {

    private String nombre;
    private String valor;
}
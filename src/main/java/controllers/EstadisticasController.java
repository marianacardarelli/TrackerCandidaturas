package controllers;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import models.Estadistica;
import service.EstadisticasService;
import utils.Contexto;
import utils.NavigateTo;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de estadísticas: muestra el número de ofertas por empresa,
 * el porcentaje de cada estado (el de "aceptado" es el porcentaje de éxito)
 * y el número de ofertas por mes.
 */
public class EstadisticasController implements Initializable {

    public Button btnCandidaturas;
    @FXML
    private TableView<Estadistica> tblOfertasPorEmpresa;
    @FXML
    private TableColumn<Estadistica, String> colEmpresaEstadistica;
    @FXML
    private TableColumn<Estadistica, String> colCantidadEmpresa;
    @FXML
    private TableView<Estadistica> tblExitoPorEstado;
    @FXML
    private TableColumn<Estadistica, String> colEstadoExito;
    @FXML
    private TableColumn<Estadistica, String> colPorcentajeExito;
    @FXML
    private TableView<Estadistica> tblOfertasPorMes;
    @FXML
    private TableColumn<Estadistica, String> colMes;
    @FXML
    private TableColumn<Estadistica, String> colCantidadMes;
    private static final String RUTA_OFERTAS = "/views/ofertas-view.fxml";

    private final EstadisticasService estadisticasService = Contexto.getEstadisticasService();

    /**
     * Enlaza las columnas de las tres tablas con {@link Estadistica} y las rellena
     * con los datos del servicio.
     *
     * @param location  ubicación del FXML (no se usa)
     * @param resources recursos del FXML (no se usan)
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colEmpresaEstadistica.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCantidadEmpresa.setCellValueFactory(new PropertyValueFactory<>("valor"));
        colEstadoExito.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPorcentajeExito.setCellValueFactory(new PropertyValueFactory<>("valor"));
        colMes.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCantidadMes.setCellValueFactory(new PropertyValueFactory<>("valor"));

        tblOfertasPorEmpresa.setItems(FXCollections.observableArrayList(
                estadisticasService.ofertasPorEmpresa()));
        tblExitoPorEstado.setItems(FXCollections.observableArrayList(
                estadisticasService.porcentajePorEstado()));
        tblOfertasPorMes.setItems(FXCollections.observableArrayList(
                estadisticasService.ofertasPorMes()));
    }

    /** Vuelve a la pantalla de candidaturas. */
    @FXML
    private void candidaturas() {
        NavigateTo.cambiarPantalla(btnCandidaturas, RUTA_OFERTAS);
    }
}
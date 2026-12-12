package controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import models.Entrevista;
import models.Nota;
import models.Oferta;
import service.EntrevistaService;
import service.NotaService;
import utils.Contexto;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de detalle de una oferta: muestra sus datos,
 * la lista de sus entrevistas y sus notas, que se pueden añadir y eliminar.
 */
public class OfertaDetalleController implements Initializable {

    @FXML
    private Label lblEstado;
    @FXML
    private Label lblFecha;
    @FXML
    private Label lblEnlace;
    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblSalario;
    @FXML
    private Label lblEmpresa;
    @FXML
    private TableColumn<Entrevista, String> colTipoEntrevista;
    @FXML
    private TableColumn<Entrevista, String> colResultadoEntrevista;
    @FXML
    private TableView<Entrevista> tblEntrevistas;
    @FXML
    private TableColumn<Entrevista, LocalDate> colFechaEntrevista;
    @FXML
    private ListView<Nota> lvNotas;
    @FXML
    private Button btnEliminarNota;
    @FXML
    private Button btnAnadirNota;
    @FXML
    private TextField txtNota;

    private final EntrevistaService entrevistaService = Contexto.getEntrevistaService();
    private final NotaService notaService = Contexto.getNotaService();

    /** Notas de la oferta mostrada; la lista de la pantalla se actualiza sola al cambiarla. */
    private final ObservableList<Nota> notas = FXCollections.observableArrayList();

    /** Oferta que se está mostrando. */
    private Oferta oferta;

    /**
     * Enlaza las columnas de la tabla de entrevistas con los datos de {@link Entrevista}
     * y la lista de notas con su lista observable.
     *
     * @param location  ubicación del FXML (no se usa)
     * @param resources recursos del FXML (no se usan)
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colFechaEntrevista.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colTipoEntrevista.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colResultadoEntrevista.setCellValueFactory(new PropertyValueFactory<>("resultado"));
        lvNotas.setItems(notas);
    }

    /**
     * Muestra en pantalla los datos, las entrevistas y las notas de la oferta recibida.
     *
     * @param oferta oferta a mostrar
     */
    public void setOferta(Oferta oferta) {
        this.oferta = oferta;
        lblTitulo.setText(oferta.getTitulo());
        lblEmpresa.setText("Empresa: " + oferta.getEmpresa().getNombre());
        lblEstado.setText("Estado: " + oferta.getEstado());
        lblFecha.setText("Fecha: " + oferta.getFechaPostulacion());
        lblSalario.setText("Salario: " + oferta.getSalario());
        lblEnlace.setText("Enlace: " + oferta.getEnlace());
        tblEntrevistas.setItems(FXCollections.observableArrayList(
                entrevistaService.findByOferta(oferta.getId())));
        notas.setAll(notaService.findByOferta(oferta.getId()));
    }

    /**
     * Elimina la nota seleccionada en la lista.
     *
     * @param actionEvent evento del botón (no se usa)
     */
    @FXML
    public void eliminarNota(ActionEvent actionEvent) {
        Nota seleccionada = lvNotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una nota para eliminarla.").showAndWait();
            return;
        }
        notaService.eliminarNota(seleccionada.getId());
        notas.remove(seleccionada);
    }

    /**
     * Añade a la oferta la nota escrita en el campo de texto.
     *
     * @param actionEvent evento del botón (no se usa)
     */
    @FXML
    public void anadirNota(ActionEvent actionEvent) {
        try {
            Nota nueva = notaService.anadirNota(oferta.getId(), txtNota.getText());
            notas.add(0, nueva);
            txtNota.clear();
        } catch (IllegalArgumentException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        }
    }
}
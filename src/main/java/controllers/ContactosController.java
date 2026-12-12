package controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import models.Contacto;
import service.ContactoService;
import utils.Contexto;
import utils.NavigateTo;

import java.net.URL;
import java.util.ResourceBundle;

public class ContactosController implements Initializable {

    private final ContactoService contactoService = Contexto.getContactoService();

    private FilteredList<Contacto> contactosFiltrados;
    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<Contacto> tblContactos;
    @FXML
    private TableColumn<Contacto, String> colNombre;
    @FXML
    private TableColumn<Contacto, String> colEmpresa;
    @FXML
    private TableColumn<Contacto, String> colPuesto;
    @FXML
    private TableColumn<Contacto, String> colEmail;
    @FXML
    private Button btnContactoEditar;
    @FXML
    private Button btnContactoBorrar;
    @FXML
    private Button btnCandidaturas;
    @FXML
    private Button btnEntrevista;
    @FXML
    private Button btnNuevoContacto;
    @FXML
    private Button btnEmpresas;

    /**
     * Enlaza las columnas con los datos de {@link Contacto}, activa el filtro
     * y carga los contactos desde la base de datos.
     *
     * @param location  ubicación del FXML (no se usa)
     * @param resources recursos del FXML (no se usan)
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEmpresa.setCellValueFactory(datos ->
                new SimpleStringProperty(datos.getValue().getEmpresa().getNombre()));
        colPuesto.setCellValueFactory(new PropertyValueFactory<>("puesto"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        txtBuscar.textProperty().addListener((obs, anterior, texto) -> filtrar(texto));
        recargar();
    }

    /** Abre el formulario vacío para crear un contacto nuevo. */
    @FXML
    private void nuevoContacto() {
        abrirFormulario(null);
    }

    /** Abre el formulario con los datos del contacto seleccionado. */
    @FXML
    private void editarContacto() {
        Contacto seleccionado = tblContactos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAviso("Selecciona un contacto de la lista.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    /** Borra el contacto seleccionado tras pedir confirmación. */
    @FXML
    private void borrarContacto() {
        Contacto seleccionado = tblContactos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAviso("Selecciona un contacto de la lista.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Borrar el contacto " + seleccionado.getNombre() + "?", ButtonType.OK, ButtonType.CANCEL);
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            contactoService.deleteById(seleccionado.getId());
            recargar();
        } catch (IllegalArgumentException e) {
            mostrarAviso(e.getMessage());
        }
    }

    /**
     * Abre el formulario de contacto en una ventana nueva y, al cerrarla,
     * refresca la tabla.
     *
     * @param contacto contacto a editar, o {@code null} para crear uno nuevo
     */
    private void abrirFormulario(Contacto contacto) {
        String titulo = contacto == null ? "Nuevo contacto" : "Editar contacto";
        NavigateTo.abrirModal("/views/contacto-form-view.fxml", titulo,
                (ContactoFormController formulario) -> formulario.setContacto(contacto));
        recargar();
    }

    /** Vuelve a leer los contactos de la base de datos y refresca la tabla. */
    public void recargar() {
        contactosFiltrados = new FilteredList<>(FXCollections.observableArrayList(contactoService.findAll()));
        tblContactos.setItems(contactosFiltrados);
        filtrar(txtBuscar.getText());
    }

    /**
     * Deja en la tabla solo los contactos cuyo nombre o empresa contienen el texto indicado,
     * sin distinguir mayúsculas de minúsculas.
     *
     * @param texto texto a buscar; vacío o {@code null} muestra todos
     */
    private void filtrar(String texto) {
        String buscado = texto == null ? "" : texto.trim().toLowerCase();
        contactosFiltrados.setPredicate(c ->
                c.getNombre().toLowerCase().contains(buscado)
                        || c.getEmpresa().getNombre().toLowerCase().contains(buscado));
    }

    /**
     * Muestra un aviso con el mensaje indicado.
     *
     * @param mensaje texto del aviso
     */
    private void mostrarAviso(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje, ButtonType.OK).showAndWait();
    }

    /**
     * Cambia a la pantalla del listado de ofertas.
     *
     * @param evento evento del botón, para localizar la ventana actual
     */
    @FXML
    private void candidatura(ActionEvent evento) {
        NavigateTo.cambiarPantalla((Node) evento.getSource(), "/views/ofertas-view.fxml");
    }

    /**
     * Cambia a la pantalla del listado de empresas.
     *
     * @param evento evento del botón, para localizar la ventana actual
     */
    @FXML
    private void empresa(ActionEvent evento) {
        NavigateTo.cambiarPantalla((Node) evento.getSource(), "/views/empresas-view.fxml");
    }

    /**
     * Cambia a la pantalla de entrevistas.
     *
     * @param evento evento del botón, para localizar la ventana actual
     */
    @FXML
    private void entrevista(ActionEvent evento) {
        NavigateTo.cambiarPantalla((Node) evento.getSource(), "/views/entrevistas-view.fxml");
    }

}
package controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import models.Contacto;
import models.Empresa;
import service.ContactoService;
import service.EmpresaService;
import utils.Contexto;

import java.net.URL;
import java.util.ResourceBundle;

public class ContactoFormController implements Initializable {

    private final ContactoService contactoService = Contexto.getContactoService();
    private final EmpresaService empresaService = Contexto.getEmpresaService();

    private Contacto contacto;

    @FXML
    private Label titulo;
    @FXML
    private ComboBox<Empresa> cmbEmpresa;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtPuesto;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TextField txtNotas;
    @FXML
    private Label lblError;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;

    /**
     * Rellena el desplegable de empresas y deja vacío el mensaje de error.
     *
     * @param location  ubicación del FXML (no se usa)
     * @param resources recursos del FXML (no se usan)
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cmbEmpresa.getItems().addAll(empresaService.findAll());
        lblError.setText("");
    }

    /**
     * Prepara el formulario para editar un contacto. Si es {@code null},
     * el formulario se queda vacío para crear uno nuevo.
     *
     * @param contacto contacto a editar, o {@code null} para crear uno nuevo
     */
    public void setContacto(Contacto contacto) {
        this.contacto = contacto;
        if (contacto != null) {
            cmbEmpresa.setValue(contacto.getEmpresa());
            txtNombre.setText(contacto.getNombre());
            txtPuesto.setText(contacto.getPuesto());
            txtEmail.setText(contacto.getEmail());
            txtTelefono.setText(contacto.getTelefono());
            txtNotas.setText(contacto.getNotas());
        }
    }

    /**
     * Guarda el contacto (alta o edición) y cierra la ventana. Si los datos no son
     * válidos, muestra el motivo en {@code lblError} y deja la ventana abierta.
     */
    @FXML
    private void guardar() {
        Contacto datos = new Contacto();
        if (contacto != null) {
            datos.setId(contacto.getId());
            datos.setFechaContacto(contacto.getFechaContacto());
        }
        datos.setEmpresa(cmbEmpresa.getValue());
        datos.setNombre(txtNombre.getText().trim());
        datos.setPuesto(txtPuesto.getText().trim());
        datos.setEmail(txtEmail.getText().trim());
        datos.setTelefono(textoOpcional(txtTelefono.getText()));
        datos.setNotas(textoOpcional(txtNotas.getText()));

        try {
            if (contacto == null) {
                contactoService.save(datos);
            } else {
                contactoService.update(datos);
            }
            cerrar();
        } catch (IllegalArgumentException e) {
            lblError.setText(e.getMessage());
        }
    }

    /** Cierra la ventana sin guardar nada. */
    @FXML
    private void cancelar() {
        cerrar();
    }

    /**
     * Quita los espacios de un texto opcional.
     *
     * @param texto texto escrito por el usuario
     * @return el texto sin espacios, o {@code null} si está vacío
     */
    private String textoOpcional(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim();
    }

    private void cerrar() {
        btnGuardar.getScene().getWindow().hide();
    }
}
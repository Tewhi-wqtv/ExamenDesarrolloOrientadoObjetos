package cl.duoc.pcmarketfx.controller;


import cl.duoc.pcmarketfx.model.Componente;
import cl.duoc.pcmarketfx.model.ComponenteOperacion;
import cl.duoc.pcmarketfx.model.ComponenteSoporte;
import cl.duoc.pcmarketfx.model.Proveedor;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import java.sql.SQLException;
import cl.duoc.pcmarketfx.repository.ProveedorRepository;
import cl.duoc.pcmarketfx.repository.ComponenteRepository;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;

public class FormularioController {


    @FXML private Label lblTitulo;
    @FXML private ComboBox<Proveedor> cmbProveedor;
    @FXML private ComboBox<String> cmbCategoria;
    @FXML private TextField txtMarca;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtDescripcion;
    @FXML private ComboBox<String> cmbCondicion;
    @FXML private TextField txtDimensiones;
    @FXML private Label lblEstado;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private VBox panelOperacion;
    @FXML private TextField txtTecnologia;
    @FXML private TextField txtTemperatura;

    @FXML private VBox panelSoporte;
    @FXML private TextField txtFormato;
    @FXML private TextField txtMaterial;
    @FXML private TextField txtCompatibilidad;

    @FXML private Label lblMensaje;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private final ComponenteRepository componenteRepository = new ComponenteRepository();    private final ProveedorRepository proveedorRepository = new ProveedorRepository();
    private Componente componenteEditar;
    private boolean guardado = false;
    private boolean proveedorModificado = false;


    @FXML
    public void initialize() {
        cmbCategoria.setItems(FXCollections.observableArrayList(
                "CPU", "GPU", "RAM", "Almacenamiento",
                "Placas madre", "Fuente de poder", "Refrigeración", "Gabinetes"));
        cmbCondicion.setItems(FXCollections.observableArrayList("Nuevo", "Usado", "Reacondicionado"));
        cmbEstado.setItems(FXCollections.observableArrayList("Disponible", "Reservado", "Vendido", "Entregado"));

        mostrarEstado(false);

        cmbProveedor.setConverter(new StringConverter<Proveedor>() {
            @Override
            public String toString(Proveedor p) {
                if (p == null) {
                    return "";
                }
                return p.getIdProveedor() + " - " + p.getNombreComercial();
            }

            @Override
            public Proveedor fromString(String texto) {
                return null;
            }
        });

        try {
            cmbProveedor.setItems(FXCollections.observableArrayList(proveedorRepository.listar()));
        } catch (SQLException e) {
            lblMensaje.setText("No se pudieron cargar los proveedores: " + e.getMessage());
        }

        cmbCategoria.valueProperty().addListener((observable, anterior, nueva) -> mostrarPanelFamilia(nueva));
    }


    private void mostrarPanelFamilia(String categoria) {
        boolean esOperacion = categoria != null && (categoria.equals("CPU")
                || categoria.equals("GPU")
                || categoria.equals("RAM")
                || categoria.equals("Almacenamiento"));
        boolean esSoporte = categoria != null && !esOperacion;

        panelOperacion.setVisible(esOperacion);
        panelOperacion.setManaged(esOperacion);
        panelSoporte.setVisible(esSoporte);
        panelSoporte.setManaged(esSoporte);

        if (panelOperacion.getScene() != null) {
            panelOperacion.getScene().getWindow().sizeToScene();
        }
    }

    private void mostrarEstado(boolean mostrar) {
        lblEstado.setVisible(mostrar);
        lblEstado.setManaged(mostrar);
        cmbEstado.setVisible(mostrar);
        cmbEstado.setManaged(mostrar);
    }


    public void cargarComponente(Componente c) {
        componenteEditar = c;
        lblTitulo.setText("Editar componente " + c.getIdComponente());

        for (Proveedor p : cmbProveedor.getItems()) {
            if (p.getIdProveedor().equals(c.getProveedor().getIdProveedor())) {
                cmbProveedor.setValue(p);
            }
        }

        cmbCategoria.setValue(c.getCategoria());
        cmbCategoria.setDisable(true);

        txtMarca.setText(c.getMarca());
        txtNombre.setText(c.getNombreProducto());
        txtPrecio.setText(String.valueOf(c.getPrecioBase()));
        txtDescripcion.setText(c.getDescripcion());
        cmbCondicion.setValue(c.getCondicion());
        txtDimensiones.setText(c.getDimensiones());
        mostrarEstado(true);
        cmbEstado.setValue(c.getEstado());

        if (c instanceof ComponenteOperacion op) {
            txtTecnologia.setText(op.getTecnologiaConexion());
            txtTemperatura.setText(String.valueOf(op.getTemperaturaMaxima()));
        } else if (c instanceof ComponenteSoporte sop) {
            txtFormato.setText(sop.getFormatoFisico());
            txtMaterial.setText(sop.getMaterialPrincipal());
            txtCompatibilidad.setText(sop.getCompatibilidadMontaje());
        }
    }

    @FXML
    private void guardar() {
        try {
            if (cmbProveedor.getValue() == null) {
                throw new IllegalArgumentException("Debe seleccionar un proveedor");
            }
            if (cmbCategoria.getValue() == null) {
                throw new IllegalArgumentException("Debe seleccionar una categoría");
            }
            if (cmbCondicion.getValue() == null) {
                throw new IllegalArgumentException("Debe seleccionar una condición");
            }

            int precio = leerEntero(txtPrecio.getText(), "El precio");
            if (componenteEditar == null) {
                registrar(precio);
            } else {
                actualizar(precio);
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());
        } catch (SQLException e) {
            lblMensaje.setText("Error en la base de datos: " + e.getMessage());
        }
    }

    private void registrar(int precio) throws SQLException {
        if (panelOperacion.isVisible()) {
            double temperatura = leerDecimal(txtTemperatura.getText(), "La temperatura");
            componenteRepository.insertarOperacion(cmbProveedor.getValue(), txtMarca.getText().trim(),
                    txtNombre.getText().trim(), precio, cmbCategoria.getValue(),
                    txtDescripcion.getText().trim(), cmbCondicion.getValue(),
                    txtDimensiones.getText().trim(), txtTecnologia.getText().trim(), temperatura);
        } else {
            componenteRepository.insertarSoporte(cmbProveedor.getValue(), txtMarca.getText().trim(),
                    txtNombre.getText().trim(), precio, cmbCategoria.getValue(),
                    txtDescripcion.getText().trim(), cmbCondicion.getValue(),
                    txtDimensiones.getText().trim(), txtFormato.getText().trim(),
                    txtMaterial.getText().trim(), txtCompatibilidad.getText().trim());
        }
    }

    private void actualizar(int precio) throws SQLException {
        componenteEditar.setProveedor(cmbProveedor.getValue());
        componenteEditar.setMarca(txtMarca.getText().trim());
        componenteEditar.setNombreProducto(txtNombre.getText().trim());
        componenteEditar.setPrecioBase(precio);
        componenteEditar.setDescripcion(txtDescripcion.getText().trim());
        componenteEditar.setCondicion(cmbCondicion.getValue());
        componenteEditar.setDimensiones(txtDimensiones.getText().trim());
        componenteEditar.setEstado(cmbEstado.getValue());

        if (componenteEditar instanceof ComponenteOperacion op) {
            op.setTecnologiaConexion(txtTecnologia.getText().trim());
            op.setTemperaturaMaxima(leerDecimal(txtTemperatura.getText(), "La temperatura"));
        } else if (componenteEditar instanceof ComponenteSoporte sop) {
            sop.setFormatoFisico(txtFormato.getText().trim());
            sop.setMaterialPrincipal(txtMaterial.getText().trim());
            sop.setCompatibilidadMontaje(txtCompatibilidad.getText().trim());
        }

        componenteRepository.actualizar(componenteEditar);
    }


    private int leerEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim().replace(".", ""));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " debe ser un número entero");
        }
    }

    private double leerDecimal(String texto, String campo) {
        try {
            return Double.parseDouble(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " debe ser un número");
        }
    }

    @FXML
    private void registrarProveedor() {
        abrirFormularioProveedor(null);
    }

    @FXML
    private void editarProveedor() {

        Proveedor seleccionado = cmbProveedor.getValue();

        if (seleccionado == null) {
            lblMensaje.setText("Debe seleccionar un proveedor");
            return;
        }

        abrirFormularioProveedor(seleccionado);
    }
    @FXML
    private void eliminarProveedor() {

        Proveedor seleccionado = cmbProveedor.getValue();

        if (seleccionado == null) {

            lblMensaje.setText("Debe seleccionar un proveedor");

            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmacion.initOwner(
                cmbProveedor.getScene().getWindow()
        );

        confirmacion.setTitle("Eliminar proveedor");

        confirmacion.setHeaderText(
                "¿Desea eliminar el proveedor seleccionado?"
        );

        confirmacion.setContentText(
                "ID: " + seleccionado.getIdProveedor()
                        + "\nProveedor: "
                        + seleccionado.getNombreComercial()
        );

        ButtonType respuesta = confirmacion.showAndWait()
                .orElse(ButtonType.CANCEL);

        if (respuesta != ButtonType.OK) {

            lblMensaje.setText("Eliminación cancelada");

            return;
        }

        try {

            proveedorRepository.eliminar(
                    seleccionado.getIdProveedor()
            );

            cmbProveedor.getItems().remove(seleccionado);

            cmbProveedor.getSelectionModel().clearSelection();

            cmbProveedor.setValue(null);

            proveedorModificado = true;

            lblMensaje.setText(
                    "Proveedor eliminado correctamente"
            );

        } catch (SQLException | IllegalStateException e) {

            lblMensaje.setText(e.getMessage());
        }
    }

    private void abrirFormularioProveedor(Proveedor proveedorEditar) {

        boolean editando = proveedorEditar != null;

        Dialog<ButtonType> dialogo = new Dialog<>();

        dialogo.setTitle(editando
                ? "Editar proveedor"
                : "Registrar proveedor");

        dialogo.initOwner(cmbProveedor.getScene().getWindow());

        DialogPane panel = dialogo.getDialogPane();

        panel.getStylesheets().add(
                getClass().getResource(
                        "/cl/duoc/pcmarketfx/estilos.css"
                ).toExternalForm()
        );

        panel.getStyleClass().add("ventana-principal");
        panel.setPrefWidth(480);

        ButtonType guardar = new ButtonType(
                "Guardar", ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancelar = new ButtonType(
                "Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE
        );

        panel.getButtonTypes().addAll(cancelar, guardar);

        TextField nombre = new TextField();
        TextField correo = new TextField();
        TextField telefono = new TextField();
        TextField rut = new TextField();
        TextField direccion = new TextField();
        TextField descripcion = new TextField();

        nombre.setPromptText("Nombre comercial");
        correo.setPromptText("contacto@ejemplo.cl");
        telefono.setPromptText("912345678");
        rut.setPromptText("12.345.678-5");
        direccion.setPromptText("Dirección comercial");
        descripcion.setPromptText("Descripción del proveedor");

        if (editando) {
            nombre.setText(proveedorEditar.getNombreComercial());
            correo.setText(proveedorEditar.getCorreo());
            telefono.setText(proveedorEditar.getTelefono());
            rut.setText(proveedorEditar.getRut());
            direccion.setText(proveedorEditar.getDireccion());
            descripcion.setText(proveedorEditar.getDescripcion());
        }

        GridPane campos = new GridPane();

        campos.setHgap(12);
        campos.setVgap(10);
        campos.setPadding(new Insets(15));

        campos.addRow(0, new Label("Nombre comercial:"), nombre);
        campos.addRow(1, new Label("Correo:"), correo);
        campos.addRow(2, new Label("Teléfono:"), telefono);
        campos.addRow(3, new Label("RUT:"), rut);
        campos.addRow(4, new Label("Dirección:"), direccion);
        campos.addRow(5, new Label("Descripción:"), descripcion);

        Label mensaje = new Label();

        mensaje.getStyleClass().add("mensaje");
        mensaje.setWrapText(true);
        mensaje.setMaxWidth(420);

        VBox contenido = new VBox(10, campos, mensaje);

        panel.setContent(contenido);

        Button botonGuardar = (Button) panel.lookupButton(guardar);
        Button botonCancelar = (Button) panel.lookupButton(cancelar);

        botonGuardar.getStyleClass().add("boton-registrar");
        botonCancelar.getStyleClass().add("boton-menu");

        botonGuardar.addEventFilter(ActionEvent.ACTION, evento -> {

            try {

                Proveedor resultado;

                if (editando) {

                    resultado = new Proveedor(
                            proveedorEditar.getIdProveedor(),
                            nombre.getText().trim(),
                            correo.getText().trim(),
                            telefono.getText().trim(),
                            rut.getText().trim(),
                            direccion.getText().trim(),
                            descripcion.getText().trim()
                    );

                    proveedorRepository.actualizar(resultado);

                    int indice = cmbProveedor.getItems()
                            .indexOf(proveedorEditar);

                    cmbProveedor.getItems().set(indice, resultado);

                    proveedorModificado = true;

                    lblMensaje.setText(
                            "Proveedor actualizado correctamente"
                    );

                } else {

                    resultado = proveedorRepository.insertar(
                            nombre.getText().trim(),
                            correo.getText().trim(),
                            telefono.getText().trim(),
                            rut.getText().trim(),
                            direccion.getText().trim(),
                            descripcion.getText().trim()
                    );

                    cmbProveedor.getItems().add(resultado);

                    proveedorModificado = true;

                    lblMensaje.setText(
                            "Proveedor registrado correctamente"
                    );
                }

                cmbProveedor.setValue(resultado);

            } catch (IllegalArgumentException e) {

                mensaje.setText(e.getMessage());
                evento.consume();

            } catch (SQLException | IllegalStateException e) {

                mensaje.setText(
                        "Error en la base de datos: " + e.getMessage()
                );

                evento.consume();
            }
        });

        dialogo.showAndWait();
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        Stage ventana = (Stage) btnCancelar.getScene().getWindow();
        ventana.close();
    }

    public boolean isGuardado() {
        return guardado;
    }
    public boolean isProveedorModificado() {
        return proveedorModificado;
    }
}

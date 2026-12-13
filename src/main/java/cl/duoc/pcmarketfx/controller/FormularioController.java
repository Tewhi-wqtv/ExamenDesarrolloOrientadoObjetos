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

    // ===== Datos del controlador =====
    private final ComponenteRepository componenteRepository = new ComponenteRepository();    private final ProveedorRepository proveedorRepository = new ProveedorRepository();
    private Componente componenteEditar;
    private boolean guardado = false;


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
}
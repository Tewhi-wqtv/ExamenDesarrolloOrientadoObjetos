package cl.duoc.pcmarketfx.controller;

import cl.duoc.pcmarketfx.repository.ComponenteRepository;
import cl.duoc.pcmarketfx.model.Componente;
import cl.duoc.pcmarketfx.model.ComponenteOperacion;
import cl.duoc.pcmarketfx.model.CalculadoraDescuento;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class MainController {

    @FXML
    private TableView<Componente> tablaComponentes;
    @FXML
    private TableColumn<Componente, String> colId;
    @FXML
    private TableColumn<Componente, String> colTipo;
    @FXML
    private TableColumn<Componente, String> colProveedor;
    @FXML
    private TableColumn<Componente, String> colEstado;
    @FXML
    private TableColumn<Componente, Number> colPrecio;

    @FXML
    private TextField txtBuscar;

    @FXML
    private Button btnRegistrar;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnLimpiar;

    @FXML
    private Label lblMensaje;

    private final ObservableList<Componente> componentes =
            FXCollections.observableArrayList();

    private final ObservableList<Componente> componentesVisibles =
            FXCollections.observableArrayList();

    private final CalculadoraDescuento calculadora =
            new CalculadoraDescuento();

    private final ComponenteRepository componenteRepository =
            new ComponenteRepository();

    @FXML
    public void initialize() {

        configurarColumnas();

        tablaComponentes.setItems(componentesVisibles);

        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) -> buscarComponentes());

        btnLimpiar.setOnAction(evento -> limpiarBusqueda());

        btnRegistrar.setOnAction(evento -> registrarComponente());

        btnEditar.setOnAction(evento -> editarComponente());

        btnEliminar.setOnAction(evento -> eliminarComponente());

        btnEditar.disableProperty().bind(
                tablaComponentes.getSelectionModel()
                        .selectedItemProperty().isNull());

        btnEliminar.disableProperty().bind(
                tablaComponentes.getSelectionModel()
                        .selectedItemProperty().isNull());

        cargarDesdeBaseDeDatos();
    }

    private void configurarColumnas() {

        colId.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(
                        dato.getValue().getIdComponente()));

        colTipo.setCellValueFactory(dato -> {

            Componente componente = dato.getValue();
            String tipo;

            if (componente instanceof ComponenteOperacion) {
                tipo = "Operación";
            } else {
                tipo = "Soporte";
            }

            return new ReadOnlyStringWrapper(
                    tipo + " - " + componente.getCategoria());
        });

        colProveedor.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(
                        dato.getValue().getProveedor()
                                .getNombreComercial()));

        colEstado.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(
                        dato.getValue().getEstado()));

        colPrecio.setCellValueFactory(dato ->
                new ReadOnlyDoubleWrapper(
                        calculadora.calcularPrecio(
                                dato.getValue(), componentes)));
        colPrecio.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number precio, boolean vacio) {
                super.updateItem(precio, vacio);
                if (vacio || precio == null) {
                    setText(null);
                } else {
                    setText(String.format(Locale.of("es", "CL"), "$%,.0f", precio.doubleValue()));
                }
            }
        });
    }


    public boolean cargarDesdeBaseDeDatos() {

        try {

            cargarComponentes(componenteRepository.listar());

            lblMensaje.setText(
                    "Componentes cargados correctamente: "
                            + componentes.size());

            return true;

        } catch (SQLException | IllegalArgumentException |
                 IllegalStateException e) {

            lblMensaje.setText(
                    "Error al cargar los componentes: "
                            + e.getMessage());

            return false;
        }
    }

    public void cargarComponentes(List<Componente> lista) {

        componentes.setAll(lista);

        buscarComponentes();
    }

    @FXML
    public void buscarComponentes() {

        String busqueda = txtBuscar.getText()
                .trim().toLowerCase();

        componentesVisibles.clear();

        for (Componente componente : componentes) {

            String id = componente.getIdComponente()
                    .toLowerCase();

            String proveedor = componente.getProveedor()
                    .getNombreComercial().toLowerCase();

            String idProveedor = componente.getProveedor()
                    .getIdProveedor().toLowerCase();

            if (id.contains(busqueda)
                    || proveedor.contains(busqueda)
                    || idProveedor.contains(busqueda)) {

                componentesVisibles.add(componente);
            }
        }

        tablaComponentes.refresh();

        lblMensaje.setText(
                "Componentes encontrados: "
                        + componentesVisibles.size());
    }

    @FXML
    public void limpiarBusqueda() {

        txtBuscar.clear();

        buscarComponentes();
    }

    @FXML
    public void registrarComponente() {

        abrirFormulario(null);
    }

    @FXML
    public void editarComponente() {

        Componente seleccionado = tablaComponentes
                .getSelectionModel().getSelectedItem();

        if (seleccionado == null) {

            lblMensaje.setText(
                    "Debe seleccionar un componente");

            return;
        }

        try {

            Componente componente = componenteRepository.buscarPorCodigo(
                    seleccionado.getIdComponente());

            if (componente == null) {

                lblMensaje.setText(
                        "El componente seleccionado no existe");

                return;
            }

            abrirFormulario(componente);

        } catch (SQLException | IllegalArgumentException |
                 IllegalStateException e) {

            lblMensaje.setText(
                    "Error al recuperar el componente: "
                            + e.getMessage());
        }
    }

    private void abrirFormulario(Componente componente) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/cl/duoc/pcmarketfx/formulario-componente.fxml"));

            Parent raiz = loader.load();

            FormularioController controlador =
                    loader.getController();

            Stage ventana = new Stage();

            ventana.initOwner(
                    tablaComponentes.getScene().getWindow());

            ventana.initModality(Modality.WINDOW_MODAL);

            if (componente == null) {

                ventana.setTitle("Registrar componente");

            } else {

                ventana.setTitle("Editar componente");

                controlador.cargarComponente(componente);
            }

            ventana.setScene(new Scene(raiz));

            ventana.sizeToScene();

            ventana.showAndWait();

            if (controlador.isGuardado()) {

                if (cargarDesdeBaseDeDatos()) {

                    if (componente == null) {

                        lblMensaje.setText(
                                "Componente registrado correctamente");

                    } else {

                        lblMensaje.setText(
                                "Componente actualizado correctamente");
                    }
                }

            } else if (controlador.isProveedorModificado()) {

                if (cargarDesdeBaseDeDatos()) {

                    lblMensaje.setText(
                            "Cambios de proveedores guardados correctamente"
                    );
                }

            } else {

                lblMensaje.setText("Operación cancelada");
            }

        } catch (IOException | IllegalStateException |
                 IllegalArgumentException e) {

            lblMensaje.setText(
                    "Error al abrir el formulario: "
                            + e.getMessage());
        }
    }

    @FXML
    public void eliminarComponente() {

        Componente seleccionado = tablaComponentes
                .getSelectionModel().getSelectedItem();

        if (seleccionado == null) {

            lblMensaje.setText(
                    "Debe seleccionar un componente");

            return;
        }

        Alert confirmacion =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.initOwner(
                tablaComponentes.getScene().getWindow());

        confirmacion.setTitle("Eliminar componente");

        confirmacion.setHeaderText(
                "¿Desea eliminar el componente seleccionado?");

        confirmacion.setContentText(
                "Código: " + seleccionado.getIdComponente()
                        + "\nProducto: "
                        + seleccionado.getNombreProducto());

        ButtonType respuesta = confirmacion.showAndWait()
                .orElse(ButtonType.CANCEL);

        if (respuesta != ButtonType.OK) {

            lblMensaje.setText("Eliminación cancelada");

            return;
        }

        try {

            componenteRepository.eliminar(
                    seleccionado.getIdComponente());

            if (cargarDesdeBaseDeDatos()) {

                lblMensaje.setText(
                        "Componente eliminado correctamente");
            }

        } catch (SQLException | IllegalArgumentException |
                 IllegalStateException e) {

            lblMensaje.setText(
                    "Error al eliminar el componente: "
                            + e.getMessage());
        }
    }
}
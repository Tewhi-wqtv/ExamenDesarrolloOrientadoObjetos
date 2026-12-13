package cl.duoc.pcmarketfx.controller;

import cl.duoc.pcmarketfx.dao.ComponenteDAO;
import cl.duoc.pcmarketfx.model.Componente;
import cl.duoc.pcmarketfx.model.ComponenteOperacion;
import cl.duoc.pcmarketfx.model.CalculadoraDescuento;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.util.List;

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

    private final ComponenteDAO componenteDAO =
            new ComponenteDAO();

    @FXML
    public void initialize() {

        colId.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(
                        dato.getValue().getIdComponente()));

        colTipo.setCellValueFactory(dato -> {

            Componente componente = dato.getValue();
            String tipo;

            if (componente instanceof ComponenteOperacion) {
                tipo = "Operacion";
            } else {
                tipo = "Soporte";
            }

            return new ReadOnlyStringWrapper(
                    tipo + " - " + componente.getCategoria());
        });

        colProveedor.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(
                        dato.getValue().getProveedor().getNombreComercial()));

        colEstado.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(
                        dato.getValue().getEstado()));

        colPrecio.setCellValueFactory(dato ->
                new ReadOnlyDoubleWrapper(
                        calculadora.calcularPrecio(
                                dato.getValue(), componentes)));

        tablaComponentes.setItems(componentesVisibles);

        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) -> buscarComponentes());

        btnLimpiar.setOnAction(evento -> limpiarBusqueda());

        btnRegistrar.setDisable(true);
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);

        cargarDesdeBaseDeDatos();
    }

    private void cargarDesdeBaseDeDatos() {

        try {

            cargarComponentes(componenteDAO.listar());

            lblMensaje.setText("Componentes cargados correctamente: "
                    + componentes.size());

        } catch (SQLException | IllegalArgumentException |
                 IllegalStateException e) {

            lblMensaje.setText("Error al cargar los componentes");

            System.out.println("Error: " + e.getMessage());
        }
    }

    public void cargarComponentes(List<Componente> lista) {

        componentes.setAll(lista);

        buscarComponentes();
    }

    @FXML
    public void buscarComponentes() {

        String busqueda = txtBuscar.getText().trim().toLowerCase();

        componentesVisibles.clear();

        for (Componente componente : componentes) {

            String id = componente.getIdComponente().toLowerCase();

            String proveedor = componente.getProveedor()
                    .getNombreComercial().toLowerCase();

            String idProveedor = componente.getProveedor()
                    .getIdProveedor();

            if (id.contains(busqueda)
                    || proveedor.contains(busqueda)
                    || idProveedor.contains(busqueda)) {

                componentesVisibles.add(componente);
            }
        }

        tablaComponentes.refresh();

        lblMensaje.setText("Componentes encontrados: "
                + componentesVisibles.size());
    }

    @FXML
    public void limpiarBusqueda() {

        txtBuscar.clear();

        buscarComponentes();
    }
}
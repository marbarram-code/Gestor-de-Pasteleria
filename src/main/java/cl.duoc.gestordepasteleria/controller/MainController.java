package cl.duoc.gestordepasteleria.controller;

import cl.duoc.gestordepasteleria.dao.ProductoPedidoDAO;
import cl.duoc.gestordepasteleria.dao.PersistenciaException;
import cl.duoc.gestordepasteleria.model.ProductoPedido;
import cl.duoc.gestordepasteleria.model.PastelPersonalizado;
import cl.duoc.gestordepasteleria.model.PastelVitrina;
import cl.duoc.gestordepasteleria.dao.ProductoPedidoDAOmysql;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;


public class MainController {
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private PedidoRepository repository;

    private final ObservableList<ProductoPedido> productos = FXCollections.observableArrayList();
    private FilteredList<ProductoPedido> filtrados;

    private ProductoPedido enEdicion;

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtPrecioBase;
    @FXML private TextField txtMinutosBase;
    @FXML private DatePicker dpFechaEntrega;

    @FXML private GridPane boxPersonalizado;
    @FXML private TextField txtPorciones;
    @FXML private TextField txtTematica;
    @FXML private TextField txtMensaje;
    @FXML private TextField txtRecargoDiseno;


    @FXML private TextField boxVitrina;
    @FXML private TextField txtStock;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtDescuentoMayorista;


    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TextField txtBuscar;
    @FXML private TableView<ProductoPedido> tabla;
    @FXML private TableColumn<ProductoPedido, Integer> colId;
    @FXML private TableColumn<ProductoPedido, String> colNombre;@FXML private TableColumn<ProductoPedido, String> colTipo;
    @FXML private TableColumn<ProductoPedido, String> colEntrega;
    @FXML private TableColumn<ProductoPedido, String> colTiempo;
    @FXML private TableColumn<ProductoPedido, String> colPrecio;



    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(PastelPersonalizado.TIPO, PastelVitrina.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        dpFechaEntrega.setEditable(false);

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colEntrega.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getFechaEntrega().format(FORMATO_FECHA)));
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecioFinal())));
        colTiempo.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().calcularTiempoPreparacion() + " min"));

        // Lista observable -> filtrada -> ordenada -> tabla
        filtrados = new FilteredList<>(productos, p -> true);
        SortedList<ProductoPedido> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);
        tabla.setPlaceholder(new Label("No hay productos para mostrar."));

        // Filtro en tiempo real: se ejecuta en cada letra que escribe el usuario
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro(nuevo));

        limpiarFormulario();
    }

    public void setRepository(PedidoRepository repository) {
        this.repository = repository;
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        if (!hayRepositorio()) {
            return;
        }
        if (enEdicion == null){
            mostrarError("No puede dejar en blanco la edicion.")
            return;
        }

        ProductoPedido producto;
        try {
            LocalDate fechaPedido;
            if(enEdicion == null) {
                fechaPedido = LocalDate.now();
            }else{
                fechaPedido = enEdicion.getFechaPedido();
            }
            producto = crearDesdeFormulario(fechaPedido);
            }catch (IllegalArgumentException e){
            mostrarError.(e.getMessenge());
            return;
        }

        try {
            if (enEdicion == null) {
                repository.registrar(producto);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(producto) + " registrado correctamente.");
            } else {
                producto.setId(enEdicion.getId());
                repository.actualizar(producto);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(producto) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        ProductoPedido seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtNombre.setText(seleccionado.getNombre());
        txtPrecioBase.setText(String.valueOf(seleccionado.getPrecioBase()));
        txtMinutosBase.setText(String.valueOf(seleccionado.getMinutosBase()));
        dpFechaEntrega.setValue(seleccionado.getFechaEntrega());

        if (seleccionado instanceof PastelPersonalizado pastel) {
            txtPorciones.setText(String.valueOf(pastel.getPorciones()));
            txtTematica.setText(pastel.getTematica());
            txtMensaje.setText(pastel.getMensajeEscrito());
            txtRecargoDiseno.setText(String.valueOf(pastel.getRecargoDiseno()));
        } else if (seleccionado instanceof PastelVitrina vitrina) {
            txtStock.setText(String.valueOf(vitrina.getStockDisponible()));
            txtCantidad.setText(String.valueOf(vitrina.getCantidadSolicitada()));
            txtDescuentoMayorista.setText(String.valueOf(vitrina.getPorcentajeDescuentoMayorista()));
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtCodigo.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado) + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayRepositorio()) {
            return;
        }
        ProductoPedido seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminar(seleccionado.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ------------------------------------------------------------ apoyo

    /** Vuelve a leer todo desde el Repository y actualiza la lista observable. */
    private void cargarTabla() {
        if (!hayRepositorio()) {
            productos.clear();
            return;
        }
        try {
            productos.setAll(repository.obtenerTodos());
        } catch (PersistenciaException e) {
            productos.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void aplicarFiltro(String criterio) {
        String texto = (criterio == null) ? "" : criterio.trim().toLowerCase(LOCALE_CL);
        filtrados.setPredicate(p -> texto.isEmpty()
                || p.getCodigo().toLowerCase(LOCALE_CL).contains(texto)
                || p.getNombre().toLowerCase(LOCALE_CL).contains(texto)
                || p.getTipo().toLowerCase(LOCALE_CL).contains(texto));
    }

    private boolean hayRepositorio() {
        if (repository == null) {
            mostrarError("La aplicación aún no tiene un repositorio asignado.");
            return false;
        }
        return true;
    }

    private ProductoPedido crearDesdeFormulario(LocalDate fechaPedido) {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de producto.");
        }
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        double precioBase = leerDecimal(txtPrecioBase.getText(), "Precio base");
        int minutosBase = leerEntero(txtMinutosBase.getText(), "Minutos base");
        LocalDate fechaEntrega = dpFechaEntrega.getValue();
        if (fechaEntrega == null) {
            throw new IllegalArgumentException("Selecciona la fecha de entrega.");
        }

        if (PastelPersonalizado.TIPO.equals(tipo)) {
            return new PastelPersonalizado(codigo, nombre, precioBase, minutosBase, fechaPedido, fechaEntrega,
                    leerEntero(txtPorciones.getText(), "Porciones"),
                    txtTematica.getText(),
                    txtMensaje.getText(),
                    leerDecimal(txtRecargoDiseno.getText(), "Recargo de diseño"));
        }
        return new PastelVitrina(codigo, nombre, precioBase, minutosBase, fechaPedido, fechaEntrega,
                leerEntero(txtStock.getText(), "Stock disponible"),
                leerEntero(txtCantidad.getText(), "Cantidad solicitada"),
                leerDecimal(txtDescuentoMayorista.getText(), "Descuento mayorista (%)"));
    }

    private int leerEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + ": debe ser un número entero.");
        }
    }

    private double leerDecimal(String texto, String campo) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + ": debe ser un número.");
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esPersonalizado = PastelPersonalizado.TIPO.equals(cbTipo.getValue());
        boolean esVitrina = PastelVitrina.TIPO.equals(cbTipo.getValue());
        gridPersonalizado.setDisable(!esPersonalizado);
        gridVitrina.setDisable(!esVitrina);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtNombre.clear();
        txtPrecioBase.clear();
        txtMinutosBase.clear();
        dpFechaEntrega.setValue(null);
        txtPorciones.clear();
        txtTematica.clear();
        txtMensaje.clear();
        txtRecargoDiseno.clear();
        txtStock.clear();
        txtCantidad.clear();
        txtDescuentoMayorista.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(ProductoPedido producto) {
        return producto.getCodigo() + " (" + producto.getTipo() + ")";
    }

    private String formatearPrecio(double precio) {
        return String.format(LOCALE_CL, "$%,.0f", precio);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}






        }

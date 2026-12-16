/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.java.gimnacio.controller;

import com.mycompany.java.gimnacio.dao.*;
import com.mycompany.java.gimnacio.model.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

// Controlador JavaFX: conecta los controles FXML con la lógica y el repositorio.
public class MainController {

    @FXML private TableView<Membresia> tablaMembresias;
    @FXML private TableColumn<Membresia, String> colCodigo;
    @FXML private TableColumn<Membresia, String> colTipo;
    @FXML private TableColumn<Membresia, String> colSocio;
    @FXML private TableColumn<Membresia, String> colEstado;
    @FXML private TableColumn<Membresia, Double> colValor;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;

    // El controlador accede a los datos mediante Repository, no ejecuta SQL directamente.
    private final MembresiaRepository repository =
            new MembresiaRepository(new MembresiaDAOMySQL());

    private final ObservableList<Membresia> datos =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        colCodigo.setCellValueFactory(
                new PropertyValueFactory<>("codigo"));

        colTipo.setCellValueFactory(cell -> {
            Membresia m = cell.getValue();
            String tipo = m instanceof MembresiaDiaria
                    ? "Básica" : "Premium";
            return new javafx.beans.property.SimpleStringProperty(tipo);
        });

        colSocio.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getSocio().getNombre()));

        colEstado.setCellValueFactory(
                new PropertyValueFactory<>("estado"));

        colValor.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        cell.getValue().calcularValorMensual()));

        cmbFiltroTipo.setItems(FXCollections.observableArrayList(
                "Todos", "Básica", "Premium"));

        cmbFiltroTipo.setValue("Todos");

        txtBuscar.textProperty().addListener(
                (obs, anterior, nuevo) -> aplicarFiltros());

        cmbFiltroTipo.valueProperty().addListener(
                (obs, anterior, nuevo) -> aplicarFiltros());

        cargarMembresias();
    }

    // Lee los registros de la base y actualiza la tabla y el resumen.
    private void cargarMembresias() {

        try {
            datos.setAll(repository.listar());
            aplicarFiltros();
            actualizarResumen();

        } catch (Exception e) {
            mostrarError("No se pudieron cargar las membresías: "
                    + e.getMessage());
        }
    }

    // Aplica búsqueda por código/nombre y filtro por tipo de membresía.
    private void aplicarFiltros() {

        String busqueda = txtBuscar.getText() == null
                ? "" : txtBuscar.getText().toLowerCase().trim();

        String tipo = cmbFiltroTipo.getValue();

        List<Membresia> filtradas = datos.stream()
                .filter(m -> {
                    boolean coincideBusqueda =
                            m.getCodigo().toLowerCase().contains(busqueda)
                            || m.getSocio().getNombre()
                                    .toLowerCase().contains(busqueda)
                            || m.getSocio().getCodigoSocio()
                                    .toLowerCase().contains(busqueda);

                    boolean coincideTipo =
                            tipo == null
                            || tipo.equals("Todos")
                            || (tipo.equals("Básica")
                                && m instanceof MembresiaDiaria)
                            || (tipo.equals("Premium")
                                && m instanceof MembresiaMensual);

                    return coincideBusqueda && coincideTipo;
                })
                .collect(Collectors.toList());

        tablaMembresias.setItems(
                FXCollections.observableArrayList(filtradas));
    }

    @FXML
    private void nuevoMembresia() {
        mostrarFormulario(null);
    }

    @FXML
    private void editarMembresia() {

        Membresia seleccionada =
                tablaMembresias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Selecciona una membresía.");
            return;
        }

        if ("Finalizada".equals(seleccionada.getEstado())) {
            mostrarError("Una membresía finalizada no se puede editar.");
            return;
        }

        mostrarFormulario(seleccionada);
    }

    @FXML
    private void eliminarMembresia() {

        Membresia seleccionada =
                tablaMembresias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Selecciona una membresía.");
            return;
        }

        if ("Finalizada".equals(seleccionada.getEstado())) {
            mostrarError("Una membresía finalizada no se puede eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar membresía");
        confirmacion.setHeaderText("¿Eliminar " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent()
                && resultado.get() == ButtonType.OK) {

            try {
                repository.eliminar(seleccionada.getIdMembresia());
                cargarMembresias();

            } catch (Exception e) {
                mostrarError("No se pudo eliminar: " + e.getMessage());
            }
        }
    }

    @FXML
    private void avanzarEstado() {

        Membresia seleccionada =
                tablaMembresias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Selecciona una membresía.");
            return;
        }

        String[] estados = {
            "Pendiente", "Activa", "Suspendida", "Finalizada"
        };

        int posicion = -1;

        for (int i = 0; i < estados.length; i++) {
            if (estados[i].equals(seleccionada.getEstado())) {
                posicion = i;
                break;
            }
        }

        if (posicion == -1 || posicion == estados.length - 1) {
            mostrarError("La membresía ya está en su último estado.");
            return;
        }

        seleccionada.setEstado(estados[posicion + 1]);

        try {
            repository.actualizar(seleccionada);
            cargarMembresias();

        } catch (Exception e) {
            mostrarError("No se pudo cambiar el estado: " + e.getMessage());
        }
    }

    // Construye el formulario dinámico para crear o editar una membresía.
    private void mostrarFormulario(Membresia existente) {

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle(existente == null
                ? "Nueva membresía" : "Editar membresía");

        ButtonType guardar = new ButtonType(
                "Guardar", ButtonBar.ButtonData.OK_DONE);

        dialogo.getDialogPane().getButtonTypes().addAll(
                guardar, ButtonType.CANCEL);

        TextField txtCodigo = new TextField();
        TextField txtCodigoSocio = new TextField();
        TextField txtNombre = new TextField();
        TextField txtTelefono = new TextField();
        TextField txtCorreo = new TextField();

        DatePicker fechaInicio = new DatePicker(LocalDate.now());
        DatePicker fechaTermino = new DatePicker(
                LocalDate.now().plusMonths(1).minusDays(1));

        ComboBox<String> tipo = new ComboBox<>();
        tipo.getItems().addAll("Básica", "Premium");

        ComboBox<String> franja = new ComboBox<>();
        franja.getItems().addAll("Mañana", "Tarde");

        ComboBox<Integer> dias = new ComboBox<>();
        dias.getItems().addAll(2, 3);

        Spinner<Integer> sesiones = new Spinner<>(0, 8, 0);

        CheckBox clases = new CheckBox("Acceso a clases grupales");

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(10);
        formulario.setPadding(new Insets(15));

        int fila = 0;

        formulario.add(new Label("Código membresía:"), 0, fila);
        formulario.add(txtCodigo, 1, fila++);

        formulario.add(new Label("Código socio:"), 0, fila);
        formulario.add(txtCodigoSocio, 1, fila++);

        formulario.add(new Label("Nombre socio:"), 0, fila);
        formulario.add(txtNombre, 1, fila++);

        formulario.add(new Label("Teléfono:"), 0, fila);
        formulario.add(txtTelefono, 1, fila++);

        formulario.add(new Label("Correo:"), 0, fila);
        formulario.add(txtCorreo, 1, fila++);

        formulario.add(new Label("Fecha inicio:"), 0, fila);
        formulario.add(fechaInicio, 1, fila++);

        formulario.add(new Label("Fecha término:"), 0, fila);
        formulario.add(fechaTermino, 1, fila++);

        formulario.add(new Label("Tipo:"), 0, fila);
        formulario.add(tipo, 1, fila++);

        formulario.add(new Label("Franja horaria:"), 0, fila);
        formulario.add(franja, 1, fila++);

        formulario.add(new Label("Días por semana:"), 0, fila);
        formulario.add(dias, 1, fila++);

        formulario.add(new Label("Sesiones entrenador:"), 0, fila);
        formulario.add(sesiones, 1, fila++);

        formulario.add(new Label("Clases grupales:"), 0, fila);
        formulario.add(clases, 1, fila);

        tipo.setOnAction(e -> {
            boolean basica = "Básica".equals(tipo.getValue());

            franja.setDisable(!basica);
            dias.setDisable(!basica);

            sesiones.setDisable(basica);
            clases.setDisable(basica);
        });

        if (existente == null) {
            tipo.setValue("Básica");
            franja.setValue("Mañana");
            dias.setValue(2);
            txtCodigo.setPromptText("MEM-0000");
        } else {
            txtCodigo.setText(existente.getCodigo());
            txtCodigo.setDisable(true);

            txtCodigoSocio.setText(
                    existente.getSocio().getCodigoSocio());
            txtNombre.setText(existente.getSocio().getNombre());
            txtTelefono.setText(existente.getSocio().getTelefono());
            txtCorreo.setText(existente.getSocio().getCorreo());

            fechaInicio.setValue(existente.getFechaInicio());
            fechaTermino.setValue(existente.getFechaTermino());

            if (existente instanceof MembresiaDiaria diaria) {
                tipo.setValue("Básica");
                franja.setValue(diaria.getFranjaHoraria());
                dias.setValue(diaria.getDiasSemana());
            } else if (existente instanceof MembresiaMensual premium) {
                tipo.setValue("Premium");
                sesiones.getValueFactory().setValue(
                        premium.getSesionesEntrenador());
                clases.setSelected(premium.isClasesGrupales());
            }
        }

        tipo.getOnAction().handle(null);

        dialogo.getDialogPane().setContent(formulario);

        dialogo.setResultConverter(boton ->
                boton == guardar ? guardar : null);

        Optional<ButtonType> resultado = dialogo.showAndWait();

        if (resultado.isEmpty() || resultado.get() != guardar) {
            return;
        }

        try {
            String codigo = txtCodigo.getText().trim();
            String codigoSocio = txtCodigoSocio.getText().trim();
            String nombre = txtNombre.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String correo = txtCorreo.getText().trim();

            if (codigo.isEmpty() || codigoSocio.isEmpty()
                    || nombre.isEmpty() || telefono.isEmpty()
                    || correo.isEmpty()) {
                throw new IllegalArgumentException(
                        "Completa todos los campos obligatorios.");
            }

            if (existente == null
                    && !codigo.matches("MEM-[0-9]{4}")) {
                throw new IllegalArgumentException(
                        "El código debe tener el formato MEM-0000.");
            }
            // ojo con esta parte (O ) (O )
            if (fechaInicio.getValue() == null
                    || fechaTermino.getValue() == null
                    || fechaTermino.getValue().isBefore(fechaInicio.getValue())) {
                throw new IllegalArgumentException(
                        "Revisa las fechas de la membresía.");
            }

            Socio socio = new Socio(
                    existente == null ? 0 : existente.getSocio().getIdSocio(),
                    codigoSocio, nombre, telefono, correo);

            Membresia membresia;

            if ("Básica".equals(tipo.getValue())) {

                if (franja.getValue() == null || dias.getValue() == null) {
                    throw new IllegalArgumentException(
                            "Selecciona franja horaria y días.");
                }

                membresia = new MembresiaDiaria(
                        existente == null ? 0 : existente.getIdMembresia(),
                        codigo,
                        fechaInicio.getValue(),
                        fechaTermino.getValue(),
                        existente == null ? "Pendiente" : existente.getEstado(),
                        socio,
                        franja.getValue(),
                        dias.getValue());

            } else {

                membresia = new MembresiaMensual(
                        existente == null ? 0 : existente.getIdMembresia(),
                        codigo,
                        fechaInicio.getValue(),
                        fechaTermino.getValue(),
                        existente == null ? "Pendiente" : existente.getEstado(),
                        socio,
                        sesiones.getValue(),
                        clases.isSelected());
            }

            if (existente == null) {
                repository.insertar(membresia);
            } else {
                repository.actualizar(membresia);
            }

            cargarMembresias();

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    // Calcula cantidad y suma de valores mensuales de la lista cargada.
    private void actualizarResumen() {

        lblCantidad.setText("Membresías: " + datos.size());

        double total = datos.stream()
                .mapToDouble(Membresia::calcularValorMensual)
                .sum();

        lblTotal.setText(String.format("Valor mensual total: $%,.0f", total));
    }

    // Muestra errores al usuario mediante una ventana de alerta.
    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Activafit");
        alerta.setHeaderText("Se produjo un error");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}

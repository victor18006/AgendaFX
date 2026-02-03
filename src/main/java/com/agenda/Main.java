package com.agenda;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.ArrayList;

public class Main extends Application {

    // Componentes de la interfaz
    private TableView<Persona> tablaPersonas;
    private TextField txtNombre, txtDireccion, txtTelefono;
    private ListView<String> listaTelefonos;
    private PersonaDAO personaDAO;
    private Persona personaSeleccionada;

    @Override
    public void start(Stage primaryStage) {
        personaDAO = new PersonaDAO();

        // Crear interfaz completa
        BorderPane root = new BorderPane();
        root.setTop(crearTitulo());
        root.setCenter(crearTabla());
        root.setBottom(crearFormulario());

        Scene scene = new Scene(root, 900, 700);
        primaryStage.setTitle("Gestión de Agenda - MariaDB");
        primaryStage.setScene(scene);
        primaryStage.show();

        cargarPersonas();
        configurarEventos();
    }

    private HBox crearTitulo() {
        Label titulo = new Label("Gestión de Agenda");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        HBox hbox = new HBox(titulo);
        hbox.setAlignment(Pos.CENTER);
        hbox.setPadding(new Insets(15));
        hbox.setStyle("-fx-background-color: #0fd4f2; -fx-text-fill: white;");
        return hbox;
    }

    private TableView<Persona> crearTabla() {
        tablaPersonas = new TableView<>();

        TableColumn<Persona, Integer> colId = new TableColumn<>("ID");
        colId.setPrefWidth(50);
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Persona, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setPrefWidth(200);
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));

        TableColumn<Persona, String> colDireccion = new TableColumn<>("Dirección");
        colDireccion.setPrefWidth(250);
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));

        TableColumn<Persona, String> colTelefonos = new TableColumn<>("Teléfonos");
        colTelefonos.setPrefWidth(300);
        colTelefonos.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        String.join(", ", cellData.getValue().getTelefonos())
                )
        );

        tablaPersonas.getColumns().addAll(colId, colNombre, colDireccion, colTelefonos);
        return tablaPersonas;
    }

    private VBox crearFormulario() {
        VBox formulario = new VBox(10);
        formulario.setPadding(new Insets(15));
        formulario.setStyle("-fx-background-color: #ecf0f1;");

        // Panel de datos de persona
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Nombre:"), 0, 0);
        txtNombre = new TextField();
        txtNombre.setPromptText("Ingrese el nombre");
        grid.add(txtNombre, 1, 0);

        grid.add(new Label("Dirección:"), 0, 1);
        txtDireccion = new TextField();
        txtDireccion.setPromptText("Ingrese la dirección");
        grid.add(txtDireccion, 1, 1);

        // Panel de teléfonos
        VBox panelTelefonos = new VBox(5);
        panelTelefonos.getChildren().add(new Label("Teléfono:"));

        HBox panelInput = new HBox(5);
        txtTelefono = new TextField();
        txtTelefono.setPromptText("Ingrese un teléfono");
        Button btnAgregarTel = new Button("Agregar");
        btnAgregarTel.setOnAction(e -> agregarTelefono());
        panelInput.getChildren().addAll(txtTelefono, btnAgregarTel);
        HBox.setHgrow(txtTelefono, Priority.ALWAYS);

        listaTelefonos = new ListView<>();
        listaTelefonos.setPrefHeight(100);

        Button btnEliminarTel = new Button("Eliminar Teléfono Seleccionado");
        btnEliminarTel.setOnAction(e -> eliminarTelefono());

        panelTelefonos.getChildren().addAll(panelInput, listaTelefonos, btnEliminarTel);

        // Panel de botones principales
        HBox botones = new HBox(10);
        botones.setAlignment(Pos.CENTER);

        Button btnNuevo = new Button("Nueva Persona");
        btnNuevo.setOnAction(e -> nuevaPersona());

        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnGuardar.setOnAction(e -> guardarPersona());

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnEliminar.setOnAction(e -> eliminarPersona());

        botones.getChildren().addAll(btnNuevo, btnGuardar, btnEliminar);

        formulario.getChildren().addAll(
                new Label("Datos de la Persona:"),
                grid,
                new Separator(),
                panelTelefonos,
                new Separator(),
                botones
        );

        return formulario;
    }

    private void configurarEventos() {
        tablaPersonas.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> seleccionarPersona(newValue)
        );

        txtTelefono.setOnAction(e -> agregarTelefono());
    }

    private void cargarPersonas() {
        try {
            tablaPersonas.getItems().clear();
            tablaPersonas.getItems().addAll(personaDAO.obtenerTodas());
        } catch (SQLException e) {
            mostrarError("Error", "No se pudieron cargar las personas: " + e.getMessage());
        }
    }

    private void seleccionarPersona(Persona persona) {
        personaSeleccionada = persona;
        if (persona != null) {
            txtNombre.setText(persona.getNombre());
            txtDireccion.setText(persona.getDireccion());
            listaTelefonos.getItems().clear();
            listaTelefonos.getItems().addAll(persona.getTelefonos());
        } else {
            limpiarCampos();
        }
    }

    private void agregarTelefono() {
        String telefono = txtTelefono.getText().trim();
        if (!telefono.isEmpty()) {
            listaTelefonos.getItems().add(telefono);
            txtTelefono.clear();
        }
    }

    private void eliminarTelefono() {
        String seleccionado = listaTelefonos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            listaTelefonos.getItems().remove(seleccionado);
        }
    }

    private void nuevaPersona() {
        tablaPersonas.getSelectionModel().clearSelection();
        limpiarCampos();
        personaSeleccionada = null;
    }

    private void guardarPersona() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            mostrarError("Error", "El nombre es obligatorio");
            return;
        }

        Persona persona = new Persona(nombre, txtDireccion.getText().trim());
        persona.setTelefonos(new ArrayList<>(listaTelefonos.getItems()));

        try {
            if (personaSeleccionada == null) {
                personaDAO.insertar(persona);
                mostrarInfo("Éxito", "Persona agregada correctamente");
            } else {
                persona.setId(personaSeleccionada.getId());
                personaDAO.actualizar(persona);
                mostrarInfo("Éxito", "Persona actualizada correctamente");
            }

            cargarPersonas();
            limpiarCampos();
            tablaPersonas.getSelectionModel().clearSelection();

        } catch (SQLException e) {
            mostrarError("Error", "No se pudo guardar: " + e.getMessage());
        }
    }

    private void eliminarPersona() {
        if (personaSeleccionada != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmar eliminación");
            alert.setHeaderText("¿Eliminar persona?");
            alert.setContentText("¿Está seguro de eliminar a " + personaSeleccionada.getNombre() + "?");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        personaDAO.eliminar(personaSeleccionada.getId());
                        cargarPersonas();
                        limpiarCampos();
                        mostrarInfo("Éxito", "Persona eliminada correctamente");
                    } catch (SQLException e) {
                        mostrarError("Error", "No se pudo eliminar: " + e.getMessage());
                    }
                }
            });
        }
    }

    private void limpiarCampos() {
        txtNombre.clear();
        txtDireccion.clear();
        txtTelefono.clear();
        listaTelefonos.getItems().clear();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarInfo(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
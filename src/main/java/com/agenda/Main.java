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
import java.util.List;

public class Main extends Application {

    // Componentes de la interfaz
    private TableView<Persona> tablaPersonas;
    private TextField txtNombre, txtTelefono;
    private ListView<String> listaTelefonos;
    private ListView<Direccion> listaDirecciones;
    private Button btnAgregarDireccion, btnSeleccionarDireccionExistente;
    private ComboBox<Direccion> comboDireccionesCompartidas;
    private PersonaDAO personaDAO;
    private DireccionDAO direccionDAO;
    private Persona personaSeleccionada;

    @Override
    public void start(Stage primaryStage) {
        personaDAO = new PersonaDAO();
        direccionDAO = new DireccionDAO();

        // Crear interfaz completa
        BorderPane root = new BorderPane();
        root.setTop(crearTitulo());
        root.setCenter(crearTabla());
        root.setBottom(crearFormulario());

        Scene scene = new Scene(root, 1000, 750);
        primaryStage.setTitle("Gestión de Agenda - MariaDB");
        primaryStage.setScene(scene);
        primaryStage.show();

        cargarPersonas();
        configurarEventos();
        cargarDireccionesCompartidas();
    }

    private HBox crearTitulo() {
        Label titulo = new Label("Gestión de Agenda - Con Múltiples Direcciones");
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

        TableColumn<Persona, String> colDireccion = new TableColumn<>("Dirección Principal");
        colDireccion.setPrefWidth(300);
        colDireccion.setCellValueFactory(cellData -> {
            Direccion dirPrincipal = cellData.getValue().obtenerDireccionPrincipal();
            return new javafx.beans.property.SimpleStringProperty(
                    dirPrincipal != null ? dirPrincipal.toString() : "(sin dirección)"
            );
        });

        TableColumn<Persona, String> colTelefonos = new TableColumn<>("Teléfonos");
        colTelefonos.setPrefWidth(200);
        colTelefonos.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        String.join(", ", cellData.getValue().getTelefonos())
                )
        );

        TableColumn<Persona, String> colTotalDirecciones = new TableColumn<>("# Direcciones");
        colTotalDirecciones.setPrefWidth(100);
        colTotalDirecciones.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(cellData.getValue().getDirecciones().size())
                )
        );

        tablaPersonas.getColumns().addAll(colId, colNombre, colDireccion, colTelefonos, colTotalDirecciones);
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

        // Panel de direcciones (NUEVO)
        VBox panelDirecciones = crearPanelDirecciones();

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
                new Label("Direcciones:"),
                panelDirecciones,
                new Separator(),
                panelTelefonos,
                new Separator(),
                botones
        );

        return formulario;
    }

    private VBox crearPanelDirecciones() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-border-color: #bdc3c7; -fx-border-radius: 5;");

        // Lista de direcciones
        listaDirecciones = new ListView<>();
        listaDirecciones.setPrefHeight(150);
        listaDirecciones.setCellFactory(lv -> new ListCell<Direccion>() {
            @Override
            protected void updateItem(Direccion item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    if (item.isCompartida()) {
                        setStyle("-fx-text-fill: #2980b9; -fx-font-weight: bold;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });

        // Botones para direcciones
        HBox botonesDirecciones = new HBox(10);

        btnAgregarDireccion = new Button("Nueva Dirección");
        btnAgregarDireccion.setOnAction(e -> mostrarDialogoNuevaDireccion());

        btnSeleccionarDireccionExistente = new Button("Usar Dirección Existente");
        btnSeleccionarDireccionExistente.setOnAction(e -> mostrarSeleccionDireccionExistente());

        Button btnEliminarDireccion = new Button("Eliminar Dirección");
        btnEliminarDireccion.setOnAction(e -> eliminarDireccionSeleccionada());

        botonesDirecciones.getChildren().addAll(
                btnAgregarDireccion, btnSeleccionarDireccionExistente, btnEliminarDireccion
        );

        // Combo para direcciones compartidas
        HBox panelDireccionesCompartidas = new HBox(5);
        panelDireccionesCompartidas.getChildren().add(new Label("Direcciones Compartidas Disponibles:"));

        comboDireccionesCompartidas = new ComboBox<>();
        comboDireccionesCompartidas.setPrefWidth(350);
        comboDireccionesCompartidas.setPromptText("Seleccione una dirección compartida");

        Button btnUsarDireccionCompartida = new Button("Usar");
        btnUsarDireccionCompartida.setOnAction(e -> usarDireccionCompartida());

        panelDireccionesCompartidas.getChildren().addAll(
                comboDireccionesCompartidas, btnUsarDireccionCompartida
        );

        panel.getChildren().addAll(
                listaDirecciones,
                botonesDirecciones,
                new Separator(),
                panelDireccionesCompartidas
        );

        return panel;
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

    private void cargarDireccionesCompartidas() {
        try {
            List<Direccion> compartidas = direccionDAO.obtenerDireccionesCompartidas();
            comboDireccionesCompartidas.getItems().clear();
            comboDireccionesCompartidas.getItems().addAll(compartidas);
        } catch (SQLException e) {
            mostrarError("Error", "No se pudieron cargar direcciones compartidas: " + e.getMessage());
        }
    }

    private void seleccionarPersona(Persona persona) {
        personaSeleccionada = persona;
        if (persona != null) {
            txtNombre.setText(persona.getNombre());
            listaTelefonos.getItems().clear();
            listaTelefonos.getItems().addAll(persona.getTelefonos());

            // Cargar direcciones
            listaDirecciones.getItems().clear();
            listaDirecciones.getItems().addAll(persona.getDirecciones());

            // Recargar direcciones compartidas
            cargarDireccionesCompartidas();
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

    // NUEVOS MÉTODOS PARA DIRECCIONES

    private void mostrarDialogoNuevaDireccion() {
        Dialog<Direccion> dialog = new Dialog<>();
        dialog.setTitle("Nueva Dirección");
        dialog.setHeaderText("Ingrese los datos de la nueva dirección");

        // Crear formulario de dirección
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField txtCalle = new TextField();
        txtCalle.setPromptText("Calle");
        TextField txtNumExt = new TextField();
        txtNumExt.setPromptText("Número Exterior");
        TextField txtNumInt = new TextField();
        txtNumInt.setPromptText("Número Interior (opcional)");
        TextField txtColonia = new TextField();
        txtColonia.setPromptText("Colonia");
        TextField txtMunicipio = new TextField();
        txtMunicipio.setPromptText("Municipio");
        TextField txtEstado = new TextField();
        txtEstado.setPromptText("Estado");
        TextField txtCP = new TextField();
        txtCP.setPromptText("Código Postal");

        ComboBox<String> comboTipo = new ComboBox<>();
        comboTipo.getItems().addAll("CASA", "TRABAJO", "OTRO");
        comboTipo.setValue("CASA");

        CheckBox checkCompartida = new CheckBox("¿Esta dirección puede ser compartida por otras personas?");

        grid.add(new Label("Calle:"), 0, 0);
        grid.add(txtCalle, 1, 0);
        grid.add(new Label("Número Ext:"), 0, 1);
        grid.add(txtNumExt, 1, 1);
        grid.add(new Label("Número Int:"), 0, 2);
        grid.add(txtNumInt, 1, 2);
        grid.add(new Label("Colonia:"), 0, 3);
        grid.add(txtColonia, 1, 3);
        grid.add(new Label("Municipio:"), 0, 4);
        grid.add(txtMunicipio, 1, 4);
        grid.add(new Label("Estado:"), 0, 5);
        grid.add(txtEstado, 1, 5);
        grid.add(new Label("C.P.:"), 0, 6);
        grid.add(txtCP, 1, 6);
        grid.add(new Label("Tipo:"), 0, 7);
        grid.add(comboTipo, 1, 7);
        grid.add(checkCompartida, 0, 8, 2, 1);

        dialog.getDialogPane().setContent(grid);

        ButtonType btnAgregar = new ButtonType("Agregar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnAgregar, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnAgregar) {
                if (txtCalle.getText().isEmpty() || txtNumExt.getText().isEmpty() ||
                        txtColonia.getText().isEmpty() || txtMunicipio.getText().isEmpty() ||
                        txtEstado.getText().isEmpty() || txtCP.getText().isEmpty()) {
                    mostrarError("Error", "Todos los campos obligatorios deben ser llenados");
                    return null;
                }

                Direccion nuevaDireccion = new Direccion(
                        txtCalle.getText(), txtNumExt.getText(), txtColonia.getText(),
                        txtMunicipio.getText(), txtEstado.getText(), txtCP.getText(),
                        comboTipo.getValue()
                );
                nuevaDireccion.setNumeroInterior(txtNumInt.getText());
                nuevaDireccion.setCompartida(checkCompartida.isSelected());
                return nuevaDireccion;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(direccion -> {
            if (direccion != null) {
                listaDirecciones.getItems().add(direccion);
            }
        });
    }

    private void mostrarSeleccionDireccionExistente() {
        try {
            List<Direccion> todasDirecciones = direccionDAO.obtenerDireccionesCompartidas();

            Dialog<Direccion> dialog = new Dialog<>();
            dialog.setTitle("Seleccionar Dirección Existente");
            dialog.setHeaderText("Seleccione una dirección existente para reutilizar");

            ListView<Direccion> listaSeleccion = new ListView<>();
            listaSeleccion.getItems().addAll(todasDirecciones);
            listaSeleccion.setPrefHeight(300);
            listaSeleccion.setPrefWidth(500);

            dialog.getDialogPane().setContent(listaSeleccion);

            ButtonType btnSeleccionar = new ButtonType("Seleccionar", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(btnSeleccionar, ButtonType.CANCEL);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == btnSeleccionar) {
                    return listaSeleccion.getSelectionModel().getSelectedItem();
                }
                return null;
            });

            dialog.showAndWait().ifPresent(direccion -> {
                if (direccion != null && !listaDirecciones.getItems().contains(direccion)) {
                    listaDirecciones.getItems().add(direccion);
                }
            });

        } catch (SQLException e) {
            mostrarError("Error", "No se pudieron cargar las direcciones: " + e.getMessage());
        }
    }

    private void eliminarDireccionSeleccionada() {
        Direccion seleccionada = listaDirecciones.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            listaDirecciones.getItems().remove(seleccionada);
        }
    }

    private void usarDireccionCompartida() {
        Direccion seleccionada = comboDireccionesCompartidas.getValue();
        if (seleccionada != null && !listaDirecciones.getItems().contains(seleccionada)) {
            listaDirecciones.getItems().add(seleccionada);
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

        Persona persona = new Persona(nombre);
        persona.setTelefonos(new ArrayList<>(listaTelefonos.getItems()));

        // Agregar direcciones
        persona.setDirecciones(new ArrayList<>(listaDirecciones.getItems()));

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
            cargarDireccionesCompartidas();

        } catch (SQLException e) {
            mostrarError("Error", "No se pudo guardar: " + e.getMessage());
        }
    }

    private void eliminarPersona() {
        if (personaSeleccionada != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmar eliminación");
            alert.setHeaderText("¿Eliminar persona?");
            alert.setContentText("¿Está seguro de eliminar a " + personaSeleccionada.getNombre() +
                    "?\nEsta acción eliminará todos sus teléfonos y relaciones con direcciones.");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        personaDAO.eliminar(personaSeleccionada.getId());
                        cargarPersonas();
                        limpiarCampos();
                        cargarDireccionesCompartidas();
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
        txtTelefono.clear();
        listaTelefonos.getItems().clear();
        listaDirecciones.getItems().clear();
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
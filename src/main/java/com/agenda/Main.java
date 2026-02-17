package com.agenda;

import com.agenda.model.Persona;
import com.agenda.model.Direccion;
import com.agenda.service.PersonaService;
import com.agenda.factory.RepositoryFactory;
import com.agenda.repository.IPersonaRepository;
import com.agenda.repository.IDireccionRepository;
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
    private PersonaService personaService;
    private IDireccionRepository direccionRepository;
    private Persona personaSeleccionada;

    @Override
    public void start(Stage primaryStage) {
        // Inicializar servicios con inyección de dependencias
        IPersonaRepository personaRepo = RepositoryFactory.getPersonaRepository();
        direccionRepository = RepositoryFactory.getDireccionRepository();
        personaService = new PersonaService(personaRepo, direccionRepository);

        // Crear interfaz completa
        BorderPane root = new BorderPane();
        root.setTop(crearTitulo());
        root.setCenter(crearTabla());
        root.setBottom(crearFormulario());

        Scene scene = new Scene(root, 1100, 800);
        primaryStage.setTitle("Gestión de Agenda - SOLID Design");
        primaryStage.setScene(scene);
        primaryStage.show();

        cargarPersonas();
        configurarEventos();
        cargarDireccionesCompartidas();
    }

    private HBox crearTitulo() {
        Label titulo = new Label("Sistema de Agenda - Principios SOLID");
        titulo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;");

        HBox hbox = new HBox(titulo);
        hbox.setAlignment(Pos.CENTER);
        hbox.setPadding(new Insets(15));
        hbox.setStyle("-fx-background-color: #2c3e50;");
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

        TableColumn<Persona, String> colDireccionPrincipal = new TableColumn<>("Dirección Principal");
        colDireccionPrincipal.setPrefWidth(350);
        colDireccionPrincipal.setCellValueFactory(cellData -> {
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

        TableColumn<Persona, Integer> colNumDirecciones = new TableColumn<>("# Direcciones");
        colNumDirecciones.setPrefWidth(100);
        colNumDirecciones.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(
                        cellData.getValue().getDirecciones().size()
                ).asObject()
        );

        tablaPersonas.getColumns().addAll(colId, colNombre, colDireccionPrincipal,
                colTelefonos, colNumDirecciones);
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
        panelTelefonos.getChildren().add(new Label("Teléfonos:"));

        HBox panelInputTelefono = new HBox(5);
        txtTelefono = new TextField();
        txtTelefono.setPromptText("Ingrese un teléfono");
        Button btnAgregarTel = new Button("Agregar Teléfono");
        btnAgregarTel.setOnAction(e -> agregarTelefono());
        panelInputTelefono.getChildren().addAll(txtTelefono, btnAgregarTel);
        HBox.setHgrow(txtTelefono, Priority.ALWAYS);

        listaTelefonos = new ListView<>();
        listaTelefonos.setPrefHeight(80);

        Button btnEliminarTel = new Button("Eliminar Teléfono Seleccionado");
        btnEliminarTel.setOnAction(e -> eliminarTelefono());

        panelTelefonos.getChildren().addAll(panelInputTelefono, listaTelefonos, btnEliminarTel);

        // Panel de direcciones
        VBox panelDirecciones = crearPanelDirecciones();

        // Panel de botones principales
        HBox botones = new HBox(10);
        botones.setAlignment(Pos.CENTER);

        Button btnNuevo = new Button("Nueva Persona");
        btnNuevo.setOnAction(e -> nuevaPersona());

        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        btnGuardar.setOnAction(e -> guardarPersona());

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        btnEliminar.setOnAction(e -> eliminarPersona());

        botones.getChildren().addAll(btnNuevo, btnGuardar, btnEliminar);

        formulario.getChildren().addAll(
                new Label("DATOS DE LA PERSONA:"),
                grid,
                new Separator(),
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
        panel.setStyle("-fx-border-color: #3498db; -fx-border-radius: 5; -fx-border-width: 2;");

        Label titulo = new Label("DIRECCIONES (Múltiples por persona, pueden ser compartidas)");
        titulo.setStyle("-fx-font-weight: bold; -fx-text-fill: #2980b9;");

        // Lista de direcciones
        listaDirecciones = new ListView<>();
        listaDirecciones.setPrefHeight(150);
        listaDirecciones.setCellFactory(lv -> new ListCell<Direccion>() {
            @Override
            protected void updateItem(Direccion item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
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

        // Radio buttons para tipo de uso
        ToggleGroup grupoTipoUso = new ToggleGroup();
        RadioButton rbPrincipal = new RadioButton("Principal");
        rbPrincipal.setToggleGroup(grupoTipoUso);
        rbPrincipal.setSelected(true);
        RadioButton rbSecundario = new RadioButton("Secundario");
        rbSecundario.setToggleGroup(grupoTipoUso);

        HBox panelTipoUso = new HBox(10, new Label("Tipo de uso:"), rbPrincipal, rbSecundario);

        // Botones para direcciones
        HBox botonesDirecciones = new HBox(10);

        btnAgregarDireccion = new Button("+ Nueva Dirección");
        btnAgregarDireccion.setOnAction(e -> {
            Direccion nueva = mostrarDialogoNuevaDireccion();
            if (nueva != null) {
                nueva.setTipoUso(rbPrincipal.isSelected() ? "PRINCIPAL" : "SECUNDARIO");
                listaDirecciones.getItems().add(nueva);
            }
        });

        btnSeleccionarDireccionExistente = new Button("↺ Usar Dirección Existente");
        btnSeleccionarDireccionExistente.setOnAction(e -> {
            Direccion seleccionada = mostrarSeleccionDireccionExistente();
            if (seleccionada != null && !listaDirecciones.getItems().contains(seleccionada)) {
                seleccionada.setTipoUso(rbPrincipal.isSelected() ? "PRINCIPAL" : "SECUNDARIO");
                listaDirecciones.getItems().add(seleccionada);
            }
        });

        Button btnEliminarDireccion = new Button("✖ Eliminar Dirección");
        btnEliminarDireccion.setOnAction(e -> {
            Direccion seleccionada = listaDirecciones.getSelectionModel().getSelectedItem();
            if (seleccionada != null) {
                listaDirecciones.getItems().remove(seleccionada);
            }
        });

        botonesDirecciones.getChildren().addAll(
                btnAgregarDireccion, btnSeleccionarDireccionExistente, btnEliminarDireccion
        );

        // Combo para direcciones compartidas disponibles
        HBox panelDireccionesCompartidas = new HBox(5);
        panelDireccionesCompartidas.getChildren().add(new Label("Compartidas disponibles:"));

        comboDireccionesCompartidas = new ComboBox<>();
        comboDireccionesCompartidas.setPrefWidth(400);
        comboDireccionesCompartidas.setPromptText("Seleccione una dirección compartida");

        Button btnUsarDireccionCompartida = new Button("Usar");
        btnUsarDireccionCompartida.setOnAction(e -> {
            Direccion seleccionada = comboDireccionesCompartidas.getValue();
            if (seleccionada != null && !listaDirecciones.getItems().contains(seleccionada)) {
                seleccionada.setTipoUso(rbPrincipal.isSelected() ? "PRINCIPAL" : "SECUNDARIO");
                listaDirecciones.getItems().add(seleccionada);
            }
        });

        panelDireccionesCompartidas.getChildren().addAll(
                comboDireccionesCompartidas, btnUsarDireccionCompartida
        );

        panel.getChildren().addAll(
                titulo,
                listaDirecciones,
                panelTipoUso,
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
            tablaPersonas.getItems().addAll(personaService.obtenerTodasLasPersonas());
        } catch (SQLException e) {
            mostrarError("Error", "No se pudieron cargar las personas: " + e.getMessage());
        }
    }

    private void cargarDireccionesCompartidas() {
        try {
            List<Direccion> compartidas = personaService.obtenerDireccionesCompartidas();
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

            listaDirecciones.getItems().clear();
            listaDirecciones.getItems().addAll(persona.getDirecciones());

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

    private Direccion mostrarDialogoNuevaDireccion() {
        Dialog<Direccion> dialog = new Dialog<>();
        dialog.setTitle("Nueva Dirección");
        dialog.setHeaderText("Ingrese los datos de la nueva dirección");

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
        TextField txtCiudad = new TextField();
        txtCiudad.setPromptText("Ciudad/Municipio");
        TextField txtEstado = new TextField();
        txtEstado.setPromptText("Estado");
        TextField txtCP = new TextField();
        txtCP.setPromptText("Código Postal");

        ComboBox<String> comboTipo = new ComboBox<>();
        comboTipo.getItems().addAll("CASA", "TRABAJO", "OTRO");
        comboTipo.setValue("CASA");

        CheckBox checkCompartida = new CheckBox("Permitir que sea compartida");

        grid.add(new Label("Calle:"), 0, 0);
        grid.add(txtCalle, 1, 0);
        grid.add(new Label("Número Ext:"), 0, 1);
        grid.add(txtNumExt, 1, 1);
        grid.add(new Label("Número Int:"), 0, 2);
        grid.add(txtNumInt, 1, 2);
        grid.add(new Label("Colonia:"), 0, 3);
        grid.add(txtColonia, 1, 3);
        grid.add(new Label("Ciudad:"), 0, 4);
        grid.add(txtCiudad, 1, 4);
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
                        txtColonia.getText().isEmpty() || txtCiudad.getText().isEmpty() ||
                        txtEstado.getText().isEmpty() || txtCP.getText().isEmpty()) {
                    mostrarError("Error", "Todos los campos obligatorios deben ser llenados");
                    return null;
                }

                Direccion nuevaDireccion = new Direccion(
                        txtCalle.getText(), txtNumExt.getText(), txtColonia.getText(),
                        txtCiudad.getText(), txtEstado.getText(), txtCP.getText(),
                        comboTipo.getValue()
                );
                nuevaDireccion.setNumeroInterior(txtNumInt.getText());
                nuevaDireccion.setCompartida(checkCompartida.isSelected());
                return nuevaDireccion;
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    private Direccion mostrarSeleccionDireccionExistente() {
        try {
            List<Direccion> todasDirecciones = direccionRepository.obtenerDireccionesCompartidas();

            Dialog<Direccion> dialog = new Dialog<>();
            dialog.setTitle("Seleccionar Dirección Existente");
            dialog.setHeaderText("Seleccione una dirección existente para reutilizar");

            ListView<Direccion> listaSeleccion = new ListView<>();
            listaSeleccion.getItems().addAll(todasDirecciones);
            listaSeleccion.setPrefHeight(300);
            listaSeleccion.setPrefWidth(600);

            dialog.getDialogPane().setContent(listaSeleccion);

            ButtonType btnSeleccionar = new ButtonType("Seleccionar", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(btnSeleccionar, ButtonType.CANCEL);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == btnSeleccionar) {
                    return listaSeleccion.getSelectionModel().getSelectedItem();
                }
                return null;
            });

            return dialog.showAndWait().orElse(null);

        } catch (SQLException e) {
            mostrarError("Error", "No se pudieron cargar las direcciones: " + e.getMessage());
            return null;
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
        persona.setDirecciones(new ArrayList<>(listaDirecciones.getItems()));

        // Verificar que tenga al menos una dirección principal si tiene direcciones
        if (!persona.getDirecciones().isEmpty()) {
            boolean tienePrincipal = persona.getDirecciones().stream()
                    .anyMatch(d -> "PRINCIPAL".equals(d.getTipoUso()));
            if (!tienePrincipal) {
                persona.getDirecciones().get(0).setTipoUso("PRINCIPAL");
            }
        }

        try {
            if (personaSeleccionada != null) {
                persona.setId(personaSeleccionada.getId());
            }

            personaService.guardarPersona(persona);

            mostrarInfo("Éxito", personaSeleccionada == null ?
                    "Persona agregada correctamente" :
                    "Persona actualizada correctamente");

            cargarPersonas();
            limpiarCampos();
            tablaPersonas.getSelectionModel().clearSelection();
            cargarDireccionesCompartidas();

        } catch (SQLException | IllegalArgumentException e) {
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
                        personaService.eliminarPersona(personaSeleccionada.getId());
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
        personaSeleccionada = null;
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
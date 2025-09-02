import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class AgendaFX extends Application {

    private ListView<Persona> listaPersonas;
    private ListView<Telefono> listaTelefonos;
    private ListView<Direccion> listaDirecciones;

    private ObservableList<Persona> personas;
    private ObservableList<Telefono> telefonos;
    private ObservableList<Direccion> direcciones;

    private PersonaService servicio;

    @Override
    public void start(Stage stage) {
        servicio = new PersonaService(new PersonaDAO());

        personas = FXCollections.observableArrayList();
        telefonos = FXCollections.observableArrayList();
        direcciones = FXCollections.observableArrayList();

        listaPersonas = new ListView<>(personas);
        listaTelefonos = new ListView<>(telefonos);
        listaDirecciones = new ListView<>(direcciones);

        Button btnAgregar = new Button("Agregar Persona");
        Button btnEditar = new Button("Editar Persona");
        Button btnEliminar = new Button("Eliminar Persona");

        Button btnAgregarTel = new Button("Agregar Teléfono");
        Button btnEliminarTel = new Button("Eliminar Teléfono");

        Button btnAgregarDir = new Button("Agregar Dirección");
        Button btnEliminarDir = new Button("Eliminar Dirección");

        HBox botonesPersonas = new HBox(10, btnAgregar, btnEditar, btnEliminar);
        HBox botonesTelefonos = new HBox(10, btnAgregarTel, btnEliminarTel);
        HBox botonesDirecciones = new HBox(10, btnAgregarDir, btnEliminarDir);

        botonesPersonas.setPadding(new Insets(10));
        botonesTelefonos.setPadding(new Insets(10));
        botonesDirecciones.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setLeft(listaPersonas);

        SplitPane centerPane = new SplitPane(listaTelefonos, listaDirecciones);
        root.setCenter(centerPane);

        root.setTop(botonesPersonas);
        root.setBottom(new VBox(10, botonesTelefonos, botonesDirecciones));

        Scene scene = new Scene(root, 800, 500);
        stage.setScene(scene);
        stage.setTitle("Agenda 2.0 (SOLID)");
        stage.show();

        cargarPersonas();

        listaPersonas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, nueva) -> {
            if (nueva != null) {
                cargarTelefonos(nueva.getId());
                cargarDirecciones(nueva.getId());
            }
        });

        btnAgregar.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Agregar Persona");
            dialog.setHeaderText("Nueva Persona");
            dialog.setContentText("Nombre:");

            dialog.showAndWait().ifPresent(nombre -> {
                try {
                    servicio.registrarPersona(nombre);
                    cargarPersonas();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            });
        });

        btnEditar.setOnAction(e -> {
            Persona seleccionada = listaPersonas.getSelectionModel().getSelectedItem();
            if (seleccionada == null) return;

            TextInputDialog dialog = new TextInputDialog(seleccionada.getNombre());
            dialog.setTitle("Editar Persona");
            dialog.setHeaderText("Modificar Persona");
            dialog.setContentText("Nombre:");

            dialog.showAndWait().ifPresent(nombre -> {
                try {
                    servicio.modificarPersona(seleccionada.getId(), nombre);
                    cargarPersonas();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            });
        });

        btnEliminar.setOnAction(e -> {
            Persona seleccionada = listaPersonas.getSelectionModel().getSelectedItem();
            if (seleccionada == null) return;

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Eliminar Persona");
            alert.setHeaderText("¿Seguro que quieres eliminar esta persona?");
            alert.setContentText(seleccionada.toString());

            alert.showAndWait().ifPresent(res -> {
                if (res == ButtonType.OK) {
                    try {
                        servicio.borrarPersona(seleccionada.getId());
                        cargarPersonas();
                        telefonos.clear();
                        direcciones.clear();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
            });
        });

        btnAgregarTel.setOnAction(e -> {
            Persona seleccionada = listaPersonas.getSelectionModel().getSelectedItem();
            if (seleccionada == null) return;

            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Agregar Teléfono");
            dialog.setHeaderText("Nuevo Teléfono para " + seleccionada.getNombre());
            dialog.setContentText("Número:");

            dialog.showAndWait().ifPresent(numero -> {
                try {
                    servicio.registrarTelefono(seleccionada.getId(), numero);
                    cargarTelefonos(seleccionada.getId());
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            });
        });

        btnEliminarTel.setOnAction(e -> {
            Telefono seleccionado = listaTelefonos.getSelectionModel().getSelectedItem();
            if (seleccionado == null) return;

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Eliminar Teléfono");
            alert.setHeaderText("¿Seguro que quieres eliminar este teléfono?");
            alert.setContentText(seleccionado.getTelefono());

            alert.showAndWait().ifPresent(res -> {
                if (res == ButtonType.OK) {
                    try {
                        servicio.borrarTelefono(seleccionado.getId());
                        cargarTelefonos(seleccionado.getPersonaId());
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
            });
        });

        btnAgregarDir.setOnAction(e -> {
            Persona seleccionada = listaPersonas.getSelectionModel().getSelectedItem();
            if (seleccionada == null) return;

            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Agregar Dirección");
            dialog.setHeaderText("Nueva Dirección para " + seleccionada.getNombre());
            dialog.setContentText("Dirección:");

            dialog.showAndWait().ifPresent(direccion -> {
                try {
                    servicio.registrarDireccion(seleccionada.getId(), direccion);
                    cargarDirecciones(seleccionada.getId());
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            });
        });

        btnEliminarDir.setOnAction(e -> {
            Persona persona = listaPersonas.getSelectionModel().getSelectedItem();
            Direccion direccion = listaDirecciones.getSelectionModel().getSelectedItem();
            if (persona == null || direccion == null) return;

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Eliminar Dirección");
            alert.setHeaderText("¿Seguro que quieres eliminar esta relación?");
            alert.setContentText(direccion.getDireccion());

            alert.showAndWait().ifPresent(res -> {
                if (res == ButtonType.OK) {
                    try {
                        servicio.borrarDireccion(persona.getId(), direccion.getId());
                        cargarDirecciones(persona.getId());
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
            });
        });
    }

    private void cargarPersonas() {
        try {
            personas.setAll(servicio.obtenerPersonas());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarTelefonos(int personaId) {
        try {
            telefonos.setAll(servicio.obtenerTelefonos(personaId));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarDirecciones(int personaId) {
        try {
            direcciones.setAll(servicio.obtenerDirecciones(personaId));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

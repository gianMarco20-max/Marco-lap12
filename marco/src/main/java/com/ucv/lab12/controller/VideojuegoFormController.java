package com.ucv.lab12.controller;

import com.ucv.lab12.model.Distribuidor;
import com.ucv.lab12.model.Videojuego;
import com.ucv.lab12.service.IDistribuidorService;
import com.ucv.lab12.service.IVideojuegoService;
import com.ucv.lab12.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.net.URL;
import java.util.ResourceBundle;

public class VideojuegoFormController implements Initializable {

    @FXML private Label lblTitulo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtConsola;
    @FXML private TextField txtGenero;
    @FXML private TextField txtClasificacion;
    @FXML private TextArea txtDescripcion;
    @FXML private ComboBox<Distribuidor> cmbDistribuidor;
    @FXML private Button btnCancelar;

    private final IVideojuegoService videojuegoService;
    private final IDistribuidorService distribuidorService;
    private Videojuego videojuego;
    private Runnable onGuardar;

    public VideojuegoFormController(IVideojuegoService videojuegoService,
                                    IDistribuidorService distribuidorService) {
        this.videojuegoService = videojuegoService;
        this.distribuidorService = distribuidorService;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        limitarLongitud(txtNombre, 100);
        limitarLongitud(txtConsola, 50);
        limitarLongitud(txtGenero, 50);
        limitarLongitud(txtClasificacion, 20);
        limitarLongitud(txtDescripcion, 300);
        cargarDistribuidores();
    }

    public void setVideojuego(Videojuego videojuego) {
        this.videojuego = videojuego;
        if (videojuego == null) {
            lblTitulo.setText("Nuevo Videojuego");
            return;
        }

        lblTitulo.setText("Editar Videojuego");
        txtNombre.setText(videojuego.getNombre());
        txtConsola.setText(videojuego.getConsola());
        txtGenero.setText(videojuego.getGenero());
        txtClasificacion.setText(videojuego.getClasificacion() == null ? "" : videojuego.getClasificacion());
        txtDescripcion.setText(videojuego.getDescripcion() == null ? "" : videojuego.getDescripcion());

        cmbDistribuidor.getItems().stream()
            .filter(d -> d.getIdDistribuidor() == videojuego.getIdDistribuidor())
            .findFirst()
            .ifPresent(cmbDistribuidor::setValue);
    }

    public void setOnGuardar(Runnable onGuardar) {
        this.onGuardar = onGuardar;
    }

    @FXML
    private void onGuardar() {
        Distribuidor distribuidor = cmbDistribuidor.getValue();

        Videojuego v = videojuego != null ? videojuego : new Videojuego();
        v.setNombre(txtNombre.getText().trim());
        v.setConsola(txtConsola.getText().trim());
        v.setGenero(txtGenero.getText().trim());
        v.setClasificacion(txtClasificacion.getText().trim());
        v.setDescripcion(txtDescripcion.getText().trim());
        v.setIdDistribuidor(distribuidor == null ? 0 : distribuidor.getIdDistribuidor());

        try {
            if (videojuego == null) {
                videojuegoService.crear(v);
                AlertUtil.info("Éxito", "Videojuego creado exitosamente.");
            } else {
                videojuegoService.actualizar(v);
                AlertUtil.info("Éxito", "Videojuego actualizado exitosamente.");
            }
            if (onGuardar != null) onGuardar.run();
            cerrar();
        } catch (IllegalArgumentException e) {
            AlertUtil.advertencia("Validación", e.getMessage());
        } catch (Exception e) {
            AlertUtil.error("Error", "No se pudo guardar:\n" + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cargarDistribuidores() {
        cmbDistribuidor.setConverter(new StringConverter<>() {
            @Override
            public String toString(Distribuidor distribuidor) {
                return distribuidor == null ? "" : distribuidor.getRazonSocial();
            }

            @Override
            public Distribuidor fromString(String value) {
                return null;
            }
        });
        cmbDistribuidor.getItems().setAll(distribuidorService.listar());
    }

    private void cerrar() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }

    private void limitarLongitud(TextInputControl control, int max) {
        control.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.length() > max) {
                control.setText(oldVal);
            }
        });
    }
}

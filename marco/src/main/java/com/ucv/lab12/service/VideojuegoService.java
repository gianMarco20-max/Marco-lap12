package com.ucv.lab12.service;

import com.ucv.lab12.model.Videojuego;
import com.ucv.lab12.repository.IVideojuegoRepository;

import java.util.List;

public class VideojuegoService implements IVideojuegoService {

    private final IVideojuegoRepository repository;

    public VideojuegoService(IVideojuegoRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Videojuego> listar() {
        return repository.findAll();
    }

    @Override
    public List<Videojuego> buscar(String nombre, String consola) {
        return repository.findByFilters(nombre, consola);
    }

    @Override
    public void crear(Videojuego videojuego) {
        validar(videojuego);
        repository.save(videojuego);
    }

    @Override
    public void actualizar(Videojuego videojuego) {
        validar(videojuego);
        repository.update(videojuego);
    }

    @Override
    public void eliminar(int id) {
        repository.delete(id);
    }

    @Override
    public void eliminarSeleccionados(List<Integer> ids) {
        repository.deleteAll(ids);
    }

    @Override
    public void validar(Videojuego v) {
        if (v.getNombre() == null || v.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del videojuego es obligatorio.");
        }
        if (v.getConsola() == null || v.getConsola().trim().isEmpty()) {
            throw new IllegalArgumentException("La consola es obligatoria.");
        }
        if (v.getGenero() == null || v.getGenero().trim().isEmpty()) {
            throw new IllegalArgumentException("El género es obligatorio.");
        }
        if (v.getIdDistribuidor() <= 0) {
            throw new IllegalArgumentException("Seleccione un distribuidor.");
        }
        if (v.getConsola().trim().length() > 50) {
            throw new IllegalArgumentException("La consola no puede superar 50 caracteres.");
        }
        if (v.getNombre().trim().length() > 100) {
            throw new IllegalArgumentException("El nombre no puede superar 100 caracteres.");
        }
        if (v.getGenero().trim().length() > 50) {
            throw new IllegalArgumentException("El género no puede superar 50 caracteres.");
        }
    }
}

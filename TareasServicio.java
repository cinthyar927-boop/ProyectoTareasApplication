package com.ejemplos.ProyectoTareasApplication;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TareasServicio {

    @Autowired
    private TareasRepositorio tareasRepositorio;

    public List<Tarea> findAll() {
        return tareasRepositorio.findAll();
    }

    public void save(Tarea tarea) {
        tareasRepositorio.save(tarea);
    }

    public void delete(Long idTarea) {
        tareasRepositorio.deleteById(idTarea);
    }

    public Tarea findById(Long idTarea) {
        return tareasRepositorio.findById(idTarea)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));
    }

    // 1. Búsqueda parcial por título sin distinguir mayúsculas/minúsculas[span_5](start_span)[span_5](end_span)
    public List<Tarea> findByTituloContainingIgnoreCase(String texto) {
        return tareasRepositorio.findByTituloContainingIgnoreCase(texto);
    }

    // 2 y 7. Filtro por estado (pendientes / realizadas)[span_6](start_span)[span_6](end_span)[span_7](start_span)[span_7](end_span)
    public List<Tarea> findByRealizada(Boolean realizada) {
        return tareasRepositorio.findByRealizada(realizada);
    }

    public void update(Long idTarea, Tarea tareaActualizada) {
        Optional<Tarea> tareaExistente = tareasRepositorio.findById(idTarea);
        if (tareaExistente.isPresent()) {
            Tarea existente = tareaExistente.get();
            existente.setTitulo(tareaActualizada.getTitulo());
            existente.setDescripcion(tareaActualizada.getDescripcion());
            existente.setRealizada(tareaActualizada.getRealizada());
            tareasRepositorio.save(existente);
        }
    }
}
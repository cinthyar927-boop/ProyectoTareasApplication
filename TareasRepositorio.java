package com.ejemplos.ProyectoTareasApplication;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TareasRepositorio extends JpaRepository<Tarea, Long> {
	List<Tarea> findByTituloContainingIgnoreCase(String texto);
	List<Tarea> findByRealizada(Boolean realizada);
}
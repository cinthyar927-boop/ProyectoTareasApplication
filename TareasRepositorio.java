package com.ejemplos.ProyectoTareasApplication;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TareasRepositorio extends JpaRepository<Tarea, Long> {
}


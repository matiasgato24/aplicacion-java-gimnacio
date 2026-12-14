package com.mycompany.java.gimnacio.model;

import java.time.LocalDate;

// Membresía Premium: agrega sesiones con entrenador y clases grupales.
public class MembresiaMensual extends Membresia implements Evaluable {

    private int sesionesEntrenador;
    private boolean clasesGrupales;

    public MembresiaMensual(int idMembresia, String codigo,
            LocalDate fechaInicio, LocalDate fechaTermino,
            String estado, Socio socio,
            int sesionesEntrenador, boolean clasesGrupales) {

        super(idMembresia, codigo, fechaInicio,
                fechaTermino, estado, socio);

        this.sesionesEntrenador = sesionesEntrenador;
        this.clasesGrupales = clasesGrupales;
    }

    @Override
    public double calcularValorMensual() {
        return 30000 + (sesionesEntrenador * 5000);
    }

    @Override
    public void renovarMembresia() {
        setFechaInicio(getFechaTermino().plusDays(1));
        setFechaTermino(getFechaInicio().plusMonths(1).minusDays(1));
    }

    public int getSesionesEntrenador() {
        return sesionesEntrenador;
    }

    public void setSesionesEntrenador(int sesionesEntrenador) {
        this.sesionesEntrenador = sesionesEntrenador;
    }

    public boolean isClasesGrupales() {
        return clasesGrupales;
    }

    public void setClasesGrupales(boolean clasesGrupales) {
        this.clasesGrupales = clasesGrupales;
    }
}
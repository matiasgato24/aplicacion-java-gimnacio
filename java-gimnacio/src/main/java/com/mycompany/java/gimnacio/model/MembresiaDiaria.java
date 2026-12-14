package com.mycompany.java.gimnacio.model;

import java.time.LocalDate;

// Membresía Básica: hereda datos comunes y agrega franja y días por semana.
public class MembresiaDiaria extends Membresia implements Evaluable {

    private String franjaHoraria;
    private int diasSemana;

    public MembresiaDiaria(int idMembresia, String codigo,
            LocalDate fechaInicio, LocalDate fechaTermino,
            String estado, Socio socio,
            String franjaHoraria, int diasSemana) {

        super(idMembresia, codigo, fechaInicio,
                fechaTermino, estado, socio);

        this.franjaHoraria = franjaHoraria;
        this.diasSemana = diasSemana;
    }

    @Override
    public double calcularValorMensual() {
        return diasSemana == 3 ? 20000 : 18000;
    }

    @Override
    public void renovarMembresia() {
        setFechaInicio(getFechaTermino().plusDays(1));
        setFechaTermino(getFechaInicio().plusMonths(1).minusDays(1));
    }

    public String getFranjaHoraria() {
        return franjaHoraria;
    }

    public void setFranjaHoraria(String franjaHoraria) {
        this.franjaHoraria = franjaHoraria;
    }

    public int getDiasSemana() {
        return diasSemana;
    }

    public void setDiasSemana(int diasSemana) {
        this.diasSemana = diasSemana;
    }
}
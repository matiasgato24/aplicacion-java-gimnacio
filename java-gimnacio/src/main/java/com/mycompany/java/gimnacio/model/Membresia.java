/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.java.gimnacio.model;

import java.time.LocalDate;

// Clase base abstracta: reúne los datos comunes de cualquier membresía.
public abstract class Membresia {

    // Atributos comunes compartidos por las membresías Básica y Premium.
    private int idMembresia;
    private String codigo;
    private LocalDate fechaInicio;
    private LocalDate fechaTermino;
    private String estado;
    private Socio socio;

    public Membresia(int idMembresia, String codigo,
            LocalDate fechaInicio, LocalDate fechaTermino,
            String estado, Socio socio) {

        this.idMembresia = idMembresia;
        this.codigo = codigo;
        this.fechaInicio = fechaInicio;
        this.fechaTermino = fechaTermino;
        this.estado = estado;
        this.socio = socio;
    }

    // Cada subtipo debe implementar su propia fórmula de cobro.
    public abstract double calcularValorMensual();

    public int getIdMembresia() {
        return idMembresia;
    }

    public void setIdMembresia(int idMembresia) {
        this.idMembresia = idMembresia;
    }

    public String getCodigo() {
        return codigo;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaTermino() {
        return fechaTermino;
    }

    public void setFechaTermino(LocalDate fechaTermino) {
        this.fechaTermino = fechaTermino;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        this.socio = socio;
    }
}
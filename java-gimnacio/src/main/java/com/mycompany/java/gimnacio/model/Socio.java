/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.java.gimnacio.model;

// Representa a una persona inscrita en Activafit.
public class Socio {

    // idSocio es la clave interna generada por la base de datos.
    private int idSocio;
    private String codigoSocio;
    private String nombre;
    private String telefono;
    private String correo;

    // Constructor: recibe los datos necesarios para crear un socio.
    public Socio(int idSocio, String codigoSocio,
            String nombre, String telefono, String correo) {

        this.idSocio = idSocio;
        this.codigoSocio = codigoSocio;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
    }

    public int getIdSocio() {
        return idSocio;
    }

    public void setIdSocio(int idSocio) {
        this.idSocio = idSocio;
    }

    public String getCodigoSocio() {
        return codigoSocio;
    }

    public void setCodigoSocio(String codigoSocio) {
        this.codigoSocio = codigoSocio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String toString() {
        return nombre + " (" + codigoSocio + ")";
    }
}
package es.uah.oleum.model;

import java.io.Serializable;

/**
 * Persona que ha iniciado sesión. El login (C) guarda este objeto en la sesión con el nombre «usuario» y lo
 * leen la cabecera, las fichas, el carrito y los filtros. No lleva el hash de la contraseña a propósito: la
 * sesión no lo necesita, y lo que no se guarda no se puede filtrar.
 * Es Serializable porque Tomcat escribe las sesiones en disco al reiniciarse.
 */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ROL_CLIENTE = "cliente";
    public static final String ROL_ADMIN = "admin";

    private int id;
    private String nombre;
    private String email;
    private String rol;
    private String direccion;
    private String telefono;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public boolean isAdmin() {
        return ROL_ADMIN.equals(rol);
    }
}

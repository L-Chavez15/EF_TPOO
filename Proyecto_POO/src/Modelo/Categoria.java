/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author leoch
 */
public class Categoria 
{
    private Integer idCategoria;
    private String nombreCategoria;
    private String descripcion;

    public Categoria(Integer idCategoria, String nombreCategoria, String descripcion) {
        this.idCategoria = idCategoria;
        this.nombreCategoria = nombreCategoria;
        this.descripcion = descripcion;
    }

    public Integer getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Integer idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }

    public void setNombreCategoria(String nombreCategoria) {
        this.nombreCategoria = nombreCategoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public void mostrar() {
        System.out.println("===== CATEGORIA =====");
        System.out.println("ID: " + idCategoria);
        System.out.println("Nombre: " + nombreCategoria);
        System.out.println("Descripcion: " + descripcion);
    }
    @Override//sobrescribiendo un método
    public String toString()
    {
        return nombreCategoria;
    }
    
}

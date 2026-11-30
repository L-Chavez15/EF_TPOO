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
        setNombreCategoria(nombreCategoria);
        setDescripcion(descripcion);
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

    public void setNombreCategoria(String nombreCategoria) 
    {
        //VERIFICAMOS QUE NO SEA NULO NI VACIO.
        //IllegalArgumentException: idica que un metodo recibió un argumento invalido
         if (nombreCategoria == null || nombreCategoria.trim().isEmpty()) 
         {
             throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío");
         }
         nombreCategoria = nombreCategoria.trim();//Limpiamos espacios innecesarios 
         
        if (!nombreCategoria.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")) //si el texto no coincide con letras, salta el error
        {
            throw new IllegalArgumentException("El nombre solo debe contener letras");
        }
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

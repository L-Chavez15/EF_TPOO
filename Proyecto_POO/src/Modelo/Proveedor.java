/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author leoch
 */
public class Proveedor 
{
    private Integer idProveedor; 
    private String nombre;
    private String ruc;
    private String telefono;
    
    public Proveedor(Integer idProveedor, String nombre, String ruc, String telefono) 
    {
        this.idProveedor = idProveedor;
        this.nombre = nombre;
        this.ruc = ruc;
        this.telefono = telefono;
    }

    public Integer getIdProveedor() {
        return idProveedor;
    }

    public boolean setIdProveedor(Integer idProveedor)
   {
    if (idProveedor != null)
    {
        if (idProveedor > 0)
        {
            this.idProveedor = idProveedor;
            return true;
        }
    }

    System.out.println("ERROR: ID DEL PROVEEDOR INVALIDO");
    return false;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean setNombre(String nombre)
    {
    if (nombre != null)
    {
        if (nombre.trim().length() > 0)
        {
            this.nombre = nombre;
            return true;
        }
    }

    System.out.println("ERROR: NOMBRE DEL PROVEEDOR INVALIDO");
    return false;
    }

    public String getRuc() {
        return ruc;
    }

    public boolean setRuc(String ruc)
    {
    if (ruc != null)
    {
        if (ruc.matches("[0-9]{11}"))
        {
            this.ruc = ruc;
            return true;
        }
    }

    System.out.println("ERROR: EL RUC DEBE TENER 11 DIGITOS");
    return false;
    }

    public String getTelefono() {
        return telefono;
    }
    
    public boolean setTelefono(String telefono)
    {
    if (telefono != null)
    {
        if (telefono.matches("[0-9]{9}"))
        {
            this.telefono = telefono;
            return true;
        }
    }

    System.out.println("ERROR: EL TELEFONO DEBE TENER 9 DIGITOS");
    return false;
    }
    public void Mostrar ()
    {
        
    }
    
}

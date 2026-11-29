/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Cliente;
import java.util.ArrayList;

/**
 *
 * @author leoch
 */
public class ControladorCliente 
{
    private ArrayList<Cliente> lista_clientes = new ArrayList();

    public boolean agregar(Cliente cliente_nuevo)//Recibe un cliente y comprieba que no sea nulo
    {
        if (cliente_nuevo != null)
        {
            if (this.buscar(cliente_nuevo.getNroDoc()) == null)//verifica si ya exite un cliente con el mismo Documento
            {
                lista_clientes.add(cliente_nuevo);
                return true;
            }
            else
            {
                System.out.println("ERROR: EL CLIENTE YA ESTA REGISTRADO");
                return false;
            }
        }
        else
        {
            System.out.println("ERROR: CLIENTE NO VALIDO");
            return false;
        }
    }
    public Cliente buscar(String nroDoc)
    {
        for (Cliente c : lista_clientes)
        {
            if (c.getNroDoc().equals(nroDoc))
            {
                return c;
            }
        }

        return null;
    }
    public Cliente buscarPorId(int idCliente)
    {
        for (Cliente c : lista_clientes)//recorre todos los cliente almacenados
        {
            if (c.getIdCliente() == idCliente)// compara el registro que tenemos guardado con el que recibimos
            {
                return c;// devuelve el objeto cliente y termina el metodo
            }
        }

        return null;
    }
    //Recibe el ID que vamos a modificar y todos sus nuevos datos
    public boolean editar(int idCliente, String tipoDoc, String nroDoc,String nombre, String apellido_pa, String apellido_ma, String telefono)
    {
        Cliente cliente_editar = null;

        for (Cliente c : lista_clientes)
        {
            if (c.getIdCliente() == idCliente)
            {
                cliente_editar = c;
            }
        }

        if (cliente_editar != null)
        {
            //Recorremos nuevamente la lista para comprobar si el nuevo número de documento ya pertenece a otro
            for (Cliente c : lista_clientes)
            {
                if (c.getIdCliente() != idCliente)
                {
                    if (c.getNroDoc().equals(nroDoc))
                    {
                        System.out.println("ERROR: DOCUMENTO YA REGISTRADO");
                        return false;
                    }
                }
            }
            //IMPORTANTE: VALIDAR SETTER DE PERSONA
            Cliente cliente_nuevo = new Cliente(idCliente, tipoDoc, nroDoc,nombre, apellido_pa, apellido_ma, telefono);

            lista_clientes.set(lista_clientes.indexOf(cliente_editar), cliente_nuevo);

            return true;
        }

        return false;
    }
    public boolean eliminar(int idCliente)
    {
        Cliente cliente_eliminar = null;//Creamos variable donde almacenará el cliente que queremeos eliminar

        for (Cliente c : lista_clientes)//Recorremos todos los clientes registrados y comparamos IDs
        {
            if (c.getIdCliente() == idCliente)
            {
                cliente_eliminar = c;
            }
        }

        if (cliente_eliminar != null)
        {
            lista_clientes.remove(cliente_eliminar);
            return true;
        }

        return false;
    }
    public ArrayList<Cliente> obtenerTodos()
    {
        return new ArrayList<Cliente>(lista_clientes);//DEVUELVE TODOS LOS CLIENTES REGISTRADOS
    }
    public void listar()
    {
        for (Cliente c : lista_clientes)
        {
            c.verDatos();
        }
    }
}

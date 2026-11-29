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
        if (cliente_nuevo.getTipoDoc() != null
                && cliente_nuevo.getNroDoc() != null
                && cliente_nuevo.getNombre() != null
                && cliente_nuevo.getApellido_pa() != null
                && cliente_nuevo.getApellido_ma() != null
                && cliente_nuevo.getTelefono() != null)
        {
            for (Cliente c : lista_clientes)//recorre toda la lista
            {
                if (c.getNroDoc().equals(cliente_nuevo.getNroDoc())
                        || c.getTelefono().equals(cliente_nuevo.getTelefono()))
                {
                    return false;
                }
            }

            lista_clientes.add(cliente_nuevo);
            return true;
        }
        else
        {
            return false;
        }
    }
    else
    {
        return false;
    }
    }
    public Cliente buscar(String nroDoc)
        {
        if (nroDoc != null)
        {
            nroDoc = nroDoc.trim();

            for (Cliente c : lista_clientes)
            {
                if (c.getNroDoc().equals(nroDoc))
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
        if (nroDoc != null)
        {
            nroDoc = nroDoc.trim();
        }

        if (telefono != null)
        {
            telefono = telefono.trim();
        }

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
            for (Cliente c : lista_clientes)
            {
                if (c.getIdCliente() != idCliente)
                {
                    if (c.getNroDoc().equals(nroDoc)
                            || c.getTelefono().equals(telefono))
                    {
                        return false;
                    }
                }
            }

            Cliente cliente_nuevo = new Cliente(idCliente, tipoDoc, nroDoc,
                    nombre, apellido_pa, apellido_ma, telefono);

            if (cliente_nuevo.getTipoDoc() != null
                    && cliente_nuevo.getNroDoc() != null
                    && cliente_nuevo.getNombre() != null
                    && cliente_nuevo.getApellido_pa() != null
                    && cliente_nuevo.getApellido_ma() != null
                    && cliente_nuevo.getTelefono() != null)
            {
                lista_clientes.set(lista_clientes.indexOf(cliente_editar), cliente_nuevo);
                return true;
            }
            else
            {
                return false;
            }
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

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Persona;
import Modelo.Empleado;
import java.util.ArrayList;

/**
 *
 * @author leoch
 */
public class ControladorPersona 
{
     private ArrayList<Persona> lista_personas = new ArrayList();

    public boolean agregar(Persona persona_nueva)
    {
        if (persona_nueva != null)
        {
            if (this.buscar(persona_nueva.getNroDoc()) == null)
            {
                lista_personas.add(persona_nueva);
                return true;
            }
            else
            {
                System.out.println("ERROR: EL DOCUMENTO YA ESTA REGISTRADO");
                return false;
            }
        }
        else
        {
            System.out.println("ERROR: PERSONA NO VALIDA");
            return false;
        }
    }

    public Persona buscar(String dni)
    {
        for (Persona p : lista_personas)
        {
            if (p.getNroDoc().equals(dni))
            {
                return p;
            }
        }
        return null;
    }
    public Empleado validarEmpleado(String usuario, String contrasena)
    {
        for (Persona p : lista_personas)//recorre todas las personas registradas
        {
            if (p instanceof Empleado)//solo revisa a los empleados
            {
                Empleado e = (Empleado) p;

                if (e.getUsuario().equals(usuario) && e.getContrasena().equals(contrasena))
                {
                    return e;//usuario y contraseña correctos
                }
            }
        }
        return null;//no se encontró
    }


    // Se utiliza para mostrar los registros en las tablas de la vista.
    public ArrayList<Persona> obtenerTodos()
    {
        return new ArrayList<Persona>(lista_personas);
    }

    public void listar()
    {
        if (lista_personas.isEmpty())
        {
            System.out.println("NO HAY PERSONAS REGISTRADAS");
        }
        else
        {
            for (Persona p : lista_personas)
            {
                p.verDatos();
                System.out.println("--------------------------");
            }
        }
    }
    
}

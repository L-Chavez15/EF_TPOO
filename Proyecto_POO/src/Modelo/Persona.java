/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author leoch
 */
public abstract class Persona 
{
    private String tipoDoc;
    private String nroDoc;
    private String Nombre;
    private String Apellido_pa;
    private String Apellido_ma;
    private String Telefono;

    public Persona() {
    }

    public Persona(String tipoDoc, String nroDoc, String Nombre, String Apellido_pa,
        String Apellido_ma, String Telefono)
    {
        //actualiza los setters
        this.setTipoDoc(tipoDoc);
        this.setNroDoc(nroDoc);
        this.setNombre(Nombre);
        this.setApellido_pa(Apellido_pa);
        this.setApellido_ma(Apellido_ma);
        this.setTelefono(Telefono);
    }

    public String getTipoDoc() 
    {
        return tipoDoc;
    }

    public boolean setTipoDoc(String tipoDoc) 
    {
         if (tipoDoc != null)//Verifica que el valor recibido no sea null
        {
            tipoDoc = tipoDoc.trim();//trim() elimina los espacios en blanco que se encuentran al principio y al final de la cadena

            if (tipoDoc.equalsIgnoreCase("DNI") || tipoDoc.equalsIgnoreCase("CE"))
            {
                this.tipoDoc = tipoDoc.toUpperCase();//guarda el tipo de documento
                return true;
            }
            else
            {
                return false;//se ejecuta cuando el tipo de documento no es DNI ni CE
            }
        }
        else
        {
            return false;
        }
    }

    public String getNroDoc() {
        return nroDoc;
    }

    public boolean setNroDoc(String nroDoc) 
    {
        if (nroDoc != null && this.tipoDoc != null)//verifica si hay valores
        {
            nroDoc = nroDoc.trim();

            if (this.tipoDoc.equals("DNI") && nroDoc.matches("[0-9]{8}"))//verifica que sea DNI Y Comprueba que el número de documento tenga exactamente 8 dígitos
            {
                this.nroDoc = nroDoc;
                return true;
            }
            else if (this.tipoDoc.equals("CE") && nroDoc.matches("[0-9]{9,12}"))//verifica que sea DNI Y Comprueba que el número de documento tenga exactamente 12 dígitos
            {
                this.nroDoc = nroDoc;
                return true;
            }
            else
            {
                System.out.println("ERROR: NUMERO DE DOCUMENTO INVALIDO");
                return false;
            }
        }
        else
        {
            System.out.println("ERROR: DOCUMENTO O TIPO DE DOCUMENTO NO VALIDO");
            return false;
        }
    }

    public String getNombre() {
        return Nombre;
    }

    public boolean setNombre(String Nombre) 
    {
        if (Nombre != null)
        {
            Nombre = Nombre.trim();

            if (!Nombre.isEmpty() && Nombre.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ]+(\\s+[a-zA-ZáéíóúÁÉÍÓÚñÑ]+)*"))
            {
                this.Nombre = Nombre;
                return true;
            }
            else
            {
                System.out.println("ERROR: NOMBRE INVALIDO");
                return false;
            }
        }
        else
        {
            System.out.println("ERROR: NOMBRE NO VALIDO");
            return false;
        }
    }

    public String getApellido_pa() {
        return Apellido_pa;
    }

    public boolean setApellido_pa(String Apellido_pa) 
    {
        if (Apellido_pa != null)
        {
            Apellido_pa = Apellido_pa.trim();

            if (!Apellido_pa.isEmpty() && Apellido_pa.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ]+(\\s+[a-zA-ZáéíóúÁÉÍÓÚñÑ]+)*"))
            {
                this.Apellido_pa = Apellido_pa;
                return true;
            }
            else
            {
                System.out.println("ERROR: APELLIDO PATERNO INVALIDO");
                return false;
            }
        }
        else
        {
            System.out.println("ERROR: APELLIDO PATERNO NO VALIDO");
            return false;
        }
    }

    public String getApellido_ma() {
        return Apellido_ma;
    }

    public boolean setApellido_ma(String Apellido_ma) 
    {
        if (Apellido_ma != null)
        {
            Apellido_ma = Apellido_ma.trim();

            if (!Apellido_ma.isEmpty() && Apellido_ma.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ]+(\\s+[a-zA-ZáéíóúÁÉÍÓÚñÑ]+)*"))
            {
                this.Apellido_ma = Apellido_ma;
                return true;
            }
            else
            {
                System.out.println("ERROR: APELLIDO MATERNO INVALIDO");
                return false;
            }
        }
        else
        {
            System.out.println("ERROR: APELLIDO MATERNO NO VALIDO");
            return false;
        }
    }

    public String getTelefono() {
        return Telefono;
    }

    public boolean setTelefono(String Telefono) 
    {
        if (Telefono != null)
        {
            Telefono = Telefono.trim();

            if (Telefono.matches("[0-9]{9}"))
            {
                this.Telefono = Telefono;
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
    
    public abstract void  verDatos();
}

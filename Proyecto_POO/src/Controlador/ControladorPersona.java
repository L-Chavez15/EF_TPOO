/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;
 
import Modelo.Conexion;
import Modelo.Empleado;
import Modelo.Persona;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
 
public class ControladorPersona

{

    public boolean agregar(Empleado empleado_nuevo)

    {
        try

        {
            Connection con = new Conexion().conectarMysql();

            PreparedStatement sql = con.prepareStatement("insert into empleado " +

                    "(usuario, contrasena, sueldo, tipo_doc, nro_doc, nombre, Apellido_pa, Apellido_ma, telefono) " +

                    "values (?, ?, ?, ?, ?, ?, ?, ?, ?);");//aquí sí se envía el usuario: es la clave

            sql.setString(1, empleado_nuevo.getUsuario());
            sql.setString(2, empleado_nuevo.getContrasena());
            sql.setDouble(3, empleado_nuevo.getSueldo());
            sql.setString(4, empleado_nuevo.getTipoDoc());
            sql.setString(5, empleado_nuevo.getNroDoc());
            sql.setString(6, empleado_nuevo.getNombre());
            sql.setString(7, empleado_nuevo.getApellido_pa());
            sql.setString(8, empleado_nuevo.getApellido_ma());
            sql.setString(9, empleado_nuevo.getTelefono());
            int res = sql.executeUpdate();
            con.close();
            if (res > 0)
            {
                return true;
            }
        }

        catch (SQLException e)//usuario o documento repetido

        {

            System.out.println(e.getMessage());

        }

        return false;

    }
 
    public Persona buscar(String nroDoc)//lo usa Ventas para buscar al empleado por documento

    {

        Persona persona = null;

        try

        {

            Connection con = new Conexion().conectarMysql();

            PreparedStatement sql = con.prepareStatement("select * from empleado " +

                    "where nro_doc=?;");

            sql.setString(1, nroDoc);

            ResultSet rs = sql.executeQuery();

            if (rs.next())

            {

                persona = crearEmpleado(rs);

            }

            con.close();

        }

        catch (SQLException e)

        {

            System.out.println(e.getMessage());

        }

        return persona;

    }
    
        public Empleado buscarPorUsuario(String usuario)//lo usa el historial de ventas

    {

        Empleado empleado = null;

        try

        {

            Connection con = new Conexion().conectarMysql();

            PreparedStatement sql = con.prepareStatement("select * from empleado " +

                    "where usuario=?;");

            sql.setString(1, usuario);

            ResultSet rs = sql.executeQuery();

            if (rs.next())

            {

                empleado = crearEmpleado(rs);

            }

            con.close();

        }

        catch (SQLException e)

        {

            System.out.println(e.getMessage());

        }

        return empleado;

    }
 
 
    public Empleado validarEmpleado(String usuario, String contrasena)//lo usa el Login
    {
        Empleado empleado = null;
        try
        {
            Connection con = new Conexion().conectarMysql();
            PreparedStatement sql = con.prepareStatement("select * from empleado " +
                    "where usuario=? and contrasena=?;");
            sql.setString(1, usuario);
            sql.setString(2, contrasena);
            ResultSet rs = sql.executeQuery();
            if (rs.next())//si encontró una fila, el usuario y la contraseña son correctos
            {
                empleado = crearEmpleado(rs);
            }
            con.close();
        }
        catch (SQLException e)
        {

            System.out.println(e.getMessage());
        }
        return empleado;
    }
    
    public boolean eliminar(String usuario)
    {
        try
        {
            Connection con = new Conexion().conectarMysql();
            PreparedStatement sql = con.prepareStatement("delete from empleado " +"where usuario=?;");

            sql.setString(1, usuario);

            int res = sql.executeUpdate();

            con.close();

            if (res > 0)

            {

                return true;

            }

        }

        catch (SQLException e)

        {

            System.out.println(e.getMessage());

        }

        return false;

    }
 
    public ArrayList<Persona> obtenerTodos()//devuelve Persona para que el instanceof de la vista siga funcionando

    {

        ArrayList<Persona> lista_personas = new ArrayList<>();

        try

        {

            Connection con = new Conexion().conectarMysql();

            PreparedStatement sql = con.prepareStatement("select * from empleado " +

                    "order by nombre;");

            ResultSet rs = sql.executeQuery();

            while (rs.next())

            {

                lista_personas.add(crearEmpleado(rs));

            }

            con.close();

        }

        catch (SQLException e)

        {

            System.out.println(e.getMessage());

        }

        return lista_personas;

    }
 
    public void listar()

    {

        for (Persona p : obtenerTodos())

        {

            System.out.println(p);

        }

    }
 
    private Empleado crearEmpleado(ResultSet rs) throws SQLException//arma un Empleado con la fila actual

    {

        Empleado empleado = new Empleado(rs.getString("usuario"), rs.getString("contrasena"), rs.getDouble("sueldo"),

                rs.getString("nombre"), rs.getString("apellido_pa"), rs.getString("apellido_ma"),

                rs.getString("tipo_doc"), rs.getString("nro_doc"), rs.getString("telefono"));

        return empleado;

    }

}
 
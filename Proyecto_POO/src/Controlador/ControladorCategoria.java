/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Categoria;
import Modelo.Producto;
import Modelo.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 *
 * @author leoch
 */
public class ControladorCategoria
{
 //Ya no se usa ArrayList para guardar: ahora todo se guarda en la tabla categoria de MySQL
 
    public boolean agregar(Categoria categoria_nueva)
    {
        if (categoria_nueva != null)//verifica que los datos existan
        {
            if (this.buscar(categoria_nueva.getNombreCategoria()) == null)//verifica que no exista otra con el mismo nombre
            {
                try
                {
                    Connection con = new Conexion().conectarMysql();//primero agregamos el objeto "con"de tipo Connection que nos permite acceder a la base de datos
                    PreparedStatement sql = con.prepareStatement("insert into categoria " +
                            "(nombre_categoria, descripcion) " +
                            "values (?, ?);");//?= espacios vacios que llenaremos
                    sql.setString(1, categoria_nueva.getNombreCategoria());
                    sql.setString(2, categoria_nueva.getDescripcion());
 
                    int res = sql.executeUpdate();//manda la consulta a la base de datos, Se inserta a la base de datos
                                                  //devuelve el numero de lineas afectadas
                    con.close();//cierra la conexión
 
                    if (res == 1)//¿se inserto una fila?
                    {
                        return true;//devuelve true si todo sale bien
                    }
                }
                catch (SQLException e)//si la conexion con la BD falla
                {
                    System.out.println(e.getMessage());//explica que salió mal
                }
                return false;//avisa al metodo que categoria NO se guardo
            }
            else
            {
                System.out.println("ERROR: CATEGORIA YA REGISTRADA");
                return false;
            }
        }
        else
        {
            System.out.println("ERROR: CATEGORIA NO VALIDA");
            return false;
        }
    }
 
    public boolean editar(Integer idCategoria, String nombreNuevo, String descripcionNueva)
    {
        if (nombreNuevo != null && !nombreNuevo.trim().isEmpty())//verifica que el nombre sea valido
        {
            //verifica que el nuevo nombre no lo tenga OTRA categoría
            Categoria otra = this.buscar(nombreNuevo);//Busca en la BD si existe una categoria con ese nombre buscado
            if (otra != null && !otra.getIdCategoria().equals(idCategoria))//evitamos duplicidad
            {
                System.out.println("ERROR: CATEGORIA YA REGISTRADA");
                return false;
            }
            try
            {
                Connection con = new Conexion().conectarMysql();
                PreparedStatement sql = con.prepareStatement("update categoria set " +
                        " nombre_categoria=?, descripcion=?" +
                        " where id_categoria=?;");
                sql.setString(1, nombreNuevo);
                sql.setString(2, descripcionNueva);
                sql.setInt(3, idCategoria);//es el id por el cual buscas el registro y asi lo modificas
 
                int res = sql.executeUpdate();
                con.close();
 
                if (res == 1)
                {
                    return true;
                }
            }
            catch (SQLException e)
            {
                System.out.println(e.getMessage());
            }
        }
        return false;
    }
 
    public boolean eliminar(Integer idCategoria, ArrayList<Producto> lista_productos)
    {
        //verifica que ningún producto use esta categoría
        for (Producto p : lista_productos)
        {
            if (p.getCategoria() != null && p.getCategoria().getIdCategoria().equals(idCategoria))
            {
                System.out.println("ERROR: LA CATEGORIA TIENE PRODUCTOS REGISTRADOS");
                return false;
            }
        }
 
        try
        {
            Connection con = new Conexion().conectarMysql();//crea un objeto condicion de tipo con, y generamos la conexion BD
            PreparedStatement sql = con.prepareStatement("delete from categoria " +
                    " where id_categoria=?;");
            sql.setInt(1, idCategoria);//estructura de la consulta, los signos de pregunta sirve para insertar un dato que nosotros colocaremos
 
            int res = sql.executeUpdate();
            con.close();
 
            if (res > 0)//mayor a 0: al menos 1 registro eliminado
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
 
    public Categoria buscar(String nombre)
    {
        Categoria categoria = null;
        try
        {
            Connection con = new Conexion().conectarMysql();
            PreparedStatement sql = con.prepareStatement("select * from categoria " +
                    " where nombre_categoria=?;");
            sql.setString(1, nombre);
 
            ResultSet rs = sql.executeQuery();//executeQuery se usa para consultas SELECT
 
            if (rs.next())//si encontró un registro
            {
                categoria = new Categoria(rs.getInt("id_categoria"), rs.getString("nombre_categoria"), rs.getString("descripcion"));
            }
            con.close();
        }
        catch (SQLException e)
        {
            System.out.println(e.getMessage());
        }
        return categoria;//devuelve null si no la encontró
    }
 
    public Categoria buscarPorId(Integer idCategoria)
    {
        Categoria categoria = null;
        try
        {
            Connection con = new Conexion().conectarMysql();
            PreparedStatement sql = con.prepareStatement("select * from categoria " +
                    " where id_categoria=?;");
            sql.setInt(1, idCategoria);
 
            ResultSet rs = sql.executeQuery();
 
            if (rs.next())
            {
                categoria = new Categoria(rs.getInt("id_categoria"), rs.getString("nombre_categoria"), rs.getString("descripcion"));
            }
            con.close();
        }
        catch (SQLException e)
        {
            System.out.println(e.getMessage());
        }
        return categoria;
    }
 
    // Se utiliza para mostrar los registros en las tablas de la vista.
    public ArrayList<Categoria> obtenerTodos()
    {
        ArrayList<Categoria> lista = new ArrayList<Categoria>();
        try
        {
            Connection con = new Conexion().conectarMysql();
            PreparedStatement sql = con.prepareStatement("select * from categoria order by id_categoria;");
 
            ResultSet rs = sql.executeQuery();
 
            while (rs.next())//recorre cada fila que devolvió la consulta
            {
                lista.add(new Categoria(rs.getInt("id_categoria"), rs.getString("nombre_categoria"), rs.getString("descripcion")));
            }
            con.close();
        }
        catch (SQLException e)
        {
            System.out.println(e.getMessage());
        }
        return lista;
    }
 
    public void listar()
    {
        System.out.println("::::::::LISTA DE CATEGORIAS::::::::");
        for (Categoria c : this.obtenerTodos())
        {
            c.mostrar();
            System.out.println("----------------------------");
        }
    }
}
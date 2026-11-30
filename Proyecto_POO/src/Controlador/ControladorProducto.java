/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;
 
import Modelo.Categoria;
import Modelo.Conexion;
import Modelo.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
 
public class ControladorProducto
{
    public boolean agregar(Producto producto_nuevo)
    {
        if (producto_nuevo == null || !producto_nuevo.validarDatos()) 
        {
        return false;
           }

        try
        {
            Connection con = new Conexion().conectarMysql();
            PreparedStatement sql = con.prepareStatement("insert into producto " +
                    "(nombre, talla, color, precio, stock, id_categoria) " +
                    "values (?, ?, ?, ?, ?, ?);");//el id no se envía: lo genera MySQL (AUTO_INCREMENT)
            sql.setString(1, producto_nuevo.getNombre());
            sql.setString(2, producto_nuevo.getTalla());
            sql.setString(3, producto_nuevo.getColor());
            sql.setDouble(4, producto_nuevo.getPrecio());
            sql.setInt(5, producto_nuevo.getStock());
            if (producto_nuevo.getCategoria() != null)
            {
                sql.setInt(6, producto_nuevo.getCategoria().getIdCategoria());
            }
            else
            {
                sql.setNull(6, java.sql.Types.INTEGER);//producto sin categoría
            }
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
 
    public Producto buscar(int idProducto)
    {
        Producto producto = null;
        try
        {
            Connection con = new Conexion().conectarMysql();
            PreparedStatement sql = con.prepareStatement("select p.*, c.nombre_categoria, c.descripcion " +
                    "from producto p left join categoria c on p.id_categoria = c.id_categoria " +
                    "where p.id_producto=?;");//trae el producto junto con su categoría
            sql.setInt(1, idProducto);
            ResultSet rs = sql.executeQuery();
            if (rs.next())
            {
                producto = crearProducto(rs);
            }
            con.close();
        }
        catch (SQLException e)
        {
            System.out.println(e.getMessage());
        }
        return producto;
    }
 
    public boolean editar(Integer idProducto, String nombre, String talla, String color, double precio, Integer stock, Categoria categoria)
    {
        Producto producto_editar = buscar(idProducto);
        if (producto_editar == null)
        {
            return false;
        }
        if (!producto_editar.setNombre(nombre)|| !producto_editar.setTalla(talla)|| !producto_editar.setColor(color)|| !producto_editar.setPrecio(precio)
        || !producto_editar.setStock(stock)
        || !producto_editar.setCategoria(categoria)) 
        {
            return false;
        }
        try
        {
            Connection con = new Conexion().conectarMysql();
            PreparedStatement sql = con.prepareStatement("update producto set " +
                    "nombre=?, talla=?, color=?, precio=?, stock=?, id_categoria=? " +
                    "where id_producto=?;");
            sql.setString(1, producto_editar.getNombre());
            sql.setString(2, producto_editar.getTalla());
            sql.setString(3, producto_editar.getColor());
            sql.setDouble(4, producto_editar.getPrecio());
            sql.setInt(5, producto_editar.getStock());
            if (producto_editar.getCategoria() != null)
            {
                sql.setInt(6, producto_editar.getCategoria().getIdCategoria());
            }
            else
            {
                sql.setNull(6, java.sql.Types.INTEGER);
            }
            sql.setInt(7, idProducto);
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
 
    public boolean eliminar(Integer idProducto)
    {
        try
        {
            Connection con = new Conexion().conectarMysql();
            PreparedStatement sql = con.prepareStatement("delete from producto " +
                    "where id_producto=?;");
            sql.setInt(1, idProducto);
            int res = sql.executeUpdate();
            con.close();
            if (res > 0)
            {
                return true;
            }
        }
        catch (SQLException e)//si el producto tiene ventas, MySQL no deja borrarlo (RESTRICT)
        {
            System.out.println(e.getMessage());
        }
        return false;
    }
 
    public boolean existeProducto(String nombre, String talla, String color)
    {
        boolean existe = false;
        try
        {
            Connection con = new Conexion().conectarMysql();
            PreparedStatement sql = con.prepareStatement("select * from producto " +
                    "where nombre=? and talla=? and color=?;");
            sql.setString(1, nombre);
            sql.setString(2, talla);
            sql.setString(3, color);
            ResultSet rs = sql.executeQuery();
            if (rs.next())//si encontró una fila, ya existe
            {
                existe = true;
            }
            con.close();
        }
        catch (SQLException e)
        {
            System.out.println(e.getMessage());
        }
        return existe;
    }
 
    public ArrayList<Producto> obtenerTodos()
    {
        ArrayList<Producto> lista_productos = new ArrayList<>();
        try
        {
            Connection con = new Conexion().conectarMysql();
            PreparedStatement sql = con.prepareStatement("select p.*, c.nombre_categoria, c.descripcion " +
                    "from producto p left join categoria c on p.id_categoria = c.id_categoria " +
                    "order by p.id_producto;");
            ResultSet rs = sql.executeQuery();
            while (rs.next())//recorre fila por fila
            {
                lista_productos.add(crearProducto(rs));
            }
            con.close();
        }
        catch (SQLException e)
        {
            System.out.println(e.getMessage());
        }
        return lista_productos;
    }
 
    public void listar()
    {
        for (Producto p : obtenerTodos())
        {
            System.out.println(p);
        }
    }
 
    private Producto crearProducto(ResultSet rs) throws SQLException//arma un Producto con la fila actual
    {
        Categoria categoria = null;
        int idCategoria = rs.getInt("id_categoria");
        if (!rs.wasNull())//si el producto sí tiene categoría
        {
            categoria = new Categoria(idCategoria, rs.getString("nombre_categoria"), rs.getString("descripcion"));
        }
        Producto producto = new Producto(rs.getInt("id_producto"), rs.getString("nombre"), rs.getString("talla"),
                rs.getString("color"), rs.getDouble("precio"), rs.getInt("stock"), categoria);
        return producto;
    }
}
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;
 
import Modelo.Cliente;
import Modelo.Conexion;
import Modelo.DetalleVenta;
import Modelo.Empleado;
import Modelo.FormaPago;
import Modelo.Producto;
import Modelo.Venta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
 
/**
*
* @author leoch
*/
public class ControladorVenta
{
    public boolean agregar(Venta venta_nueva)
    {
        if (venta_nueva != null)
        {
            try
            {
                Connection con = new Conexion().conectarMysql();
 
                //1. guarda la venta (el id no se envía: lo genera MySQL)
                PreparedStatement sql = con.prepareStatement("insert into venta " +
                        "(fecha, total, id_cliente, usuario_empleado, fecha_pago, monto_pago, metodo_pago) " +
                        "values (?, ?, ?, ?, ?, ?, ?);", Statement.RETURN_GENERATED_KEYS);//pide que devuelva el id generado
                sql.setDate(1, java.sql.Date.valueOf(venta_nueva.getFecha()));//convierte LocalDate a fecha de MySQL
                sql.setDouble(2, venta_nueva.calcularTotal());
                sql.setInt(3, venta_nueva.getCliente().getIdCliente());
                sql.setString(4, venta_nueva.getEmpleado().getUsuario());
                sql.setDate(5, java.sql.Date.valueOf(venta_nueva.getFormaPago().getFechaPago()));
                sql.setDouble(6, venta_nueva.getFormaPago().getMontoPago());
                sql.setString(7, venta_nueva.getFormaPago().getMetodoPago());
                int res = sql.executeUpdate();
 
                if (res > 0)
                {
                    //2. obtiene el id que MySQL le dio a la venta
                    ResultSet rsId = sql.getGeneratedKeys();
                    if (rsId.next())
                    {
                        venta_nueva.setIdVenta(rsId.getInt(1));
                    }
 
                    //3. guarda cada detalle y descuenta el stock
                    for (DetalleVenta dv : venta_nueva.getLista_detalleVenta())
                    {
                        PreparedStatement sqlDetalle = con.prepareStatement("insert into detalle_venta " +
                                "(id_venta, id_producto, cantidad, precio) " +
                                "values (?, ?, ?, ?);");
                        sqlDetalle.setInt(1, venta_nueva.getIdVenta());
                        sqlDetalle.setInt(2, dv.getProducto().getIdProducto());
                        sqlDetalle.setInt(3, dv.getCantidad());
                        sqlDetalle.setDouble(4, dv.getPrecio());
                        sqlDetalle.executeUpdate();
 
                        PreparedStatement sqlStock = con.prepareStatement("update producto " +
                                "set stock = stock - ? where id_producto=?;");//resta lo vendido al stock actual
                        sqlStock.setInt(1, dv.getCantidad());
                        sqlStock.setInt(2, dv.getProducto().getIdProducto());
                        sqlStock.executeUpdate();
                    }
                    con.close();
                    return true;
                }
                con.close();
            }
            catch (SQLException e)
            {
                System.out.println(e.getMessage());
            }
        }
        else
        {
            System.out.println("ERROR: VENTA NO VALIDA");
        }
        return false;
    }
 
    public Venta buscar(int idVenta)
    {
        Venta venta = null;
        try
        {
            Connection con = new Conexion().conectarMysql();
            PreparedStatement sql = con.prepareStatement("select * from venta " +
                    "where id_venta=?;");
            sql.setInt(1, idVenta);
            ResultSet rs = sql.executeQuery();
            if (rs.next())
            {
                venta = crearVenta(rs);
            }
            con.close();
        }
        catch (SQLException e)
        {
            System.out.println(e.getMessage());
        }
        return venta;
    }
 
    // Se utiliza para mostrar los registros en las tablas de la vista.
    public ArrayList<Venta> obtenerTodos()
    {
        ArrayList<Venta> lista_ventas = new ArrayList<>();
        try
        {
            Connection con = new Conexion().conectarMysql();
            PreparedStatement sql = con.prepareStatement("select * from venta " +
                    "order by id_venta;");
            ResultSet rs = sql.executeQuery();
            while (rs.next())
            {
                lista_ventas.add(crearVenta(rs));
            }
            con.close();
        }
        catch (SQLException e)
        {
            System.out.println(e.getMessage());
        }
        return lista_ventas;
    }
 
    public void listar()
    {
        System.out.println("::::::::LISTA DE VENTAS::::::::");
        for (Venta v : obtenerTodos())
        {
            v.mostrar();
            System.out.println("----------------------------");
        }
    }
 
    private Venta crearVenta(ResultSet rs) throws SQLException//arma una Venta con la fila actual
    {
        int idVenta = rs.getInt("id_venta");
        LocalDate fecha = rs.getDate("fecha").toLocalDate();//convierte la fecha de MySQL a LocalDate
        double total = rs.getDouble("total");
 
        //el cliente y el empleado se buscan con sus propios controladores
        Cliente cliente = new ControladorCliente().buscarPorId(rs.getInt("id_cliente"));//puede ser null si lo borraron
        Empleado empleado = new ControladorPersona().buscarPorUsuario(rs.getString("usuario_empleado"));
 
        FormaPago formaPago = null;
        if (rs.getDate("fecha_pago") != null)
        {
            formaPago = new FormaPago(rs.getDate("fecha_pago").toLocalDate(), rs.getDouble("monto_pago"), rs.getString("metodo_pago"));
        }
 
        Venta venta = new Venta(idVenta, fecha, total, cliente, empleado, formaPago, obtenerDetalles(idVenta));
        venta.setTotal(total);//el constructor pone el total en 0, por eso se asigna aquí
        return venta;
    }
 
    private ArrayList<DetalleVenta> obtenerDetalles(int idVenta)//trae los productos de una venta
    {
        ArrayList<DetalleVenta> lista_detalles = new ArrayList<>();
        ControladorProducto controladorProducto = new ControladorProducto();
        try
        {
            Connection con = new Conexion().conectarMysql();
            PreparedStatement sql = con.prepareStatement("select * from detalle_venta " +
                    "where id_venta=?;");
            sql.setInt(1, idVenta);
            ResultSet rs = sql.executeQuery();
            while (rs.next())
            {
                Producto producto = controladorProducto.buscar(rs.getInt("id_producto"));
                lista_detalles.add(new DetalleVenta(rs.getInt("cantidad"), rs.getDouble("precio"), producto));
            }
            con.close();
        }
        catch (SQLException e)
        {
            System.out.println(e.getMessage());
        }
        return lista_detalles;
    }
}

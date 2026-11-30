/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
    package Controlador;

    import Modelo.Cliente;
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
    public class ControladorCliente
    {
        //Ya no se usa ArrayList para guardar: ahora todo se guarda en la tabla cliente de MySQL

        public boolean agregar(Cliente cliente_nuevo)//Recibe un cliente y comprueba que no sea nulo
        {
            if (cliente_nuevo != null)
            {
                if (this.buscar(cliente_nuevo.getNroDoc()) == null)//verifica si ya existe un cliente con el mismo documento
                {
                    try
                    {
                        Connection con = new Conexion().conectarMysql();
                        PreparedStatement sql = con.prepareStatement("insert into cliente " +
                                "( tipo_doc, nro_doc, nombre, apellido_pa, apellido_ma, telefono) " +
                                "values ( ?, ?, ?, ?, ?, ?);");
                        sql.setString(1, cliente_nuevo.getTipoDoc());
                        sql.setString(2, cliente_nuevo.getNroDoc());
                        sql.setString(3, cliente_nuevo.getNombre());
                        sql.setString(4, cliente_nuevo.getApellido_pa());
                        sql.setString(5, cliente_nuevo.getApellido_ma());
                        sql.setString(6, cliente_nuevo.getTelefono());

                        int res = sql.executeUpdate();//manda la consulta a la base de datos
                        con.close();//cierra la conexión

                        if (res == 1)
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
            Cliente cliente = null;
            try
            {
                Connection con = new Conexion().conectarMysql();
                PreparedStatement sql = con.prepareStatement("select * from cliente " +
                        " where nro_doc=?;");
                sql.setString(1, nroDoc);

                ResultSet rs = sql.executeQuery();//executeQuery se usa para consultas SELECT

                if (rs.next())//si encontró un registro
                {
                    cliente = this.crearCliente(rs);
                }
                con.close();
            }
            catch (SQLException e)
            {
                System.out.println(e.getMessage());
            }
            return cliente;//devuelve null si no lo encontró
        }

        public Cliente buscarPorId(int idCliente)
        {
            Cliente cliente = null;
            try
            {
                Connection con = new Conexion().conectarMysql();
                PreparedStatement sql = con.prepareStatement("select * from cliente " +
                        " where id_cliente=?;");
                sql.setInt(1, idCliente);

                ResultSet rs = sql.executeQuery();

                if (rs.next())
                {
                    cliente = this.crearCliente(rs);
                }
                con.close();
            }
            catch (SQLException e)
            {
                System.out.println(e.getMessage());
            }
            return cliente;
        }

        //Recibe el ID que vamos a modificar y todos sus nuevos datos
        public boolean editar(int idCliente, String tipoDoc, String nroDoc, String nombre, String apellido_pa, String apellido_ma, String telefono)
        {
            //verifica que el nuevo documento no lo tenga OTRO cliente
            Cliente otro = this.buscar(nroDoc);
            if (otro != null && otro.getIdCliente() != idCliente)
            {
                System.out.println("ERROR: DOCUMENTO YA REGISTRADO");
                return false;
            }

            try
            {
                Connection con = new Conexion().conectarMysql();
                PreparedStatement sql = con.prepareStatement("update cliente set " +
                        " tipo_doc=?, nro_doc=?, nombre=?, apellido_pa=?, apellido_ma=?, telefono=?" +
                        " where id_cliente=?;");
                sql.setString(1, tipoDoc);
                sql.setString(2, nroDoc);
                sql.setString(3, nombre);
                sql.setString(4, apellido_pa);
                sql.setString(5, apellido_ma);
                sql.setString(6, telefono);
                sql.setInt(7, idCliente);//es el id por el cual buscas el registro y asi lo modificas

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
            return false;
        }

        public boolean eliminar(int idCliente)
        {
            try
            {
                Connection con = new Conexion().conectarMysql();
                PreparedStatement sql = con.prepareStatement("delete from cliente " +
                        " where id_cliente=?;");
                sql.setInt(1, idCliente);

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

        public ArrayList<Cliente> obtenerTodos()
        {
            ArrayList<Cliente> lista = new ArrayList<Cliente>();
            try
            {
                Connection con = new Conexion().conectarMysql();
                PreparedStatement sql = con.prepareStatement("select * from cliente order by id_cliente;");

                ResultSet rs = sql.executeQuery();

                while (rs.next())//recorre cada fila que devolvió la consulta
                {
                    lista.add(this.crearCliente(rs));
                }
                con.close();
            }
            catch (SQLException e)
            {
                System.out.println(e.getMessage());
            }
            return lista;//DEVUELVE TODOS LOS CLIENTES REGISTRADOS
        }

        //devuelve el siguiente id disponible (el id más alto + 1)
        public int obtenerSiguienteId()
        {
            int siguiente = 1;
            try
            {
                Connection con = new Conexion().conectarMysql();
                PreparedStatement sql = con.prepareStatement("select max(id_cliente) as maximo from cliente;");

                ResultSet rs = sql.executeQuery();

                if (rs.next())
                {
                    siguiente = rs.getInt("maximo") + 1;//si la tabla está vacía, max es 0 y empieza en 1
                }
                con.close();
            }
            catch (SQLException e)
            {
                System.out.println(e.getMessage());
            }
            return siguiente;
        }

        public void listar()
        {
            for (Cliente c : this.obtenerTodos())
            {
                c.verDatos();
            }
        }

        //convierte una fila de la tabla en un objeto Cliente (se usa en buscar, buscarPorId y obtenerTodos)
        private Cliente crearCliente(ResultSet rs) throws SQLException
        {
            return new Cliente(rs.getInt("id_cliente"), rs.getString("tipo_doc"), rs.getString("nro_doc"),
                    rs.getString("nombre"), rs.getString("apellido_pa"), rs.getString("apellido_ma"), rs.getString("telefono"));
        }
    }
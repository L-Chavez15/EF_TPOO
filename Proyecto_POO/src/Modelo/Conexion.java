/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author leoch
 */
public class Conexion 
{
    public Connection conectarMysql()//creamos metodo conetion
    {
        Connection conn = null;//declaramos una variable de tipo conecxion y la inicializamos en null
        try//evitamos que se corte
        {
            Class.forName("com.mysql.cj.jdbc.Driver");//cargamos el driver que vamos a manejar 
            conn =DriverManager.getConnection("jdbc:mysql://localhost:3306/tienda_poo","root","");//nombre del servidor- puerto: 3306 - nombre de base de base de datos -usuario-contraseña(no hay)
            System.out.println("Conectado con Mysql");
        } 
        catch(ClassNotFoundException|SQLException e)//hay 2 exepciones(ClassNotFoundException y SQLException e)no encuentra ese tipo de driver ||si la conexion falla
        {
            System.out.println(e.getMessage());
        }
        return conn;
    }
 
}

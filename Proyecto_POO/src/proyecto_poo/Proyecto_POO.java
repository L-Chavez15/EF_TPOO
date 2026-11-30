/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package proyecto_poo;
import Modelo.Conexion;
import Vista.Login_;
/**
 *
 * @author leoch
 */
public class Proyecto_POO {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        
        //verificar conexion con BD
        /*Conexion c = new Conexion();
        c.conectarMysql();*/
        
        try
        {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels())
            {
                if ("Nimbus".equals(info.getName()))
                {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        }
        catch (Exception ex)
        {
            System.out.println("NO SE PUDO APLICAR EL ESTILO VISUAL");
        }

        //abre la ventana de inicio de sesión
        Login_ login = new Login_();//creamos la ventana de inicio de sesión
        login.setVisible(true);//la mostramos
    }
    
}

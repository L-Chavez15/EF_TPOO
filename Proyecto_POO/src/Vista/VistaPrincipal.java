/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Vista;

import Controlador.ControladorCategoria;
import Controlador.ControladorProducto;
import Controlador.ControladorCliente;
import Controlador.ControladorPersona;
import Controlador.ControladorVenta;
import Modelo.Cliente;
import Modelo.Categoria;
import Modelo.DetalleVenta;
import Modelo.Empleado;
import Modelo.FormaPago;
import Modelo.Persona;
import Modelo.Producto;
import Modelo.Venta;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.JOptionPane;

/**
 *
 * @author leoch
 */
public class VistaPrincipal extends javax.swing.JFrame {
    
    private ControladorCategoria controladorCategoria;
    private ControladorProducto controladorProducto;
    private ControladorCliente controladorCliente;
    
    private ControladorPersona controladorPersona;//aquí se guardan los empleados
    private ControladorVenta controladorVenta;
    private Venta ventaActual;
    private Empleado empleadoSesion;//empleado que inició sesión (null si es el administrador)
    
    
    private int contadorCategoria = 1;//Este contador permitirá asignar IDs consecutivos
    private int contadorProducto = 1;//Este contador permitirá asignar IDs consecutivos
    private int contadorCliente  =1;
    private int contadorVenta = 1;//Este contador permitirá asignar IDs consecutivos
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VistaPrincipal.class.getName());

    /**
     * Creates new form Login
     */
    public VistaPrincipal() {
        initComponents();
        getContentPane().setBackground(new java.awt.Color(243, 240, 248));
        
        controladorCategoria = new ControladorCategoria();
        controladorProducto = new ControladorProducto();
        controladorCliente = new ControladorCliente();
        controladorPersona = new ControladorPersona();
        controladorVenta = new ControladorVenta();
        cargarDatosPruebaVentas();//TEMPORAL: borrar cuando exista el registro de empleados
        iniciarNuevaVenta();
        cargarCombosVenta();
        actualizarTablaCategorias();//limpia las filas vacías de las tablas
        actualizarTablaProductos();
        actualizarTablaClientes();    
    }
    private void actualizarTablaCategorias()
    {
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tblCategorias.getModel();
        modelo.setRowCount(0);//limpia la tabla.
        //for recorrerá cada categoría
        for (Categoria c : controladorCategoria.obtenerTodos())//obtiene las categorías registradas
        {
            modelo.addRow(new Object[]{c.getIdCategoria(),c.getNombreCategoria()});//agrega sus datos a la tabla.
        }
    }
    private void actualizarTablaProductos()
    {
        javax.swing.table.DefaultTableModel modelo =(javax.swing.table.DefaultTableModel) tblProductos.getModel();

        modelo.setRowCount(0);//Limpia la tabla.

        //Recorre cada producto registrado
        for (Producto p : controladorProducto.obtenerTodos())
        {
            String nombreCategoria = "";

            if (p.getCategoria() != null)
            {
                nombreCategoria = p.getCategoria().getNombreCategoria();
            }

            modelo.addRow(new Object[]{
                p.getIdProducto(),
                p.getNombre(),
                p.getTalla(),
                p.getColor(),
                nombreCategoria,
                p.getPrecio(),
                p.getStock()
            });
        }
    }
    
    private void actualizarTablaClientes()
    {
        //Obtenemos el modelo de la tabla tblClientes
        javax.swing.table.DefaultTableModel modelo =(javax.swing.table.DefaultTableModel) tblClientes.getModel();
        modelo.setRowCount(0);//Limpiar las filas existentes
        for (Cliente c : controladorCliente.obtenerTodos())//Obtenemos los clientes almacenados en el controlador y recorremos
        {
            String apellidos = c.getApellido_pa() + " " + c.getApellido_ma();
            //Agregamos los datos a la tabla
            modelo.addRow(new Object[]{
                c.getIdCliente(),
                c.getTipoDoc(),
                c.getNroDoc(),
                c.getNombre(),
                apellidos,
                c.getTelefono()
            });
        }
    }
    
    private void iniciarNuevaVenta()
    {
        ventaActual = new Venta(contadorVenta, LocalDate.now(), 0, null, null, null, new ArrayList<>());//crea una venta vacía
        txtFechaVenta.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));//muestra la fecha de hoy
        txtCantidadVenta.setText("");//limpia la cantidad
        actualizarTablaDetalleVenta();//limpia la tabla del detalle
    }
    private void cargarCombosVenta()
    {
        cboClienteVenta.removeAllItems();//limpia los combos
        cboEmpleadoVenta.removeAllItems();
        cboProductoVenta.removeAllItems();

        cboClienteVenta.addItem("-- Seleccione --");
        cboEmpleadoVenta.addItem("-- Seleccione --");
        cboProductoVenta.addItem("-- Seleccione --");

        //for recorrerá cada cliente registrado
        for (Cliente c : controladorCliente.obtenerTodos())
        {
            cboClienteVenta.addItem(c.getNroDoc() + " - " + c.getNombre() + " " + c.getApellido_pa());
        }
        //for recorrerá cada persona registrada y solo agrega a los empleados
        for (Persona p : controladorPersona.obtenerTodos())
        {
            if (p instanceof Empleado)
            {
                cboEmpleadoVenta.addItem(p.getNroDoc() + " - " + p.getNombre() + " " + p.getApellido_pa());
            }
        }
        //for recorrerá cada producto registrado
        for (Producto p : controladorProducto.obtenerTodos())
        {
            cboProductoVenta.addItem(p.getIdProducto() + " - " + p.getNombre() + " - " + p.getTalla() + " - " + p.getColor() + " - STOCK: " + p.getStock());
        }
        
        if (empleadoSesion != null)//si entró un empleado, se selecciona él mismo y no se puede cambiar
        {
            cboEmpleadoVenta.setSelectedItem(empleadoSesion.getNroDoc() + " - " + empleadoSesion.getNombre() + " " + empleadoSesion.getApellido_pa());
            cboEmpleadoVenta.setEnabled(false);
        }
        else
        {
            cboEmpleadoVenta.setEnabled(true);
        }
        
        
        
        
    }
    
    private void actualizarTablaDetalleVenta()
    {
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tblDetalleVenta.getModel();
        modelo.setRowCount(0);//limpia la tabla.
        //for recorrerá cada producto agregado a la venta
        for (DetalleVenta dv : ventaActual.getLista_detalleVenta())
        {
            modelo.addRow(new Object[]{dv.getProducto().getIdProducto(),dv.getProducto().getNombre(),dv.getProducto().getTalla(),dv.getProducto().getColor(),dv.getPrecio(),dv.getCantidad(),dv.getTotal()});//agrega sus datos a la tabla.
        }
        lblMontoTotalVenta.setText(String.format("S/ %.2f", ventaActual.calcularTotal()));//muestra el total
    }
    private void actualizarTablaHistorial()
    {
        //obtenemos el modelo de la tabla
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tblDetalleHistorial.getModel();
        //limpiamos la tabla
        modelo.setRowCount(0);
        double total = 0;
        //recorremos las ventas registradas
        for (Venta v : controladorVenta.obtenerTodos())
        {
            //obtenemos los datos del cliente
            String cliente = v.getCliente().getNombre() + " "
                    + v.getCliente().getApellido_pa();
            //obtenemos los datos del empleado
            String empleado = v.getEmpleado().getNombre() + " "
                    + v.getEmpleado().getApellido_pa();
            //agregamos los datos de la venta a la tabla
            modelo.addRow(new Object[]{
                v.getIdVenta(),
                v.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                cliente,
                empleado,
                v.getFormaPago().getMetodoPago(),
                v.getTotal()
            });
            //acumulamos el total de las ventas
            total += v.getTotal();
        }
        //mostramos el total de las ventas
        lblMontoTotalHistorial.setText("S/ " + total);
    }

    //TEMPORAL: empleado de prueba
    //cuando exista el registro de empleados o el login.
        private void cargarDatosPruebaVentas()
    {
        controladorPersona.agregar(new Empleado("atorres", "12345678", 1500, "Ana", "Torres", "Vega", "DNI", "87654321", "998877665"));
    }
        
        //el Login usa este método para validar a los empleados
    public ControladorPersona getControladorPersona()
    {
        return controladorPersona;
    }
    //prepara la ventana según quién inició sesión
    public void iniciarSesion(Empleado empleado)
    {
        empleadoSesion = empleado;

        //primero habilita todas las pestañas
        for (int i = 0; i < tabModulos.getTabCount(); i++)
        {
            tabModulos.setEnabledAt(i, true);
        }

        if (empleado == null)//entró el administrador
        {
            jLabel2.setText("Administrador");
            tabModulos.setSelectedComponent(pnlProductos);
        }
        else//entró un empleado: solo CLIENTES y VENTAS
        {
            jLabel2.setText(empleado.getNombre() + " " + empleado.getApellido_pa());
            tabModulos.setEnabledAt(tabModulos.indexOfComponent(pnlProductos), false);
            tabModulos.setEnabledAt(tabModulos.indexOfComponent(pnlCategorias), false);
            tabModulos.setEnabledAt(tabModulos.indexOfComponent(pnlHistorial), false);//pestaña HISTORIAL
            tabModulos.setSelectedComponent(pnlVentas);
        }

        iniciarNuevaVenta();//empieza con una venta vacía
        cargarCombosVenta();
    }    
        
        
     

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlEncabezado = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        btnCerrarSesion = new javax.swing.JButton();
        pnlContenido = new javax.swing.JPanel();
        tabModulos = new javax.swing.JTabbedPane();
        pnlProductos = new javax.swing.JPanel();
        lblTituloProductos = new javax.swing.JLabel();
        lblSubtituloProductos = new javax.swing.JLabel();
        spProductos = new javax.swing.JScrollPane();
        tblProductos = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        btnNuevoProducto = new javax.swing.JButton();
        btnEditarProducto = new javax.swing.JButton();
        btnEliminarProducto = new javax.swing.JButton();
        pnlCategorias = new javax.swing.JPanel();
        lblTituloCategorias = new javax.swing.JLabel();
        lblSubtituloCategorias = new javax.swing.JLabel();
        pnlBusquedaCategorias = new javax.swing.JPanel();
        lblBuscarCategoria = new javax.swing.JLabel();
        txtBuscarCategoria = new javax.swing.JTextField();
        btnBuscarCategoria = new javax.swing.JButton();
        spCategorias = new javax.swing.JScrollPane();
        tblCategorias = new javax.swing.JTable();
        btnNuevaCategoria = new javax.swing.JButton();
        btnEditarCategoria = new javax.swing.JButton();
        btnEliminarCategoria = new javax.swing.JButton();
        btnLimpiarCategoria = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        lblTituloClientes = new javax.swing.JLabel();
        lblSubtituloClientes = new javax.swing.JLabel();
        pnlBusquedaClientes = new javax.swing.JPanel();
        lblBuscarCliente = new javax.swing.JLabel();
        txtBuscarCliente = new javax.swing.JTextField();
        btnBuscarCliente = new javax.swing.JButton();
        spClientes = new javax.swing.JScrollPane();
        tblClientes = new javax.swing.JTable();
        btnNuevoCliente = new javax.swing.JButton();
        btnEditarCliente = new javax.swing.JButton();
        btnEliminarCliente = new javax.swing.JButton();
        btnLimpiarCliente = new javax.swing.JButton();
        pnlVentas = new javax.swing.JPanel();
        pnlEncabezadoVentas = new javax.swing.JPanel();
        lblTituloVentas = new javax.swing.JLabel();
        pnlDatosVenta = new javax.swing.JPanel();
        lblClienteVenta = new javax.swing.JLabel();
        cboClienteVenta = new javax.swing.JComboBox<>();
        lblEmpleadoVenta = new javax.swing.JLabel();
        cboEmpleadoVenta = new javax.swing.JComboBox<>();
        lblFechaVenta = new javax.swing.JLabel();
        txtFechaVenta = new javax.swing.JTextField();
        pnlAgregarProductoVenta = new javax.swing.JPanel();
        lblProductoVenta = new javax.swing.JLabel();
        cboProductoVenta = new javax.swing.JComboBox<>();
        lblCantidadVenta = new javax.swing.JLabel();
        txtCantidadVenta = new javax.swing.JTextField();
        btnAgregarProductoVenta = new javax.swing.JButton();
        spDetalleVenta = new javax.swing.JScrollPane();
        tblDetalleVenta = new javax.swing.JTable();
        pnlResumenVenta = new javax.swing.JPanel();
        lblTotalVenta = new javax.swing.JLabel();
        lblMontoTotalVenta = new javax.swing.JLabel();
        btnQuitarProductoVenta = new javax.swing.JButton();
        btnLimpiarVenta = new javax.swing.JButton();
        btnRegistrarVenta = new javax.swing.JButton();
        pnlHistorial = new javax.swing.JPanel();
        pnlEncabezadoHistorial = new javax.swing.JPanel();
        lblTituloHistorial = new javax.swing.JLabel();
        pnlDatosHistorial = new javax.swing.JPanel();
        lblBuscarVenta = new javax.swing.JLabel();
        btnBuscarVenta = new javax.swing.JButton();
        txtBuscarVenta = new javax.swing.JTextField();
        pnlDetalleHistorial = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDetalleHistorial = new javax.swing.JTable();
        pnlTotaldeVentas = new javax.swing.JPanel();
        lblTotalHistorial = new javax.swing.JLabel();
        lblMontoTotalHistorial = new javax.swing.JLabel();
        btnVerDetalleVenta = new javax.swing.JButton();
        btnLimpiarHistorial = new javax.swing.JButton();
        btnMostrarVentas = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Tienda de Ropa - Panel Principal");
        setBackground(new java.awt.Color(243, 240, 248));
        setMinimumSize(new java.awt.Dimension(1015, 580));
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlEncabezado.setBackground(new java.awt.Color(37, 33, 59));
        pnlEncabezado.setForeground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitulo.setFont(new java.awt.Font("Arial", 1, 26)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTitulo.setText("TIENDA DE ROPA");
        pnlEncabezado.add(lblTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 12, 300, 30));

        lblSubtitulo.setBackground(new java.awt.Color(255, 255, 255));
        lblSubtitulo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblSubtitulo.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblSubtitulo.setText("PANEL DE ADMINISTRACIÓN · SISTEMA DE VENTAS");
        pnlEncabezado.add(lblSubtitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 45, 400, 25));

        jLabel2.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Administrador");
        pnlEncabezado.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 20, 150, 45));

        btnCerrarSesion.setBackground(new java.awt.Color(220, 53, 69));
        btnCerrarSesion.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnCerrarSesion.setForeground(new java.awt.Color(255, 255, 255));
        btnCerrarSesion.setText("CERRAR SESIÓN");
        btnCerrarSesion.addActionListener(this::btnCerrarSesionActionPerformed);
        pnlEncabezado.add(btnCerrarSesion, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 20, 160, 40));

        getContentPane().add(pnlEncabezado, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1000, 90));

        pnlContenido.setBackground(new java.awt.Color(255, 255, 255));
        pnlContenido.setForeground(new java.awt.Color(255, 255, 255));
        pnlContenido.setPreferredSize(new java.awt.Dimension(980, 455));
        pnlContenido.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tabModulos.setBackground(new java.awt.Color(121, 63, 230));
        tabModulos.setForeground(new java.awt.Color(255, 255, 255));
        tabModulos.setTabLayoutPolicy(javax.swing.JTabbedPane.SCROLL_TAB_LAYOUT);
        tabModulos.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        tabModulos.setMinimumSize(new java.awt.Dimension(925, 370));
        tabModulos.setPreferredSize(new java.awt.Dimension(925, 370));
        tabModulos.addChangeListener(this::tabModulosStateChanged);

        pnlProductos.setBackground(new java.awt.Color(243, 240, 248));
        pnlProductos.setPreferredSize(new java.awt.Dimension(925, 370));
        pnlProductos.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTituloProductos.setBackground(new java.awt.Color(243, 240, 248));
        lblTituloProductos.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lblTituloProductos.setForeground(new java.awt.Color(37, 33, 59));
        lblTituloProductos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTituloProductos.setText("GESTIÓN DE PRODUCTOS");
        lblTituloProductos.setOpaque(true);
        pnlProductos.add(lblTituloProductos, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, 400, 30));

        lblSubtituloProductos.setBackground(new java.awt.Color(243, 240, 248));
        lblSubtituloProductos.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        lblSubtituloProductos.setForeground(new java.awt.Color(120, 120, 120));
        lblSubtituloProductos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblSubtituloProductos.setText("Administra el inventario y los productos de la tienda");
        pnlProductos.add(lblSubtituloProductos, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 48, 500, 25));

        spProductos.setBackground(new java.awt.Color(255, 255, 255));
        spProductos.setForeground(new java.awt.Color(37, 33, 59));
        spProductos.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N

        tblProductos.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        tblProductos.setForeground(new java.awt.Color(37, 33, 59));
        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Nombre", "Talla", "Color", "Categoría", "Precio", "Stock"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Double.class, java.lang.Integer.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblProductos.setOpaque(false);
        tblProductos.setRowHeight(30);
        tblProductos.setSelectionBackground(new java.awt.Color(243, 240, 248));
        tblProductos.setSelectionForeground(new java.awt.Color(255, 255, 255));
        tblProductos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblProductos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        spProductos.setViewportView(tblProductos);

        pnlProductos.add(spProductos, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 80, 910, 210));

        jPanel1.setBackground(new java.awt.Color(243, 240, 248));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnNuevoProducto.setBackground(new java.awt.Color(121, 63, 230));
        btnNuevoProducto.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnNuevoProducto.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevoProducto.setText("+ NUEVO");
        btnNuevoProducto.addActionListener(this::btnNuevoProductoActionPerformed);
        jPanel1.add(btnNuevoProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 160, 40));

        btnEditarProducto.setBackground(new java.awt.Color(121, 63, 230));
        btnEditarProducto.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnEditarProducto.setForeground(new java.awt.Color(255, 255, 255));
        btnEditarProducto.setText(" Editar");
        btnEditarProducto.addActionListener(this::btnEditarProductoActionPerformed);
        jPanel1.add(btnEditarProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 10, 160, 40));

        btnEliminarProducto.setBackground(new java.awt.Color(121, 63, 230));
        btnEliminarProducto.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnEliminarProducto.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminarProducto.setText("Eliminar");
        btnEliminarProducto.addActionListener(this::btnEliminarProductoActionPerformed);
        jPanel1.add(btnEliminarProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 10, 160, 40));

        pnlProductos.add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 300, 910, 65));

        tabModulos.addTab("PRODUCTOS", pnlProductos);

        pnlCategorias.setBackground(new java.awt.Color(243, 240, 248));
        pnlCategorias.setMinimumSize(new java.awt.Dimension(925, 370));
        pnlCategorias.setPreferredSize(new java.awt.Dimension(925, 370));
        pnlCategorias.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTituloCategorias.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lblTituloCategorias.setForeground(new java.awt.Color(37, 33, 59));
        lblTituloCategorias.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTituloCategorias.setText("GESTIÓN DE CATEGORÍAS");
        pnlCategorias.add(lblTituloCategorias, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, 500, 28));

        lblSubtituloCategorias.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        lblSubtituloCategorias.setForeground(new java.awt.Color(120, 120, 130));
        lblSubtituloCategorias.setText("Administra las categorías de los productos de la tienda");
        pnlCategorias.add(lblSubtituloCategorias, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 48, 600, 22));

        pnlBusquedaCategorias.setBackground(new java.awt.Color(243, 240, 248));
        pnlBusquedaCategorias.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblBuscarCategoria.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        lblBuscarCategoria.setForeground(new java.awt.Color(37, 33, 59));
        lblBuscarCategoria.setText("Buscar categoría:");
        pnlBusquedaCategorias.add(lblBuscarCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, 125, 25));

        txtBuscarCategoria.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtBuscarCategoria.setForeground(new java.awt.Color(37, 33, 59));
        pnlBusquedaCategorias.add(txtBuscarCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(145, 10, 520, 35));

        btnBuscarCategoria.setBackground(new java.awt.Color(124, 58, 237));
        btnBuscarCategoria.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnBuscarCategoria.setForeground(new java.awt.Color(255, 255, 255));
        btnBuscarCategoria.setText("BUSCAR");
        btnBuscarCategoria.addActionListener(this::btnBuscarCategoriaActionPerformed);
        pnlBusquedaCategorias.add(btnBuscarCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 10, 180, 35));

        pnlCategorias.add(pnlBusquedaCategorias, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 72, 885, 50));

        spCategorias.setBackground(new java.awt.Color(255, 255, 255));
        spCategorias.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        tblCategorias.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        tblCategorias.setForeground(new java.awt.Color(37, 33, 59));
        tblCategorias.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "ID", "Nombre"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblCategorias.setRowHeight(30);
        spCategorias.setViewportView(tblCategorias);

        pnlCategorias.add(spCategorias, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 135, 885, 175));

        btnNuevaCategoria.setBackground(new java.awt.Color(124, 58, 237));
        btnNuevaCategoria.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnNuevaCategoria.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevaCategoria.setText("+ NUEVA");
        btnNuevaCategoria.addActionListener(this::btnNuevaCategoriaActionPerformed);
        pnlCategorias.add(btnNuevaCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 320, 160, 40));

        btnEditarCategoria.setBackground(new java.awt.Color(124, 58, 237));
        btnEditarCategoria.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnEditarCategoria.setForeground(new java.awt.Color(255, 255, 255));
        btnEditarCategoria.setText("EDITAR");
        btnEditarCategoria.addActionListener(this::btnEditarCategoriaActionPerformed);
        pnlCategorias.add(btnEditarCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 320, 160, 40));

        btnEliminarCategoria.setBackground(new java.awt.Color(220, 53, 69));
        btnEliminarCategoria.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnEliminarCategoria.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminarCategoria.setText("ELIMINAR");
        btnEliminarCategoria.addActionListener(this::btnEliminarCategoriaActionPerformed);
        pnlCategorias.add(btnEliminarCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 320, 160, 40));

        btnLimpiarCategoria.setBackground(new java.awt.Color(100, 92, 120));
        btnLimpiarCategoria.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnLimpiarCategoria.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiarCategoria.setText("LIMPIAR");
        btnLimpiarCategoria.addActionListener(this::btnLimpiarCategoriaActionPerformed);
        pnlCategorias.add(btnLimpiarCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 320, 160, 40));

        tabModulos.addTab("CATEGORIAS", pnlCategorias);

        jPanel3.setBackground(new java.awt.Color(243, 240, 248));
        jPanel3.setMinimumSize(new java.awt.Dimension(925, 370));
        jPanel3.setPreferredSize(new java.awt.Dimension(925, 370));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTituloClientes.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lblTituloClientes.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTituloClientes.setText("GESTIÓN DE CLIENTES");
        jPanel3.add(lblTituloClientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, 500, 28));

        lblSubtituloClientes.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        lblSubtituloClientes.setForeground(new java.awt.Color(120, 120, 130));
        lblSubtituloClientes.setText("Administra la información de los clientes registrados");
        jPanel3.add(lblSubtituloClientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, 600, 22));

        pnlBusquedaClientes.setBackground(new java.awt.Color(243, 240, 248));
        pnlBusquedaClientes.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblBuscarCliente.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        lblBuscarCliente.setText("Buscar cliente:");
        pnlBusquedaClientes.add(lblBuscarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, 125, 25));

        txtBuscarCliente.setForeground(new java.awt.Color(37, 33, 59));
        pnlBusquedaClientes.add(txtBuscarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(145, 10, 520, 35));

        btnBuscarCliente.setBackground(new java.awt.Color(124, 58, 237));
        btnBuscarCliente.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnBuscarCliente.setForeground(new java.awt.Color(255, 255, 255));
        btnBuscarCliente.setText("BUSCAR");
        btnBuscarCliente.addActionListener(this::btnBuscarClienteActionPerformed);
        pnlBusquedaClientes.add(btnBuscarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 10, 180, 35));

        jPanel3.add(pnlBusquedaClientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 72, 885, 50));

        spClientes.setBackground(new java.awt.Color(255, 255, 255));

        tblClientes.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        tblClientes.setForeground(new java.awt.Color(37, 33, 59));
        tblClientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Tipo Doc.", "N.º Documento", "Nombre", "Apellidos", "Teléfono"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblClientes.setRowHeight(30);
        tblClientes.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        spClientes.setViewportView(tblClientes);

        jPanel3.add(spClientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 135, 885, 175));

        btnNuevoCliente.setBackground(new java.awt.Color(124, 58, 237));
        btnNuevoCliente.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnNuevoCliente.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevoCliente.setText("+ NUEVO");
        btnNuevoCliente.addActionListener(this::btnNuevoClienteActionPerformed);
        jPanel3.add(btnNuevoCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 320, 160, 40));

        btnEditarCliente.setBackground(new java.awt.Color(124, 58, 237));
        btnEditarCliente.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnEditarCliente.setForeground(new java.awt.Color(255, 255, 255));
        btnEditarCliente.setText("EDITAR");
        btnEditarCliente.addActionListener(this::btnEditarClienteActionPerformed);
        jPanel3.add(btnEditarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 320, 160, 40));

        btnEliminarCliente.setBackground(new java.awt.Color(220, 53, 69));
        btnEliminarCliente.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnEliminarCliente.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminarCliente.setText("ELIMINAR");
        btnEliminarCliente.addActionListener(this::btnEliminarClienteActionPerformed);
        jPanel3.add(btnEliminarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 320, 160, 40));

        btnLimpiarCliente.setBackground(new java.awt.Color(100, 92, 120));
        btnLimpiarCliente.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnLimpiarCliente.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiarCliente.setText("LIMPIAR");
        btnLimpiarCliente.addActionListener(this::btnLimpiarClienteActionPerformed);
        jPanel3.add(btnLimpiarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 320, 160, 40));

        tabModulos.addTab("CLIENTES", jPanel3);

        pnlVentas.setBackground(new java.awt.Color(243, 240, 248));
        pnlVentas.setMinimumSize(new java.awt.Dimension(930, 480));
        pnlVentas.setPreferredSize(new java.awt.Dimension(930, 480));
        pnlVentas.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlEncabezadoVentas.setBackground(new java.awt.Color(40, 33, 63));
        pnlEncabezadoVentas.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTituloVentas.setFont(new java.awt.Font("Arial", 1, 15)); // NOI18N
        lblTituloVentas.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloVentas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTituloVentas.setText("REGISTRO DE VENTAS");
        pnlEncabezadoVentas.add(lblTituloVentas, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 5, 900, 30));

        pnlVentas.add(pnlEncabezadoVentas, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 920, 42));

        pnlDatosVenta.setBackground(new java.awt.Color(255, 255, 255));
        pnlDatosVenta.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblClienteVenta.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lblClienteVenta.setForeground(new java.awt.Color(36, 32, 57));
        lblClienteVenta.setText("Cliente:");
        pnlDatosVenta.add(lblClienteVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 8, 65, 30));

        cboClienteVenta.setForeground(new java.awt.Color(36, 32, 57));
        cboClienteVenta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlDatosVenta.add(cboClienteVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 8, 250, 30));

        lblEmpleadoVenta.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lblEmpleadoVenta.setForeground(new java.awt.Color(36, 32, 57));
        lblEmpleadoVenta.setText("Empleado:");
        pnlDatosVenta.add(lblEmpleadoVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 8, 70, 30));

        cboEmpleadoVenta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlDatosVenta.add(cboEmpleadoVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 10, 220, 30));

        lblFechaVenta.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lblFechaVenta.setForeground(new java.awt.Color(36, 32, 57));
        lblFechaVenta.setText("Fecha:");
        pnlDatosVenta.add(lblFechaVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(655, 8, 60, 30));

        txtFechaVenta.setEditable(false);
        txtFechaVenta.setBackground(new java.awt.Color(255, 255, 255));
        txtFechaVenta.setForeground(new java.awt.Color(36, 32, 57));
        pnlDatosVenta.add(txtFechaVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(715, 8, 175, 30));

        pnlVentas.add(pnlDatosVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 920, 50));

        pnlAgregarProductoVenta.setBackground(new java.awt.Color(243, 240, 248));
        pnlAgregarProductoVenta.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblProductoVenta.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lblProductoVenta.setForeground(new java.awt.Color(40, 33, 63));
        lblProductoVenta.setText("Producto:");
        pnlAgregarProductoVenta.add(lblProductoVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, 70, 20));

        cboProductoVenta.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        cboProductoVenta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlAgregarProductoVenta.add(cboProductoVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 15, 350, 30));

        lblCantidadVenta.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lblCantidadVenta.setText("Cantidad:");
        pnlAgregarProductoVenta.add(lblCantidadVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 20, 70, 20));

        txtCantidadVenta.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        pnlAgregarProductoVenta.add(txtCantidadVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 15, 100, 30));

        btnAgregarProductoVenta.setBackground(new java.awt.Color(124, 58, 237));
        btnAgregarProductoVenta.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnAgregarProductoVenta.setForeground(new java.awt.Color(255, 255, 255));
        btnAgregarProductoVenta.setText("+ AGREGAR");
        btnAgregarProductoVenta.addActionListener(this::btnAgregarProductoVentaActionPerformed);
        pnlAgregarProductoVenta.add(btnAgregarProductoVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 15, 245, 30));

        pnlVentas.add(pnlAgregarProductoVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 100, 920, 50));

        spDetalleVenta.setBackground(new java.awt.Color(216, 201, 244));
        spDetalleVenta.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        spDetalleVenta.setForeground(new java.awt.Color(40, 33, 63));
        spDetalleVenta.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N

        tblDetalleVenta.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Producto", "Talla", "Color", "Precio unitario", "Cantidad", "Subtotal"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Double.class, java.lang.Integer.class, java.lang.Double.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDetalleVenta.setGridColor(new java.awt.Color(225, 225, 225));
        tblDetalleVenta.setSelectionBackground(new java.awt.Color(216, 201, 244));
        spDetalleVenta.setViewportView(tblDetalleVenta);

        pnlVentas.add(spDetalleVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 170, 920, 120));

        pnlResumenVenta.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTotalVenta.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTotalVenta.setForeground(new java.awt.Color(36, 32, 57));
        lblTotalVenta.setText("TOTAL:");
        lblTotalVenta.setOpaque(true);
        pnlResumenVenta.add(lblTotalVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 12, 80, 30));

        lblMontoTotalVenta.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblMontoTotalVenta.setForeground(new java.awt.Color(124, 58, 237));
        lblMontoTotalVenta.setText("S/ 0.00");
        lblMontoTotalVenta.setOpaque(true);
        pnlResumenVenta.add(lblMontoTotalVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(95, 12, 150, 30));

        btnQuitarProductoVenta.setBackground(new java.awt.Color(229, 72, 88));
        btnQuitarProductoVenta.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnQuitarProductoVenta.setForeground(new java.awt.Color(255, 255, 255));
        btnQuitarProductoVenta.setText("QUITAR PRODUCTO");
        btnQuitarProductoVenta.setOpaque(true);
        btnQuitarProductoVenta.addActionListener(this::btnQuitarProductoVentaActionPerformed);
        pnlResumenVenta.add(btnQuitarProductoVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 10, 180, 35));

        btnLimpiarVenta.setBackground(new java.awt.Color(98, 91, 113));
        btnLimpiarVenta.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnLimpiarVenta.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiarVenta.setText("LIMPIAR");
        btnLimpiarVenta.setOpaque(true);
        btnLimpiarVenta.addActionListener(this::btnLimpiarVentaActionPerformed);
        pnlResumenVenta.add(btnLimpiarVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(475, 10, 150, 35));

        btnRegistrarVenta.setBackground(new java.awt.Color(124, 58, 237));
        btnRegistrarVenta.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnRegistrarVenta.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarVenta.setText("REGISTRAR VENTA");
        btnRegistrarVenta.setOpaque(true);
        btnRegistrarVenta.addActionListener(this::btnRegistrarVentaActionPerformed);
        pnlResumenVenta.add(btnRegistrarVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 10, 250, 35));

        pnlVentas.add(pnlResumenVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 300, 920, 60));

        tabModulos.addTab("VENTAS", pnlVentas);

        pnlHistorial.setBackground(new java.awt.Color(243, 240, 248));
        pnlHistorial.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlEncabezadoHistorial.setBackground(new java.awt.Color(37, 33, 59));
        pnlEncabezadoHistorial.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTituloHistorial.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTituloHistorial.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloHistorial.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTituloHistorial.setText("Historial de Venta");
        pnlEncabezadoHistorial.add(lblTituloHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 5, 900, 40));

        pnlHistorial.add(pnlEncabezadoHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 920, 50));

        pnlDatosHistorial.setBackground(new java.awt.Color(255, 255, 255));
        pnlDatosHistorial.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblBuscarVenta.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lblBuscarVenta.setText(" ID de venta:");
        pnlDatosHistorial.add(lblBuscarVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, 80, 25));

        btnBuscarVenta.setBackground(new java.awt.Color(128, 56, 237));
        btnBuscarVenta.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnBuscarVenta.setForeground(new java.awt.Color(255, 255, 255));
        btnBuscarVenta.setText("BUSCAR");
        btnBuscarVenta.setOpaque(true);
        btnBuscarVenta.addActionListener(this::btnBuscarVentaActionPerformed);
        pnlDatosHistorial.add(btnBuscarVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 20, 245, 35));

        txtBuscarVenta.addActionListener(this::txtBuscarVentaActionPerformed);
        pnlDatosHistorial.add(txtBuscarVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 20, 560, 30));

        pnlHistorial.add(pnlDatosHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, 920, 60));

        pnlDetalleHistorial.setBackground(new java.awt.Color(255, 255, 255));
        pnlDetalleHistorial.setRequestFocusEnabled(false);
        pnlDetalleHistorial.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblDetalleHistorial.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        tblDetalleHistorial.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Fecha", "Cliente", "Empleado", "Forma de pago", "Total"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Double.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDetalleHistorial.setColumnSelectionAllowed(true);
        tblDetalleHistorial.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(tblDetalleHistorial);
        tblDetalleHistorial.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        pnlDetalleHistorial.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 7, 900, 160));

        pnlHistorial.add(pnlDetalleHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 135, 920, 180));

        pnlTotaldeVentas.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTotalHistorial.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTotalHistorial.setText("TOTAL DE VENTAS :");
        pnlTotaldeVentas.add(lblTotalHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 0, 140, 25));

        lblMontoTotalHistorial.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblMontoTotalHistorial.setForeground(new java.awt.Color(126, 55, 240));
        lblMontoTotalHistorial.setText("S/ 0.00");
        pnlTotaldeVentas.add(lblMontoTotalHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 150, 25));

        btnVerDetalleVenta.setBackground(new java.awt.Color(153, 51, 255));
        btnVerDetalleVenta.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnVerDetalleVenta.setForeground(new java.awt.Color(255, 255, 255));
        btnVerDetalleVenta.setText("VER DETALLE");
        btnVerDetalleVenta.setOpaque(true);
        btnVerDetalleVenta.addActionListener(this::btnVerDetalleVentaActionPerformed);
        pnlTotaldeVentas.add(btnVerDetalleVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 5, 210, 35));

        btnLimpiarHistorial.setBackground(new java.awt.Color(105, 95, 125));
        btnLimpiarHistorial.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnLimpiarHistorial.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiarHistorial.setText("LIMPIAR");
        btnLimpiarHistorial.addActionListener(this::btnLimpiarHistorialActionPerformed);
        pnlTotaldeVentas.add(btnLimpiarHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(555, 5, 185, 35));

        btnMostrarVentas.setBackground(new java.awt.Color(128, 56, 237));
        btnMostrarVentas.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnMostrarVentas.setForeground(new java.awt.Color(255, 255, 255));
        btnMostrarVentas.setText("MOSTRAR TODO");
        btnMostrarVentas.setFocusable(false);
        btnMostrarVentas.setOpaque(true);
        btnMostrarVentas.addActionListener(this::btnMostrarVentasActionPerformed);
        pnlTotaldeVentas.add(btnMostrarVentas, new org.netbeans.lib.awtextra.AbsoluteConstraints(755, 5, 155, 35));

        pnlHistorial.add(pnlTotaldeVentas, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 320, 920, 45));

        tabModulos.addTab("HISTORIAL", pnlHistorial);

        pnlContenido.add(tabModulos, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 12, 940, 410));

        getContentPane().add(pnlContenido, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 100, 980, 433));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarCategoriaActionPerformed
        // TODO add your handling code here:
        String nombre = txtBuscarCategoria.getText();//obtenemos el texto escrito
        Categoria categoria = controladorCategoria.buscar(nombre);//buscamos la categoria en el controlador
        javax.swing.table.DefaultTableModel modelo =(javax.swing.table.DefaultTableModel) tblCategorias.getModel();//obtenemos el modelo de datos de la tabla
        modelo.setRowCount(0);//limpia las filas que se mostraron
        if (categoria != null)
        {
            modelo.addRow(new Object[]{categoria.getIdCategoria(),categoria.getNombreCategoria()});//agrega la categoria en la tabla
        }
        else
        {
            JOptionPane.showMessageDialog(this, "CATEGORIA NO ENCONTRADA");//muestra mensaje si no esxite la categotia
        }
    }//GEN-LAST:event_btnBuscarCategoriaActionPerformed

    private void btnEditarProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarProductoActionPerformed
        // TODO add your handling code here:
        //obtenemos la fila seleccionada
        int fila = tblProductos.getSelectedRow();

        if (fila == -1)
        {
            JOptionPane.showMessageDialog(this, "SELECCIONE UN PRODUCTO");
            return;
        }

        // Obtenemos el producto seleccionado
        Integer idProducto = (Integer) tblProductos.getValueAt(fila, 0);
        Producto producto_editar = controladorProducto.buscar(idProducto);

        // Solicitamos los nuevos datos
        String nombreNuevo = JOptionPane.showInputDialog(this, "Ingrese el nuevo nombre:", producto_editar.getNombre());
        String tallaNueva = JOptionPane.showInputDialog(this, "Ingrese la nueva talla:", producto_editar.getTalla());
        String colorNuevo = JOptionPane.showInputDialog(this, "Ingrese el nuevo color:", producto_editar.getColor());
        String precioTexto = JOptionPane.showInputDialog(this, "Ingrese el nuevo precio:", producto_editar.getPrecio());
        String stockTexto = JOptionPane.showInputDialog(this, "Ingrese el nuevo stock:", producto_editar.getStock());

        // Verificamos que no se haya cancelado ni dejado campos vacíos
        if (nombreNuevo == null || tallaNueva == null || colorNuevo == null
                || precioTexto == null || stockTexto == null)
        {
            return;
        }

        nombreNuevo = nombreNuevo.trim();
        tallaNueva = tallaNueva.trim();
        colorNuevo = colorNuevo.trim();
        precioTexto = precioTexto.trim();
        stockTexto = stockTexto.trim();

        if (nombreNuevo.isEmpty() || tallaNueva.isEmpty() || colorNuevo.isEmpty()
                || precioTexto.isEmpty() || stockTexto.isEmpty())
        {
            JOptionPane.showMessageDialog(this, "TODOS LOS CAMPOS SON OBLIGATORIOS");
            return;
        }

        // Validamos nombre y color
        String patronTexto = "[a-zA-ZáéíóúÁÉÍÓÚñÑ]+(\\s+[a-zA-ZáéíóúÁÉÍÓÚñÑ]+)*";

        if (!nombreNuevo.matches(patronTexto))
        {
            JOptionPane.showMessageDialog(this, "EL NOMBRE SOLO DEBE CONTENER LETRAS");
            return;
        }

        if (!colorNuevo.matches(patronTexto))
        {
            JOptionPane.showMessageDialog(this, "EL COLOR SOLO DEBE CONTENER LETRAS");
            return;
        }

        // Validamos el formato de talla
        if (!tallaNueva.matches("[a-zA-Z0-9]+(-[a-zA-Z0-9]+)*"))
        {
            JOptionPane.showMessageDialog(this, "TALLA INVALIDA");
            return;
        }

        // Convertimos precio y stock
        double precioNuevo;
        Integer stockNuevo;
        try
        {
            precioNuevo = Double.parseDouble(precioTexto);
            stockNuevo = Integer.parseInt(stockTexto);
        }
        catch (NumberFormatException e)
        {
            JOptionPane.showMessageDialog(this, "EL PRECIO Y STOCK DEBEN SER NUMERICOS");
            return;
        }

        // Validamos precio y stock
        if (precioNuevo <= 0)
        {
            JOptionPane.showMessageDialog(this, "EL PRECIO DEBE SER MAYOR A CERO");
            return;
        }

        if (stockNuevo < 0)
        {
            JOptionPane.showMessageDialog(this, "EL STOCK NO PUEDE SER NEGATIVO");
            return;
        }

        // Obtenemos las categorías
        java.util.ArrayList<Categoria> listaCategorias = controladorCategoria.obtenerTodos();

        if (listaCategorias.isEmpty())
        {
            JOptionPane.showMessageDialog(this, "PRIMERO DEBE REGISTRAR UNA CATEGORIA");
            return;
        }

        String[] nombresCategorias = new String[listaCategorias.size()];

        for (int i = 0; i < listaCategorias.size(); i++)
        {
            nombresCategorias[i] = listaCategorias.get(i).getNombreCategoria();
        }

        // Seleccionamos la categoría
        String categoriaSeleccionada = (String) JOptionPane.showInputDialog(
                this,
                "Seleccione la nueva categoría:",
                "Categoría",
                JOptionPane.QUESTION_MESSAGE,
                null,
                nombresCategorias,
                producto_editar.getCategoria().getNombreCategoria()
        );

        if (categoriaSeleccionada == null)
        {
            return;
        }

        Categoria categoriaNueva = controladorCategoria.buscar(categoriaSeleccionada);

        // Modificamos el producto
        if (controladorProducto.editar(idProducto, nombreNuevo, tallaNueva.toUpperCase(),
                colorNuevo, precioNuevo, stockNuevo, categoriaNueva))
        {
            actualizarTablaProductos();
            JOptionPane.showMessageDialog(this, "PRODUCTO MODIFICADO CORRECTAMENTE");
        }
        else
        {
            JOptionPane.showMessageDialog(this, "NO SE PUDO MODIFICAR EL PRODUCTO");
        }
    }//GEN-LAST:event_btnEditarProductoActionPerformed

    private void btnLimpiarCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarCategoriaActionPerformed
        // TODO add your handling code here:
        txtBuscarCategoria.setText("");//deja vacío el campo de búsqueda
        actualizarTablaCategorias();
    }//GEN-LAST:event_btnLimpiarCategoriaActionPerformed

    private void btnNuevaCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaCategoriaActionPerformed
        // TODO add your handling code here:
        String nombre = JOptionPane.showInputDialog(this, "Ingrese el nombre de la categoria:");
        // Si cancela, salimos del método
        if (nombre == null)
        {
            return;
        }
        String descripcion = JOptionPane.showInputDialog(
            this,
            "Ingrese la descripción:"
        );

        // Si cancela, salimos del método
        if (descripcion == null)
        {
            return;
        }

        try
        {
            // Creamos el objeto categoría
            Categoria categoria_nueva = new Categoria(
                contadorCategoria,
                nombre,
                descripcion
            );

            // Intentamos registrar la categoría
            if (controladorCategoria.agregar(categoria_nueva))
            {
                contadorCategoria++;

                actualizarTablaCategorias();

                JOptionPane.showMessageDialog(this,"CATEGORÍA REGISTRADA CORRECTAMENTE");
            }
            else
            {
                JOptionPane.showMessageDialog(this,"LA CATEGORÍA YA EXISTE O NO SE PUDO REGISTRAR");
            }
        }
        catch (IllegalArgumentException e)
        {
            // Mostramos el mensaje de validación del modelo
            JOptionPane.showMessageDialog(this, e.getMessage(),"ERROR DE VALIDACIÓN",JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnNuevaCategoriaActionPerformed

    private void btnEditarCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarCategoriaActionPerformed
        // TODO add your handling code here:
        int fila = tblCategorias.getSelectedRow();
        if (fila != -1)
        {
            Integer idCategoria = (Integer) tblCategorias.getValueAt(fila, 0);
            Categoria categoria_editar = controladorCategoria.buscarPorId(idCategoria);
            String nombreNuevo = JOptionPane.showInputDialog(this,"Ingrese el nuevo nombre:",categoria_editar.getNombreCategoria());

            if (nombreNuevo != null)
            {
                String descripcionNueva = JOptionPane.showInputDialog(this,"Ingrese la nueva descripcion:",categoria_editar.getDescripcion());

                if (descripcionNueva != null)
                {
                    try
                    {
                        // Creamos una categoría temporal para validar los datos
                        Categoria categoria_validada = new Categoria(idCategoria,nombreNuevo,descripcionNueva);

                        // Enviamos los datos validados al controlador
                        if (controladorCategoria.editar(idCategoria,categoria_validada.getNombreCategoria(),categoria_validada.getDescripcion()))
                        {
                            actualizarTablaCategorias();

                            JOptionPane.showMessageDialog(this,"CATEGORIA MODIFICADA CORRECTAMENTE");
                        }
                        else
                        {
                            JOptionPane.showMessageDialog(this,"NO SE PUDO MODIFICAR LA CATEGORIA");
                        }
                    }
                    catch (IllegalArgumentException e)
                    {
                        JOptionPane.showMessageDialog(this,e.getMessage(),"ERROR DE VALIDACIÓN",JOptionPane.WARNING_MESSAGE
                        );
                    }
                }
            }
        }
        else
        {
            JOptionPane.showMessageDialog(
                    this,
                    "SELECCIONE UNA CATEGORIA"
            );
        }
    }//GEN-LAST:event_btnEditarCategoriaActionPerformed

    private void btnEliminarCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarCategoriaActionPerformed
        // Obtenemos la fila seleccionada
        int fila = tblCategorias.getSelectedRow(); // Obtiene la fila seleccionada

    if (fila != -1)
    {
        Integer idCategoria = (Integer) tblCategorias.getValueAt(fila, 0);

        // Buscamos la categoría seleccionada
        Categoria categoria = controladorCategoria.buscarPorId(idCategoria);

        if (categoria != null)
        {
            // Solicita el nuevo nombre
            String nombreNuevo = JOptionPane.showInputDialog(
                this,
                "INGRESE EL NUEVO NOMBRE DE LA CATEGORÍA:",
                categoria.getNombreCategoria()
            );

            // Si cancela, termina el método
            if (nombreNuevo == null)
            {
                return;
            }

            // Solicita la nueva descripción
            String descripcionNueva = JOptionPane.showInputDialog(
                this,
                "INGRESE LA NUEVA DESCRIPCIÓN:",
                categoria.getDescripcion()
            );

            // Si cancela, termina el método
            if (descripcionNueva == null)
            {
                return;
            }

            try
            {
                // Validamos los datos mediante el modelo Categoria
                Categoria categoria_validada = new Categoria(
                    idCategoria,
                    nombreNuevo,
                    descripcionNueva
                );

                // Enviamos los datos al controlador para editar
                if (controladorCategoria.editar(
                        idCategoria,
                        categoria_validada.getNombreCategoria(),
                        categoria_validada.getDescripcion()))
                {
                    actualizarTablaCategorias();

                    JOptionPane.showMessageDialog(
                        this,
                        "CATEGORÍA MODIFICADA CORRECTAMENTE"
                    );
                }
                else
                {
                    JOptionPane.showMessageDialog(
                        this,
                        "NO SE PUDO MODIFICAR LA CATEGORÍA"
                    );
                }
            }
            catch (IllegalArgumentException e)
            {
                JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "ERROR DE VALIDACIÓN",
                    JOptionPane.WARNING_MESSAGE
                );
            }
        }
        else
        {
            JOptionPane.showMessageDialog(
                this,
                "NO SE ENCONTRÓ LA CATEGORÍA"
            );
        }
    }
    else
    {
        JOptionPane.showMessageDialog(
            this,
            "SELECCIONE UNA CATEGORÍA"
        );
    }
    }//GEN-LAST:event_btnEliminarCategoriaActionPerformed

    private void btnNuevoProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoProductoActionPerformed
        //solicitamos el nombre del producto
        //solicitamos el nombre del producto
        String nombre = JOptionPane.showInputDialog(this, "Ingrese el nombre del producto:");

        //verificamos si el usuario cancelo
        if (nombre == null)
        {
            return;
        }

        //eliminamos los espacios al inicio y al final
        nombre = nombre.trim();

        //verificamos que el nombre no este vacio
        if (nombre.isEmpty())
        {
            JOptionPane.showMessageDialog(this, "EL NOMBRE ES OBLIGATORIO");
            return;
        }

        //verificamos que el nombre solo contenga letras
        if (!nombre.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ]+(\\s+[a-zA-ZáéíóúÁÉÍÓÚñÑ]+)*"))
        {
            JOptionPane.showMessageDialog(this, "EL NOMBRE SOLO DEBE CONTENER LETRAS");
            return;
        }

        //solicitamos la talla del producto
        String talla = JOptionPane.showInputDialog(this, "Ingrese la talla del producto:");

        //verificamos si el usuario cancelo
        if (talla == null)
        {
            return;
        }

        //eliminamos los espacios al inicio y al final
        talla = talla.trim();

        //verificamos que la talla no este vacia
        if (talla.isEmpty())
        {
            JOptionPane.showMessageDialog(this, "LA TALLA ES OBLIGATORIA");
            return;
        }

        //solicitamos el color del producto
        String color = JOptionPane.showInputDialog(this, "Ingrese el color del producto:");

        //verificamos si el usuario cancelo
        if (color == null)
        {
            return;
        }

        //eliminamos los espacios al inicio y al final
        color = color.trim();

        //verificamos que el color no este vacio
        if (color.isEmpty())
        {
            JOptionPane.showMessageDialog(this, "EL COLOR ES OBLIGATORIO");
            return;
        }

        //verificamos que el color solo contenga letras
        if (!color.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ]+(\\s+[a-zA-ZáéíóúÁÉÍÓÚñÑ]+)*"))
        {
            JOptionPane.showMessageDialog(this, "EL COLOR SOLO DEBE CONTENER LETRAS");
            return;
        }

        //verificamos si existe un producto con la misma combinación de nombre, talla y color
        if (controladorProducto.existeProducto(nombre, talla, color))
        {
            JOptionPane.showMessageDialog(this, "EL PRODUCTO YA EXISTE");
            return;
        }

        //solicitamos el precio del producto
        String precioTexto = JOptionPane.showInputDialog(this, "Ingrese el precio del producto:");

        //verificamos si el usuario cancelo
        if (precioTexto == null)
        {
            return;
        }

        //eliminamos los espacios al inicio y al final
        precioTexto = precioTexto.trim();

        //verificamos que el precio no este vacio
        if (precioTexto.isEmpty())
        {
            JOptionPane.showMessageDialog(this, "EL PRECIO ES OBLIGATORIO");
            return;
        }

        //convertimos el precio a double
        double precio;

        try
        {
            precio = Double.parseDouble(precioTexto);
        }
        catch (NumberFormatException e)
        {
            JOptionPane.showMessageDialog(this, "EL PRECIO DEBE SER NUMERICO");
            return;
        }

        //solicitamos el stock del producto
        String stockTexto = JOptionPane.showInputDialog(this, "Ingrese el stock del producto:");
        //verificamos si el usuario cancelo
        if (stockTexto == null)
        {
            return;
        }
        //eliminamos los espacios al inicio y al final
        stockTexto = stockTexto.trim();
        //verificamos que el stock no este vacio
        if (stockTexto.isEmpty())
        {
            JOptionPane.showMessageDialog(this, "EL STOCK ES OBLIGATORIO");
            return;
        }
        //convertimos el stock a entero
        int stock;
        try
        {
            stock = Integer.parseInt(stockTexto);
        }
        catch (NumberFormatException e)
        {
            JOptionPane.showMessageDialog(this, "EL STOCK DEBE SER NUMERICO");
            return;
        }

        //obtenemos las categorias registradas
        ArrayList<Categoria> lista_categorias = controladorCategoria.obtenerTodos();

        //verificamos si existen categorias registradas
        if (lista_categorias.isEmpty())
        {
            JOptionPane.showMessageDialog(this, "NO EXISTEN CATEGORIAS REGISTRADAS");
            return;
        }

        //mostramos las categorias para seleccionar
        Categoria categoria_seleccionada = (Categoria) JOptionPane.showInputDialog(
                this,
                "Seleccione una categoria:",
                "Categoria del producto",
                JOptionPane.QUESTION_MESSAGE,
                null,
                lista_categorias.toArray(),
                lista_categorias.get(0)
        );

        //verificamos si el usuario cancelo la seleccion
        if (categoria_seleccionada == null)
        {
            return;
        }

        //creamos el objeto producto
        Producto producto_nuevo = new Producto(
                contadorProducto,
                nombre,
                talla,
                color,
                precio,
                stock,
                categoria_seleccionada
        );

        //registramos el producto en el controlador
        if (controladorProducto.agregar(producto_nuevo))
        {
            contadorProducto++;

            //actualizamos la tabla de productos
            actualizarTablaProductos();

            JOptionPane.showMessageDialog(this, "PRODUCTO REGISTRADO CORRECTAMENTE");
        }
        else
        {
            JOptionPane.showMessageDialog(this, "NO SE PUDO REGISTRAR EL PRODUCTO");
        }
    }//GEN-LAST:event_btnNuevoProductoActionPerformed

    private void btnEliminarProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarProductoActionPerformed
        // TODO add your handling code here:
        //obtenemos la fila seleccionada
        int fila = tblProductos.getSelectedRow();

        //verificamos que se haya seleccionado un producto
        if (fila != -1)
        {
            //obtenemos el ID del producto
            Integer idProducto = (Integer) tblProductos.getValueAt(fila, 0);

            //intentamos eliminar el producto
            if (controladorProducto.eliminar(idProducto))
            {
                //actualizamos la tabla de productos
                actualizarTablaProductos();

                JOptionPane.showMessageDialog(this, "PRODUCTO ELIMINADO CORRECTAMENTE");
            }
            else
            {
                JOptionPane.showMessageDialog(this, "NO SE PUDO ELIMINAR EL PRODUCTO");
            }
        }
        else
        {
            JOptionPane.showMessageDialog(this, "SELECCIONE UN PRODUCTO");
        }
    }//GEN-LAST:event_btnEliminarProductoActionPerformed

    private void btnNuevoClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoClienteActionPerformed
        // TODO add your handling code here:
        String[] tiposDocumento = {"DNI", "CE"};//Creamos un arreglo que contiene las opciones disponibles
        //MOSTRAMOS LAS OPCIONES
        String tipoDoc = (String) JOptionPane.showInputDialog(this,"Seleccione el tipo de documento:",
                "Tipo de documento",
                JOptionPane.QUESTION_MESSAGE,
                null,
                tiposDocumento,
                tiposDocumento[0]
        );
        //verificamos si se cancelo la seleccion
        if (tipoDoc == null)
        {
            return;
        }
        //solicitamos el numero de documento
        String nroDoc = JOptionPane.showInputDialog(this, "Ingrese el numero de documento:");
        //verificamos si se cancelo o esta vacio
        if (nroDoc == null || nroDoc.trim().isEmpty())
        {
            JOptionPane.showMessageDialog(this, "EL DOCUMENTO ES OBLIGATORIO");
            return;
        }
        //solicitamos los datos personales
        String nombre = JOptionPane.showInputDialog(this, "Ingrese el nombre:");
        String apellido_pa = JOptionPane.showInputDialog(this, "Ingrese el apellido paterno:");
        String apellido_ma = JOptionPane.showInputDialog(this, "Ingrese el apellido materno:");
        String telefono = JOptionPane.showInputDialog(this, "Ingrese el telefono:");
        //verificamos que no se haya cancelado o dejado campos vacios
        if (nombre == null || apellido_pa == null || apellido_ma == null || telefono == null
                || nombre.trim().isEmpty() || apellido_pa.trim().isEmpty()
                || apellido_ma.trim().isEmpty() || telefono.trim().isEmpty())
        {
            JOptionPane.showMessageDialog(this, "TODOS LOS CAMPOS SON OBLIGATORIOS");
            return;
        }
        //creamos el nuevo cliente
        Cliente cliente_nuevo = new Cliente(contadorCliente, tipoDoc, nroDoc.trim(),nombre.trim(), apellido_pa.trim(), apellido_ma.trim(), telefono.trim());
        //intentamos registrar el cliente
        if (controladorCliente.agregar(cliente_nuevo))
        {
            //incrementamos el contador
            contadorCliente++;

            //actualizamos la tabla
            actualizarTablaClientes();

            JOptionPane.showMessageDialog(this, "CLIENTE REGISTRADO CORRECTAMENTE");
        }
        else
        {   
            JOptionPane.showMessageDialog(this,
                    "LOS DATOS INGRESADOS SON INVALIDOS O EL DOCUMENTO YA ESTA REGISTRADO.\n"
                    + "VERIFIQUE LA INFORMACION E INTENTE NUEVAMENTE.",
                    "ERROR DE REGISTRO",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnNuevoClienteActionPerformed

    private void btnBuscarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarClienteActionPerformed
        //obtenemos el documento ingresado
        String nroDoc = txtBuscarCliente.getText().trim();
        //verificamos que no este vacio
        if (nroDoc.isEmpty())
        {
            actualizarTablaClientes();
            JOptionPane.showMessageDialog(this, "INGRESE UN DOCUMENTO PARA BUSCAR");
            return;
        }
        //buscamos el cliente por su documento
        Cliente cliente_buscar = controladorCliente.buscar(nroDoc);
        //obtenemos el modelo de la tabla
        javax.swing.table.DefaultTableModel modelo =(javax.swing.table.DefaultTableModel) tblClientes.getModel();

        //limpiamos la tabla
        modelo.setRowCount(0);

        //verificamos si encontramos al cliente
        if (cliente_buscar != null)
        {
            //unimos los apellidos
            String apellidos = cliente_buscar.getApellido_pa() + " "+ cliente_buscar.getApellido_ma();
            //agregamos el cliente encontrado
            modelo.addRow(new Object[]{
                cliente_buscar.getIdCliente(),
                cliente_buscar.getTipoDoc(),
                cliente_buscar.getNroDoc(),
                cliente_buscar.getNombre(),
                apellidos,
                cliente_buscar.getTelefono()
            });
        }
        else
        {
            JOptionPane.showMessageDialog(this, "CLIENTE NO ENCONTRADO");
        }
    }//GEN-LAST:event_btnBuscarClienteActionPerformed

    private void btnEditarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarClienteActionPerformed
        // TODO add your handling code here:
        //obtenemos la fila seleccionada
         int fila = tblClientes.getSelectedRow();

        // VERIFICAMOS QUE SE HAYA SELECCIONADO UN CLIENTE
        if (fila != -1)
        {
            // OBTENEMOS EL ID DEL CLIENTE
            int idCliente = (int) tblClientes.getValueAt(fila, 0);

            // BUSCAMOS AL CLIENTE
            Cliente cliente_editar = controladorCliente.buscarPorId(idCliente);

            // SOLICITAMOS EL TIPO DE DOCUMENTO
            String[] tiposDocumento = {"DNI", "CE"};

            String tipoDoc = (String) JOptionPane.showInputDialog(
                    this,
                    "Seleccione el tipo de documento:",
                    "Tipo de documento",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    tiposDocumento,
                    cliente_editar.getTipoDoc()
            );

            // VERIFICAMOS SI SE CANCELÓ
            if (tipoDoc == null)
            {
                return;
            }

            // SOLICITAMOS LOS NUEVOS DATOS
            String nroDoc = JOptionPane.showInputDialog(this,
                    "Ingrese el nuevo documento:", cliente_editar.getNroDoc());

            if (nroDoc == null)
            {
                return;
            }

            String nombre = JOptionPane.showInputDialog(this,
                    "Ingrese el nuevo nombre:", cliente_editar.getNombre());

            if (nombre == null)
            {
                return;
            }

            String apellido_pa = JOptionPane.showInputDialog(this,
                    "Ingrese el nuevo apellido paterno:", cliente_editar.getApellido_pa());

            if (apellido_pa == null)
            {
                return;
            }

            String apellido_ma = JOptionPane.showInputDialog(this,
                    "Ingrese el nuevo apellido materno:", cliente_editar.getApellido_ma());

            if (apellido_ma == null)
            {
                return;
            }

            String telefono = JOptionPane.showInputDialog(this,
                    "Ingrese el nuevo telefono:", cliente_editar.getTelefono());

            if (telefono == null)
            {
                return;
            }

            // INTENTAMOS MODIFICAR EL CLIENTE
            if (controladorCliente.editar(idCliente, tipoDoc, nroDoc,
                    nombre, apellido_pa, apellido_ma, telefono))
            {
                // ACTUALIZAMOS LA TABLA
                actualizarTablaClientes();

                JOptionPane.showMessageDialog(this,
                        "CLIENTE MODIFICADO CORRECTAMENTE");
            }
            else
            {
                JOptionPane.showMessageDialog(this,
                        "LOS DATOS INGRESADOS SON INVALIDOS O EL DOCUMENTO/TELEFONO YA ESTA REGISTRADO.\n"
                        + "VERIFIQUE LA INFORMACION E INTENTE NUEVAMENTE.",
                        "ERROR DE MODIFICACION",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
        else
        {
            JOptionPane.showMessageDialog(this,
                    "SELECCIONE UN CLIENTE");
        }
    }//GEN-LAST:event_btnEditarClienteActionPerformed

    private void btnEliminarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarClienteActionPerformed
        // TODO add your handling code here:
        //obtenemos la fila seleccionada
        int fila = tblClientes.getSelectedRow();

        //verificamos que se haya seleccionado un cliente
        if (fila != -1)
        {
            //obtenemos el ID del cliente
            int idCliente = (int) tblClientes.getValueAt(fila, 0);

            //intentamos eliminar al cliente
            if (controladorCliente.eliminar(idCliente))
            {
                //actualizamos la tabla
                actualizarTablaClientes();

                JOptionPane.showMessageDialog(this, "CLIENTE ELIMINADO CORRECTAMENTE");
            }
            else
            {
                JOptionPane.showMessageDialog(this, "NO SE PUDO ELIMINAR EL CLIENTE");
            }
        }
        else
        {
            JOptionPane.showMessageDialog(this, "SELECCIONE UN CLIENTE");
        }
    }//GEN-LAST:event_btnEliminarClienteActionPerformed

    private void btnLimpiarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarClienteActionPerformed
        // TODO add your handling code here:
        //limpiamos el campo de busqueda
        txtBuscarCliente.setText("");

        //actualizamos la tabla para mostrar todos los clientes
        actualizarTablaClientes();
    }//GEN-LAST:event_btnLimpiarClienteActionPerformed

    private void btnAgregarProductoVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarProductoVentaActionPerformed
        // TODO add your handling code here:
        if (cboProductoVenta.getSelectedIndex() > 0)//verifica que se haya elegido un producto
        {
            String cantidad_texto = txtCantidadVenta.getText().trim();//obtenemos la cantidad escrita

            if (cantidad_texto.matches("[0-9]{1,5}") && Integer.parseInt(cantidad_texto) > 0)//solo números y mayor a 0
            {
                int cantidad = Integer.parseInt(cantidad_texto);
                int idProducto = Integer.parseInt(cboProductoVenta.getSelectedItem().toString().split(" - ")[0]);//el id es lo primero del texto del combo
                Producto producto = controladorProducto.buscar(idProducto);//buscamos el producto en el controlador

                boolean ya_agregado = false;
                for (DetalleVenta dv : ventaActual.getLista_detalleVenta())//revisa si el producto ya está en el detalle
                {
                    if (dv.getProducto().getIdProducto().equals(producto.getIdProducto()))
                    {
                        ya_agregado = true;
                    }
                }

                if (ya_agregado)
                {
                    JOptionPane.showMessageDialog(this, "EL PRODUCTO YA ESTA EN EL DETALLE. QUITELO SI DESEA CAMBIAR LA CANTIDAD");
                }
                else if (cantidad > producto.getStock())
                {
                    JOptionPane.showMessageDialog(this, "STOCK INSUFICIENTE. DISPONIBLE: " + producto.getStock());
                }
                else
                {
                    DetalleVenta detalle_nuevo = new DetalleVenta(cantidad, producto.getPrecio(), producto);//el precio se toma del producto
                    ventaActual.agregarDetalle(detalle_nuevo);//agrega el producto a la venta
                    txtCantidadVenta.setText("");
                    actualizarTablaDetalleVenta();
                }
            }
            else
            {
                JOptionPane.showMessageDialog(this, "INGRESE UNA CANTIDAD VALIDA");
            }
        }
        else
        {
            JOptionPane.showMessageDialog(this, "SELECCIONE UN PRODUCTO");
        }
    }//GEN-LAST:event_btnAgregarProductoVentaActionPerformed

    private void btnQuitarProductoVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarProductoVentaActionPerformed
        // TODO add your handling code here:
        int fila = tblDetalleVenta.getSelectedRow();//obtiene la fila seleccionada.
        if (fila != -1)
        {
            ventaActual.getLista_detalleVenta().remove(fila);//quita el producto de la venta
            actualizarTablaDetalleVenta();//actualiza la tabla y el total
        }
        else
        {
            JOptionPane.showMessageDialog(this, "SELECCIONE UN PRODUCTO DEL DETALLE");
        }
        
    }//GEN-LAST:event_btnQuitarProductoVentaActionPerformed

    private void btnLimpiarVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarVentaActionPerformed
        // TODO add your handling code here:
         iniciarNuevaVenta();//deja la venta vacía
        cboClienteVenta.setSelectedIndex(0);
        if (empleadoSesion == null)//solo el administrador elige empleado
        {
            cboEmpleadoVenta.setSelectedIndex(0);
        }
        cboProductoVenta.setSelectedIndex(0);
    }//GEN-LAST:event_btnLimpiarVentaActionPerformed

    private void btnRegistrarVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarVentaActionPerformed
        // TODO add your handling code here:
        if (cboClienteVenta.getSelectedIndex() > 0 && cboEmpleadoVenta.getSelectedIndex() > 0)//verifica cliente y empleado
        {
            if (!ventaActual.getLista_detalleVenta().isEmpty())//verifica que haya productos
            {
                String[] metodos = {"Efectivo", "Yape", "Plin", "Tarjeta"};
                String metodo = (String) JOptionPane.showInputDialog(this, "Seleccione la forma de pago:", "FORMA DE PAGO",
                        JOptionPane.QUESTION_MESSAGE, null, metodos, metodos[0]);

                if (metodo != null)//si no canceló
                {
                    String doc_cliente = cboClienteVenta.getSelectedItem().toString().split(" - ")[0];//el documento es lo primero del texto
                    String doc_empleado = cboEmpleadoVenta.getSelectedItem().toString().split(" - ")[0];

                    Cliente cliente = controladorCliente.buscar(doc_cliente);//el cliente se busca en su controlador
                    Empleado empleado = (Empleado) controladorPersona.buscar(doc_empleado);//el empleado se busca en ControladorPersona
                    double total = ventaActual.calcularTotal();

                    ventaActual.setCliente(cliente);
                    ventaActual.setEmpleado(empleado);
                    ventaActual.setFormaPago(new FormaPago(LocalDate.now(), total, metodo));

                    if (controladorVenta.agregar(ventaActual))
                    {
                        for (DetalleVenta dv : ventaActual.getLista_detalleVenta())//descuenta el stock de cada producto vendido
                        {
                            dv.getProducto().actualizarStock(-dv.getCantidad());
                        }
                        JOptionPane.showMessageDialog(this, "VENTA REGISTRADA CORRECTAMENTE\nTOTAL: " + String.format("S/ %.2f", total) + "\nFORMA DE PAGO: " + metodo);

                        contadorVenta++;
                        iniciarNuevaVenta();//prepara una venta nueva
                        cargarCombosVenta();//actualiza el stock en el combo
                        actualizarTablaProductos();//actualiza el stock en la pestaña PRODUCTOS
                        txtBuscarVenta.setText("");//limpiamos el campo de busqueda del historial
                        actualizarTablaHistorial();//actualizamos el historial de ventas
                    }
                    else
                    {
                        JOptionPane.showMessageDialog(this, "NO SE PUDO REGISTRAR LA VENTA");
                    }
                }
            }
            else
            {
                JOptionPane.showMessageDialog(this, "AGREGUE AL MENOS UN PRODUCTO");
            }
        }
        else
        {
            JOptionPane.showMessageDialog(this, "SELECCIONE UN CLIENTE Y UN EMPLEADO");
        }

    }//GEN-LAST:event_btnRegistrarVentaActionPerformed

    private void tabModulosStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabModulosStateChanged
        // TODO add your handling code here:
        if (tabModulos.getSelectedComponent() == pnlVentas)
        {
            cargarCombosVenta();//recarga clientes, empleados y productos en los combos
        }
    }//GEN-LAST:event_tabModulosStateChanged

    private void btnCerrarSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarSesionActionPerformed
        
        int respuesta = JOptionPane.showConfirmDialog(this, "¿DESEA CERRAR SESION?", "CERRAR SESION", JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION)
        {
            this.setVisible(false);//oculta la ventana (no la cierra, así no se pierden los datos)
            new Login_(this).setVisible(true);//vuelve al login con la misma ventana principal
        }
    }//GEN-LAST:event_btnCerrarSesionActionPerformed

    private void btnBuscarVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarVentaActionPerformed
        //obtenemos el ID ingresado
        String texto = txtBuscarVenta.getText();

        int idVenta;

        try
        {
            idVenta = Integer.parseInt(texto.trim());
        }
        catch (NumberFormatException e)
        {
            JOptionPane.showMessageDialog(this, "INGRESE UN ID VALIDO");
            return;
        }

        //buscamos la venta en el controlador
        Venta v = controladorVenta.buscar(idVenta);

        //obtenemos el modelo de la tabla
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tblDetalleHistorial.getModel();

        //limpiamos la tabla
        modelo.setRowCount(0);

        //verificamos que exista la venta
        if (v != null)
        {
            //obtenemos los datos del cliente
            String cliente = v.getCliente().getNombre() + " " + v.getCliente().getApellido_pa();

            //obtenemos los datos del empleado
            String empleado = v.getEmpleado().getNombre() + " " + v.getEmpleado().getApellido_pa();

            //mostramos los datos de la venta encontrada
            modelo.addRow(new Object[]{
                v.getIdVenta(),
                v.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                cliente,
                empleado,
                v.getFormaPago().getMetodoPago(),
                v.getTotal()
            });

            //mostramos el total de la venta encontrada
            lblMontoTotalHistorial.setText("S/ " + v.getTotal());
        }
        else
        {
         lblMontoTotalHistorial.setText("S/ 0.00");
         JOptionPane.showMessageDialog(this, "VENTA NO ENCONTRADA");
        }
    }//GEN-LAST:event_btnBuscarVentaActionPerformed

    private void btnMostrarVentasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMostrarVentasActionPerformed
       //limpiamos el campo de busqueda
       txtBuscarVenta.setText("");
         //actualizamos la tabla para mostrar todas las ventas
         actualizarTablaHistorial();
    }//GEN-LAST:event_btnMostrarVentasActionPerformed

    private void txtBuscarVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarVentaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarVentaActionPerformed

    private void btnVerDetalleVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerDetalleVentaActionPerformed
        //obtenemos la fila seleccionada
        int fila = tblDetalleHistorial.getSelectedRow();

        //verificamos que se haya seleccionado una venta
        if (fila != -1)
        {
            //obtenemos el ID de la venta
            Integer idVenta = (Integer) tblDetalleHistorial.getValueAt(fila, 0);

            //buscamos la venta en el controlador
            Venta v = controladorVenta.buscar(idVenta);

            //guardamos los datos de la venta
            String detalle = "DETALLE DE VENTA N° " + v.getIdVenta() + "\n\n";

            //recorremos los productos vendidos
            for (DetalleVenta dv : v.getLista_detalleVenta())
            {
                detalle += "Producto: " + dv.getProducto().getNombre() + "\n";
                detalle += "Talla: " + dv.getProducto().getTalla() + "\n";
                detalle += "Color: " + dv.getProducto().getColor() + "\n";
                detalle += "Cantidad: " + dv.getCantidad() + "\n";
                detalle += "Precio: S/ " + dv.getPrecio() + "\n";
                detalle += "Subtotal: S/ " + dv.calcularSubtotal() + "\n";
                detalle += "-----------------------------------\n";
            }
            //agregamos el total de la venta
            detalle += "TOTAL: S/ " + v.getTotal();
            //mostramos el detalle de la venta
            JOptionPane.showMessageDialog(this, detalle);
        }
        else
        {
            JOptionPane.showMessageDialog(this, "SELECCIONE UNA VENTA");
        }
    }//GEN-LAST:event_btnVerDetalleVentaActionPerformed

    private void btnLimpiarHistorialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarHistorialActionPerformed
      //limpiamos el campo de busqueda
      txtBuscarVenta.setText("");

      //obtenemos el modelo de la tabla
      javax.swing.table.DefaultTableModel modelo =
              (javax.swing.table.DefaultTableModel) tblDetalleHistorial.getModel();

      //limpiamos las filas de la tabla
      modelo.setRowCount(0);

      //restablecemos el total
      lblMontoTotalHistorial.setText("S/ 0.00");
    }//GEN-LAST:event_btnLimpiarHistorialActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new VistaPrincipal().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregarProductoVenta;
    private javax.swing.JButton btnBuscarCategoria;
    private javax.swing.JButton btnBuscarCliente;
    private javax.swing.JButton btnBuscarVenta;
    private javax.swing.JButton btnCerrarSesion;
    private javax.swing.JButton btnEditarCategoria;
    private javax.swing.JButton btnEditarCliente;
    private javax.swing.JButton btnEditarProducto;
    private javax.swing.JButton btnEliminarCategoria;
    private javax.swing.JButton btnEliminarCliente;
    private javax.swing.JButton btnEliminarProducto;
    private javax.swing.JButton btnLimpiarCategoria;
    private javax.swing.JButton btnLimpiarCliente;
    private javax.swing.JButton btnLimpiarHistorial;
    private javax.swing.JButton btnLimpiarVenta;
    private javax.swing.JButton btnMostrarVentas;
    private javax.swing.JButton btnNuevaCategoria;
    private javax.swing.JButton btnNuevoCliente;
    private javax.swing.JButton btnNuevoProducto;
    private javax.swing.JButton btnQuitarProductoVenta;
    private javax.swing.JButton btnRegistrarVenta;
    private javax.swing.JButton btnVerDetalleVenta;
    private javax.swing.JComboBox<String> cboClienteVenta;
    private javax.swing.JComboBox<String> cboEmpleadoVenta;
    private javax.swing.JComboBox<String> cboProductoVenta;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblBuscarCategoria;
    private javax.swing.JLabel lblBuscarCliente;
    private javax.swing.JLabel lblBuscarVenta;
    private javax.swing.JLabel lblCantidadVenta;
    private javax.swing.JLabel lblClienteVenta;
    private javax.swing.JLabel lblEmpleadoVenta;
    private javax.swing.JLabel lblFechaVenta;
    private javax.swing.JLabel lblMontoTotalHistorial;
    private javax.swing.JLabel lblMontoTotalVenta;
    private javax.swing.JLabel lblProductoVenta;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblSubtituloCategorias;
    private javax.swing.JLabel lblSubtituloClientes;
    private javax.swing.JLabel lblSubtituloProductos;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTituloCategorias;
    private javax.swing.JLabel lblTituloClientes;
    private javax.swing.JLabel lblTituloHistorial;
    private javax.swing.JLabel lblTituloProductos;
    private javax.swing.JLabel lblTituloVentas;
    private javax.swing.JLabel lblTotalHistorial;
    private javax.swing.JLabel lblTotalVenta;
    private javax.swing.JPanel pnlAgregarProductoVenta;
    private javax.swing.JPanel pnlBusquedaCategorias;
    private javax.swing.JPanel pnlBusquedaClientes;
    private javax.swing.JPanel pnlCategorias;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JPanel pnlDatosHistorial;
    private javax.swing.JPanel pnlDatosVenta;
    private javax.swing.JPanel pnlDetalleHistorial;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlEncabezadoHistorial;
    private javax.swing.JPanel pnlEncabezadoVentas;
    private javax.swing.JPanel pnlHistorial;
    private javax.swing.JPanel pnlProductos;
    private javax.swing.JPanel pnlResumenVenta;
    private javax.swing.JPanel pnlTotaldeVentas;
    private javax.swing.JPanel pnlVentas;
    private javax.swing.JScrollPane spCategorias;
    private javax.swing.JScrollPane spClientes;
    private javax.swing.JScrollPane spDetalleVenta;
    private javax.swing.JScrollPane spProductos;
    private javax.swing.JTabbedPane tabModulos;
    private javax.swing.JTable tblCategorias;
    private javax.swing.JTable tblClientes;
    private javax.swing.JTable tblDetalleHistorial;
    private javax.swing.JTable tblDetalleVenta;
    private javax.swing.JTable tblProductos;
    private javax.swing.JTextField txtBuscarCategoria;
    private javax.swing.JTextField txtBuscarCliente;
    private javax.swing.JTextField txtBuscarVenta;
    private javax.swing.JTextField txtCantidadVenta;
    private javax.swing.JTextField txtFechaVenta;
    // End of variables declaration//GEN-END:variables
}

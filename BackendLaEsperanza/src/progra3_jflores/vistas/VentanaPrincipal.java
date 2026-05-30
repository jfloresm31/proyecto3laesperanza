package progra3_jflores.vistas;

import progra3_jflores.conexion.ConexionDB;
import progra3_jflores.controladores.ClienteControlador;
import progra3_jflores.controladores.DashboardControlador;
import progra3_jflores.controladores.PedidoControlador;
import progra3_jflores.controladores.ProductoControlador;
import progra3_jflores.modelos.Cliente;
import progra3_jflores.modelos.Pedido;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class VentanaPrincipal extends JFrame {

    private JPanel panelContenidoCentral;
    private CardLayout cardLayout;

    private PedidoControlador pedidoControlador = new PedidoControlador();
    private ClienteControlador clienteControlador = new ClienteControlador();
    private DashboardControlador dashboardControlador = new DashboardControlador();

    // Variables de Registro
    private JTextField txtRegNombre, txtRegCorreo, txtRegDireccion;
    private JComboBox<String> cmbRegNivelTech;
    
    // Variables de Kiosco/Checkout
    private JTextField txtCompClienteId, txtCompCantidad, txtKioscoToken;
    private JComboBox<String> cmbCompProductos;
    private JTextArea txtTicketOutput, txtKioscoOutput;
    
    // Variables de Tablas y Dashboard
    private DefaultTableModel modeloTablaCatalogo;
    private JPanel panelCards;

    // --- PALETA DE COLORES MODERN UI ---
    private Color colorSidebar = new Color(30, 41, 59);     
    private Color colorSidebarHover = new Color(51, 65, 85); 
    private Color colorPrimario = new Color(15, 157, 88); 
    private Color colorFondoGris = new Color(248, 249, 250); 
    private Color colorTextoOscuro = new Color(33, 37, 41);  
    private Color colorBlanco = Color.WHITE;
    private Color colorBorde = new Color(206, 212, 218);

    private Font fuenteMenu = new Font("Segoe UI", Font.BOLD, 14);
    private Font fuenteTitulo = new Font("Segoe UI", Font.BOLD, 22);
    private Font fuenteSubtitulo = new Font("Segoe UI", Font.BOLD, 16);
    private Font fuenteLabel = new Font("Segoe UI", Font.BOLD, 13);
    private Font fuenteTexto = new Font("Segoe UI", Font.PLAIN, 14);

    public VentanaPrincipal() {
        setTitle("La Esperanza - Panel de Administración Comercial");
        setSize(1150, 700); // 1. Hacemos la ventana principal mucho más ancha
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel contenedorBase = new JPanel(new BorderLayout());
        contenedorBase.setBackground(colorFondoGris);

        // ==========================================
        // SIDEBAR (MEDIDAS BLINDADAS CONTRA ESCALA WINDOWS)
        // ==========================================
        JPanel sidebar = new JPanel();
        sidebar.setBackground(colorSidebar);
        
        // 2. Obligamos a Java a darle 340 pixeles al menú, sin importar la escala
        sidebar.setPreferredSize(new Dimension(340, 0));
        sidebar.setMinimumSize(new Dimension(340, 0));
        sidebar.setMaximumSize(new Dimension(340, Integer.MAX_VALUE)); 
        
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(30, 20, 30, 20));

        JLabel lblBrand = new JLabel("LA ESPERANZA");
        lblBrand.setForeground(colorBlanco);
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblBrand.setMaximumSize(new Dimension(300, 50)); // Asegura que el título tampoco se corte
        sidebar.add(lblBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 50))); 

        JButton btnAppMobile = crearBotonMenu("Abrir App Cliente", "APP");
        JButton btnDash = crearBotonMenu("Inicio / Dashboard", "DASHBOARD");
        JButton btnReg = crearBotonMenu("Registro de Usuarios", "REGISTRO");
        JButton btnCat = crearBotonMenu("Catálogo de Productos", "CATALOGO");
        JButton btnPed = crearBotonMenu("Punto de Venta / Kiosco", "PEDIDOS");

        sidebar.add(btnAppMobile); sidebar.add(Box.createRigidArea(new Dimension(0, 30)));
        sidebar.add(btnDash); sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnReg);  sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnCat);  sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnPed);

        btnAppMobile.addActionListener(e -> new SimuladorAppCliente().setVisible(true));

        contenedorBase.add(sidebar, BorderLayout.WEST);

        // ==========================================
        // PANEL CENTRAL
        // ==========================================
        cardLayout = new CardLayout();
        panelContenidoCentral = new JPanel(cardLayout);
        panelContenidoCentral.setBackground(colorFondoGris);
        panelContenidoCentral.setBorder(new EmptyBorder(20, 25, 25, 25));

        panelContenidoCentral.add(crearPantallaDashboard(), "DASHBOARD");
        panelContenidoCentral.add(crearPantallaRegistro(), "REGISTRO");
        panelContenidoCentral.add(crearPantallaCatalogo(), "CATALOGO");
        panelContenidoCentral.add(crearPantallaPedidos(), "PEDIDOS");

        btnCat.addActionListener(e -> {
            cargarDatosTablaDinamica();
            cardLayout.show(panelContenidoCentral, "CATALOGO");
        });
        
        btnPed.addActionListener(e -> {
            cargarComboProductosAdmin();
            cardLayout.show(panelContenidoCentral, "PEDIDOS");
        });

        contenedorBase.add(panelContenidoCentral, BorderLayout.CENTER);
        add(contenedorBase);
    }

    // ==========================================
    // 1. DASHBOARD DINÁMICO
    // ==========================================
    private JPanel crearPantallaDashboard() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(colorFondoGris);

        JPanel panelTop = new JPanel(new BorderLayout());
        panelTop.setBackground(colorFondoGris);
        
        JLabel lblTitulo = new JLabel("Panel de Control Gerencial");
        lblTitulo.setFont(fuenteTitulo);
        lblTitulo.setForeground(colorTextoOscuro);
        panelTop.add(lblTitulo, BorderLayout.WEST);

        JButton btnActualizar = crearBotonAccion("Actualizar Métricas");
        btnActualizar.addActionListener(e -> cargarDatosDashboard());
        panelTop.add(btnActualizar, BorderLayout.EAST);

        panel.add(panelTop, BorderLayout.NORTH);

        panelCards = new JPanel(new GridLayout(1, 3, 20, 0));
        panelCards.setBackground(colorFondoGris);
        cargarDatosDashboard(); 

        panel.add(panelCards, BorderLayout.CENTER);
        return panel;
    }

    private void cargarDatosDashboard() {
        panelCards.removeAll(); 
        int totalClientes = dashboardControlador.getTotalAgricultores();
        int totalPedidos = dashboardControlador.getTotalPedidos();
        int porcentajeInt = dashboardControlador.getPorcentajeInternet();

        panelCards.add(crearCardMetrica("Total Agricultores", totalClientes + " Activos", new Color(59, 130, 246)));
        panelCards.add(crearCardMetrica("Órdenes de Compra", totalPedidos + " Pedidos", colorPrimario));
        panelCards.add(crearCardMetrica("Tasa de Conectividad", porcentajeInt + "% Internet", new Color(155, 89, 182)));

        panelCards.revalidate();
        panelCards.repaint();
    }

    // ==========================================
    // 2. REGISTRO DE CLIENTES
    // ==========================================
    private JPanel crearPantallaRegistro() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(colorBlanco);
        panel.setBorder(BorderFactory.createCompoundBorder(new LineBorder(colorBorde, 1, true), new EmptyBorder(30, 40, 30, 40)));

        JLabel lblTitulo = new JLabel("Afiliación de Nuevos Productores");
        lblTitulo.setFont(fuenteTitulo);
        lblTitulo.setForeground(colorTextoOscuro);
        panel.add(lblTitulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 15, 25));
        form.setBackground(colorBlanco);

        form.add(crearLabelForm("Nombre Completo:"));
        txtRegNombre = crearTextField(); form.add(txtRegNombre);

        form.add(crearLabelForm("Correo Electrónico (Login):"));
        txtRegCorreo = crearTextField(); form.add(txtRegCorreo);

        form.add(crearLabelForm("Dirección / Aldea:"));
        txtRegDireccion = crearTextField(); form.add(txtRegDireccion);

        form.add(crearLabelForm("Nivel Tecnológico:"));
        String[] opcionesTech = {"Smartphone (Internet)", "Teléfono Básico (Offline)"};
        cmbRegNivelTech = new JComboBox<>(opcionesTech);
        cmbRegNivelTech.setFont(fuenteTexto);
        form.add(cmbRegNivelTech);

        JButton btnGuardarUser = crearBotonAccion("Guardar Productor");
        form.add(new JLabel(""));
        form.add(btnGuardarUser);

        panel.add(form, BorderLayout.CENTER);

        btnGuardarUser.addActionListener(e -> {
            String nombre = txtRegNombre.getText().trim();
            String correo = txtRegCorreo.getText().trim();
            String dir = txtRegDireccion.getText().trim();
            String tech = cmbRegNivelTech.getSelectedIndex() == 0 ? "Smartphone" : "Basico";

            if(nombre.isEmpty() || correo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nombre y Correo son campos obligatorios.");
                return;
            }

            Cliente nuevo = new Cliente(correo, nombre, dir, tech);
            if(clienteControlador.registrarCliente(nuevo)) {
                JOptionPane.showMessageDialog(this, "Productor registrado en el sistema exitosamente.");
                txtRegNombre.setText(""); txtRegCorreo.setText(""); txtRegDireccion.setText("");
                cargarDatosDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Error al registrar en la base de datos.");
            }
        });

        return panel;
    }

    // ==========================================
    // 3. CATÁLOGO CENTRAL 
    // ==========================================
    private JPanel crearPantallaCatalogo() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(colorBlanco);
        panel.setBorder(BorderFactory.createCompoundBorder(new LineBorder(colorBorde, 1, true), new EmptyBorder(20, 20, 20, 20)));

        JPanel panelTop = new JPanel(new BorderLayout());
        panelTop.setBackground(colorBlanco);
        JLabel lblTitulo = new JLabel("Inventario Central de la Asociación");
        lblTitulo.setFont(fuenteTitulo);
        lblTitulo.setForeground(colorTextoOscuro);
        panelTop.add(lblTitulo, BorderLayout.WEST);
        
        JButton btnRefrescar = crearBotonAccion("Refrescar Inventario");
        btnRefrescar.addActionListener(e -> cargarDatosTablaDinamica());
        panelTop.add(btnRefrescar, BorderLayout.EAST);
        
        panel.add(panelTop, BorderLayout.NORTH);

        String[] columnas = {"ID", "Producto", "Categoría", "Precio Estándar", "Stock Actual"};
        modeloTablaCatalogo = new DefaultTableModel(columnas, 0);
        JTable tabla = new JTable(modeloTablaCatalogo);
        tabla.setFont(fuenteTexto);
        tabla.setRowHeight(35);
        tabla.getTableHeader().setFont(fuenteLabel);
        tabla.getTableHeader().setBackground(colorSidebar);
        tabla.getTableHeader().setForeground(colorBlanco);
        
        cargarDatosTablaDinamica(); 

        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    private void cargarDatosTablaDinamica() {
        modeloTablaCatalogo.setRowCount(0); 
        ConexionDB db = new ConexionDB();
        try (Connection con = db.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM producto");
             ResultSet rs = ps.executeQuery()) {
            
            while(rs.next()) {
                modeloTablaCatalogo.addRow(new Object[]{
                    rs.getInt("id_producto"),
                    rs.getString("nombre"),
                    rs.getString("categoria"),
                    "Q. " + rs.getDouble("precio_unitario"),
                    rs.getInt("stock_disponible") + " Unidades"
                });
            }
        } catch(Exception e) {
            System.out.println("Error al cargar la tabla: " + e.getMessage());
        }
    }

    // ==========================================
    // 4. PUNTO DE VENTA Y KIOSCO
    // ==========================================
    private JPanel crearPantallaPedidos() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 0));
        panel.setBackground(colorFondoGris);

        JPanel panelCompra = new JPanel(new BorderLayout(10, 10));
        panelCompra.setBackground(colorBlanco);
        panelCompra.setBorder(BorderFactory.createCompoundBorder(new LineBorder(colorBorde, 1, true), new EmptyBorder(15, 20, 15, 20)));
        
        JLabel lblTituloCompra = new JLabel("Punto de Venta / Kiosco");
        lblTituloCompra.setFont(fuenteSubtitulo);
        panelCompra.add(lblTituloCompra, BorderLayout.NORTH);

        JPanel formCompra = new JPanel(new GridLayout(3, 2, 10, 15));
        formCompra.setBackground(colorBlanco);
        
        formCompra.add(crearLabelForm("ID Cliente:"));
        txtCompClienteId = crearTextField(); txtCompClienteId.setText("1");
        formCompra.add(txtCompClienteId);

        formCompra.add(crearLabelForm("Seleccionar Producto:"));
        cmbCompProductos = new JComboBox<>();
        cmbCompProductos.setFont(fuenteTexto);
        formCompra.add(cmbCompProductos);

        formCompra.add(crearLabelForm("Cantidad:"));
        txtCompCantidad = crearTextField();
        formCompra.add(txtCompCantidad);

        JButton btnComprar = crearBotonAccion("Procesar Venta en Kiosco");
        
        JPanel leftCenter = new JPanel(new BorderLayout(10,10));
        leftCenter.setBackground(colorBlanco);
        leftCenter.add(formCompra, BorderLayout.NORTH);
        
        txtTicketOutput = new JTextArea();
        txtTicketOutput.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtTicketOutput.setEditable(false);
        txtTicketOutput.setBorder(new LineBorder(colorBorde));
        leftCenter.add(new JScrollPane(txtTicketOutput), BorderLayout.CENTER);

        panelCompra.add(leftCenter, BorderLayout.CENTER);
        panelCompra.add(btnComprar, BorderLayout.SOUTH);

        JPanel panelKiosco = new JPanel(new BorderLayout(10, 10));
        panelKiosco.setBackground(colorBlanco);
        panelKiosco.setBorder(BorderFactory.createCompoundBorder(new LineBorder(colorBorde, 1, true), new EmptyBorder(15, 20, 15, 20)));
        
        JLabel lblTituloKiosco = new JLabel("Módulo de Despacho Digital");
        lblTituloKiosco.setFont(fuenteSubtitulo);
        panelKiosco.add(lblTituloKiosco, BorderLayout.NORTH);

        JPanel formKiosco = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        formKiosco.setBackground(colorBlanco);
        
        formKiosco.add(crearLabelForm("Token Digital:"));
        txtKioscoToken = crearTextField();
        txtKioscoToken.setPreferredSize(new Dimension(120, 35));
        formKiosco.add(txtKioscoToken);

        JButton btnValidar = crearBotonAccion("Validar");
        formKiosco.add(btnValidar);

        panelKiosco.add(formKiosco, BorderLayout.NORTH);

        txtKioscoOutput = new JTextArea();
        txtKioscoOutput.setBackground(colorSidebar);
        txtKioscoOutput.setForeground(colorBlanco);
        txtKioscoOutput.setFont(new Font("Monospaced", Font.BOLD, 14));
        txtKioscoOutput.setEditable(false);
        txtKioscoOutput.setMargin(new Insets(15,15,15,15));
        panelKiosco.add(new JScrollPane(txtKioscoOutput), BorderLayout.CENTER);

        panel.add(panelCompra);
        panel.add(panelKiosco);

        btnComprar.addActionListener(e -> {
            try {
                int idCliente = Integer.parseInt(txtCompClienteId.getText().trim());
                int cant = Integer.parseInt(txtCompCantidad.getText().trim());
                
                String seleccion = cmbCompProductos.getSelectedItem().toString();
                String[] partes = seleccion.split(" - ");
                int idProd = Integer.parseInt(partes[0]);
                double precio = Double.parseDouble(partes[2].split(" ")[0].replace("Q", ""));
                int stockDisp = Integer.parseInt(partes[2].split("Stock: ")[1].replace(")", ""));

                if (cant > stockDisp) {
                    JOptionPane.showMessageDialog(this, "La cantidad supera el stock en la base de datos.");
                    return;
                }

                double total = precio * cant;
                Pedido p = new Pedido(idCliente, "Kiosco", "Efectivo", total);
                
                if(pedidoControlador.procesarCheckout(p)) {
                    ProductoControlador pc = new ProductoControlador();
                    pc.actualizarStock(idProd, cant, true);
                    
                    txtTicketOutput.setText(
                        "======= TICKET KIOSCO =======\n\n" +
                        " Producto: " + partes[1] + "\n" +
                        " Cantidad: " + cant + "\n" +
                        " Total a Pagar: Q. " + total + "\n" +
                        "-----------------------------\n" +
                        " TOKEN DIGITAL: " + p.getCodigoDigitalEntrega() + "\n" +
                        "============================="
                    );
                    txtCompCantidad.setText("");
                    cargarComboProductosAdmin(); 
                }
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(this, "Verifique que todos los datos sean correctos.");
            }
        });

        btnValidar.addActionListener(e -> {
            String token = txtKioscoToken.getText().trim();
            if(!token.isEmpty()) {
                String res = pedidoControlador.buscarPedidoPorCodigo(token);
                txtKioscoOutput.setText("\n" + res);
            }
        });

        return panel;
    }

    private void cargarComboProductosAdmin() {
        if(cmbCompProductos != null) {
            cmbCompProductos.removeAllItems();
            ProductoControlador pc = new ProductoControlador();
            List<String> items = pc.obtenerCatalogoDinamico();
            for(String item : items) {
                cmbCompProductos.addItem(item);
            }
        }
    }

    // ==========================================
    // UTILIDADES DE DISEÑO
    // ==========================================
    private JLabel crearLabelForm(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(fuenteLabel);
        lbl.setForeground(colorTextoOscuro);
        return lbl;
    }

    // 3. Forzamos los botones a tener 320 de ancho para que el texto respire
    private JButton crearBotonMenu(String texto, String targetCard) {
        JButton btn = new JButton("  " + texto);
        btn.setFont(fuenteMenu);
        btn.setForeground(colorBlanco);
        btn.setBackground(colorSidebar);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setPreferredSize(new Dimension(320, 45));
        btn.setMaximumSize(new Dimension(320, 45)); 
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> cardLayout.show(panelContenidoCentral, targetCard));
        return btn;
    }

    private JTextField crearTextField() {
        JTextField t = new JTextField();
        t.setFont(fuenteTexto);
        t.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(colorBorde, 1, true),
            new EmptyBorder(8, 10, 8, 10)
        ));
        return t;
    }

    private JButton crearBotonAccion(String texto) {
        JButton b = new JButton(texto);
        b.setFont(fuenteLabel);
        b.setBackground(colorPrimario);
        b.setForeground(colorBlanco);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false); 
        b.setOpaque(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10, 15, 10, 15));
        return b;
    }

    private JPanel crearCardMetrica(String titulo, String valor, Color colorLinea) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(colorBlanco);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(colorBorde, 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(fuenteLabel);
        lblTit.setForeground(new Color(108, 117, 125));

        JLabel lblVal = new JLabel(valor);
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblVal.setForeground(colorTextoOscuro);

        JPanel barraIndicadora = new JPanel();
        barraIndicadora.setBackground(colorLinea);
        barraIndicadora.setPreferredSize(new Dimension(6, 0));

        card.add(barraIndicadora, BorderLayout.WEST);
        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblVal, BorderLayout.CENTER);

        return card;
    }
}
package progra3_jflores.vistas;

import progra3_jflores.controladores.ClienteControlador;
import progra3_jflores.controladores.PedidoControlador;
import progra3_jflores.controladores.ProductoControlador;
import progra3_jflores.modelos.Cliente;
import progra3_jflores.modelos.Pedido;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

public class SimuladorAppCliente extends JFrame {

    private CardLayout cardLayout;
    private JPanel panelPantallas;
    
    // --- VARIABLES DE SESIÓN GLOBALES ---
    private int idClienteActual = 0; 
    private String nombreClienteActual = "";
    private String direccionClienteActual = "";

    // --- VARIABLES DE COMPRA ---
    private List<Integer> carritoIds = new ArrayList<>();
    private List<Integer> carritoCantidades = new ArrayList<>();
    private StringBuilder resumenCarrito = new StringBuilder();
    private double totalCalculado = 0.0;
    private String tipoEntregaSeleccionado = "";
    private String metodoPagoSeleccionado = "Efectivo";
    private String tokenGeneradoFinal = "";

    // --- VARIABLES DE VENTA ---
    private int idProductoVender = 0;
    private int cantidadVender = 0;
    private double totalRecibir = 0.0;
    private String metodoCobro = "Efectivo";

    // --- COMPONENTES VISUALES DINÁMICOS (SOLUCIÓN AL ERROR ROJO) ---
    private JComboBox<String> cmbCatalogoDinamico; // ¡Aquí está la variable que faltaba!
    private JComboBox<String> cmbVentaDinamica;
    private JLabel lblResumenConfirmacion, lblTicketFinal, lblMontoRecibir, lblResumenVenta;
    private JTextArea txtCarritoVisual; 
    private JLabel lblTotalCarrito, lblInfoCliente, lblInfoDireccion;
    private JButton btnConfirmarPago;

    // --- DISEÑO ---
    private Color colorVerdeApp = new Color(15, 157, 88);       
    private Color colorFondo = new Color(248, 249, 250);        
    private Color colorBlanco = Color.WHITE;                    
    private Color colorTextoDark = new Color(33, 37, 41);       
    private Font fuenteAppTitle = new Font("Segoe UI", Font.BOLD, 18);
    private Font fuenteTitulo = new Font("Segoe UI", Font.BOLD, 15);
    private Font fuenteTexto = new Font("Segoe UI", Font.PLAIN, 13);
    private Font fuenteBoton = new Font("Segoe UI", Font.BOLD, 13);

    public SimuladorAppCliente() {
        setTitle("App Cliente - La Esperanza");
        setSize(370, 680); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        panelPantallas = new JPanel(cardLayout);
        panelPantallas.setBackground(colorFondo);

        panelPantallas.add(crearPantallaLogin(), "LOGIN");
        panelPantallas.add(crearPantallaRegistroCliente(), "REGISTRO_APP"); 
        panelPantallas.add(crearPantallaActividad(), "ACTIVIDAD");
        
        panelPantallas.add(crearPantallaComprar(), "COMPRAR");
        panelPantallas.add(crearPantallaTipoEntrega(), "ENTREGA");
        panelPantallas.add(crearPantallaConfirmar(), "CONFIRMAR");
        panelPantallas.add(crearPantallaPedidoConfirmado(), "EXITO_COMPRA");

        panelPantallas.add(crearPantallaVenderCatalogo(), "VENDER_CATALOGO");
        panelPantallas.add(crearPantallaVenderPago(), "VENDER_PAGO");
        panelPantallas.add(crearPantallaVenderConfirmar(), "VENDER_CONFIRMAR");
        panelPantallas.add(crearPantallaVentaExitosa(), "EXITO_VENTA");

        add(panelPantallas);
    }

    // ==========================================
    // 1. LOGIN Y REGISTRO
    // ==========================================
    private JPanel crearPantallaLogin() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(colorBlanco);

        JPanel panelTop = new JPanel(new BorderLayout());
        panelTop.setBackground(colorVerdeApp);
        panelTop.setPreferredSize(new Dimension(360, 150));
        JLabel lblLogo = new JLabel("LA ESPERANZA", SwingConstants.CENTER);
        lblLogo.setForeground(colorBlanco); lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        panelTop.add(lblLogo, BorderLayout.CENTER);
        panel.add(panelTop, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
        panelCentro.setBackground(colorBlanco);
        panelCentro.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel lblInstruccion = new JLabel("Ingresa tu Correo Electrónico");
        lblInstruccion.setFont(fuenteTitulo); lblInstruccion.setForeground(colorTextoDark);
        lblInstruccion.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelCentro.add(lblInstruccion);
        panelCentro.add(Box.createRigidArea(new Dimension(0, 15)));

        JTextField txtCorreo = crearTextField();
        txtCorreo.setMaximumSize(new Dimension(250, 40));
        panelCentro.add(txtCorreo);
        panelCentro.add(Box.createRigidArea(new Dimension(0, 30)));

        JButton btnLogin = crearBotonPrimario("Ingresar");
        btnLogin.setMaximumSize(new Dimension(250, 45));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelCentro.add(btnLogin);
        
        panelCentro.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton btnRegistrar = crearBotonSecundario("Crear Cuenta Nueva");
        btnRegistrar.setMaximumSize(new Dimension(250, 45));
        btnRegistrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelCentro.add(btnRegistrar);

        panel.add(panelCentro, BorderLayout.CENTER);

        btnLogin.addActionListener(e -> {
            String correo = txtCorreo.getText().trim();
            if(!correo.contains("@")) {
                mostrarAlerta("Por favor, ingrese un correo válido.");
                return;
            }

            ClienteControlador ctrl = new ClienteControlador();
            String[] datos = ctrl.buscarClientePorCorreo(correo);

            if (datos != null) {
                idClienteActual = Integer.parseInt(datos[0]);
                nombreClienteActual = datos[1];
                direccionClienteActual = datos[2];
                cardLayout.show(panelPantallas, "ACTIVIDAD"); 
            } else {
                mostrarAlerta("Correo no registrado. Por favor crea una cuenta nueva.");
            }
        });

        btnRegistrar.addActionListener(e -> {
            txtCorreo.setText("");
            cardLayout.show(panelPantallas, "REGISTRO_APP");
        });

        return panel;
    }

    private JPanel crearPantallaRegistroCliente() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(colorFondo);
        panel.add(crearHeaderApp("Crear Cuenta"), BorderLayout.NORTH);

        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
        panelCentro.setBorder(new EmptyBorder(20, 25, 20, 25));
        panelCentro.setBackground(colorFondo);

        panelCentro.add(crearLabelForm("Nombre Completo:"));
        JTextField txtNombre = crearTextField();
        txtNombre.setMaximumSize(new Dimension(320, 40));
        panelCentro.add(txtNombre);
        panelCentro.add(Box.createRigidArea(new Dimension(0, 15)));

        panelCentro.add(crearLabelForm("Correo Electrónico:"));
        JTextField txtCorreo = crearTextField();
        txtCorreo.setMaximumSize(new Dimension(320, 40));
        panelCentro.add(txtCorreo);
        panelCentro.add(Box.createRigidArea(new Dimension(0, 15)));

        panelCentro.add(crearLabelForm("Dirección exacta:"));
        JTextField txtDireccion = crearTextField();
        txtDireccion.setMaximumSize(new Dimension(320, 40));
        panelCentro.add(txtDireccion);

        panel.add(panelCentro, BorderLayout.CENTER);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlBotones.setBackground(colorFondo);
        JButton btnCancelar = crearBotonSecundario("Cancelar");
        JButton btnGuardar = crearBotonPrimario("Registrarme");
        pnlBotones.add(btnCancelar); pnlBotones.add(btnGuardar);
        panel.add(pnlBotones, BorderLayout.SOUTH);

        btnGuardar.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            String correo = txtCorreo.getText().trim();
            String direccion = txtDireccion.getText().trim();

            if (nombre.isEmpty() || correo.isEmpty() || direccion.isEmpty()) {
                mostrarAlerta("Todos los campos son obligatorios.");
                return;
            }
            if (!correo.contains("@")) {
                mostrarAlerta("El correo ingresado no es válido.");
                return;
            }

            Cliente nuevoCliente = new Cliente(correo, nombre, direccion, "Smartphone");
            ClienteControlador ctrl = new ClienteControlador();
            
            if (ctrl.registrarCliente(nuevoCliente)) {
                JOptionPane.showMessageDialog(this, "¡Cuenta creada exitosamente! Bienvenido.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                
                String[] datos = ctrl.buscarClientePorCorreo(correo);
                if (datos != null) {
                    idClienteActual = Integer.parseInt(datos[0]);
                    nombreClienteActual = datos[1];
                    direccionClienteActual = datos[2];
                    
                    txtNombre.setText(""); txtCorreo.setText(""); txtDireccion.setText("");
                    cardLayout.show(panelPantallas, "ACTIVIDAD");
                }
            } else {
                mostrarAlerta("Error al conectar con la base de datos.");
            }
        });

        btnCancelar.addActionListener(e -> cardLayout.show(panelPantallas, "LOGIN"));
        return panel;
    }

    // ==========================================
    // 2. ACTIVIDAD
    // ==========================================
    private JPanel crearPantallaActividad() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(colorFondo);
        
        JPanel panelTop = crearHeaderApp("Bienvenido"); 
        JLabel lblTituloHeader = (JLabel) panelTop.getComponent(0);
        
        panel.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                String nombreCorto = nombreClienteActual.split(" ")[0];
                lblTituloHeader.setText("  Hola, " + nombreCorto);
            }
        });
        panel.add(panelTop, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
        panelCentro.setBackground(colorFondo);
        panelCentro.setBorder(new EmptyBorder(50, 40, 50, 40));

        JButton btnComprar = crearBotonPrimario("Realizar Compra");
        btnComprar.setMaximumSize(new Dimension(280, 50));
        btnComprar.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton btnVender = crearBotonPrimario("Ofrecer Cosecha");
        btnVender.setMaximumSize(new Dimension(280, 50));
        btnVender.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton btnCerrarSesion = crearBotonSecundario("Cerrar Sesión");
        btnCerrarSesion.setMaximumSize(new Dimension(280, 40));
        btnCerrarSesion.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelCentro.add(btnComprar);
        panelCentro.add(Box.createRigidArea(new Dimension(0, 30)));
        panelCentro.add(btnVender);
        panelCentro.add(Box.createRigidArea(new Dimension(0, 50)));
        panelCentro.add(btnCerrarSesion);

        panel.add(panelCentro, BorderLayout.CENTER);

        btnComprar.addActionListener(e -> {
            actualizarComboProductos(); 
            cardLayout.show(panelPantallas, "COMPRAR");
        });
        btnVender.addActionListener(e -> {
            actualizarComboProductos();
            cardLayout.show(panelPantallas, "VENDER_CATALOGO");
        });
        
        btnCerrarSesion.addActionListener(e -> {
            idClienteActual = 0; nombreClienteActual = ""; direccionClienteActual = "";
            cardLayout.show(panelPantallas, "LOGIN");
        });

        return panel;
    }

    // ==========================================
    // 3. FLUJO COMPRAS 
    // ==========================================
    private JPanel crearPantallaComprar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(colorFondo);
        panel.add(crearHeaderApp("Catálogo Disponible"), BorderLayout.NORTH);

        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
        panelCentro.setBorder(new EmptyBorder(15, 20, 10, 20));
        panelCentro.setBackground(colorFondo);
        
        panelCentro.add(crearLabelForm("Producto (Desde BD):"));
        cmbCatalogoDinamico = new JComboBox<>(); 
        cmbCatalogoDinamico.setMaximumSize(new Dimension(320, 35));
        panelCentro.add(cmbCatalogoDinamico);
        panelCentro.add(Box.createRigidArea(new Dimension(0, 10)));

        panelCentro.add(crearLabelForm("Cantidad:"));
        JTextField txtCantidad = crearTextField();
        txtCantidad.setMaximumSize(new Dimension(100, 35));
        panelCentro.add(txtCantidad);
        panelCentro.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton btnAgregar = crearBotonSecundario("Agregar al Carrito");
        btnAgregar.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelCentro.add(btnAgregar);
        panelCentro.add(Box.createRigidArea(new Dimension(0, 15)));

        txtCarritoVisual = new JTextArea(5, 20);
        txtCarritoVisual.setEditable(false);
        txtCarritoVisual.setFont(fuenteTexto);
        JScrollPane scroll = new JScrollPane(txtCarritoVisual);
        scroll.setBorder(BorderFactory.createTitledBorder("Mi Carrito"));
        panelCentro.add(scroll);

        lblTotalCarrito = new JLabel("Total Actual: Q.0.00");
        lblTotalCarrito.setFont(fuenteTitulo); lblTotalCarrito.setForeground(colorVerdeApp);
        panelCentro.add(lblTotalCarrito);

        panel.add(panelCentro, BorderLayout.CENTER);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlBotones.setBackground(colorFondo);
        JButton btnCancelar = crearBotonSecundario("Vaciar y Salir");
        JButton btnSiguiente = crearBotonPrimario("Siguiente");
        pnlBotones.add(btnCancelar); pnlBotones.add(btnSiguiente);
        panel.add(pnlBotones, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> {
            try {
                if (cmbCatalogoDinamico.getSelectedItem() == null) return;
                String seleccion = cmbCatalogoDinamico.getSelectedItem().toString();
                int qty = Integer.parseInt(txtCantidad.getText().trim());
                
                String[] partes = seleccion.split(" - ");
                int idProd = Integer.parseInt(partes[0]);
                String nombre = partes[1];
                double precio = Double.parseDouble(partes[2].split(" ")[0].replace("Q", ""));
                int stockDisp = Integer.parseInt(partes[2].split("Stock: ")[1].replace(")", ""));

                if (qty <= 0 || qty > stockDisp) {
                    mostrarAlerta("Cantidad no válida o supera el stock en BD.");
                    return;
                }

                carritoIds.add(idProd);
                carritoCantidades.add(qty);
                totalCalculado += (precio * qty);
                resumenCarrito.append(qty).append("x ").append(nombre).append(" (Q").append(precio*qty).append(")\n");
                
                txtCarritoVisual.setText(resumenCarrito.toString());
                lblTotalCarrito.setText("Total Actual: Q." + String.format("%.2f", totalCalculado));
                txtCantidad.setText("");

            } catch (Exception ex) { mostrarAlerta("Ingrese una cantidad válida."); }
        });

        btnSiguiente.addActionListener(e -> {
            if(carritoIds.isEmpty()) mostrarAlerta("El carrito está vacío.");
            else cardLayout.show(panelPantallas, "ENTREGA");
        });

        btnCancelar.addActionListener(e -> {
            limpiarCarrito();
            cardLayout.show(panelPantallas, "ACTIVIDAD");
        });

        return panel;
    }

    private void actualizarComboProductos() {
        // Actualiza el catálogo de COMPRAS (solo con stock)
        if(cmbCatalogoDinamico != null) {
            cmbCatalogoDinamico.removeAllItems();
            ProductoControlador pc = new ProductoControlador();
            List<String> items = pc.obtenerCatalogoDinamico();
            for(String item : items) cmbCatalogoDinamico.addItem(item);
        }
        
        // Actualiza el catálogo de VENTAS (muestra todos los productos de la BD)
        if(cmbVentaDinamica != null) {
            cmbVentaDinamica.removeAllItems();
            ProductoControlador pc = new ProductoControlador();
            List<String> items = pc.obtenerCatalogoParaVender(); // <-- AQUÍ LLAMAMOS AL MÉTODO NUEVO
            for(String item : items) cmbVentaDinamica.addItem(item);
        }
    }

    private void limpiarCarrito() {
        carritoIds.clear(); carritoCantidades.clear();
        resumenCarrito.setLength(0); totalCalculado = 0;
        if(txtCarritoVisual != null) txtCarritoVisual.setText("");
        if(lblTotalCarrito != null) lblTotalCarrito.setText("Total Actual: Q.0.00");
    }

    private JPanel crearPantallaTipoEntrega() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(colorFondo);
        panel.add(crearHeaderApp("Envío"), BorderLayout.NORTH);

        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
        panelCentro.setBorder(new EmptyBorder(30, 25, 30, 25));
        panelCentro.setBackground(colorFondo);

        JRadioButton rbDomicilio = new JRadioButton("  Envío a Domicilio");
        JRadioButton rbKiosco = new JRadioButton("  Retiro en Kiosco (Gratis)");
        rbKiosco.setSelected(true); 

        ButtonGroup bgEntrega = new ButtonGroup();
        bgEntrega.add(rbDomicilio); bgEntrega.add(rbKiosco);

        rbDomicilio.setBackground(colorFondo); rbDomicilio.setFont(fuenteTitulo);
        rbKiosco.setBackground(colorFondo); rbKiosco.setFont(fuenteTitulo);

        panelCentro.add(crearLabelForm("¿Cómo recibirás tu pedido?"));
        panelCentro.add(Box.createRigidArea(new Dimension(0,20)));
        panelCentro.add(rbDomicilio); 
        panelCentro.add(Box.createRigidArea(new Dimension(0,15)));
        panelCentro.add(rbKiosco);

        panel.add(panelCentro, BorderLayout.CENTER);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlBotones.setBackground(colorFondo);
        JButton btnSiguiente = crearBotonPrimario("Confirmar Entrega");
        pnlBotones.add(btnSiguiente);
        panel.add(pnlBotones, BorderLayout.SOUTH);

        btnSiguiente.addActionListener(e -> {
            tipoEntregaSeleccionado = rbDomicilio.isSelected() ? "Domicilio" : "Kiosco";
            actualizarTextoConfirmacion(); 
            cardLayout.show(panelPantallas, "CONFIRMAR");
        });

        return panel;
    }

    private JPanel crearPantallaConfirmar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(colorFondo);
        panel.add(crearHeaderApp("Confirmar Pedido"), BorderLayout.NORTH);

        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
        panelCentro.setBorder(new EmptyBorder(15, 20, 15, 20));
        panelCentro.setBackground(colorFondo);

        JPanel pnlInfo = new JPanel(new GridLayout(2,1));
        pnlInfo.setBackground(colorBlanco);
        pnlInfo.setBorder(BorderFactory.createCompoundBorder(new LineBorder(colorVerdeApp, 1, true), new EmptyBorder(10,15,10,15)));
        
        lblInfoCliente = new JLabel("Cliente: ");
        lblInfoCliente.setFont(fuenteTexto);
        lblInfoDireccion = new JLabel("Ubicación: ");
        lblInfoDireccion.setFont(fuenteTexto);
        
        pnlInfo.add(lblInfoCliente);
        pnlInfo.add(lblInfoDireccion);
        
        panelCentro.add(pnlInfo);
        panelCentro.add(Box.createRigidArea(new Dimension(0,15)));

        lblResumenConfirmacion = new JLabel("Resumen...");
        lblResumenConfirmacion.setFont(fuenteTexto);
        lblResumenConfirmacion.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelCentro.add(lblResumenConfirmacion);
        panelCentro.add(Box.createRigidArea(new Dimension(0,15)));

        JPanel pnlPago = new JPanel(new GridLayout(3,1));
        pnlPago.setBackground(colorBlanco);
        pnlPago.setBorder(BorderFactory.createTitledBorder("Forma de Pago"));
        JRadioButton rbTarjeta = new JRadioButton("Tarjeta");
        JRadioButton rbEfectivo = new JRadioButton("Efectivo");
        JRadioButton rbDeposito = new JRadioButton("Depósito");
        rbEfectivo.setSelected(true);
        rbTarjeta.setBackground(colorBlanco); rbEfectivo.setBackground(colorBlanco); rbDeposito.setBackground(colorBlanco);
        
        ButtonGroup bgPago = new ButtonGroup();
        bgPago.add(rbTarjeta); bgPago.add(rbEfectivo); bgPago.add(rbDeposito);
        pnlPago.add(rbTarjeta); pnlPago.add(rbEfectivo); pnlPago.add(rbDeposito);
        
        panelCentro.add(pnlPago);
        panel.add(panelCentro, BorderLayout.CENTER);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlBotones.setBackground(colorFondo);
        JButton btnEditar = crearBotonSecundario("Editar");
        
        btnConfirmarPago = crearBotonPrimario("Pagar Q.0.00");
        
        pnlBotones.add(btnEditar);
        pnlBotones.add(btnConfirmarPago);
        panel.add(pnlBotones, BorderLayout.SOUTH);

        btnConfirmarPago.addActionListener(e -> {
            metodoPagoSeleccionado = rbTarjeta.isSelected() ? "Tarjeta" : (rbDeposito.isSelected() ? "Deposito" : "Efectivo");

            Pedido nuevoPedido = new Pedido(idClienteActual, tipoEntregaSeleccionado, metodoPagoSeleccionado, totalCalculado);
            PedidoControlador ctrl = new PedidoControlador();

            if(ctrl.procesarCheckout(nuevoPedido)) {
                ProductoControlador pc = new ProductoControlador();
                for(int i=0; i<carritoIds.size(); i++) {
                    pc.actualizarStock(carritoIds.get(i), carritoCantidades.get(i), true); 
                }
                
                tokenGeneradoFinal = nuevoPedido.getCodigoDigitalEntrega();
                actualizarTicketFinal();
                cardLayout.show(panelPantallas, "EXITO_COMPRA"); 
            } else {
                mostrarAlerta("Error al procesar en el servidor.");
            }
        });

        btnEditar.addActionListener(e -> cardLayout.show(panelPantallas, "COMPRAR"));

        return panel;
    }

    private void actualizarTextoConfirmacion() {
        lblInfoCliente.setText("Cliente: " + nombreClienteActual);
        lblInfoDireccion.setText("Ubicación: " + direccionClienteActual);
        
        lblResumenConfirmacion.setText(String.format("<html><div style='text-align: center;'><b>%d artículos en carrito</b><br><span style='color:#6c757d;'>Entrega: %s</span><br><br><span style='font-size:18px; color:#0F9D58;'><b>Total: Q.%.2f</b></span></div></html>", 
            carritoCantidades.stream().mapToInt(Integer::intValue).sum(), tipoEntregaSeleccionado, totalCalculado));
            
        btnConfirmarPago.setText(String.format("Pagar Q.%.2f", totalCalculado));
    }

    private JPanel crearPantallaPedidoConfirmado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(colorVerdeApp); 

        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
        panelCentro.setBackground(colorVerdeApp);
        panelCentro.setBorder(new EmptyBorder(40, 20, 40, 20));

        JLabel lblExito = new JLabel("¡COMPRA EXITOSA!");
        lblExito.setForeground(colorBlanco); lblExito.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblExito.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelCentro.add(Box.createRigidArea(new Dimension(0, 30)));
        panelCentro.add(lblExito); 
        panelCentro.add(Box.createRigidArea(new Dimension(0, 40)));

        lblTicketFinal = new JLabel("...");
        lblTicketFinal.setForeground(colorBlanco); lblTicketFinal.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblTicketFinal.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelCentro.add(lblTicketFinal);
        panelCentro.add(Box.createRigidArea(new Dimension(0, 50)));

        JButton btnVolver = new JButton("Volver al Inicio");
        btnVolver.setFont(fuenteBoton); btnVolver.setBackground(colorBlanco); btnVolver.setForeground(colorVerdeApp);
        btnVolver.setFocusPainted(false); btnVolver.setBorder(new EmptyBorder(12, 30, 12, 30));
        btnVolver.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelCentro.add(btnVolver);

        panel.add(panelCentro, BorderLayout.CENTER);

        btnVolver.addActionListener(e -> {
            limpiarCarrito();
            cardLayout.show(panelPantallas, "ACTIVIDAD");
        });

        return panel;
    }

    private void actualizarTicketFinal() {
        String fechaHoy = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        lblTicketFinal.setText(String.format("<html><div style='text-align: center; border: 2px dashed white; padding: 15px;'>" +
            "TOKEN DE RETIRO<br><span style='font-size:24px; font-weight:bold;'>#%s</span><br><br>" +
            "<span style='font-size:12px;'>Fecha: %s</span></div></html>", 
            tokenGeneradoFinal, fechaHoy));
    }

    // ==========================================
    // 4. FLUJO DE VENTAS 
    // ==========================================
    private JPanel crearPantallaVenderCatalogo() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(colorFondo);
        panel.add(crearHeaderApp("Vender Cosecha"), BorderLayout.NORTH);

        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
        panelCentro.setBorder(new EmptyBorder(20, 25, 20, 25));
        panelCentro.setBackground(colorFondo);
        
        panelCentro.add(crearLabelForm("Producto que entregarás a la BD:"));
        cmbVentaDinamica = new JComboBox<>();
        cmbVentaDinamica.setFont(fuenteTexto); cmbVentaDinamica.setForeground(colorTextoDark); cmbVentaDinamica.setBackground(colorBlanco);
        cmbVentaDinamica.setMaximumSize(new Dimension(320, 35));
        panelCentro.add(cmbVentaDinamica);
        panelCentro.add(Box.createRigidArea(new Dimension(0,15)));

        panelCentro.add(crearLabelForm("Cantidad (Libras o QQ):"));
        JTextField txtCantidad = crearTextField();
        txtCantidad.setMaximumSize(new Dimension(320, 35));
        panelCentro.add(txtCantidad);

        panel.add(panelCentro, BorderLayout.CENTER);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlBotones.setBackground(colorFondo);
        JButton btnCancelar = crearBotonSecundario("Cancelar");
        JButton btnSiguiente = crearBotonPrimario("Calcular Pago");
        pnlBotones.add(btnCancelar); pnlBotones.add(btnSiguiente);
        panel.add(pnlBotones, BorderLayout.SOUTH);

        btnSiguiente.addActionListener(e -> {
            try {
                if (cmbVentaDinamica.getSelectedItem() == null) return;
                cantidadVender = Integer.parseInt(txtCantidad.getText().trim());
                String seleccion = cmbVentaDinamica.getSelectedItem().toString();
                idProductoVender = Integer.parseInt(seleccion.split(" - ")[0]);
                
                totalRecibir = cantidadVender * 4.00; 

                txtCantidad.setText("");
                lblMontoRecibir.setText("Q. " + String.format("%.2f", totalRecibir));
                cardLayout.show(panelPantallas, "VENDER_PAGO");
            } catch (Exception ex) {
                mostrarAlerta("Ingrese una cantidad válida.");
            }
        });

        btnCancelar.addActionListener(e -> cardLayout.show(panelPantallas, "ACTIVIDAD"));
        return panel;
    }

    private JPanel crearPantallaVenderPago() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(colorFondo);
        panel.add(crearHeaderApp("Cobro"), BorderLayout.NORTH);

        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
        panelCentro.setBorder(new EmptyBorder(30, 25, 30, 25));
        panelCentro.setBackground(colorFondo);

        panelCentro.add(crearLabelForm("La Asociación te pagará:"));
        lblMontoRecibir = new JLabel("Q. 0.00", SwingConstants.CENTER);
        lblMontoRecibir.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblMontoRecibir.setForeground(colorVerdeApp);
        panelCentro.add(lblMontoRecibir);
        panelCentro.add(Box.createRigidArea(new Dimension(0,25)));

        JRadioButton rbEfectivo = new JRadioButton("  Efectivo en Kiosco");
        rbEfectivo.setSelected(true);
        ButtonGroup bgCobro = new ButtonGroup(); bgCobro.add(rbEfectivo); 
        rbEfectivo.setBackground(colorFondo); rbEfectivo.setFont(fuenteTitulo);

        panelCentro.add(rbEfectivo);
        panel.add(panelCentro, BorderLayout.CENTER);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlBotones.setBackground(colorFondo);
        JButton btnSiguiente = crearBotonPrimario("Revisar Entrega");
        pnlBotones.add(btnSiguiente);
        panel.add(pnlBotones, BorderLayout.SOUTH);

        btnSiguiente.addActionListener(e -> {
            actualizarResumenVenta();
            cardLayout.show(panelPantallas, "VENDER_CONFIRMAR");
        });

        return panel;
    }

    private JPanel crearPantallaVenderConfirmar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(colorFondo);
        panel.add(crearHeaderApp("Confirmar Entrega"), BorderLayout.NORTH);

        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
        panelCentro.setBorder(new EmptyBorder(20, 25, 20, 25));
        panelCentro.setBackground(colorFondo);

        lblResumenVenta = new JLabel("Resumen...");
        lblResumenVenta.setFont(fuenteTexto);
        lblResumenVenta.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelCentro.add(lblResumenVenta);
        
        panel.add(panelCentro, BorderLayout.CENTER);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlBotones.setBackground(colorFondo);
        JButton btnConfirmar = crearBotonPrimario("Confirmar Venta a la DB");
        pnlBotones.add(btnConfirmar);
        panel.add(pnlBotones, BorderLayout.SOUTH);

        btnConfirmar.addActionListener(e -> {
            ProductoControlador pc = new ProductoControlador();
            if (pc.actualizarStock(idProductoVender, cantidadVender, false)) { 
                cardLayout.show(panelPantallas, "EXITO_VENTA");
            } else {
                mostrarAlerta("Error al registrar stock en XAMPP");
            }
        });

        return panel;
    }

    private void actualizarResumenVenta() {
        lblResumenVenta.setText(String.format("<html><div style='text-align: center; border: 1px solid #ced4da; padding: 15px; background-color: white;'>" +
            "<span style='color:#6c757d;'>Entregarás:</span><br><span style='font-size:16px;'><b>%d unidades</b></span><br><br>" +
            "<span style='color:#6c757d;'>Método de cobro:</span><br><span>%s</span><br><br>" +
            "<span style='font-size:18px; color:#0F9D58;'><b>Recibirás: Q.%.2f</b></span></div></html>", 
            cantidadVender, metodoCobro, totalRecibir));
    }

    private JPanel crearPantallaVentaExitosa() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(colorVerdeApp); 

        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
        panelCentro.setBackground(colorVerdeApp);
        panelCentro.setBorder(new EmptyBorder(40, 20, 30, 20));

        JLabel lblExito = new JLabel("¡STOCK AUMENTADO!");
        lblExito.setForeground(colorBlanco); lblExito.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblExito.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel lblInstruccion = new JLabel("<html><div style='text-align: center;'>Tu cosecha ya está disponible<br>en la base de datos para que<br>otros usuarios la compren.</div></html>");
        lblInstruccion.setForeground(colorBlanco); lblInstruccion.setFont(fuenteTexto);
        lblInstruccion.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelCentro.add(Box.createRigidArea(new Dimension(0, 40)));
        panelCentro.add(lblExito); 
        panelCentro.add(Box.createRigidArea(new Dimension(0, 30)));
        panelCentro.add(lblInstruccion);
        panelCentro.add(Box.createRigidArea(new Dimension(0, 50)));

        JButton btnVolver = new JButton("Volver al Inicio");
        btnVolver.setFont(fuenteBoton); btnVolver.setBackground(colorBlanco); btnVolver.setForeground(colorVerdeApp);
        btnVolver.setFocusPainted(false); btnVolver.setBorder(new EmptyBorder(12, 30, 12, 30));
        btnVolver.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelCentro.add(btnVolver);

        panel.add(panelCentro, BorderLayout.CENTER);

        btnVolver.addActionListener(e -> {
            totalRecibir = 0; cantidadVender = 0;
            cardLayout.show(panelPantallas, "ACTIVIDAD");
        });

        return panel;
    }

    // ==========================================
    // UTILIDADES DE DISEÑO
    // ==========================================
    private JPanel crearHeaderApp(String titulo) {
        JPanel panelTop = new JPanel(new BorderLayout());
        panelTop.setBackground(colorVerdeApp);
        panelTop.setPreferredSize(new Dimension(360, 60));
        
        JLabel lblTitulo = new JLabel("  " + titulo, SwingConstants.LEFT);
        lblTitulo.setForeground(colorBlanco);
        lblTitulo.setFont(fuenteAppTitle);
        panelTop.add(lblTitulo, BorderLayout.CENTER);
        return panelTop;
    }

    private JLabel crearLabelForm(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(fuenteBoton); label.setForeground(colorTextoDark);
        return label;
    }

    private JTextField crearTextField() {
        JTextField txt = new JTextField();
        txt.setFont(fuenteTexto); txt.setForeground(colorTextoDark);
        txt.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(206, 212, 218), 1, true), new EmptyBorder(8, 10, 8, 10)));
        return txt;
    }

    private JButton crearBotonPrimario(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(colorVerdeApp); btn.setForeground(colorBlanco); 
        btn.setFont(fuenteBoton); btn.setFocusPainted(false);
        btn.setContentAreaFilled(false); btn.setOpaque(true); 
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton crearBotonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(new Color(222, 226, 230)); btn.setForeground(colorTextoDark); 
        btn.setFont(fuenteBoton); btn.setFocusPainted(false);
        btn.setContentAreaFilled(false); btn.setOpaque(true); 
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void mostrarAlerta(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}
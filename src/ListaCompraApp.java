import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class ListaCompraApp extends JFrame {

    private DefaultListModel<Producto> modeloLista;
    private JList<Producto> listaProductos;
    private JTextField campoProducto;
    private JLabel lblTotal;
    private JLabel lblComprados;

    public ListaCompraApp() {
        configurarVentana();
        inicializarComponentes();
        actualizarContadores();
    }

    private void configurarVentana() {
        setTitle("Lista de la compra");
        setSize(720, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void inicializarComponentes() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBorder(new EmptyBorder(20, 20, 20, 20));
        panelPrincipal.setBackground(new Color(245, 247, 250));

        JLabel titulo = new JLabel("Lista de la compra");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setForeground(new Color(45, 55, 72));

        panelPrincipal.add(titulo, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new BorderLayout(10, 10));
        panelCentro.setBackground(new Color(245, 247, 250));

        JPanel panelEntrada = new JPanel(new BorderLayout(10, 10));
        panelEntrada.setBackground(new Color(245, 247, 250));

        campoProducto = new JTextField();
        campoProducto.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        campoProducto.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 200)),
                new EmptyBorder(8, 10, 8, 10)
        ));

        JButton btnAgregar = crearBoton("Añadir", new Color(46, 125, 50));
        JButton btnEliminar = crearBoton("Eliminar seleccionado", new Color(198, 40, 40));
        JButton btnMarcar = crearBoton("Marcar/Desmarcar comprado", new Color(25, 118, 210));
        JButton btnVaciar = crearBoton("Vaciar lista", new Color(117, 117, 117));

        panelEntrada.add(campoProducto, BorderLayout.CENTER);
        panelEntrada.add(btnAgregar, BorderLayout.EAST);

        modeloLista = new DefaultListModel<>();
        listaProductos = new JList<>(modeloLista);
        listaProductos.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        listaProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaProductos.setFixedCellHeight(38);
        listaProductos.setCellRenderer(new ProductoRenderer());

        JScrollPane scrollLista = new JScrollPane(listaProductos);
        scrollLista.setBorder(BorderFactory.createLineBorder(new Color(200, 210, 220)));

        JPanel panelBotones = new JPanel(new GridLayout(1, 3, 10, 10));
        panelBotones.setBackground(new Color(245, 247, 250));
        panelBotones.add(btnEliminar);
        panelBotones.add(btnMarcar);
        panelBotones.add(btnVaciar);

        JPanel panelInfo = new JPanel(new GridLayout(1, 2, 10, 10));
        panelInfo.setBackground(new Color(245, 247, 250));

        lblTotal = new JLabel();
        lblComprados = new JLabel();

        configurarLabelInfo(lblTotal);
        configurarLabelInfo(lblComprados);

        panelInfo.add(lblTotal);
        panelInfo.add(lblComprados);

        panelCentro.add(panelEntrada, BorderLayout.NORTH);
        panelCentro.add(scrollLista, BorderLayout.CENTER);
        panelCentro.add(panelBotones, BorderLayout.SOUTH);

        panelPrincipal.add(panelCentro, BorderLayout.CENTER);
        panelPrincipal.add(panelInfo, BorderLayout.SOUTH);

        add(panelPrincipal);

        btnAgregar.addActionListener(e -> agregarProducto());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnMarcar.addActionListener(e -> marcarProducto());
        btnVaciar.addActionListener(e -> vaciarLista());

        campoProducto.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    agregarProducto();
                }
            }
        });
    }

    private JButton crearBoton(String texto, Color colorFondo) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setBackground(colorFondo);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(10, 12, 10, 12));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private void configurarLabelInfo(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(Color.WHITE);
        label.setForeground(new Color(45, 55, 72));
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                new EmptyBorder(10, 10, 10, 10)
        ));
    }

    private void agregarProducto() {
        String nombre = campoProducto.getText().trim();

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No puedes añadir un producto vacío.",
                    "Producto vacío",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (existeProducto(nombre)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Este producto ya está en la lista.",
                    "Producto repetido",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Producto nuevoProducto = new Producto(nombre);
        modeloLista.addElement(nuevoProducto);

        campoProducto.setText("");
        campoProducto.requestFocus();

        actualizarContadores();
    }

    private boolean existeProducto(String nombre) {
        for (int i = 0; i < modeloLista.size(); i++) {
            Producto producto = modeloLista.getElementAt(i);

            if (producto.getNombre().equalsIgnoreCase(nombre)) {
                return true;
            }
        }

        return false;
    }

    private void eliminarProducto() {
        int indiceSeleccionado = listaProductos.getSelectedIndex();

        if (indiceSeleccionado == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona un producto para eliminar.",
                    "Sin selección",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        Producto producto = modeloLista.getElementAt(indiceSeleccionado);

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Quieres eliminar \"" + producto.getNombre() + "\" de la lista?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion == JOptionPane.YES_OPTION) {
            modeloLista.remove(indiceSeleccionado);
            actualizarContadores();
        }
    }

    private void marcarProducto() {
        int indiceSeleccionado = listaProductos.getSelectedIndex();

        if (indiceSeleccionado == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona un producto para marcarlo como comprado.",
                    "Sin selección",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        Producto producto = modeloLista.getElementAt(indiceSeleccionado);
        producto.setComprado(!producto.isComprado());

        listaProductos.repaint();
        actualizarContadores();
    }

    private void vaciarLista() {
        if (modeloLista.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "La lista ya está vacía.",
                    "Lista vacía",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que quieres vaciar completamente la lista?",
                "Confirmar vaciado",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion == JOptionPane.YES_OPTION) {
            modeloLista.clear();
            actualizarContadores();
        }
    }

    private void actualizarContadores() {
        int total = modeloLista.size();
        int comprados = 0;

        for (int i = 0; i < modeloLista.size(); i++) {
            if (modeloLista.getElementAt(i).isComprado()) {
                comprados++;
            }
        }

        lblTotal.setText("Total de productos: " + total);
        lblComprados.setText("Productos comprados: " + comprados);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ListaCompraApp app = new ListaCompraApp();
            app.setVisible(true);
        });
    }
}

class Producto {

    private String nombre;
    private boolean comprado;

    public Producto(String nombre) {
        this.nombre = nombre;
        this.comprado = false;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isComprado() {
        return comprado;
    }

    public void setComprado(boolean comprado) {
        this.comprado = comprado;
    }

    @Override
    public String toString() {
        return nombre;
    }
}

class ProductoRenderer extends DefaultListCellRenderer {

    @Override
    public Component getListCellRendererComponent(
            JList<?> list,
            Object value,
            int index,
            boolean isSelected,
            boolean cellHasFocus
    ) {
        JLabel label = (JLabel) super.getListCellRendererComponent(
                list,
                value,
                index,
                isSelected,
                cellHasFocus
        );

        if (value instanceof Producto) {
            Producto producto = (Producto) value;

            if (producto.isComprado()) {
                label.setText("[COMPRADO] " + producto.getNombre());
                label.setForeground(new Color(46, 125, 50));
                label.setFont(new Font("Segoe UI", Font.ITALIC, 16));
            } else {
                label.setText("• " + producto.getNombre());
                label.setForeground(new Color(45, 55, 72));
                label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            }
        }

        label.setBorder(new EmptyBorder(6, 10, 6, 10));

        if (isSelected) {
            label.setBackground(new Color(219, 234, 254));
        } else {
            label.setBackground(Color.WHITE);
        }

        return label;
    }
}

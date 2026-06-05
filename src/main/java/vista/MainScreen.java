package vista;

import javax.swing.*;
import java.awt.*;

public class MainScreen extends JFrame {
    private JDesktopPane desktopPane;

    public MainScreen() {
        setTitle("VideoRent - Sistema de Gestión de Alquiler de Películas");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        desktopPane = new JDesktopPane();
        desktopPane.setBackground(new Color(200, 230, 255));
        add(desktopPane, BorderLayout.CENTER);

        // Panel de bienvenida en el centro
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setOpaque(true);
        infoPanel.setBackground(new Color(173, 216, 230));

        JTextArea infoText = new JTextArea(
                "VideoRent – Sistema de Alquiler de Películas\n\n" +
                        "Gestione sucursales, empleados, catálogo de películas,\n" +
                        "copias (videos), clientes y alquileres desde el menú superior."
        );
        infoText.setFont(new Font("Times New Roman", Font.ITALIC, 22));
        infoText.setForeground(new Color(40, 40, 120));
        infoText.setWrapStyleWord(true);
        infoText.setLineWrap(true);
        infoText.setEditable(false);
        infoText.setOpaque(false);
        infoText.setAlignmentX(CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.insets = new Insets(50,50,50,50);
        infoPanel.add(infoText, gbc);
        infoPanel.setBounds(100, 80, 700, 260);
        desktopPane.add(infoPanel, JLayeredPane.DEFAULT_LAYER);

        // ===================== MENÚ =====================
        JMenuBar menuBar = new JMenuBar();

        JMenu menuEntidades = new JMenu("E N T I D A D E S");
        menuEntidades.setFont(new Font("SansSerif", Font.BOLD, 16));

        addEntityMenu(menuEntidades, "Sucursal");
        addEntityMenu(menuEntidades, "Empleado");
        addEntityMenu(menuEntidades, "Pelicula");
        addEntityMenu(menuEntidades, "Video");
        addEntityMenu(menuEntidades, "Cliente");
        addEntityMenu(menuEntidades, "Alquiler");

        menuBar.add(menuEntidades);
        setJMenuBar(menuBar);
        // ================================================

        // Reposicionar panel al redimensionar
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent e) {
                int w=(int)(desktopPane.getWidth()*0.6), h=(int)(desktopPane.getHeight()*0.35);
                infoPanel.setBounds((desktopPane.getWidth()-w)/2,(desktopPane.getHeight()-h)/2,w,h);
                infoPanel.revalidate(); infoPanel.repaint();
            }
        });

        setVisible(true);
        SwingUtilities.invokeLater(() -> {
            int w=(int)(desktopPane.getWidth()*0.6), h=(int)(desktopPane.getHeight()*0.35);
            infoPanel.setBounds((desktopPane.getWidth()-w)/2,(desktopPane.getHeight()-h)/2,w,h);
        });
    }//MainScreen

    private void addEntityMenu(JMenu menuPadre, String entidad) {
        JMenu sub = new JMenu(entidad);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        for (String op : new String[]{"Alta","Baja","Cambio","Consulta"}) {
            JMenuItem item = new JMenuItem(op);
            item.addActionListener(e -> abrirABCC(entidad));
            sub.add(item);
        }//for
        menuPadre.add(sub);
    }//addEntityMenu

    private void abrirABCC(String entidad) {
        JInternalFrame frame = null;
        switch (entidad) {
            case "Sucursal":    frame = new ABCCSucursal(); break;
            case "Empleado":    frame = new ABCCEmpleado(); break;
            case "Pelicula":    frame = new ABCCPelicula(); break;
            case "Video":       frame = new ABCCVideo();    break;
            case "Cliente":     frame = new ABCCCliente();  break;
            case "Alquiler":    frame = new ABCCAlquiler(); break;
            default: return;
        }//switch

        desktopPane.add(frame);
        frame.setVisible(true);
        try { frame.setSelected(true); } catch (java.beans.PropertyVetoException ex) { ex.printStackTrace(); }
    }//abrirABCC

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ex) { ex.printStackTrace(); }
            new MainScreen();
        });
    }//main

}//MainScreen

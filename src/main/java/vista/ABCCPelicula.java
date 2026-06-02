package vista;

import Controlador.PeliculaDAO;
import Controlador.PeliculaDAOImpl;
import modelo.Pelicula;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ABCCPelicula extends JInternalFrame {
    private JTextField txtCatalogo, txtTitulo, txtAlquiler, txtCosto, txtDirector, txtActores;
    private JComboBox<String> comboCategoria;
    private JButton btnAlta, btnBaja, btnCambio, btnConsulta, btnReestablecer, btnCargar;
    private JTable tabla;
    private DefaultTableModel modelo;
    private final PeliculaDAO dao;

    public ABCCPelicula() {
        dao = new PeliculaDAOImpl();
        setTitle("ABCC Películas");
        setSize(750, 480);
        setClosable(true); setMaximizable(true); setIconifiable(true);
        setLayout(new BorderLayout());

        JPanel panelPrincipal = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ((Graphics2D)g).setPaint(new GradientPaint(0,0,new Color(173,216,230),0,getHeight(),Color.WHITE));
                g.fillRect(0,0,getWidth(),getHeight());
            }
        };

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);
        campos.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5); gbc.fill = GridBagConstraints.HORIZONTAL;
        Font f = new Font("SansSerif",Font.BOLD,12);

        txtCatalogo=new JTextField(10); txtTitulo=new JTextField(25);
        comboCategoria=new JComboBox<>(new String[]{"Acción","Adultos","Niños","Drama","Terror","Ciencia Ficción","Comedia"});
        txtAlquiler=new JTextField(8); txtCosto=new JTextField(8);
        txtDirector=new JTextField(20); txtActores=new JTextField(30);

        String[] labs={"No. Catálogo:","Título:","Categoría:","Alquiler Diario $:","Costo $:","Director:","Actores Principales:"};
        java.awt.Component[] comps={txtCatalogo,txtTitulo,comboCategoria,txtAlquiler,txtCosto,txtDirector,txtActores};
        for(int i=0;i<labs.length;i++){
            gbc.gridx=0; gbc.gridy=i; JLabel l=new JLabel(labs[i]); l.setFont(f); campos.add(l,gbc);
            gbc.gridx=1; campos.add(comps[i],gbc);
        }//for

        Color gris=new Color(176,183,191);
        JPanel botones=new JPanel(new FlowLayout()); botones.setOpaque(false);
        btnAlta=btn("Alta",gris); btnBaja=btn("Baja",gris); btnCambio=btn("Cambio",gris);
        btnConsulta=btn("Consultar",gris); btnCargar=btn("Cargar Selección",gris); btnReestablecer=btn("Reestablecer",gris);
        btnAlta.addActionListener(e->alta()); btnBaja.addActionListener(e->baja());
        btnCambio.addActionListener(e->cambio()); btnConsulta.addActionListener(e->consultar());
        btnCargar.addActionListener(e->cargar()); btnReestablecer.addActionListener(e->reestablecer());
        for(JButton b:new JButton[]{btnAlta,btnBaja,btnCambio,btnConsulta,btnCargar,btnReestablecer}) botones.add(b);

        JPanel superior=new JPanel(new BorderLayout()); superior.setOpaque(false);
        superior.add(campos,BorderLayout.CENTER); superior.add(botones,BorderLayout.SOUTH);

        modelo=new DefaultTableModel(new String[]{"No.Catálogo","Título","Categoría","Alquiler/día","Costo","Director"},0);
        tabla=new JTable(modelo); tabla.setGridColor(new Color(200,200,200));

        panelPrincipal.add(superior,BorderLayout.NORTH);
        panelPrincipal.add(new JScrollPane(tabla),BorderLayout.CENTER);
        add(panelPrincipal,BorderLayout.CENTER);
        cargarTodos();
    }//Constructor

    private JButton btn(String t,Color c){ JButton b=new JButton(t); b.setBackground(c); b.setForeground(Color.BLACK); b.setFont(new Font("SansSerif",Font.BOLD,12)); return b; }

    // USO DE HILO (SwingWorker) para cargar datos sin bloquear la UI
    private void cargarTodos() {
        new SwingWorker<List<Pelicula>,Void>() {
            @Override protected List<Pelicula> doInBackground() throws Exception { return dao.consultaTodos(); }
            @Override protected void done() {
                try { List<Pelicula> lista=get(); modelo.setRowCount(0);
                    for(Pelicula p:lista) modelo.addRow(new Object[]{p.getNumeroCatalogo(),p.getTitulo(),p.getCategoria(),p.getAlquilerDiario(),p.getCosto(),p.getDirector()});
                } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCPelicula.this,"Error: "+ex.getMessage()); }
            }
        }.execute();
    }//cargarTodos

    private void cargar() {
        int fila=tabla.getSelectedRow();
        if(fila==-1){ JOptionPane.showMessageDialog(this,"Seleccione una película"); return; }
        final String id=modelo.getValueAt(fila,0).toString();
        // USO DE HILO (SwingWorker) para cargar selección sin bloquear la UI
        new SwingWorker<Pelicula,Void>() {
            @Override protected Pelicula doInBackground() throws Exception { return dao.consulta(id); }
            @Override protected void done() {
                try { Pelicula p=get(); if(p!=null) mostrar(p); } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCPelicula.this,"Error: "+ex.getMessage()); }
            }
        }.execute();
    }//cargar

    private boolean validar() {
        if(txtCatalogo.getText().trim().isEmpty()||txtTitulo.getText().trim().isEmpty()||txtAlquiler.getText().trim().isEmpty()||txtCosto.getText().trim().isEmpty()||txtDirector.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"Los campos obligatorios no pueden estar vacíos","Advertencia",JOptionPane.WARNING_MESSAGE); return false;
        }//if
        try { Double.parseDouble(txtAlquiler.getText().trim()); Double.parseDouble(txtCosto.getText().trim()); }
        catch(NumberFormatException ex){ JOptionPane.showMessageDialog(this,"Alquiler y costo deben ser números válidos","Advertencia",JOptionPane.WARNING_MESSAGE); return false; }
        return true;
    }//validar

    private Pelicula construir() {
        return new Pelicula(txtCatalogo.getText().trim(), txtTitulo.getText().trim(),
                comboCategoria.getSelectedItem().toString(),
                Double.parseDouble(txtAlquiler.getText().trim()),
                Double.parseDouble(txtCosto.getText().trim()),
                txtDirector.getText().trim(), txtActores.getText().trim());
    }//construir

    private void alta() {
        if(!validar()) return; Pelicula p=construir();
        // USO DE HILO (SwingWorker) para insertar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.alta(p); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCPelicula.this,"Alta exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCPelicula.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//alta

    private void baja() {
        int fila=tabla.getSelectedRow();
        String id=fila!=-1?modelo.getValueAt(fila,0).toString():txtCatalogo.getText().trim();
        if(id.isEmpty()){ JOptionPane.showMessageDialog(this,"Ingrese el No. de catálogo o seleccione una fila"); return; }
        if(JOptionPane.showConfirmDialog(this,"¿Eliminar película "+id+"?","Confirmar",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        final String idF=id;
        // USO DE HILO (SwingWorker) para eliminar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.baja(idF); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCPelicula.this,"Baja exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCPelicula.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//baja

    private void cambio() {
        if(!validar()) return; Pelicula p=construir();
        // USO DE HILO (SwingWorker) para actualizar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.cambio(p); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCPelicula.this,"Cambio exitoso","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCPelicula.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//cambio

    private void consultar() {
        String id=txtCatalogo.getText().trim();
        if(id.isEmpty()){ JOptionPane.showMessageDialog(this,"Ingrese el No. de catálogo"); return; }
        // USO DE HILO (SwingWorker) para consultar sin bloquear la UI
        new SwingWorker<Pelicula,Void>() {
            @Override protected Pelicula doInBackground() throws Exception { return dao.consulta(id); }
            @Override protected void done() {
                try { Pelicula p=get(); if(p!=null){ mostrar(p); modelo.setRowCount(0); modelo.addRow(new Object[]{p.getNumeroCatalogo(),p.getTitulo(),p.getCategoria(),p.getAlquilerDiario(),p.getCosto(),p.getDirector()}); JOptionPane.showMessageDialog(ABCCPelicula.this,"Consulta exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); }
                else JOptionPane.showMessageDialog(ABCCPelicula.this,"Película no encontrada","Error",JOptionPane.ERROR_MESSAGE);
                } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCPelicula.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//consultar

    private void mostrar(Pelicula p) { txtCatalogo.setText(p.getNumeroCatalogo()); txtTitulo.setText(p.getTitulo()); comboCategoria.setSelectedItem(p.getCategoria()); txtAlquiler.setText(String.valueOf(p.getAlquilerDiario())); txtCosto.setText(String.valueOf(p.getCosto())); txtDirector.setText(p.getDirector()); txtActores.setText(p.getActoresPrincipales()!=null?p.getActoresPrincipales():""); }
    private void reestablecer() { txtCatalogo.setText(""); txtTitulo.setText(""); comboCategoria.setSelectedIndex(0); txtAlquiler.setText(""); txtCosto.setText(""); txtDirector.setText(""); txtActores.setText(""); tabla.clearSelection(); }
}//ABCCPelicula

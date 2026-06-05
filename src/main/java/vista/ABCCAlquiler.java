package vista;

import Controlador.AlquilerDAO;
import Controlador.AlquilerDAOImpl;
import modelo.Alquiler;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ABCCAlquiler extends JInternalFrame {
    private JTextField txtNumAlquiler, txtIdCliente, txtNumVideo, txtFechaAlquiler, txtFechaDevolucion;
    private JButton btnAlta, btnBaja, btnCambio, btnConsulta, btnReestablecer, btnCargar;
    private JTable tabla;
    private DefaultTableModel modelo;
    private final AlquilerDAO dao;

    public ABCCAlquiler() {
        dao = new AlquilerDAOImpl();
        setTitle("ABCC Alquileres");
        setSize(700, 460);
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

        txtNumAlquiler=new JTextField(10); txtIdCliente=new JTextField(10);
        txtNumVideo=new JTextField(10); txtFechaAlquiler=new JTextField(12);
        txtFechaDevolucion=new JTextField(12);

        String[] labs={"No. Alquiler:","ID Cliente:","No. Video:","Fecha Alquiler (YYYY-MM-DD):","Fecha Devolución (YYYY-MM-DD):"};
        JTextField[] fields={txtNumAlquiler,txtIdCliente,txtNumVideo,txtFechaAlquiler,txtFechaDevolucion};
        for(int i=0;i<labs.length;i++){
            gbc.gridx=0; gbc.gridy=i; JLabel l=new JLabel(labs[i]); l.setFont(f); campos.add(l,gbc);
            gbc.gridx=1; campos.add(fields[i],gbc);
        }//for

        // nota informativa
        gbc.gridx=0; gbc.gridy=5; gbc.gridwidth=2;
        JLabel nota=new JLabel("* Fecha Devolución puede dejarse vacía si aún no se devuelve");
        nota.setFont(new Font("SansSerif",Font.ITALIC,11));
        nota.setForeground(new Color(100,100,100));
        campos.add(nota,gbc); gbc.gridwidth=1;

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

        modelo=new DefaultTableModel(new String[]{"No.Alquiler","ID Cliente","No.Video","Fecha Alquiler","Fecha Devolución"},0);
        tabla=new JTable(modelo); tabla.setGridColor(new Color(200,200,200));

        panelPrincipal.add(superior,BorderLayout.NORTH);
        panelPrincipal.add(new JScrollPane(tabla),BorderLayout.CENTER);
        add(panelPrincipal,BorderLayout.CENTER);
        cargarTodos();
    }//Constructor

    private JButton btn(String t,Color c){ JButton b=new JButton(t); b.setBackground(c); b.setForeground(Color.BLACK); b.setFont(new Font("SansSerif",Font.BOLD,12)); return b; }

    // USO DE HILO (SwingWorker) para cargar datos sin bloquear la UI
    private void cargarTodos() {
        new SwingWorker<List<Alquiler>,Void>() {
            @Override protected List<Alquiler> doInBackground() throws Exception { return dao.consultaTodos(); }
            @Override protected void done() {
                try { List<Alquiler> lista=get(); modelo.setRowCount(0);
                    for(Alquiler a:lista) modelo.addRow(new Object[]{a.getNumeroAlquiler(),a.getIdCliente(),a.getNumeroVideo(),a.getFechaAlquiler(),a.getFechaDevolucion()!=null?a.getFechaDevolucion():"—"});
                } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCAlquiler.this,"Error: "+ex.getMessage()); }
            }
        }.execute();
    }//cargarTodos

    private void cargar() {
        int fila=tabla.getSelectedRow();
        if(fila==-1){ JOptionPane.showMessageDialog(this,"Seleccione un alquiler"); return; }
        final String id=modelo.getValueAt(fila,0).toString();
        // USO DE HILO (SwingWorker) para cargar selección sin bloquear la UI
        new SwingWorker<Alquiler,Void>() {
            @Override protected Alquiler doInBackground() throws Exception { return dao.consulta(id); }
            @Override protected void done() {
                try { Alquiler a=get(); if(a!=null) mostrar(a); } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCAlquiler.this,"Error: "+ex.getMessage()); }
            }
        }.execute();
    }//cargar

    private LocalDate parseFecha(String texto) {
        if(texto.trim().isEmpty()) return null;
        try { return LocalDate.parse(texto.trim(),DateTimeFormatter.ofPattern("yyyy-MM-dd")); }
        catch(DateTimeParseException ex){ throw new IllegalArgumentException("Fecha inválida: use formato YYYY-MM-DD"); }
    }//parseFecha

    private boolean validar() {
        if(txtNumAlquiler.getText().trim().isEmpty()||txtIdCliente.getText().trim().isEmpty()||txtNumVideo.getText().trim().isEmpty()||txtFechaAlquiler.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"Los campos No.Alquiler, ID Cliente, No.Video y Fecha Alquiler son obligatorios","Advertencia",JOptionPane.WARNING_MESSAGE); return false;
        }//if
        try { parseFecha(txtFechaAlquiler.getText()); parseFecha(txtFechaDevolucion.getText()); }
        catch(IllegalArgumentException ex){ JOptionPane.showMessageDialog(this,ex.getMessage(),"Advertencia",JOptionPane.WARNING_MESSAGE); return false; }
        return true;
    }//validar

    private Alquiler construir() {
        return new Alquiler(txtNumAlquiler.getText().trim(),txtIdCliente.getText().trim(),txtNumVideo.getText().trim(),
                parseFecha(txtFechaAlquiler.getText()),parseFecha(txtFechaDevolucion.getText()));
    }//construir

    private void alta() {
        if(!validar()) return; Alquiler a=construir();
        // USO DE HILO (SwingWorker) para insertar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.alta(a); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCAlquiler.this,"Alta exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCAlquiler.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//alta

    private void baja() {
        int fila=tabla.getSelectedRow();
        String id=fila!=-1?modelo.getValueAt(fila,0).toString():txtNumAlquiler.getText().trim();
        if(id.isEmpty()){ JOptionPane.showMessageDialog(this,"Ingrese el No. de alquiler o seleccione una fila"); return; }
        if(JOptionPane.showConfirmDialog(this,"¿Eliminar alquiler "+id+"?","Confirmar",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        final String idF=id;
        // USO DE HILO (SwingWorker) para eliminar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.baja(idF); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCAlquiler.this,"Baja exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCAlquiler.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//baja

    private void cambio() {
        if(!validar()) return; Alquiler a=construir();
        // USO DE HILO (SwingWorker) para actualizar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.cambio(a); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCAlquiler.this,"Cambio exitoso","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCAlquiler.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//cambio

    private void consultar() {
        String id=txtNumAlquiler.getText().trim();
        if(id.isEmpty()){ JOptionPane.showMessageDialog(this,"Ingrese el No. de alquiler"); return; }
        // USO DE HILO (SwingWorker) para consultar sin bloquear la UI
        new SwingWorker<Alquiler,Void>() {
            @Override protected Alquiler doInBackground() throws Exception { return dao.consulta(id); }
            @Override protected void done() {
                try { Alquiler a=get(); if(a!=null){ mostrar(a); modelo.setRowCount(0); modelo.addRow(new Object[]{a.getNumeroAlquiler(),a.getIdCliente(),a.getNumeroVideo(),a.getFechaAlquiler(),a.getFechaDevolucion()!=null?a.getFechaDevolucion():"—"}); JOptionPane.showMessageDialog(ABCCAlquiler.this,"Consulta exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); }
                else JOptionPane.showMessageDialog(ABCCAlquiler.this,"Alquiler no encontrado","Error",JOptionPane.ERROR_MESSAGE);
                } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCAlquiler.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//consultar

    private void mostrar(Alquiler a) { txtNumAlquiler.setText(a.getNumeroAlquiler()); txtIdCliente.setText(a.getIdCliente()); txtNumVideo.setText(a.getNumeroVideo()); txtFechaAlquiler.setText(a.getFechaAlquiler().toString()); txtFechaDevolucion.setText(a.getFechaDevolucion()!=null?a.getFechaDevolucion().toString():""); }
    private void reestablecer() { txtNumAlquiler.setText(""); txtIdCliente.setText(""); txtNumVideo.setText(""); txtFechaAlquiler.setText(""); txtFechaDevolucion.setText(""); tabla.clearSelection(); }
}//ABCCAlquiler

package vista;

import Controlador.VideoDAO;
import Controlador.VideoDAOImpl;
import modelo.Video;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ABCCVideo extends JInternalFrame {
    private JTextField txtNumeroVideo, txtNumeroCatalogo, txtIdSucursal;
    private JComboBox<String> comboEstado;
    private JButton btnAlta, btnBaja, btnCambio, btnConsulta, btnReestablecer, btnCargar;
    private JTable tabla;
    private DefaultTableModel modelo;
    private final VideoDAO dao;

    public ABCCVideo() {
        dao = new VideoDAOImpl();
        setTitle("ABCC Videos (Copias)");
        setSize(600, 420);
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

        txtNumeroVideo=new JTextField(10); txtNumeroCatalogo=new JTextField(10);
        txtIdSucursal=new JTextField(10);
        comboEstado=new JComboBox<>(new String[]{"Disponible","Alquilado"});

        String[] labs={"No. Video:","No. Catálogo:","ID Sucursal:","Estado:"};
        java.awt.Component[] comps={txtNumeroVideo,txtNumeroCatalogo,txtIdSucursal,comboEstado};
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

        modelo=new DefaultTableModel(new String[]{"No.Video","No.Catálogo","Sucursal","Estado"},0);
        tabla=new JTable(modelo); tabla.setGridColor(new Color(200,200,200));

        panelPrincipal.add(superior,BorderLayout.NORTH);
        panelPrincipal.add(new JScrollPane(tabla),BorderLayout.CENTER);
        add(panelPrincipal,BorderLayout.CENTER);
        cargarTodos();
    }//Constructor

    private JButton btn(String t,Color c){ JButton b=new JButton(t); b.setBackground(c); b.setForeground(Color.BLACK); b.setFont(new Font("SansSerif",Font.BOLD,12)); return b; }

    // USO DE HILO (SwingWorker) para cargar datos sin bloquear la UI
    private void cargarTodos() {
        new SwingWorker<List<Video>,Void>() {
            @Override protected List<Video> doInBackground() throws Exception { return dao.consultaTodos(); }
            @Override protected void done() {
                try { List<Video> lista=get(); modelo.setRowCount(0);
                    for(Video v:lista) modelo.addRow(new Object[]{v.getNumeroVideo(),v.getNumeroCatalogo(),v.getIdSucursal(),v.getEstado()});
                } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCVideo.this,"Error: "+ex.getMessage()); }
            }
        }.execute();
    }//cargarTodos

    private void cargar() {
        int fila=tabla.getSelectedRow();
        if(fila==-1){ JOptionPane.showMessageDialog(this,"Seleccione un video"); return; }
        final String id=modelo.getValueAt(fila,0).toString();
        // USO DE HILO (SwingWorker) para cargar selección sin bloquear la UI
        new SwingWorker<Video,Void>() {
            @Override protected Video doInBackground() throws Exception { return dao.consulta(id); }
            @Override protected void done() {
                try { Video v=get(); if(v!=null) mostrar(v); } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCVideo.this,"Error: "+ex.getMessage()); }
            }
        }.execute();
    }//cargar

    private boolean validar() {
        if(txtNumeroVideo.getText().trim().isEmpty()||txtNumeroCatalogo.getText().trim().isEmpty()||txtIdSucursal.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"Todos los campos son obligatorios","Advertencia",JOptionPane.WARNING_MESSAGE); return false;
        }//if
        return true;
    }//validar

    private Video construir() { return new Video(txtNumeroVideo.getText().trim(),txtNumeroCatalogo.getText().trim(),txtIdSucursal.getText().trim(),comboEstado.getSelectedItem().toString()); }

    private void alta() {
        if(!validar()) return; Video v=construir();
        // USO DE HILO (SwingWorker) para insertar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.alta(v); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCVideo.this,"Alta exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCVideo.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//alta

    private void baja() {
        int fila=tabla.getSelectedRow();
        String id=fila!=-1?modelo.getValueAt(fila,0).toString():txtNumeroVideo.getText().trim();
        if(id.isEmpty()){ JOptionPane.showMessageDialog(this,"Ingrese el No. de video o seleccione una fila"); return; }
        if(JOptionPane.showConfirmDialog(this,"¿Eliminar video "+id+"?","Confirmar",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        final String idF=id;
        // USO DE HILO (SwingWorker) para eliminar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.baja(idF); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCVideo.this,"Baja exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCVideo.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//baja

    private void cambio() {
        if(!validar()) return; Video v=construir();
        // USO DE HILO (SwingWorker) para actualizar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.cambio(v); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCVideo.this,"Cambio exitoso","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCVideo.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//cambio

    private void consultar() {
        String id=txtNumeroVideo.getText().trim();
        if(id.isEmpty()){ JOptionPane.showMessageDialog(this,"Ingrese el No. de video"); return; }
        // USO DE HILO (SwingWorker) para consultar sin bloquear la UI
        new SwingWorker<Video,Void>() {
            @Override protected Video doInBackground() throws Exception { return dao.consulta(id); }
            @Override protected void done() {
                try { Video v=get(); if(v!=null){ mostrar(v); modelo.setRowCount(0); modelo.addRow(new Object[]{v.getNumeroVideo(),v.getNumeroCatalogo(),v.getIdSucursal(),v.getEstado()}); JOptionPane.showMessageDialog(ABCCVideo.this,"Consulta exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); }
                else JOptionPane.showMessageDialog(ABCCVideo.this,"Video no encontrado","Error",JOptionPane.ERROR_MESSAGE);
                } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCVideo.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//consultar

    private void mostrar(Video v) { txtNumeroVideo.setText(v.getNumeroVideo()); txtNumeroCatalogo.setText(v.getNumeroCatalogo()); txtIdSucursal.setText(v.getIdSucursal()); comboEstado.setSelectedItem(v.getEstado()); }
    private void reestablecer() { txtNumeroVideo.setText(""); txtNumeroCatalogo.setText(""); txtIdSucursal.setText(""); comboEstado.setSelectedIndex(0); tabla.clearSelection(); }
}//ABCCVideo

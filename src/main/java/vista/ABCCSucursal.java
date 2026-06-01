package vista;

import controlador.SucursalDAO;
import controlador.SucursalDAOImpl;
import modelo.Sucursal;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ABCCSucursal extends JInternalFrame {
    private JTextField txtId, txtCalle, txtCiudad, txtEstado, txtCP, txtTelefono;
    private JButton btnAlta, btnBaja, btnCambio, btnConsulta, btnReestablecer, btnCargar;
    private JTable tabla;
    private DefaultTableModel modelo;
    private final SucursalDAO dao;

    public ABCCSucursal() {
        dao = new SucursalDAOImpl();
        setTitle("ABCC Sucursales");
        setSize(700, 450);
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
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        Font f = new Font("SansSerif", Font.BOLD, 12);

        String[] labels = {"ID Sucursal:","Calle:","Ciudad:","Estado:","Código Postal:","Teléfono:"};
        txtId=new JTextField(10); txtCalle=new JTextField(20); txtCiudad=new JTextField(15);
        txtEstado=new JTextField(15); txtCP=new JTextField(8); txtTelefono=new JTextField(12);
        JTextField[] fields = {txtId, txtCalle, txtCiudad, txtEstado, txtCP, txtTelefono};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx=0; gbc.gridy=i; JLabel l=new JLabel(labels[i]); l.setFont(f); campos.add(l,gbc);
            gbc.gridx=1; campos.add(fields[i],gbc);
        }//for

        Color gris = new Color(176,183,191);
        JPanel botones = new JPanel(new FlowLayout()); botones.setOpaque(false);
        btnAlta=btn("Alta",gris); btnBaja=btn("Baja",gris); btnCambio=btn("Cambio",gris);
        btnConsulta=btn("Consultar",gris); btnCargar=btn("Cargar Selección",gris); btnReestablecer=btn("Reestablecer",gris);
        btnAlta.addActionListener(e->alta()); btnBaja.addActionListener(e->baja());
        btnCambio.addActionListener(e->cambio()); btnConsulta.addActionListener(e->consultar());
        btnCargar.addActionListener(e->cargar()); btnReestablecer.addActionListener(e->reestablecer());
        for (JButton b : new JButton[]{btnAlta,btnBaja,btnCambio,btnConsulta,btnCargar,btnReestablecer}) botones.add(b);

        JPanel superior = new JPanel(new BorderLayout()); superior.setOpaque(false);
        superior.add(campos, BorderLayout.CENTER); superior.add(botones, BorderLayout.SOUTH);

        modelo = new DefaultTableModel(new String[]{"ID","Calle","Ciudad","Estado","CP","Teléfono"},0);
        tabla = new JTable(modelo);
        tabla.setGridColor(new Color(200,200,200));

        panelPrincipal.add(superior, BorderLayout.NORTH);
        panelPrincipal.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(panelPrincipal, BorderLayout.CENTER);
        cargarTodos();
    }//Constructor

    private JButton btn(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setBackground(color); b.setForeground(Color.BLACK);
        b.setFont(new Font("SansSerif",Font.BOLD,12));
        return b;
    }//btn

    // USO DE HILO (SwingWorker) para cargar datos sin bloquear la UI
    private void cargarTodos() {
        new SwingWorker<List<Sucursal>,Void>() {
            @Override protected List<Sucursal> doInBackground() throws Exception { return dao.consultaTodos(); }
            @Override protected void done() {
                try { List<Sucursal> lista=get(); modelo.setRowCount(0);
                    for(Sucursal s:lista) modelo.addRow(new Object[]{s.getIdSucursal(),s.getCalle(),s.getCiudad(),s.getEstado(),s.getCodigoPostal(),s.getTelefono()});
                } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCSucursal.this,"Error: "+ex.getMessage()); }
            }
        }.execute();
    }//cargarTodos

    private void cargar() {
        int fila = tabla.getSelectedRow();
        if(fila==-1){ JOptionPane.showMessageDialog(this,"Seleccione una sucursal de la tabla"); return; }
        final String id = modelo.getValueAt(fila,0).toString();
        // USO DE HILO (SwingWorker) para cargar selección sin bloquear la UI
        new SwingWorker<Sucursal,Void>() {
            @Override protected Sucursal doInBackground() throws Exception { return dao.consulta(id); }
            @Override protected void done() {
                try { Sucursal s=get(); if(s!=null) mostrar(s); } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCSucursal.this,"Error: "+ex.getMessage()); }
            }
        }.execute();
    }//cargar

    private boolean validar() {
        if(txtId.getText().trim().isEmpty()||txtCalle.getText().trim().isEmpty()||
                txtCiudad.getText().trim().isEmpty()||txtEstado.getText().trim().isEmpty()||
                txtCP.getText().trim().isEmpty()||txtTelefono.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"Todos los campos son obligatorios","Advertencia",JOptionPane.WARNING_MESSAGE); return false;
        }//if
        if(!txtCP.getText().trim().matches("\\d+")){ JOptionPane.showMessageDialog(this,"El código postal debe contener solo números","Advertencia",JOptionPane.WARNING_MESSAGE); return false; }
        if(!txtTelefono.getText().trim().matches("\\d+")){ JOptionPane.showMessageDialog(this,"El teléfono debe contener solo números","Advertencia",JOptionPane.WARNING_MESSAGE); return false; }
        return true;
    }//validar

    private Sucursal construir() {
        return new Sucursal(txtId.getText().trim(),txtCalle.getText().trim(),txtCiudad.getText().trim(),txtEstado.getText().trim(),txtCP.getText().trim(),txtTelefono.getText().trim());
    }//construir

    private void alta() {
        if(!validar()) return;
        Sucursal s = construir();
        // USO DE HILO (SwingWorker) para insertar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.alta(s); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCSucursal.this,"Alta exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCSucursal.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//alta

    private void baja() {
        int fila=tabla.getSelectedRow();
        String id = fila!=-1 ? modelo.getValueAt(fila,0).toString() : txtId.getText().trim();
        if(id.isEmpty()){ JOptionPane.showMessageDialog(this,"Ingrese el ID o seleccione una fila"); return; }
        if(JOptionPane.showConfirmDialog(this,"¿Eliminar sucursal "+id+"?","Confirmar",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        final String idFinal=id;
        // USO DE HILO (SwingWorker) para eliminar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.baja(idFinal); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCSucursal.this,"Baja exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCSucursal.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//baja

    private void cambio() {
        if(!validar()) return;
        Sucursal s=construir();
        // USO DE HILO (SwingWorker) para actualizar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.cambio(s); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCSucursal.this,"Cambio exitoso","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCSucursal.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//cambio

    private void consultar() {
        String id=txtId.getText().trim();
        if(id.isEmpty()){ JOptionPane.showMessageDialog(this,"Ingrese el ID a consultar"); return; }
        // USO DE HILO (SwingWorker) para consultar sin bloquear la UI
        new SwingWorker<Sucursal,Void>() {
            @Override protected Sucursal doInBackground() throws Exception { return dao.consulta(id); }
            @Override protected void done() {
                try { Sucursal s=get(); if(s!=null){ mostrar(s); modelo.setRowCount(0); modelo.addRow(new Object[]{s.getIdSucursal(),s.getCalle(),s.getCiudad(),s.getEstado(),s.getCodigoPostal(),s.getTelefono()}); JOptionPane.showMessageDialog(ABCCSucursal.this,"Consulta exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); }
                else JOptionPane.showMessageDialog(ABCCSucursal.this,"Sucursal no encontrada","Error",JOptionPane.ERROR_MESSAGE);
                } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCSucursal.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//consultar

    private void mostrar(Sucursal s) { txtId.setText(s.getIdSucursal()); txtCalle.setText(s.getCalle()); txtCiudad.setText(s.getCiudad()); txtEstado.setText(s.getEstado()); txtCP.setText(s.getCodigoPostal()); txtTelefono.setText(s.getTelefono()); }

    private void reestablecer() { txtId.setText(""); txtCalle.setText(""); txtCiudad.setText(""); txtEstado.setText(""); txtCP.setText(""); txtTelefono.setText(""); tabla.clearSelection(); }

}//ABCCSucursal

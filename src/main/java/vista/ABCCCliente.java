package vista;

import controlador.ClienteDAO;
import controlador.ClienteDAOImpl;
import modelo.Cliente;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ABCCCliente extends JInternalFrame {
    private JTextField txtId, txtNombre, txtApellido, txtCalle, txtCiudad, txtEstado, txtCP, txtFecha, txtIdSucursal;
    private JButton btnAlta, btnBaja, btnCambio, btnConsulta, btnReestablecer, btnCargar;
    private JTable tabla;
    private DefaultTableModel modelo;
    private final ClienteDAO dao;

    public ABCCCliente() {
        dao = new ClienteDAOImpl();
        setTitle("ABCC Clientes");
        setSize(750, 500);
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

        txtId=new JTextField(10); txtNombre=new JTextField(15); txtApellido=new JTextField(15);
        txtCalle=new JTextField(20); txtCiudad=new JTextField(15); txtEstado=new JTextField(15);
        txtCP=new JTextField(8); txtFecha=new JTextField(12); txtIdSucursal=new JTextField(10);

        String[] labs={"ID Cliente:","Nombre:","Apellido:","Calle:","Ciudad:","Estado:","Código Postal:","Fecha Registro (YYYY-MM-DD):","ID Sucursal:"};
        JTextField[] fields={txtId,txtNombre,txtApellido,txtCalle,txtCiudad,txtEstado,txtCP,txtFecha,txtIdSucursal};
        for(int i=0;i<labs.length;i++){
            gbc.gridx=0; gbc.gridy=i; JLabel l=new JLabel(labs[i]); l.setFont(f); campos.add(l,gbc);
            gbc.gridx=1; campos.add(fields[i],gbc);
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

        modelo=new DefaultTableModel(new String[]{"ID","Nombre","Apellido","Ciudad","Estado","Fecha Registro","Sucursal"},0);
        tabla=new JTable(modelo); tabla.setGridColor(new Color(200,200,200));

        panelPrincipal.add(superior,BorderLayout.NORTH);
        panelPrincipal.add(new JScrollPane(tabla),BorderLayout.CENTER);
        add(panelPrincipal,BorderLayout.CENTER);
        cargarTodos();
    }//Constructor

    private JButton btn(String t,Color c){ JButton b=new JButton(t); b.setBackground(c); b.setForeground(Color.BLACK); b.setFont(new Font("SansSerif",Font.BOLD,12)); return b; }

    // USO DE HILO (SwingWorker) para cargar datos sin bloquear la UI
    private void cargarTodos() {
        new SwingWorker<List<Cliente>,Void>() {
            @Override protected List<Cliente> doInBackground() throws Exception { return dao.consultaTodos(); }
            @Override protected void done() {
                try { List<Cliente> lista=get(); modelo.setRowCount(0);
                    for(Cliente c:lista) modelo.addRow(new Object[]{c.getIdCliente(),c.getNombre(),c.getApellido(),c.getCiudad(),c.getEstado(),c.getFechaRegistro(),c.getIdSucursal()});
                } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCCliente.this,"Error: "+ex.getMessage()); }
            }
        }.execute();
    }//cargarTodos

    private void cargar() {
        int fila=tabla.getSelectedRow();
        if(fila==-1){ JOptionPane.showMessageDialog(this,"Seleccione un cliente"); return; }
        final String id=modelo.getValueAt(fila,0).toString();
        // USO DE HILO (SwingWorker) para cargar selección sin bloquear la UI
        new SwingWorker<Cliente,Void>() {
            @Override protected Cliente doInBackground() throws Exception { return dao.consulta(id); }
            @Override protected void done() {
                try { Cliente c=get(); if(c!=null) mostrar(c); } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCCliente.this,"Error: "+ex.getMessage()); }
            }
        }.execute();
    }//cargar

    private boolean validar() {
        if(txtId.getText().trim().isEmpty()||txtNombre.getText().trim().isEmpty()||txtApellido.getText().trim().isEmpty()||txtFecha.getText().trim().isEmpty()||txtIdSucursal.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"Los campos obligatorios no pueden estar vacíos","Advertencia",JOptionPane.WARNING_MESSAGE); return false;
        }//if
        if(!txtCP.getText().trim().isEmpty()&&!txtCP.getText().trim().matches("\\d+")){
            JOptionPane.showMessageDialog(this,"El código postal debe contener solo números","Advertencia",JOptionPane.WARNING_MESSAGE); return false;
        }//if
        try { LocalDate.parse(txtFecha.getText().trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd")); }
        catch(DateTimeParseException ex){ JOptionPane.showMessageDialog(this,"La fecha debe estar en formato YYYY-MM-DD","Advertencia",JOptionPane.WARNING_MESSAGE); return false; }
        return true;
    }//validar

    private Cliente construir() {
        return new Cliente(txtId.getText().trim(),txtNombre.getText().trim(),txtApellido.getText().trim(),
                txtCalle.getText().trim(),txtCiudad.getText().trim(),txtEstado.getText().trim(),
                txtCP.getText().trim(),LocalDate.parse(txtFecha.getText().trim(),DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                txtIdSucursal.getText().trim());
    }//construir

    private void alta() {
        if(!validar()) return; Cliente c=construir();
        // USO DE HILO (SwingWorker) para insertar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.alta(c); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCCliente.this,"Alta exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCCliente.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//alta

    private void baja() {
        int fila=tabla.getSelectedRow();
        String id=fila!=-1?modelo.getValueAt(fila,0).toString():txtId.getText().trim();
        if(id.isEmpty()){ JOptionPane.showMessageDialog(this,"Ingrese el ID o seleccione una fila"); return; }
        if(JOptionPane.showConfirmDialog(this,"¿Eliminar cliente "+id+"?","Confirmar",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        final String idF=id;
        // USO DE HILO (SwingWorker) para eliminar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.baja(idF); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCCliente.this,"Baja exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCCliente.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//baja

    private void cambio() {
        if(!validar()) return; Cliente c=construir();
        // USO DE HILO (SwingWorker) para actualizar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.cambio(c); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCCliente.this,"Cambio exitoso","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCCliente.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//cambio

    private void consultar() {
        String id=txtId.getText().trim();
        if(id.isEmpty()){ JOptionPane.showMessageDialog(this,"Ingrese el ID del cliente"); return; }
        // USO DE HILO (SwingWorker) para consultar sin bloquear la UI
        new SwingWorker<Cliente,Void>() {
            @Override protected Cliente doInBackground() throws Exception { return dao.consulta(id); }
            @Override protected void done() {
                try { Cliente c=get(); if(c!=null){ mostrar(c); modelo.setRowCount(0); modelo.addRow(new Object[]{c.getIdCliente(),c.getNombre(),c.getApellido(),c.getCiudad(),c.getEstado(),c.getFechaRegistro(),c.getIdSucursal()}); JOptionPane.showMessageDialog(ABCCCliente.this,"Consulta exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); }
                else JOptionPane.showMessageDialog(ABCCCliente.this,"Cliente no encontrado","Error",JOptionPane.ERROR_MESSAGE);
                } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCCliente.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//consultar

    private void mostrar(Cliente c) { txtId.setText(c.getIdCliente()); txtNombre.setText(c.getNombre()); txtApellido.setText(c.getApellido()); txtCalle.setText(c.getCalle()); txtCiudad.setText(c.getCiudad()); txtEstado.setText(c.getEstado()); txtCP.setText(c.getCodigoPostal()); txtFecha.setText(c.getFechaRegistro().toString()); txtIdSucursal.setText(c.getIdSucursal()); }
    private void reestablecer() { txtId.setText(""); txtNombre.setText(""); txtApellido.setText(""); txtCalle.setText(""); txtCiudad.setText(""); txtEstado.setText(""); txtCP.setText(""); txtFecha.setText(""); txtIdSucursal.setText(""); tabla.clearSelection(); }
}//ABCCCliente
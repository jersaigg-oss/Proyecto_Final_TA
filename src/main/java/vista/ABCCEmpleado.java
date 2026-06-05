package vista;

import Controlador.EmpleadoDAO;
import Controlador.EmpleadoDAOImpl;
import modelo.Empleado;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class ABCCEmpleado extends JInternalFrame {
    private JTextField txtId, txtNombre, txtIdSucursal, txtSalario;
    private JComboBox<String> comboCategoria;
    private JCheckBox chkGerente;
    private JButton btnAlta, btnBaja, btnCambio, btnConsulta, btnReestablecer, btnCargar;
    private JTable tabla;
    private DefaultTableModel modelo;
    private final EmpleadoDAO dao;

    public ABCCEmpleado() {
        dao = new EmpleadoDAOImpl();
        setTitle("ABCC Empleados");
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
        gbc.insets = new Insets(5,5,5,5); gbc.fill = GridBagConstraints.HORIZONTAL;
        Font f = new Font("SansSerif",Font.BOLD,12);

        txtId=new JTextField(10); txtNombre=new JTextField(20);
        txtSalario=new JTextField(10); txtIdSucursal=new JTextField(10);

        comboCategoria = new JComboBox<>(new String[]{"Gerente","Cajero","Asistente","Supervisor","Otro"});
        chkGerente = new JCheckBox("Es Gerente");

        Object[][] filas = {
                {"ID Empleado:",txtId}, {"Nombre:",txtNombre},
                {"Categoría:",comboCategoria}, {"Salario:",txtSalario},
                {"ID Sucursal:",txtIdSucursal}, {"",chkGerente}
        };
        for(int i=0;i<filas.length;i++){
            gbc.gridx=0; gbc.gridy=i;
            if(!filas[i][0].toString().isEmpty()){ JLabel l=new JLabel(filas[i][0].toString()); l.setFont(f); campos.add(l,gbc); }
            gbc.gridx=1; campos.add((java.awt.Component)filas[i][1],gbc);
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

        modelo=new DefaultTableModel(new String[]{"ID","Nombre","Categoría","Salario","Sucursal","Gerente"},0);
        tabla=new JTable(modelo); tabla.setGridColor(new Color(200,200,200));

        panelPrincipal.add(superior,BorderLayout.NORTH);
        panelPrincipal.add(new JScrollPane(tabla),BorderLayout.CENTER);
        add(panelPrincipal,BorderLayout.CENTER);
        cargarTodos();
    }//Constructor

    private JButton btn(String t,Color c){ JButton b=new JButton(t); b.setBackground(c); b.setForeground(Color.BLACK); b.setFont(new Font("SansSerif",Font.BOLD,12)); return b; }

    // USO DE HILO (SwingWorker) para cargar datos sin bloquear la UI
    private void cargarTodos() {
        new SwingWorker<List<Empleado>,Void>() {
            @Override protected List<Empleado> doInBackground() throws Exception { return dao.consultaTodos(); }
            @Override protected void done() {
                try { List<Empleado> lista=get(); modelo.setRowCount(0);
                    for(Empleado e:lista) modelo.addRow(new Object[]{e.getIdEmpleado(),e.getNombre(),e.getCategoria(),e.getSalario(),e.getIdSucursal(),e.isEsGerente()?"Sí":"No"});
                } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCEmpleado.this,"Error: "+ex.getMessage()); }
            }
        }.execute();
    }//cargarTodos

    private void cargar() {
        int fila=tabla.getSelectedRow();
        if(fila==-1){ JOptionPane.showMessageDialog(this,"Seleccione un empleado"); return; }
        final String id=modelo.getValueAt(fila,0).toString();
        // USO DE HILO (SwingWorker) para cargar selección sin bloquear la UI
        new SwingWorker<Empleado,Void>() {
            @Override protected Empleado doInBackground() throws Exception { return dao.consulta(id); }
            @Override protected void done() {
                try { Empleado e=get(); if(e!=null) mostrar(e); } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCEmpleado.this,"Error: "+ex.getMessage()); }
            }
        }.execute();
    }//cargar

    private boolean validar() {
        if(txtId.getText().trim().isEmpty()||txtNombre.getText().trim().isEmpty()||txtSalario.getText().trim().isEmpty()||txtIdSucursal.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"Todos los campos son obligatorios","Advertencia",JOptionPane.WARNING_MESSAGE); return false;
        }//if
        try { Double.parseDouble(txtSalario.getText().trim()); } catch(NumberFormatException ex){ JOptionPane.showMessageDialog(this,"El salario debe ser un número válido","Advertencia",JOptionPane.WARNING_MESSAGE); return false; }
        return true;
    }//validar

    private Empleado construir() {
        return new Empleado(txtId.getText().trim(), txtNombre.getText().trim(),
                comboCategoria.getSelectedItem().toString(),
                Double.parseDouble(txtSalario.getText().trim()),
                txtIdSucursal.getText().trim(), chkGerente.isSelected());
    }//construir

    private void alta() {
        if(!validar()) return;
        Empleado e=construir();
        // USO DE HILO (SwingWorker) para insertar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.alta(e); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCEmpleado.this,"Alta exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCEmpleado.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//alta

    private void baja() {
        int fila=tabla.getSelectedRow();
        String id=fila!=-1?modelo.getValueAt(fila,0).toString():txtId.getText().trim();
        if(id.isEmpty()){ JOptionPane.showMessageDialog(this,"Ingrese el ID o seleccione una fila"); return; }
        if(JOptionPane.showConfirmDialog(this,"¿Eliminar empleado "+id+"?","Confirmar",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        final String idF=id;
        // USO DE HILO (SwingWorker) para eliminar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.baja(idF); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCEmpleado.this,"Baja exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCEmpleado.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//baja

    private void cambio() {
        if(!validar()) return;
        Empleado e=construir();
        // USO DE HILO (SwingWorker) para actualizar sin bloquear la UI
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { dao.cambio(e); return null; }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(ABCCEmpleado.this,"Cambio exitoso","Éxito",JOptionPane.INFORMATION_MESSAGE); cargarTodos(); reestablecer(); }
                catch(Exception ex){ JOptionPane.showMessageDialog(ABCCEmpleado.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//cambio

    private void consultar() {
        String id=txtId.getText().trim();
        if(id.isEmpty()){ JOptionPane.showMessageDialog(this,"Ingrese el ID a consultar"); return; }
        // USO DE HILO (SwingWorker) para consultar sin bloquear la UI
        new SwingWorker<Empleado,Void>() {
            @Override protected Empleado doInBackground() throws Exception { return dao.consulta(id); }
            @Override protected void done() {
                try { Empleado e=get(); if(e!=null){ mostrar(e); modelo.setRowCount(0); modelo.addRow(new Object[]{e.getIdEmpleado(),e.getNombre(),e.getCategoria(),e.getSalario(),e.getIdSucursal(),e.isEsGerente()?"Sí":"No"}); JOptionPane.showMessageDialog(ABCCEmpleado.this,"Consulta exitosa","Éxito",JOptionPane.INFORMATION_MESSAGE); }
                else JOptionPane.showMessageDialog(ABCCEmpleado.this,"Empleado no encontrado","Error",JOptionPane.ERROR_MESSAGE);
                } catch(Exception ex){ JOptionPane.showMessageDialog(ABCCEmpleado.this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }//consultar

    private void mostrar(Empleado e) { txtId.setText(e.getIdEmpleado()); txtNombre.setText(e.getNombre()); comboCategoria.setSelectedItem(e.getCategoria()); txtSalario.setText(String.valueOf(e.getSalario())); txtIdSucursal.setText(e.getIdSucursal()); chkGerente.setSelected(e.isEsGerente()); }
    private void reestablecer() { txtId.setText(""); txtNombre.setText(""); txtSalario.setText(""); txtIdSucursal.setText(""); comboCategoria.setSelectedIndex(0); chkGerente.setSelected(false); tabla.clearSelection(); }
}//ABCCEmpleado

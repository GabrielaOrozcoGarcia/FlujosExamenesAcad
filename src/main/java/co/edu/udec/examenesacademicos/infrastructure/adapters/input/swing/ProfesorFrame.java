/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package co.edu.udec.examenesacademicos.infrastructure.adapters.input.swing;

import co.edu.udec.examenesacademicos.application.port.in.GestionProfesorUseCase;
import co.edu.udec.examenesacademicos.application.port.out.ProfesorRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Profesor;
import co.edu.udec.examenesacademicos.domain.service.GestionProfesorService;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.repository.ProfesorRepositoryJDBC;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.JOptionPane;

/**
 *
 * @author Gabriela
 */
public class ProfesorFrame extends javax.swing.JFrame {
    
    private GestionProfesorUseCase gestionProfesorUseCase;
    private Long idProfesorActual; // Variable para almacenar el ID del profesor en edicion
    /**
     * Creates new form ProfesorFrame
     */
    public ProfesorFrame() {
        initComponents();
        initDependencies();
        setupForm();
    }
    
    private void initDependencies() {
        try {
            // Inicializar dependencias
            ProfesorRepositoryPort profesorRepository = new ProfesorRepositoryJDBC();
            this.gestionProfesorUseCase = new GestionProfesorService(profesorRepository);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error inicializando dependencias: " + e.getMessage());
        }
    }
    
    private void setupForm() {
        // Configuracion inicial del formulario
        actualizarEstadoBotones(false);
        
        // Configurar opciones del combo box de tipo de contrato
        cmbTipoContrato.removeAllItems();
        cmbTipoContrato.addItem("TIEMPO_COMPLETO");
        cmbTipoContrato.addItem("MEDIO_TIEMPO");
        cmbTipoContrato.addItem("CATEDRA");
        cmbTipoContrato.addItem("OCASIONAL");
        
        // El campo "activo" se establece automaticamente en true segun el servicio
        txtActivo.setSelected(true); // Por defecto activo
    }
    
    private void guardarProfesor() {
        try {
            // Primero, verificar si estamos en modo busqueda o creacion
            if (idProfesorActual != null) {
                // Si ya hay un profesor cargado, actualizarlo
                actualizarProfesor();
                return;
            }

            // Verificar si el usuario quiere buscar por ID
            String idText = txtId.getText().trim();
            if (!idText.isEmpty()) {
                // Buscar profesor por ID
                Long id = Long.parseLong(idText);
                Optional<Profesor> profesorOpt = gestionProfesorUseCase.obtenerProfesorPorId(id);
                
                if (profesorOpt.isPresent()) {
                    // Cargar el profesor encontrado
                    cargarProfesorEnFormulario(profesorOpt.get());
                    JOptionPane.showMessageDialog(this, 
                        "Profesor encontrado y cargado para modificacion\nID: " + id);
                    return;
                } else {
                    // Si no encuentra, preguntar si quiere crear nuevo
                    int opcion = JOptionPane.showConfirmDialog(this,
                        "No se encontro profesor con ID: " + id + ". ¿Desea crear un nuevo profesor?",
                        "Profesor No Encontrado",
                        JOptionPane.YES_NO_OPTION);
                    
                    if (opcion != JOptionPane.YES_OPTION) {
                        return; // El usuario no quiere crear nuevo
                    }
                    // Continuar con la creacion de nuevo profesor
                }
            }

            // Si llegamos aqui, crear nuevo profesor
            crearNuevoProfesor();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "ID debe ser un numero valido", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en guardar/buscar: " + e.getMessage());
        }
    }
    
    private void buscarProfesoresPorNombre() {
        try {
            String nombre = txtNombre.getText().trim();
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Ingrese un nombre para buscar profesores", 
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            List<Profesor> todosProfesores = gestionProfesorUseCase.obtenerTodosLosProfesores();
            List<Profesor> profesoresEncontrados = new ArrayList<>();
            
            for (Profesor profesor : todosProfesores) {
                if (profesor.getNombres().toLowerCase().contains(nombre.toLowerCase()) ||
                    (profesor.getApellidos() != null && profesor.getApellidos().toLowerCase().contains(nombre.toLowerCase()))) {
                    profesoresEncontrados.add(profesor);
                }
            }
            
            if (!profesoresEncontrados.isEmpty()) {
                // Mostrar dialogo para seleccionar profesor
                Profesor profesorSeleccionado = mostrarDialogoSeleccionProfesor(profesoresEncontrados);
                
                if (profesorSeleccionado != null) {
                    cargarProfesorEnFormulario(profesorSeleccionado);
                    JOptionPane.showMessageDialog(this, 
                        "Profesor cargado para modificacion\nID: " + profesorSeleccionado.getIdProfesor());
                }
            } else {
                JOptionPane.showMessageDialog(this, 
                    "No se encontraron profesores con nombre: " + nombre,
                    "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error buscando profesores: " + e.getMessage());
        }
    }

    private Profesor mostrarDialogoSeleccionProfesor(List<Profesor> profesores) {
        if (profesores.isEmpty()) {
            return null;
        }
        
        // Crear array de strings para mostrar en el dialogo
        String[] opciones = new String[profesores.size()];
        for (int i = 0; i < profesores.size(); i++) {
            Profesor p = profesores.get(i);
            opciones[i] = String.format("ID: %d | Nombre: %s %s | Codigo: %s | Email: %s", 
                p.getIdProfesor(), 
                p.getNombres(), 
                p.getApellidos() != null ? p.getApellidos() : "",
                p.getCodigoProfesor(),
                p.getEmail());
        }
        
        // Mostrar dialogo de seleccion
        String seleccion = (String) JOptionPane.showInputDialog(
            this,
            "Se encontraron " + profesores.size() + " profesores:\nSeleccione uno para cargar:",
            "Seleccionar Profesor Existente",
            JOptionPane.QUESTION_MESSAGE,
            null,
            opciones,
            opciones[0]);
        
        // Encontrar el profesor seleccionado
        if (seleccion != null) {
            for (int i = 0; i < opciones.length; i++) {
                if (opciones[i].equals(seleccion)) {
                    return profesores.get(i);
                }
            }
        }
        
        return null;
    }

    private void crearNuevoProfesor() {
        try {
            // Validar campos obligatorios segun el servicio
            if (txtNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Los nombres del profesor son requeridos");
                return;
            }
            
            if (txtApellidos.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Los apellidos del profesor son requeridos");
                return;
            }

            if (txtEmail.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El email del profesor es requerido");
                return;
            }

            if (txtCodigo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El codigo del profesor es requerido");
                return;
            }

            // CREAR NUEVO PROFESOR (ID se generara automaticamente)
            Profesor profesor = new Profesor();
            profesor.setNombres(txtNombre.getText().trim());
            profesor.setApellidos(txtApellidos.getText().trim());
            profesor.setEmail(txtEmail.getText().trim());
            profesor.setCodigoProfesor(txtCodigo.getText().trim());
            
            // El servicio establece activo=true por defecto
            // No necesitamos setearlo aqui
            
            // Campos opcionales
            if (!txtTelefono.getText().trim().isEmpty()) {
                profesor.setTelefono(txtTelefono.getText().trim());
            }
            if (!txtEspecialidad.getText().trim().isEmpty()) {
                profesor.setEspecialidad(txtEspecialidad.getText().trim());
            }
            if (!txtAniosExperiencia.getText().trim().isEmpty()) {
                try {
                    profesor.setAniosExperiencia(Integer.parseInt(txtAniosExperiencia.getText().trim()));
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, 
                        "Anios de experiencia debe ser un numero valido", 
                        "Error de formato", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            if (cmbTipoContrato.getSelectedItem() != null) {
                profesor.setTipoContrato(cmbTipoContrato.getSelectedItem().toString());
            }
            
            Profesor profesorGuardado = gestionProfesorUseCase.crearProfesor(profesor);
            JOptionPane.showMessageDialog(this, 
                " Profesor guardado exitosamente\nID generado: " + profesorGuardado.getIdProfesor());
            cargarProfesorEnFormulario(profesorGuardado);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, " Error guardando profesor: " + e.getMessage());
        }
    }

    private void cargarProfesorEnFormulario(Profesor profesor) {
        idProfesorActual = profesor.getIdProfesor();
        txtId.setText(profesor.getIdProfesor() != null ? profesor.getIdProfesor().toString() : "");
        txtNombre.setText(profesor.getNombres() != null ? profesor.getNombres() : "");
        txtApellidos.setText(profesor.getApellidos() != null ? profesor.getApellidos() : "");
        txtEmail.setText(profesor.getEmail() != null ? profesor.getEmail() : "");
        txtCodigo.setText(profesor.getCodigoProfesor() != null ? profesor.getCodigoProfesor() : "");
        txtTelefono.setText(profesor.getTelefono() != null ? profesor.getTelefono() : "");
        txtEspecialidad.setText(profesor.getEspecialidad() != null ? profesor.getEspecialidad() : "");
        txtAniosExperiencia.setText(profesor.getAniosExperiencia() != null ? profesor.getAniosExperiencia().toString() : "");
        
        // Configurar tipo de contrato
        if (profesor.getTipoContrato() != null) {
            cmbTipoContrato.setSelectedItem(profesor.getTipoContrato());
        } else {
            cmbTipoContrato.setSelectedIndex(0); // Valor por defecto
        }
        
        // Configurar activo
        txtActivo.setSelected(profesor.getActivo() != null ? profesor.getActivo() : true);
        
        // Actualizar estado de botones
        actualizarEstadoBotones(true);
    }

    private void actualizarEstadoBotones(boolean esEdicion) {
        if (esEdicion) {
            btnGuardarBuscar.setText("GUARDAR/BUSCAR");
            btnGuardarBuscar.setEnabled(true);
            btnActualizar.setEnabled(true);
            btnEliminar.setEnabled(true);
            
        } else {
            btnGuardarBuscar.setText("GUARDAR/BUSCAR");
            btnGuardarBuscar.setEnabled(true);
            btnActualizar.setEnabled(false);
            btnEliminar.setEnabled(false);
            
        }
    }

    private void actualizarProfesor() {
        try {
            if (idProfesorActual == null) {
                JOptionPane.showMessageDialog(this, "No hay un profesor seleccionado para actualizar");
                return;
            }

            // Validar campos obligatorios segun el servicio
            if (txtNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Los nombres del profesor son requeridos");
                return;
            }
            
            if (txtApellidos.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Los apellidos del profesor son requeridos");
                return;
            }

            if (txtEmail.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El email del profesor es requerido");
                return;
            }

            Profesor profesor = new Profesor();
            profesor.setIdProfesor(idProfesorActual);
            profesor.setNombres(txtNombre.getText().trim());
            profesor.setApellidos(txtApellidos.getText().trim());
            profesor.setEmail(txtEmail.getText().trim());
            profesor.setCodigoProfesor(txtCodigo.getText().trim());
            
            // Campos opcionales
            if (!txtTelefono.getText().trim().isEmpty()) {
                profesor.setTelefono(txtTelefono.getText().trim());
            }
            if (!txtEspecialidad.getText().trim().isEmpty()) {
                profesor.setEspecialidad(txtEspecialidad.getText().trim());
            }
            if (!txtAniosExperiencia.getText().trim().isEmpty()) {
                try {
                    profesor.setAniosExperiencia(Integer.parseInt(txtAniosExperiencia.getText().trim()));
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, 
                        "Anios de experiencia debe ser un numero valido", 
                        "Error de formato", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            if (cmbTipoContrato.getSelectedItem() != null) {
                profesor.setTipoContrato(cmbTipoContrato.getSelectedItem().toString());
            }
            
            // Campo activo (solo en actualizacion)
            profesor.setActivo(txtActivo.isSelected());
            
            Profesor profesorActualizado = gestionProfesorUseCase.actualizarProfesor(idProfesorActual, profesor);
            JOptionPane.showMessageDialog(this, " Profesor actualizado correctamente");
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, " Error actualizando profesor: " + e.getMessage());
        }
    }

    private void eliminarProfesor() {
        try {
            if (idProfesorActual == null) {
                JOptionPane.showMessageDialog(this, "No hay un profesor seleccionado para eliminar");
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this, 
                "¿Esta seguro de eliminar este profesor?\nID: " + idProfesorActual, 
                "Confirmar Eliminacion", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                gestionProfesorUseCase.eliminarProfesor(idProfesorActual);
                JOptionPane.showMessageDialog(this, "✅ Profesor eliminado correctamente");
                limpiarFormulario();
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error eliminando profesor: " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        // Limpiar campos
        txtId.setText("");
        txtNombre.setText("");
        txtApellidos.setText("");
        txtEmail.setText("");
        txtCodigo.setText("");
        txtTelefono.setText("");
        txtEspecialidad.setText("");
        txtAniosExperiencia.setText("");
        cmbTipoContrato.setSelectedIndex(0);
        txtActivo.setSelected(true);
        
        // Reiniciar estado
        idProfesorActual = null;
        actualizarEstadoBotones(false);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtId = new javax.swing.JTextField();
        txtCodigo = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        txtApellidos = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        txtTelefono = new javax.swing.JTextField();
        txtEspecialidad = new javax.swing.JTextField();
        txtAniosExperiencia = new javax.swing.JTextField();
        btnGuardarBuscar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        txtActivo = new javax.swing.JCheckBox();
        cmbTipoContrato = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "..::GESTION DE PROFESORES::..", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION));

        jLabel1.setText("ID:");

        jLabel2.setText("CODIGO:");

        jLabel3.setText("NOMBRES:");

        jLabel4.setText("APELLIDOS:");

        jLabel5.setText("EMAIL:");

        jLabel6.setText("TELEFONO:");

        jLabel7.setText("ESPECIALIDAD:");

        jLabel8.setText("AÑOS EXPERIENCIA:");

        btnGuardarBuscar.setText("GUARDAR/BUSCAR");
        btnGuardarBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarBuscarActionPerformed(evt);
            }
        });

        btnActualizar.setText("ACTUALIZAR");
        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });

        btnEliminar.setText("ELIMINAR");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        btnLimpiar.setText("LIMPIAR");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        jLabel9.setText("TIPO CONTRATO:");

        jLabel10.setText("ACTIVO: ");

        cmbTipoContrato.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbTipoContrato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTipoContratoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel10)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel8)
                            .addComponent(jLabel7)
                            .addComponent(jLabel6)
                            .addComponent(jLabel5)
                            .addComponent(jLabel4)
                            .addComponent(jLabel3)
                            .addComponent(jLabel2)
                            .addComponent(jLabel1)
                            .addComponent(jLabel9))
                        .addComponent(btnGuardarBuscar)))
                .addGap(45, 45, 45)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(txtId, javax.swing.GroupLayout.DEFAULT_SIZE, 460, Short.MAX_VALUE)
                        .addComponent(txtCodigo)
                        .addComponent(txtNombre)
                        .addComponent(txtApellidos)
                        .addComponent(txtEmail)
                        .addComponent(txtTelefono)
                        .addComponent(txtEspecialidad)
                        .addComponent(txtAniosExperiencia))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addComponent(btnActualizar)
                        .addGap(100, 100, 100)
                        .addComponent(btnEliminar)
                        .addGap(75, 75, 75)
                        .addComponent(btnLimpiar))
                    .addComponent(txtActivo)
                    .addComponent(cmbTipoContrato, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(74, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(jLabel4))
                    .addComponent(txtApellidos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtEspecialidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtAniosExperiencia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(cmbTipoContrato, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 28, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(txtActivo))
                .addGap(24, 24, 24)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarBuscar)
                    .addComponent(btnActualizar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar))
                .addGap(18, 18, 18))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbTipoContratoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoContratoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbTipoContratoActionPerformed

    private void btnGuardarBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarBuscarActionPerformed
        guardarProfesor();
    }//GEN-LAST:event_btnGuardarBuscarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        actualizarProfesor();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminarProfesor();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarFormulario();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    
    
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(ProfesorFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ProfesorFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ProfesorFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ProfesorFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
             public void run() {
                new ProfesorFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardarBuscar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JComboBox<String> cmbTipoContrato;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JCheckBox txtActivo;
    private javax.swing.JTextField txtAniosExperiencia;
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtEspecialidad;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}

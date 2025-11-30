/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package co.edu.udec.examenesacademicos.infrastructure.adapters.input.swing;

import co.edu.udec.examenesacademicos.application.port.in.GestionTemaUseCase;
import co.edu.udec.examenesacademicos.application.port.out.TemaRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Tema;
import co.edu.udec.examenesacademicos.domain.service.GestionTemaService;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.repository.TemaRepositoryJDBC;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.JOptionPane;

/**
 *
 * @author Gabriela
 */
public class TemaFrame extends javax.swing.JFrame {

    private GestionTemaUseCase gestionTemaUseCase;
    private Long idTemaActual; // Variable para almacenar el ID del tema en edicion

    /**
     * Creates new form TemaFrame
     */
    public TemaFrame() {
        initComponents();
        initDependencies();
        setupForm();
    }

    private void initDependencies() {
        try {
            // Inicializar dependencias
            TemaRepositoryPort temaRepository = new TemaRepositoryJDBC();
            this.gestionTemaUseCase = new GestionTemaService(temaRepository);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error inicializando dependencias: " + e.getMessage());
        }
    }
    
    private void setupForm() {
        // Configuracion inicial del formulario
        actualizarEstadoBotones(false);
        
        // Configurar opciones del combo box de nivel de dificultad
        cmbNivelDificultad.removeAllItems();
        cmbNivelDificultad.addItem("BAJA");
        cmbNivelDificultad.addItem("MEDIA");
        cmbNivelDificultad.addItem("ALTA");
    }
    
    private void guardarTema() {
        try {
            // Primero, verificar si estamos en modo busqueda o creacion
            if (idTemaActual != null) {
                // Si ya hay un tema cargado, actualizarlo
                actualizarTema();
                return;
            }

            // Verificar si el usuario quiere buscar por ID
            String idText = txtId.getText().trim();
            if (!idText.isEmpty()) {
                // Buscar tema por ID
                Long id = Long.parseLong(idText);
                Optional<Tema> temaOpt = gestionTemaUseCase.obtenerTemaPorId(id);
                
                if (temaOpt.isPresent()) {
                    // Cargar el tema encontrado
                    cargarTemaEnFormulario(temaOpt.get());
                    JOptionPane.showMessageDialog(this, 
                        "Tema encontrado y cargado para modificacion\nID: " + id);
                    return;
                } else {
                    // Si no encuentra, preguntar si quiere crear nuevo
                    int opcion = JOptionPane.showConfirmDialog(this,
                        "No se encontro tema con ID: " + id + ". ¿Desea crear un nuevo tema?",
                        "Tema No Encontrado",
                        JOptionPane.YES_NO_OPTION);
                    
                    if (opcion != JOptionPane.YES_OPTION) {
                        return; // El usuario no quiere crear nuevo
                    }
                    // Continuar con la creacion de nuevo tema
                }
            }

            // Si llegamos aqui, crear nuevo tema
            crearNuevoTema();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "ID debe ser un numero valido", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en guardar/buscar: " + e.getMessage());
        }
    }
    
    private void buscarTemasPorAsignatura() {
        try {
            String asignaturaIdText = txtId.getText().trim();
            if (asignaturaIdText.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Ingrese un ID de asignatura para buscar temas", 
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            Long asignaturaId = Long.parseLong(asignaturaIdText);
            List<Tema> temas = gestionTemaUseCase.obtenerTemasPorAsignatura(asignaturaId);
            
            if (!temas.isEmpty()) {
                // Mostrar dialogo para seleccionar tema
                Tema temaSeleccionado = mostrarDialogoSeleccionTema(temas);
                
                if (temaSeleccionado != null) {
                    cargarTemaEnFormulario(temaSeleccionado);
                    JOptionPane.showMessageDialog(this, 
                        "Tema cargado para modificacion\nID: " + temaSeleccionado.getIdTema());
                }
            } else {
                JOptionPane.showMessageDialog(this, 
                    "No se encontraron temas para la asignatura ID: " + asignaturaId,
                    "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Asignatura ID debe ser un numero valido", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error buscando temas: " + e.getMessage());
        }
    }

    private Tema mostrarDialogoSeleccionTema(List<Tema> temas) {
        if (temas.isEmpty()) {
            return null;
        }
        
        // Crear array de strings para mostrar en el dialogo
        String[] opciones = new String[temas.size()];
        for (int i = 0; i < temas.size(); i++) {
            Tema t = temas.get(i);
            opciones[i] = String.format("ID: %d | Nombre: %s | Dificultad: %s", 
                t.getIdTema(), t.getNombreTema(), t.getNivelDificultadTema());
        }
        
        // Mostrar dialogo de seleccion
        String seleccion = (String) JOptionPane.showInputDialog(
            this,
            "Se encontraron " + temas.size() + " temas:\nSeleccione uno para cargar:",
            "Seleccionar Tema Existente",
            JOptionPane.QUESTION_MESSAGE,
            null,
            opciones,
            opciones[0]);
        
        // Encontrar el tema seleccionado
        if (seleccion != null) {
            for (int i = 0; i < opciones.length; i++) {
                if (opciones[i].equals(seleccion)) {
                    return temas.get(i);
                }
            }
        }
        
        return null;
    }
    
    private void crearNuevoTema() {
        try {
            // Validar campos obligatorios
            if (txtNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre del tema es obligatorio");
                return;
            }
            
            if (txtAsignatura.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El ID de la asignatura es obligatorio");
                return;
            }

            // CREAR NUEVO TEMA (ID se generara automaticamente)
            Tema tema = new Tema();
            tema.setNombreTema(txtNombre.getText().trim());
            tema.setIdAsignatura(Long.parseLong(txtAsignatura.getText().trim()));
            
            // Campos opcionales
            if (!txtDescripcion.getText().trim().isEmpty()) {
                tema.setDescripcionTema(txtDescripcion.getText().trim());
            }
            if (!txtRecursos.getText().trim().isEmpty()) {
                tema.setRecursos(txtRecursos.getText().trim());
            }
            if (cmbNivelDificultad.getSelectedItem() != null) {
                tema.setNivelDificultadTema(cmbNivelDificultad.getSelectedItem().toString());
            }
            
            Tema temaGuardado = gestionTemaUseCase.crearTema(tema);
            JOptionPane.showMessageDialog(this, 
                " Tema guardado exitosamente\nID generado: " + temaGuardado.getIdTema());
            cargarTemaEnFormulario(temaGuardado);
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                " Error en formato de numeros: Asegurese de ingresar valores numericos validos",
                "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, " Error guardando tema: " + e.getMessage());
        }
    }

    private void cargarTemaEnFormulario(Tema tema) {
        idTemaActual = tema.getIdTema();
        txtId.setText(tema.getIdTema() != null ? tema.getIdTema().toString() : "");
        txtAsignatura.setText(tema.getIdAsignatura() != null ? tema.getIdAsignatura().toString() : "");
        txtNombre.setText(tema.getNombreTema() != null ? tema.getNombreTema() : "");
        txtDescripcion.setText(tema.getDescripcionTema() != null ? tema.getDescripcionTema() : "");
        txtRecursos.setText(tema.getRecursos() != null ? tema.getRecursos() : "");
        
        // Configurar nivel de dificultad
        if (tema.getNivelDificultadTema() != null) {
            cmbNivelDificultad.setSelectedItem(tema.getNivelDificultadTema());
        } else {
            cmbNivelDificultad.setSelectedIndex(0); // Valor por defecto
        }
        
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

    private void actualizarTema() {
        try {
            if (idTemaActual == null) {
                JOptionPane.showMessageDialog(this, "No hay un tema seleccionado para actualizar");
                return;
            }

            // Validar campos obligatorios
            if (txtNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre del tema es obligatorio");
                return;
            }

            Tema tema = new Tema();
            tema.setIdTema(idTemaActual);
            tema.setNombreTema(txtNombre.getText().trim());
            tema.setIdAsignatura(Long.parseLong(txtAsignatura.getText().trim()));
            
            // Campos opcionales
            if (!txtDescripcion.getText().trim().isEmpty()) {
                tema.setDescripcionTema(txtDescripcion.getText().trim());
            }
            if (!txtRecursos.getText().trim().isEmpty()) {
                tema.setRecursos(txtRecursos.getText().trim());
            }
            if (cmbNivelDificultad.getSelectedItem() != null) {
                tema.setNivelDificultadTema(cmbNivelDificultad.getSelectedItem().toString());
            }
            
            Tema temaActualizado = gestionTemaUseCase.actualizarTema(idTemaActual, tema);
            JOptionPane.showMessageDialog(this, " Tema actualizado correctamente");
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, " Error actualizando tema: " + e.getMessage());
        }
    }

    private void eliminarTema() {
        try {
            if (idTemaActual == null) {
                JOptionPane.showMessageDialog(this, "No hay un tema seleccionado para eliminar");
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this, 
                "¿Esta seguro de eliminar este tema?\nID: " + idTemaActual, 
                "Confirmar Eliminacion", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                gestionTemaUseCase.eliminarTema(idTemaActual);
                JOptionPane.showMessageDialog(this, " Tema eliminado correctamente");
                limpiarFormulario();
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, " Error eliminando tema: " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        // Limpiar campos
        txtId.setText("");
        txtAsignatura.setText("");
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtRecursos.setText("");
        cmbNivelDificultad.setSelectedIndex(0);
        
        // Reiniciar estado
        idTemaActual = null;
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

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txtId = new javax.swing.JTextField();
        txtAsignatura = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        txtDescripcion = new javax.swing.JTextField();
        txtRecursos = new javax.swing.JTextField();
        btnGuardarBuscar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        cmbNivelDificultad = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "..::GESTION TEMAS::..", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION));

        jLabel1.setText("ID:");

        jLabel2.setText("ASIGNATURA:");

        jLabel3.setText("NOMBRE:");

        jLabel4.setText("DESCRIPCION:");

        jLabel5.setText("RECURSOS:");

        jLabel6.setText("NIVEL DE DIFICULTAD:");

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

        cmbNivelDificultad.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(46, 46, 46)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel6)
                            .addComponent(jLabel5)
                            .addComponent(jLabel4)
                            .addComponent(jLabel3)
                            .addComponent(jLabel2)
                            .addComponent(jLabel1))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(txtAsignatura, javax.swing.GroupLayout.PREFERRED_SIZE, 410, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, 410, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 410, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, 410, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(39, 39, 39)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(cmbNivelDificultad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtRecursos, javax.swing.GroupLayout.PREFERRED_SIZE, 410, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 46, Short.MAX_VALUE))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnGuardarBuscar)
                        .addGap(48, 48, 48)
                        .addComponent(btnActualizar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnEliminar)
                        .addGap(50, 50, 50)
                        .addComponent(btnLimpiar)
                        .addGap(73, 73, 73))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtAsignatura, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(23, 23, 23)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(34, 34, 34)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtRecursos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(cmbNivelDificultad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(68, 68, 68)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarBuscar)
                    .addComponent(btnActualizar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar))
                .addContainerGap(31, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuardarBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarBuscarActionPerformed
        guardarTema();
    }//GEN-LAST:event_btnGuardarBuscarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        actualizarTema();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminarTema();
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
            java.util.logging.Logger.getLogger(TemaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(TemaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(TemaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(TemaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new TemaFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardarBuscar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JComboBox<String> cmbNivelDificultad;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JTextField txtAsignatura;
    private javax.swing.JTextField txtDescripcion;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtRecursos;
    // End of variables declaration//GEN-END:variables
}

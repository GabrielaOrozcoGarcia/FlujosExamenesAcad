/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package co.edu.udec.examenesacademicos.infrastructure.adapters.input.swing;

import co.edu.udec.examenesacademicos.application.port.in.GestionNotaUseCase;
import co.edu.udec.examenesacademicos.application.port.out.*;
import co.edu.udec.examenesacademicos.domain.model.Nota;
import co.edu.udec.examenesacademicos.domain.service.GestionNotaService;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.repository.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JOptionPane;

/**
 *
 * @author Gabriela
 */
public class NotasFrame extends javax.swing.JFrame {
    
    private GestionNotaUseCase gestionNotaUseCase;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private Long idNotaActual; // Variable para almacenar el ID de la nota en edicion
    
    /**
     * Creates new form NotasFrame
     */
    public NotasFrame() {
        initComponents();
        initDependencies();
        setupForm();
    }
    
    private void initDependencies() {
        try {
            // Inicializar dependencias con repositorios JDBC
            NotaRepositoryPort notaRepository = new NotaRepositoryJDBC();
            EstudianteAsignaturaRepositoryPort estudianteAsignaturaRepository = new EstudianteAsignaturaRepositoryJDBC();
            EvaluacionRepositoryPort evaluacionRepository = new EvaluacionRepositoryJDBC();
            UsuarioRepositoryPort usuarioRepository = new UsuarioRepositoryJDBC();
            
            this.gestionNotaUseCase = new GestionNotaService(
                notaRepository, 
                estudianteAsignaturaRepository, 
                evaluacionRepository, 
                usuarioRepository
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error inicializando dependencias: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void setupForm() {
        // Configuracion inicial del formulario
        actualizarEstadoBotones(false);
        txtFecha.setEditable(false); // La fecha se genera automaticamente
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
    
    private void guardarNota() {
        try {
            // Primero, verificar si estamos en modo busqueda o creacion
            if (idNotaActual != null) {
                // Si ya hay una nota cargada, actualizarla
                actualizarNota();
                return;
            }

            // Verificar si el usuario quiere buscar por evaluacion
            String evaluacionIdText = txtEvaluacion.getText().trim();
            if (!evaluacionIdText.isEmpty()) {
                // Buscar notas por evaluacion
                List<Nota> notasEncontradas = buscarNotasPorEvaluacion(evaluacionIdText);
                
                if (!notasEncontradas.isEmpty()) {
                    // Mostrar dialogo para seleccionar nota
                    Nota notaSeleccionada = mostrarDialogoSeleccionNota(notasEncontradas);
                    
                    if (notaSeleccionada != null) {
                        // Cargar la nota seleccionada en el formulario
                        cargarNotaEnFormulario(notaSeleccionada);
                        JOptionPane.showMessageDialog(this, 
                            "Nota encontrada y cargada para modificacion\nID: " + notaSeleccionada.getId());
                        return;
                    } else {
                        // El usuario cancelo la seleccion, preguntar si quiere crear nueva
                        int opcion = JOptionPane.showConfirmDialog(this,
                            "¿Desea crear una nueva nota para la evaluacion: " + evaluacionIdText + "?",
                            "Crear Nueva Nota",
                            JOptionPane.YES_NO_OPTION);
                        
                        if (opcion != JOptionPane.YES_OPTION) {
                            return; // El usuario no quiere crear nueva
                        }
                        // Continuar con la creacion de nueva nota
                    }
                }
            }

            // Si llegamos aqui, crear nueva nota
            crearNuevaNota();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error en guardar/buscar: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private List<Nota> buscarNotasPorEvaluacion(String evaluacionIdText) {
        try {
            Long evaluacionId = Long.parseLong(evaluacionIdText);
            return gestionNotaUseCase.consultarNotasPorEvaluacion(evaluacionId);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "EVALUACION ID debe ser un numero valido", 
                "Error de formato", JOptionPane.ERROR_MESSAGE);
            return List.of();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error buscando notas: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            return List.of();
        }
    }

    private Nota mostrarDialogoSeleccionNota(List<Nota> notas) {
        if (notas.isEmpty()) {
            return null;
        }
        
        // Crear array de strings para mostrar en el dialogo
        String[] opciones = new String[notas.size()];
        for (int i = 0; i < notas.size(); i++) {
            Nota nota = notas.get(i);
            opciones[i] = String.format("ID: %d | Valor: %.2f | Estudiante: %d | Grupo: %s", 
                nota.getId(), nota.getValor(), nota.getEstudianteId(), nota.getGrupo());
        }
        
        // Mostrar dialogo de seleccion
        String seleccion = (String) JOptionPane.showInputDialog(
            this,
            "Se encontraron " + notas.size() + " notas:\nSeleccione una para cargar:",
            "Seleccionar Nota Existente",
            JOptionPane.QUESTION_MESSAGE,
            null,
            opciones,
            opciones[0]);
        
        // Encontrar la nota seleccionada
        if (seleccion != null) {
            for (int i = 0; i < opciones.length; i++) {
                if (opciones[i].equals(seleccion)) {
                    return notas.get(i);
                }
            }
        }
        
        return null;
    }

    private void crearNuevaNota() {
        try {
            // Validar campos obligatorios
            if (!validarCampos()) {
                return;
            }
            
            // CREAR NUEVA NOTA (ID se generara automaticamente)
            Nota nota = new Nota();
            nota.setValor(Double.parseDouble(txtValor.getText().trim()));
            nota.setGrupo(txtGrupo.getText().trim());
            nota.setEvaluacionId(Long.parseLong(txtEvaluacion.getText().trim()));
            nota.setEstudianteId(Long.parseLong(txtEstudiante.getText().trim()));
            
            Nota notaGuardada = gestionNotaUseCase.registrarNota(nota);
            JOptionPane.showMessageDialog(this, 
                " Nota guardada exitosamente\nID generado: " + notaGuardada.getId());
            cargarNotaEnFormulario(notaGuardada);
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Error en formato de numeros: Asegurese de ingresar valores numericos validos",
                "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                " Error guardando nota: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarNotaEnFormulario(Nota nota) {
        idNotaActual = nota.getId();
        txtId.setText(nota.getId() != null ? nota.getId().toString() : "");
        txtValor.setText(nota.getValor() != null ? nota.getValor().toString() : "");
        txtFecha.setText(nota.getFechaRegistro() != null ? nota.getFechaRegistro().format(dateFormatter) : "");
        txtGrupo.setText(nota.getGrupo() != null ? nota.getGrupo() : "");
        txtEvaluacion.setText(nota.getEvaluacionId() != null ? nota.getEvaluacionId().toString() : "");
        txtEstudiante.setText(nota.getEstudianteId() != null ? nota.getEstudianteId().toString() : "");
        
        // Actualizar estado de botones
        actualizarEstadoBotones(true);
    }

    private void actualizarNota() {
        try {
            if (idNotaActual == null) {
                JOptionPane.showMessageDialog(this, 
                    "No hay una nota seleccionada para actualizar",
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Validar campos obligatorios
            if (!validarCampos()) {
                return;
            }

            Nota nota = new Nota();
            nota.setId(idNotaActual);
            nota.setValor(Double.parseDouble(txtValor.getText().trim()));
            nota.setGrupo(txtGrupo.getText().trim());
            nota.setEvaluacionId(Long.parseLong(txtEvaluacion.getText().trim()));
            nota.setEstudianteId(Long.parseLong(txtEstudiante.getText().trim()));
            
            Nota notaActualizada = gestionNotaUseCase.actualizarNota(idNotaActual, nota);
            JOptionPane.showMessageDialog(this, "✅ Nota actualizada correctamente");
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "❌ Error actualizando nota: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarNota() {
        try {
            if (idNotaActual == null) {
                JOptionPane.showMessageDialog(this, 
                    "No hay una nota seleccionada para eliminar",
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this, 
                "¿Esta seguro de eliminar esta nota?\nID: " + idNotaActual, 
                "Confirmar Eliminacion", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                gestionNotaUseCase.eliminarNota(idNotaActual);
                JOptionPane.showMessageDialog(this, "✅ Nota eliminada correctamente");
                limpiarFormulario();
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "❌ Error eliminando nota: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validarCampos() {
        // Validar campos obligatorios
        if (txtValor.getText().trim().isEmpty() ||
            txtGrupo.getText().trim().isEmpty() ||
            txtEvaluacion.getText().trim().isEmpty() ||
            txtEstudiante.getText().trim().isEmpty()) {
            
            JOptionPane.showMessageDialog(this, 
                "Complete todos los campos obligatorios", "Error de Validacion", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Validar que valor sea numerico y este entre 0.0 y 5.0
        try {
            double valor = Double.parseDouble(txtValor.getText().trim());
            if (valor < 0.0 || valor > 5.0) {
                JOptionPane.showMessageDialog(this, 
                    "La nota debe estar entre 0.0 y 5.0", "Error de Validacion", 
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "El valor debe ser numerico", "Error de Validacion", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Validar que evaluacionId y estudianteId sean numericos
        try {
            Long.parseLong(txtEvaluacion.getText().trim());
            Long.parseLong(txtEstudiante.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "EVALUACION y ESTUDIANTE deben ser numeros validos", "Error de Validacion", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }

    private void limpiarFormulario() {
        txtId.setText("");
        txtValor.setText("");
        txtFecha.setText("");
        txtGrupo.setText("");
        txtEvaluacion.setText("");
        txtEstudiante.setText("");
        
        // Reiniciar estado
        idNotaActual = null;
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
        txtValor = new javax.swing.JTextField();
        txtFecha = new javax.swing.JTextField();
        txtGrupo = new javax.swing.JTextField();
        txtEvaluacion = new javax.swing.JTextField();
        txtEstudiante = new javax.swing.JTextField();
        btnGuardarBuscar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "..::GESTION NOTAS::..", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION));

        jLabel1.setText("ID:");

        jLabel2.setText("VALOR:");

        jLabel3.setText("FECHA:");

        jLabel4.setText("GRUPO:");

        jLabel5.setText("EVALUACION:");

        jLabel6.setText("ESTUDIANTE:");

        btnGuardarBuscar.setText("GURDAR/BUSCAR");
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

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnGuardarBuscar)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel3)
                                .addComponent(jLabel4)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel1)
                                    .addComponent(jLabel2)))
                            .addComponent(jLabel5)
                            .addComponent(jLabel6))
                        .addGap(27, 27, 27)))
                .addGap(49, 49, 49)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, 377, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnActualizar)
                        .addGap(59, 59, 59)
                        .addComponent(btnEliminar)
                        .addGap(59, 59, 59)
                        .addComponent(btnLimpiar))
                    .addComponent(txtValor, javax.swing.GroupLayout.PREFERRED_SIZE, 377, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 377, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtGrupo, javax.swing.GroupLayout.PREFERRED_SIZE, 377, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtEvaluacion, javax.swing.GroupLayout.PREFERRED_SIZE, 377, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtEstudiante, javax.swing.GroupLayout.PREFERRED_SIZE, 377, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(38, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(28, 28, 28)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtValor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtGrupo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtEvaluacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtEstudiante, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 32, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarBuscar)
                    .addComponent(btnActualizar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar))
                .addGap(29, 29, 29))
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
        
        guardarNota();
    }//GEN-LAST:event_btnGuardarBuscarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
           limpiarFormulario();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
         eliminarNota();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
       actualizarNota();
    }//GEN-LAST:event_btnActualizarActionPerformed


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
            java.util.logging.Logger.getLogger(NotasFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(NotasFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(NotasFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(NotasFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new NotasFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardarBuscar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JTextField txtEstudiante;
    private javax.swing.JTextField txtEvaluacion;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtGrupo;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtValor;
    // End of variables declaration//GEN-END:variables
}

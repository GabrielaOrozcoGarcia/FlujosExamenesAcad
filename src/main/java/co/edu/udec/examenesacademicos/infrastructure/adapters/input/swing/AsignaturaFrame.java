/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package co.edu.udec.examenesacademicos.infrastructure.adapters.input.swing;

import co.edu.udec.examenesacademicos.application.port.in.GestionAsignaturaUseCase;
import co.edu.udec.examenesacademicos.application.port.out.AsignaturaRepositoryPort;
import co.edu.udec.examenesacademicos.application.port.out.ProfesorRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Asignatura;
import co.edu.udec.examenesacademicos.domain.service.GestionAsignaturaService;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.repository.AsignaturaRepositoryJDBC;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.repository.ProfesorRepositoryJDBC;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 *
 * @author Gabriela
 */
public class AsignaturaFrame extends javax.swing.JFrame {

    private GestionAsignaturaUseCase gestionAsignaturaUseCase;
    private Long idAsignaturaActual; // Variable para almacenar el ID de la asignatura en edicion
    
     /**
     * Creates new form AsignaturaFrame
     */
    public AsignaturaFrame() {
        initComponents();
        initDependencies();
        setupForm();
    }
    
     private void initDependencies() {
        try {
            // Inicializar dependencias
            AsignaturaRepositoryPort asignaturaRepository = new AsignaturaRepositoryJDBC();
            ProfesorRepositoryPort profesorRepository = new ProfesorRepositoryJDBC();
            this.gestionAsignaturaUseCase = new GestionAsignaturaService(asignaturaRepository, profesorRepository);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error inicializando dependencias: " + e.getMessage());
        }
    }
       
        
      private void setupForm() {
        // Configuracion inicial del formulario
        actualizarEstadoBotones(false);
    }


private void guardarAsignatura() {
        try {
            // Primero, verificar si estamos en modo busqueda o creacion
            if (idAsignaturaActual != null) {
                // Si ya hay una asignatura cargada, actualizarla
                actualizarAsignatura();
                return;
            }

            // Verificar si el usuario quiere buscar por nombre
            String nombreAsignatura = txtNombre.getText().trim();
            if (!nombreAsignatura.isEmpty()) {
                // Buscar asignaturas por nombre
                List<Asignatura> asignaturasEncontradas = buscarAsignaturasPorNombre(nombreAsignatura);
                
                if (!asignaturasEncontradas.isEmpty()) {
                    // Mostrar dialogo para seleccionar asignatura
                    Asignatura asignaturaSeleccionada = mostrarDialogoSeleccionAsignatura(asignaturasEncontradas);
                    
                    if (asignaturaSeleccionada != null) {
                        // Cargar la asignatura seleccionada en el formulario
                        cargarAsignaturaEnFormulario(asignaturaSeleccionada);
                        JOptionPane.showMessageDialog(this, 
                            "Asignatura encontrada y cargada para modificacion\nID: " + asignaturaSeleccionada.getIdAsignatura());
                        return;
                    } else {
                        // El usuario cancelo la seleccion, preguntar si quiere crear nueva
                        int opcion = JOptionPane.showConfirmDialog(this,
                            "¿Desea crear una nueva asignatura con el nombre: " + nombreAsignatura + "?",
                            "Crear Nueva Asignatura",
                            JOptionPane.YES_NO_OPTION);
                        
                        if (opcion != JOptionPane.YES_OPTION) {
                            return; // El usuario no quiere crear nueva
                        }
                        // Continuar con la creacion de nueva asignatura
                    }
                }
            }

            // Si llegamos aqui, crear nueva asignatura
            crearNuevaAsignatura();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en guardar/buscar: " + e.getMessage());
        }
    }

    private List<Asignatura> buscarAsignaturasPorNombre(String nombre) {
        try {
            List<Asignatura> todasAsignaturas = gestionAsignaturaUseCase.obtenerTodasLasAsignaturas();
            List<Asignatura> encontradas = new ArrayList<>();
            
            for (Asignatura asignatura : todasAsignaturas) {
                if (asignatura.getNombreAsignatura().toLowerCase().contains(nombre.toLowerCase())) {
                    encontradas.add(asignatura);
                }
            }
            return encontradas;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error buscando asignaturas: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private Asignatura mostrarDialogoSeleccionAsignatura(List<Asignatura> asignaturas) {
        if (asignaturas.isEmpty()) {
            return null;
        }
        
        // Crear array de strings para mostrar en el dialogo
        String[] opciones = new String[asignaturas.size()];
        for (int i = 0; i < asignaturas.size(); i++) {
            Asignatura a = asignaturas.get(i);
            opciones[i] = String.format("ID: %d | Nombre: %s | Curso: %d | Año: %s", 
                a.getIdAsignatura(), a.getNombreAsignatura(), a.getIdCurso(), a.getAnioAcademico());
        }
        
        // Mostrar dialogo de seleccion
        String seleccion = (String) JOptionPane.showInputDialog(
            this,
            "Se encontraron " + asignaturas.size() + " asignaturas:\nSeleccione una para cargar:",
            "Seleccionar Asignatura Existente",
            JOptionPane.QUESTION_MESSAGE,
            null,
            opciones,
            opciones[0]);
        
        // Encontrar la asignatura seleccionada
        if (seleccion != null) {
            for (int i = 0; i < opciones.length; i++) {
                if (opciones[i].equals(seleccion)) {
                    return asignaturas.get(i);
                }
            }
        }
        
        return null;
    }

    private void crearNuevaAsignatura() {
        try {
            // Validar campos obligatorios
            if (txtNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre de la asignatura es obligatorio");
                return;
            }
            
            if (txtCurso.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El ID del curso es obligatorio");
                return;
            }

            // CREAR NUEVA ASIGNATURA (ID se generara automaticamente)
            Asignatura asignatura = new Asignatura();
            asignatura.setIdCurso(Long.parseLong(txtCurso.getText()));
            asignatura.setIdProfesor(txtProfesor.getText().isEmpty() ? null : Long.parseLong(txtProfesor.getText()));
            asignatura.setNombreAsignatura(txtNombre.getText());
            asignatura.setCreditos(Integer.parseInt(txtCreditos.getText()));
            asignatura.setDescripcionAsignatura(txtDescripcion.getText());
            asignatura.setAnioAcademico(txtAnio.getText());
            asignatura.setSemestre(txtSemestre.getText());
            asignatura.setHorario(txtHorario.getText());
            
            Asignatura asignaturaGuardada = gestionAsignaturaUseCase.crearAsignatura(asignatura);
            JOptionPane.showMessageDialog(this, 
                " Asignatura guardada exitosamente\nID generado: " + asignaturaGuardada.getIdAsignatura());
            limpiarFormulario();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                " Error en formato de numeros: Asegurese de ingresar valores numericos validos en Curso, Profesor y Creditos");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, " Error guardando asignatura: " + e.getMessage());
        }
    }

    private void cargarAsignaturaEnFormulario(Asignatura asignatura) {
        idAsignaturaActual = asignatura.getIdAsignatura();
        txtCurso.setText(asignatura.getIdCurso() != null ? asignatura.getIdCurso().toString() : "");
        txtProfesor.setText(asignatura.getIdProfesor() != null ? asignatura.getIdProfesor().toString() : "");
        txtNombre.setText(asignatura.getNombreAsignatura() != null ? asignatura.getNombreAsignatura() : "");
        txtCreditos.setText(asignatura.getCreditos() != null ? asignatura.getCreditos().toString() : "");
        txtDescripcion.setText(asignatura.getDescripcionAsignatura() != null ? asignatura.getDescripcionAsignatura() : "");
        txtAnio.setText(asignatura.getAnioAcademico() != null ? asignatura.getAnioAcademico() : "");
        txtSemestre.setText(asignatura.getSemestre() != null ? asignatura.getSemestre() : "");
        txtHorario.setText(asignatura.getHorario() != null ? asignatura.getHorario() : "");
        
        // Actualizar estado de botones
        actualizarEstadoBotones(true);
    }

    private void actualizarEstadoBotones(boolean esEdicion) {
        if (esEdicion) {
            btnGuardar.setText("GUARDAR/BUSCAR");
            btnGuardar.setEnabled(true);
            btnActualizar.setEnabled(true);
            btnEliminar.setEnabled(true);
        } else {
            btnGuardar.setText("GUARDAR/BUSCAR");
            btnGuardar.setEnabled(true);
            btnActualizar.setEnabled(false);
            btnEliminar.setEnabled(false);
        }
    }

    private void actualizarAsignatura() {
        try {
            if (idAsignaturaActual == null) {
                JOptionPane.showMessageDialog(this, "No hay una asignatura seleccionada para actualizar");
                return;
            }

            // Validar campos obligatorios
            if (txtNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre de la asignatura es obligatorio");
                return;
            }

            Asignatura asignatura = new Asignatura();
            asignatura.setIdAsignatura(idAsignaturaActual);
            asignatura.setIdCurso(Long.parseLong(txtCurso.getText()));
            asignatura.setIdProfesor(txtProfesor.getText().isEmpty() ? null : Long.parseLong(txtProfesor.getText()));
            asignatura.setNombreAsignatura(txtNombre.getText());
            asignatura.setCreditos(Integer.parseInt(txtCreditos.getText()));
            asignatura.setDescripcionAsignatura(txtDescripcion.getText());
            asignatura.setAnioAcademico(txtAnio.getText());
            asignatura.setSemestre(txtSemestre.getText());
            asignatura.setHorario(txtHorario.getText());
            
            Asignatura asignaturaActualizada = gestionAsignaturaUseCase.actualizarAsignatura(
                idAsignaturaActual, asignatura);
            JOptionPane.showMessageDialog(this, "✅ Asignatura actualizada correctamente");
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error actualizando asignatura: " + e.getMessage());
        }
    }



private void eliminarAsignatura() {
        try {
            if (idAsignaturaActual == null) {
                JOptionPane.showMessageDialog(this, "No hay una asignatura seleccionada para eliminar");
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this, 
                "¿Esta seguro de eliminar esta asignatura?\nID: " + idAsignaturaActual, 
                "Confirmar Eliminacion", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                gestionAsignaturaUseCase.eliminarAsignatura(idAsignaturaActual);
                JOptionPane.showMessageDialog(this, "✅ Asignatura eliminada correctamente");
                limpiarFormulario();
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error eliminando asignatura: " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        // Limpiar campos
        txtCurso.setText("");
        txtProfesor.setText("");
        txtNombre.setText("");
        txtCreditos.setText("");
        txtDescripcion.setText("");
        txtAnio.setText("");
        txtSemestre.setText("");
        txtHorario.setText("");
        txtTemas.setText("");
        txtProfesorAsignado.setText("");
        
        // Reiniciar estado
        idAsignaturaActual = null;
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
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        btnGuardar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        txtCurso = new javax.swing.JTextField();
        txtProfesor = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        txtCreditos = new javax.swing.JTextField();
        txtDescripcion = new javax.swing.JTextField();
        txtAnio = new javax.swing.JTextField();
        txtSemestre = new javax.swing.JTextField();
        txtHorario = new javax.swing.JTextField();
        txtTemas = new javax.swing.JTextField();
        txtProfesorAsignado = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "..::GESTION ASIGNATURAS::..", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION));

        jLabel1.setText("CURSO:");

        jLabel2.setText("PROFESOR:");

        jLabel3.setText("NOMBRE:");

        jLabel4.setText("CREDITOS:");

        jLabel5.setText("DESCRIPCION:");

        jLabel6.setText("AÑO:");

        jLabel7.setText("SEMESTRE:");

        jLabel8.setText("HORARIO:");

        jLabel10.setText("TEMAS:");

        jLabel21.setText("PROFESOR ASIGNADO:");

        btnGuardar.setText("GUARDAR/BUSCAR");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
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

        btnCancelar.setText("CANCELAR");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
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
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel21)
                            .addComponent(jLabel10)
                            .addComponent(jLabel8)
                            .addComponent(jLabel7)
                            .addComponent(jLabel6)
                            .addComponent(jLabel5)
                            .addComponent(jLabel4)
                            .addComponent(jLabel3)
                            .addComponent(jLabel2)
                            .addComponent(jLabel1))
                        .addGap(49, 49, 49)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtProfesorAsignado, javax.swing.GroupLayout.DEFAULT_SIZE, 429, Short.MAX_VALUE)
                            .addComponent(txtTemas, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtHorario, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtSemestre, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtAnio, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtDescripcion, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtCreditos, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtNombre, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtProfesor, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtCurso, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel17, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel18, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel19, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel20, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel22, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addComponent(btnGuardar)
                        .addGap(40, 40, 40)
                        .addComponent(btnActualizar)
                        .addGap(48, 48, 48)
                        .addComponent(btnEliminar)
                        .addGap(47, 47, 47)
                        .addComponent(btnCancelar)
                        .addGap(39, 39, 39)
                        .addComponent(btnLimpiar)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtCurso, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel2)
                        .addComponent(jLabel13))
                    .addComponent(txtProfesor, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel14)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel15)
                    .addComponent(txtCreditos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(jLabel16)
                    .addComponent(txtDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jLabel17)
                    .addComponent(txtAnio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jLabel18)
                    .addComponent(txtSemestre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(jLabel19)
                    .addComponent(txtHorario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(jLabel20)
                    .addComponent(txtTemas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel21)
                    .addComponent(jLabel22)
                    .addComponent(txtProfesorAsignado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar)
                    .addComponent(btnActualizar)
                    .addComponent(btnEliminar)
                    .addComponent(btnCancelar)
                    .addComponent(btnLimpiar))
                .addContainerGap(28, Short.MAX_VALUE))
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

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardarAsignatura();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        actualizarAsignatura();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
         eliminarAsignatura();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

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
            java.util.logging.Logger.getLogger(AsignaturaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AsignaturaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AsignaturaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AsignaturaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AsignaturaFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JTextField txtAnio;
    private javax.swing.JTextField txtCreditos;
    private javax.swing.JTextField txtCurso;
    private javax.swing.JTextField txtDescripcion;
    private javax.swing.JTextField txtHorario;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtProfesor;
    private javax.swing.JTextField txtProfesorAsignado;
    private javax.swing.JTextField txtSemestre;
    private javax.swing.JTextField txtTemas;
    // End of variables declaration//GEN-END:variables
}

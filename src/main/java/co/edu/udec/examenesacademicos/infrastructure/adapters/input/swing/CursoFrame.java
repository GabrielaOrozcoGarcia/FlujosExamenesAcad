/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package co.edu.udec.examenesacademicos.infrastructure.adapters.input.swing;

import co.edu.udec.examenesacademicos.application.port.in.GestionCursoUseCase;
import co.edu.udec.examenesacademicos.application.port.out.CursoRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Curso;
import co.edu.udec.examenesacademicos.domain.service.GestionCursoService;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.repository.CursoRepositoryJDBC;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.JOptionPane;

/**
 *
 * @author Gabriela
 */
public class CursoFrame extends javax.swing.JFrame {

    private GestionCursoUseCase gestionCursoUseCase;
    private Long idCursoActual; // Variable para almacenar el ID del curso en edicion

    /**
     * Creates new form CursoFrame
     */
    public CursoFrame() {
        initComponents();
        initDependencies();
        setupForm();
    }

    private void initDependencies() {
        try {
            // Inicializar dependencias
            CursoRepositoryPort cursoRepository = new CursoRepositoryJDBC();
            this.gestionCursoUseCase = new GestionCursoService(cursoRepository);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error inicializando dependencias: " + e.getMessage());
        }
    }
    
    private void setupForm() {
        // Configuracion inicial del formulario
        actualizarEstadoBotones(false);
    }

    private void guardarCurso() {
        try {
            // Primero, verificar si estamos en modo búsqueda o creacion
            if (idCursoActual != null) {
                // Si ya hay un curso cargado, actualizarlo
                actualizarCurso();
                return;
            }

            // Verificar si el usuario quiere buscar por ID
            String idText = txtId.getText().trim();
            if (!idText.isEmpty()) {
                // Buscar curso por ID
                Long id = Long.parseLong(idText);
                Optional<Curso> cursoOpt = gestionCursoUseCase.obtenerCursoPorId(id);
                
                if (cursoOpt.isPresent()) {
                    // Cargar el curso encontrado
                    cargarCursoEnFormulario(cursoOpt.get());
                    JOptionPane.showMessageDialog(this, 
                        "Curso encontrado y cargado para modificacion\nID: " + id);
                    return;
                } else {
                    // Si no encuentra, preguntar si quiere crear nuevo
                    int opcion = JOptionPane.showConfirmDialog(this,
                        "No se encontro curso con ID: " + id + ". ¿Desea crear un nuevo curso?",
                        "Curso No Encontrado",
                        JOptionPane.YES_NO_OPTION);
                    
                    if (opcion != JOptionPane.YES_OPTION) {
                        return; // El usuario no quiere crear nuevo
                    }
                    // Continuar con la creacion de nuevo curso
                }
            }

            // Si llegamos aqui, crear nuevo curso
            crearNuevoCurso();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "ID debe ser un número valido", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en guardar/buscar: " + e.getMessage());
        }
    }

    private void buscarCursosPorNombre() {
        try {
            String nombre = txtNombre.getText().trim();
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Ingrese un nombre para buscar cursos", 
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            List<Curso> todosCursos = gestionCursoUseCase.obtenerTodosLosCursos();
            List<Curso> cursosEncontrados = new ArrayList<>();
            
            for (Curso curso : todosCursos) {
                if (curso.getNombreCurso().toLowerCase().contains(nombre.toLowerCase())) {
                    cursosEncontrados.add(curso);
                }
            }
            
            if (!cursosEncontrados.isEmpty()) {
                // Mostrar dialogo para seleccionar curso
                Curso cursoSeleccionado = mostrarDialogoSeleccionCurso(cursosEncontrados);
                
                if (cursoSeleccionado != null) {
                    cargarCursoEnFormulario(cursoSeleccionado);
                    JOptionPane.showMessageDialog(this, 
                        "Curso cargado para modificacion\nID: " + cursoSeleccionado.getIdCurso());
                }
            } else {
                JOptionPane.showMessageDialog(this, 
                    "No se encontraron cursos con nombre: " + nombre,
                    "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error buscando cursos: " + e.getMessage());
        }
    }

    private void buscarCursosPorAnioSemestre() {
        try {
            String anio = txtAnioAcademico.getText().trim();
            String semestre = txtSemestre.getText().trim();
            
            if (anio.isEmpty() || semestre.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Ingrese anio academico y semestre para buscar", 
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            List<Curso> cursos = gestionCursoUseCase.obtenerCursosPorAnioYSemestre(anio, semestre);
            
            if (!cursos.isEmpty()) {
                // Mostrar dialogo para seleccionar curso
                Curso cursoSeleccionado = mostrarDialogoSeleccionCurso(cursos);
                
                if (cursoSeleccionado != null) {
                    cargarCursoEnFormulario(cursoSeleccionado);
                    JOptionPane.showMessageDialog(this, 
                        "Curso cargado para modificacion\nID: " + cursoSeleccionado.getIdCurso());
                }
            } else {
                JOptionPane.showMessageDialog(this, 
                    "No se encontraron cursos para anio: " + anio + " y semestre: " + semestre,
                    "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error buscando cursos: " + e.getMessage());
        }
    }

    private Curso mostrarDialogoSeleccionCurso(List<Curso> cursos) {
        if (cursos.isEmpty()) {
            return null;
        }
        
        // Crear array de strings para mostrar en el dialogo
        String[] opciones = new String[cursos.size()];
        for (int i = 0; i < cursos.size(); i++) {
            Curso c = cursos.get(i);
            opciones[i] = String.format("ID: %d | Nombre: %s | Año: %s | Semestre: %s | Capacidad: %d", 
                c.getIdCurso(), c.getNombreCurso(), c.getAnioAcademico(), 
                c.getSemestre(), c.getCapacidadMaxima());
        }
        
        // Mostrar dialogo de seleccion
        String seleccion = (String) JOptionPane.showInputDialog(
            this,
            "Se encontraron " + cursos.size() + " cursos:\nSeleccione uno para cargar:",
            "Seleccionar Curso Existente",
            JOptionPane.QUESTION_MESSAGE,
            null,
            opciones,
            opciones[0]);
        
        // Encontrar el curso seleccionado
        if (seleccion != null) {
            for (int i = 0; i < opciones.length; i++) {
                if (opciones[i].equals(seleccion)) {
                    return cursos.get(i);
                }
            }
        }
        
        return null;
    }

    private void crearNuevoCurso() {
        try {
            // Validar campos obligatorios
            if (txtNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre del curso es obligatorio");
                return;
            }
            
            if (txtAnioAcademico.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El anio academico es obligatorio");
                return;
            }

            if (txtSemestre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El semestre es obligatorio");
                return;
            }

            // CREAR NUEVO CURSO (ID se generara automaticamente)
            Curso curso = new Curso();
            curso.setNombreCurso(txtNombre.getText().trim());
            curso.setAnioAcademico(txtAnioAcademico.getText().trim());
            curso.setSemestre(txtSemestre.getText().trim());
            
            // Campos opcionales
            if (!txtDescripcion.getText().trim().isEmpty()) {
                curso.setDescripcionCurso(txtDescripcion.getText().trim());
            }
            if (!txtCapacidadMaxima.getText().trim().isEmpty()) {
                try {
                    curso.setCapacidadMaxima(Integer.parseInt(txtCapacidadMaxima.getText().trim()));
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, 
                        "Capacidad maxima debe ser un número valido", 
                        "Error de formato", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            Curso cursoGuardado = gestionCursoUseCase.crearCurso(curso);
            JOptionPane.showMessageDialog(this, 
                "✅ Curso guardado exitosamente\nID generado: " + cursoGuardado.getIdCurso());
            cargarCursoEnFormulario(cursoGuardado);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error guardando curso: " + e.getMessage());
        }
    }

    private void cargarCursoEnFormulario(Curso curso) {
        idCursoActual = curso.getIdCurso();
        txtId.setText(curso.getIdCurso() != null ? curso.getIdCurso().toString() : "");
        txtNombre.setText(curso.getNombreCurso() != null ? curso.getNombreCurso() : "");
        txtDescripcion.setText(curso.getDescripcionCurso() != null ? curso.getDescripcionCurso() : "");
        txtAnioAcademico.setText(curso.getAnioAcademico() != null ? curso.getAnioAcademico() : "");
        txtSemestre.setText(curso.getSemestre() != null ? curso.getSemestre() : "");
        txtCapacidadMaxima.setText(curso.getCapacidadMaxima() != null ? curso.getCapacidadMaxima().toString() : "");
        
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

    private void actualizarCurso() {
        try {
            if (idCursoActual == null) {
                JOptionPane.showMessageDialog(this, "No hay un curso seleccionado para actualizar");
                return;
            }

            // Validar campos obligatorios
            if (txtNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre del curso es obligatorio");
                return;
            }

            Curso curso = new Curso();
            curso.setIdCurso(idCursoActual);
            curso.setNombreCurso(txtNombre.getText().trim());
            curso.setAnioAcademico(txtAnioAcademico.getText().trim());
            curso.setSemestre(txtSemestre.getText().trim());
            
            // Campos opcionales
            if (!txtDescripcion.getText().trim().isEmpty()) {
                curso.setDescripcionCurso(txtDescripcion.getText().trim());
            }
            if (!txtCapacidadMaxima.getText().trim().isEmpty()) {
                try {
                    curso.setCapacidadMaxima(Integer.parseInt(txtCapacidadMaxima.getText().trim()));
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, 
                        "Capacidad maxima debe ser un número valido", 
                        "Error de formato", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            Curso cursoActualizado = gestionCursoUseCase.actualizarCurso(idCursoActual, curso);
            JOptionPane.showMessageDialog(this, " Curso actualizado correctamente");
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, " Error actualizando curso: " + e.getMessage());
        }
    }

    private void eliminarCurso() {
        try {
            if (idCursoActual == null) {
                JOptionPane.showMessageDialog(this, "No hay un curso seleccionado para eliminar");
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this, 
                "¿Esta seguro de eliminar este curso?\nID: " + idCursoActual, 
                "Confirmar Eliminacion", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                gestionCursoUseCase.eliminarCurso(idCursoActual);
                JOptionPane.showMessageDialog(this, "✅ Curso eliminado correctamente");
                limpiarFormulario();
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error eliminando curso: " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        // Limpiar campos
        txtId.setText("");
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtAnioAcademico.setText("");
        txtSemestre.setText("");
        txtCapacidadMaxima.setText("");
        
        // Reiniciar estado
        idCursoActual = null;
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
        txtNombre = new javax.swing.JTextField();
        txtDescripcion = new javax.swing.JTextField();
        txtAnioAcademico = new javax.swing.JTextField();
        txtSemestre = new javax.swing.JTextField();
        txtCapacidadMaxima = new javax.swing.JTextField();
        btnGuardarBuscar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "..::GESTION CURSOS::..", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION));

        jLabel1.setText("ID:");

        jLabel2.setText("NOMBRE:");

        jLabel3.setText("DESCRIPCION:");

        jLabel4.setText("AÑO:");

        jLabel5.setText("SEMESTRE:");

        jLabel6.setText("CAPACIDAD MAXIMA:");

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

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(52, 52, 52)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5)
                    .addComponent(jLabel6))
                .addGap(55, 55, 55)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtId)
                    .addComponent(txtNombre)
                    .addComponent(txtDescripcion)
                    .addComponent(txtAnioAcademico)
                    .addComponent(txtSemestre)
                    .addComponent(txtCapacidadMaxima, javax.swing.GroupLayout.DEFAULT_SIZE, 390, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(63, 63, 63)
                .addComponent(btnGuardarBuscar)
                .addGap(40, 40, 40)
                .addComponent(btnActualizar)
                .addGap(44, 44, 44)
                .addComponent(btnEliminar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 58, Short.MAX_VALUE)
                .addComponent(btnLimpiar)
                .addGap(68, 68, 68))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1)
                    .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(32, 32, 32)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(40, 40, 40)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtAnioAcademico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtSemestre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(43, 43, 43)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtCapacidadMaxima, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 54, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarBuscar)
                    .addComponent(btnActualizar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar))
                .addGap(40, 40, 40))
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
        guardarCurso();
    }//GEN-LAST:event_btnGuardarBuscarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        actualizarCurso();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminarCurso();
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
            java.util.logging.Logger.getLogger(CursoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CursoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CursoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CursoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CursoFrame().setVisible(true);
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
    private javax.swing.JTextField txtAnioAcademico;
    private javax.swing.JTextField txtCapacidadMaxima;
    private javax.swing.JTextField txtDescripcion;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtSemestre;
    // End of variables declaration//GEN-END:variables
}

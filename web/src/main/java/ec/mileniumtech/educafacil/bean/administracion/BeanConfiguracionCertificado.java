/**
 * Este software esta protegido por derechos de autor CEIMSCAP
 */
package ec.mileniumtech.educafacil.bean.administracion;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import ec.mileniumtech.educafacil.modelo.persistencia.entity.ConfiguracionCertificado;
import ec.mileniumtech.educafacil.modelo.persistencia.entity.Curso;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;

/**
 * Managed Bean para la administracion de la configuracion de certificados.
 * 
 * @author Christian Baez
 */
@Named
@ViewScoped
@Getter
@Setter
public class BeanConfiguracionCertificado implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Curso> listaCursos;
    private Integer cursoIdSeleccionado;
    private Curso cursoSeleccionado;
    private ConfiguracionCertificado configuracion;
    private List<ConfiguracionCertificado> listaConfiguraciones;

    // Datos para la vista previa interactiva
    private boolean modoEdicionAvanzada = false;
    private boolean mostrarDatosEjemplo = true;
    private String ejemploEstudiante = "Nombre del estudiante";
    private String ejemploCurso = "Diseño de experiencias digitales";
    private String ejemploFechaInicio = "3 de marzo de 2025";
    private String ejemploFechaFin = "28 de abril de 2025";
    private int ejemploHoras = 40;
    private String urlImagenPlantilla;

    @PostConstruct
    public void init() {
        listaCursos = new ArrayList<>();
        listaConfiguraciones = new ArrayList<>();
        configuracion = new ConfiguracionCertificado();
    }
}

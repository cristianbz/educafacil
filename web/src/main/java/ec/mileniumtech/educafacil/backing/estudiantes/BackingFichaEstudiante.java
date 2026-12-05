/**
Este software es propiedad de CEIMSCAP Cia.Ltda, el mismo que esta protegido por derechos de autor
*/

package ec.mileniumtech.educafacil.backing.estudiantes;

import java.io.Serializable;
import java.util.ArrayList;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ec.mileniumtech.educafacil.backing.MensajesBacking;
import ec.mileniumtech.educafacil.bean.estudiantes.BeanFichaEstudiante;
import ec.mileniumtech.educafacil.bean.usuarios.BeanLogin;
import ec.mileniumtech.educafacil.modelo.persistencia.entity.ConfiguracionCertificado;
import ec.mileniumtech.educafacil.modelo.persistencia.entity.Estudiante;
import ec.mileniumtech.educafacil.modelo.persistencia.entity.Matricula;
import ec.mileniumtech.educafacil.service.CertificadoService;
import ec.mileniumtech.educafacil.service.facade.MatriculaFacade;
import ec.mileniumtech.educafacil.utilitario.GeneracionPdf;
import ec.mileniumtech.educafacil.utilitario.Mensaje;
import ec.mileniumtech.educafacil.utilitarios.enumeraciones.EnumRol;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import lombok.Getter;

/**
 * @author [ Christian Baez ] cbaez Nov 9, 2020
 *
 */
@ViewScoped
@Named
public class BackingFichaEstudiante implements Serializable {


	private static final long serialVersionUID = 1L;
	private static final Logger log = LogManager.getLogger(BackingFichaEstudiante.class);
	
	@Inject
	@Getter
	private MensajesBacking mensajesBacking;
	
	@Inject
	@Getter
	private BeanFichaEstudiante beanFichaEstudiante;
	
	@EJB
	@Getter
	private MatriculaFacade matriculaDataService;
	
	@Inject
	@Getter
	private ComponenteBuscaEstudiante componenteBuscaEstudiante;
	
	@Inject
	@Getter	
	private BeanLogin beanLogin;
	@Getter
	private HttpSession sesion;
	
	private ExternalContext ec;
	
	@EJB
    private CertificadoService certificadoService;
	
	@PostConstruct
	public void init() {
		getBeanFichaEstudiante().setListaEstudiante(new ArrayList<>());
		getComponenteBuscaEstudiante().getBeanBuscaEstudiante().setTipoBusqueda(1);
		////nuevo
		ec = FacesContext.getCurrentInstance().getExternalContext();
		sesion=(HttpSession)ec.getSession(true);
		int rol = Integer.parseInt(sesion.getAttribute("rol").toString());
		

			if (rol== EnumRol.ESTUDIANTE.getCodigo()) {
				getBeanFichaEstudiante().setEstudiante(matriculaDataService.estudiantesPorCedula(getBeanLogin().getUsuario().getUsuaUsuario()));
				getBeanFichaEstudiante().setEstudiante(getBeanFichaEstudiante().getEstudiante());
				getBeanFichaEstudiante().setCodigoCliente(getBeanFichaEstudiante().getEstudiante().getEstuId());
				getBeanFichaEstudiante().setCodigoCargo( getBeanFichaEstudiante().getEstudiante().getEstuCargoOcupa());
				getBeanFichaEstudiante().setCodigoNivelEstudio(getBeanFichaEstudiante().getEstudiante().getEstuNivelEstudio());
				cargaMatriculas();
				Mensaje.actualizarComponente("panelEstudiante");
				
			}

	}
	public void nuevaBusqueda() {
		getBeanFichaEstudiante().setApellidos("");
		getBeanFichaEstudiante().setCedula("");
		getBeanFichaEstudiante().setEstudiante(new Estudiante());
		getBeanFichaEstudiante().setCodigoCargo("");
		getBeanFichaEstudiante().setCodigoModalidadCurso("");
		getBeanFichaEstudiante().setCodigoNivelEstudio("");
		getBeanFichaEstudiante().setListaMatricula(new ArrayList<>());
	}
	/**
	 * Busca estudiante por cedula
	 */
	public void buscarPorCedula() {

			getBeanFichaEstudiante().setEstudiante(matriculaDataService.estudiantesPorCedula(getBeanFichaEstudiante().getCedula()));
			if(getBeanFichaEstudiante().getEstudiante()==null) {
				Mensaje.verMensaje(FacesMessage.SEVERITY_ERROR, getMensajesBacking().getPropiedad("error"), getMensajesBacking().getPropiedad("error.noHayDatos"));
				Mensaje.actualizarComponente("growl");
			}else {				
				getBeanFichaEstudiante().setCodigoCliente(getBeanFichaEstudiante().getEstudiante().getEstuId());
				getBeanFichaEstudiante().setCodigoCargo( getBeanFichaEstudiante().getEstudiante().getEstuCargoOcupa());
				getBeanFichaEstudiante().setCodigoNivelEstudio(getBeanFichaEstudiante().getEstudiante().getEstuNivelEstudio());
				cargaMatriculas();
				Mensaje.ocultarDialogo("dlgClientes");
			}

	}
	/**
	 * Busca estudiante por apellidos
	 */
	public void buscarPorApellido() {

			getBeanFichaEstudiante().setListaEstudiante(matriculaDataService.estudiantesPorApellido(getBeanFichaEstudiante().getApellidos()));
			if(getBeanFichaEstudiante().getListaEstudiante().size()>0) {
				getBeanFichaEstudiante().setMatriculaSeleccionada(null);
				Mensaje.verDialogo("dlgClientes");
			}else {
				Mensaje.verMensaje(FacesMessage.SEVERITY_ERROR, getMensajesBacking().getPropiedad("error"), getMensajesBacking().getPropiedad("error.noHayDatos"));
				Mensaje.actualizarComponente("growl");
			}

	}
	/**
	 * Busca por cedula o apellidos
	 */
	public void buscarPorCedulaOApellido() {
		if(getBeanFichaEstudiante().getCedula().trim().equals("") && getBeanFichaEstudiante().getApellidos().trim().equals("")) {
			Mensaje.verMensaje(FacesMessage.SEVERITY_ERROR, getMensajesBacking().getPropiedad("error"), getMensajesBacking().getPropiedad("error.ingresecedulapellido"));
		}else if(getBeanFichaEstudiante().getCedula().equals(""))
			buscarPorApellido();
		else
			buscarPorCedula();
	}
	/**
	 * Vacia la cedula
	 */
	public void vaciarCedula() {
		getBeanFichaEstudiante().setCedula("");
	}
	/**
	 * Vacia los apellidos
	 */
	public void vaciarApellidos() {
		getBeanFichaEstudiante().setApellidos("");
	}
	/**
	 * Selecciona un estudiante filtrado por apellido
	 */
	public void seleccionarEstudiante() {
		
		if(getBeanFichaEstudiante().getListaEstudiante()!=null) {
			getBeanFichaEstudiante().getListaEstudiante().forEach(estudiante->{
				if(getBeanFichaEstudiante().getCodigoCliente()==estudiante.getEstuId()) {
					getBeanFichaEstudiante().setEstudiante(estudiante);
					getBeanFichaEstudiante().setCodigoCargo( getBeanFichaEstudiante().getEstudiante().getEstuCargoOcupa());
					getBeanFichaEstudiante().setCodigoNivelEstudio(getBeanFichaEstudiante().getEstudiante().getEstuNivelEstudio());
					cargaMatriculas();
				}
			});
			
		}
	}
	/**
	 * Carga las matriculas del estudiante
	 */
	public void cargaMatriculas() {

			getBeanFichaEstudiante().setListaMatricula(new ArrayList<>());
			getBeanFichaEstudiante().setListaMatricula(matriculaDataService.listaMatriculasEstudiante(getBeanFichaEstudiante().getCodigoCliente()));

	}
	/**
	 * Genera el certificado digital
	 */
	public void generarPdf() {
		jakarta.servlet.ServletContext servletContext = (jakarta.servlet.ServletContext) jakarta.faces.context.FacesContext.getCurrentInstance().getExternalContext().getContext();
		jakarta.servlet.http.HttpServletResponse httpServletResponse = (jakarta.servlet.http.HttpServletResponse) jakarta.faces.context.FacesContext.getCurrentInstance().getExternalContext().getResponse();
		ConfiguracionCertificado configuracionCertificado=certificadoService.obtenerConfiguracionPorCurso(getBeanFichaEstudiante().getMatriculaSeleccionada().getOfertaCursos().getOfertaCapacitacion().getCurso().getCursId());
		GeneracionPdf.generarCertificado(getBeanFichaEstudiante().getMatriculaSeleccionada(),configuracionCertificado, beanLogin, mensajesBacking, servletContext, httpServletResponse);

	}
	/**
	 * Muestra el cuadro dialogo actualizar estudiante
	 */
	public void mostrarDialogoActualizar() {
		if(getBeanFichaEstudiante().getEstudiante()!=null && getBeanFichaEstudiante().getEstudiante().getEstuId()>0) {
			Mensaje.verDialogo("dlggrabar");
		}
	}
	/**
	 * Actualiza el estudiante
	 */
	public void actualizarEstudiante() {
	
			getBeanFichaEstudiante().getEstudiante().setEstuNivelEstudio(getBeanFichaEstudiante().getCodigoNivelEstudio());
			getBeanFichaEstudiante().getEstudiante().setEstuCargoOcupa(getBeanFichaEstudiante().getCodigoCargo());
			matriculaDataService.actualizaEstudiante(getBeanFichaEstudiante().getEstudiante());
			Mensaje.verMensaje(FacesMessage.SEVERITY_INFO, getMensajesBacking().getPropiedad("info"), getMensajesBacking().getPropiedad("info.procesoexito"));
	
	}
	public void nuevaBusquedaCliente() {
		getBeanFichaEstudiante().setListaEstudiante(new ArrayList<Estudiante>());
		getBeanFichaEstudiante().setEstudiante(null);
		getBeanFichaEstudiante().setCodigoNivelEstudio(null);
		getBeanFichaEstudiante().setCodigoCargo(null);
		getBeanFichaEstudiante().setListaMatricula(new ArrayList<Matricula>());
		vaciarApellidos();
		vaciarCedula();
		Mensaje.verDialogo("dlgClientes");
	}
	
	public void metodo() {
		log.debug("Método metodo() invocado - búsqueda de estudiante");
	}
}

/**
 * Este software esta protegido por derechos de autor CEIMSCAP
 */
package ec.mileniumtech.educafacil.service;

import java.util.List;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ec.mileniumtech.educafacil.dao.ConfiguracionCertificadoDao;
import ec.mileniumtech.educafacil.dao.CursoDao;
import ec.mileniumtech.educafacil.modelo.persistencia.entity.ConfiguracionCertificado;
import ec.mileniumtech.educafacil.modelo.persistencia.entity.Curso;
import jakarta.ejb.EJB;
import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;

/**
 * Servicio de negocio para la gestion y administracion de configuraciones de certificados.
 * 
 * @author Christian Baez
 */
@Stateless
@LocalBean
public class CertificadoService {

    private static final Logger log = LogManager.getLogger(CertificadoService.class);

    @EJB
    private ConfiguracionCertificadoDao configuracionCertificadoDao;

    @EJB
    private CursoDao cursoDao;

    /**
     * Obtiene la configuracion de certificado aplicable para un curso especifico.
     * Si no existe configuracion especifica para el curso, retorna la configuracion global por defecto.
     * Si aun no existe ninguna, crea una nueva instancia con valores predeterminados.
     * 
     * @param cursId ID del curso (opcional)
     * @return ConfiguracionCertificado activa
     */
    public ConfiguracionCertificado obtenerConfiguracionPorCurso(Integer cursId) {
        if (cursId != null && cursId > 0) {
            Optional<ConfiguracionCertificado> optCurso = configuracionCertificadoDao.buscarPorCurso(cursId);
            if (optCurso.isPresent()) {
                return optCurso.get();
            }
        }
        
        Optional<ConfiguracionCertificado> optDefecto = configuracionCertificadoDao.buscarPorDefecto();
        if (optDefecto.isPresent()) {
            return optDefecto.get();
        }

        // Si no existe nada en BD aun, instanciamos una con valores por defecto
        ConfiguracionCertificado nueva = new ConfiguracionCertificado();
        return nueva;
    }

    /**
     * Obtiene una configuracion especifica para edicion de un curso o plantilla general
     * @param cursId
     * @return
     */
    public ConfiguracionCertificado obtenerConfiguracionDirecta(Integer cursId) {
        if (cursId != null && cursId > 0) {
            Optional<ConfiguracionCertificado> optCurso = configuracionCertificadoDao.buscarPorCurso(cursId);
            if (optCurso.isPresent()) {
                return optCurso.get();
            }
            // Si no tiene pero se selecciono curso, clonamos valores de la por defecto o nuevos
            ConfiguracionCertificado nuevaPorCurso = new ConfiguracionCertificado();
            Optional<ConfiguracionCertificado> optDefecto = configuracionCertificadoDao.buscarPorDefecto();
            if (optDefecto.isPresent()) {
                copiarValores(optDefecto.get(), nuevaPorCurso);
            }
            Curso curso = new Curso();
            curso.setCursId(cursId);
            nuevaPorCurso.setCurso(curso);
            return nuevaPorCurso;
        }

        Optional<ConfiguracionCertificado> optDefecto = configuracionCertificadoDao.buscarPorDefecto();
        return optDefecto.orElseGet(ConfiguracionCertificado::new);
    }

    /**
     * Guarda o actualiza la configuracion del certificado
     * @param configuracion
     */
    public void guardarConfiguracion(ConfiguracionCertificado configuracion) {
        configuracionCertificadoDao.guardarConfiguracion(configuracion);
    }

    /**
     * Lista todos los cursos disponibles
     * @return
     */
    public List<Curso> listarCursos() {
        return cursoDao.listaCursos();
    }

    /**
     * Lista todas las configuraciones guardadas
     * @return
     */
    public List<ConfiguracionCertificado> listarTodasConfiguraciones() {
        return configuracionCertificadoDao.listaConfiguraciones();
    }

    private void copiarValores(ConfiguracionCertificado origen, ConfiguracionCertificado destino) {
        destino.setConfCertPlantillaImagen(origen.getConfCertPlantillaImagen());
        destino.setConfCertFormato(origen.getConfCertFormato());
        destino.setConfCertIdioma(origen.getConfCertIdioma());
        destino.setConfCertEnvioAutomatico(origen.isConfCertEnvioAutomatico());
        destino.setConfCertTitulo(origen.getConfCertTitulo());
        destino.setConfCertTextoOtorgado(origen.getConfCertTextoOtorgado());
        destino.setConfCertTextoCompletado(origen.getConfCertTextoCompletado());
        destino.setConfCertFirmaIzquierdaCargo(origen.getConfCertFirmaIzquierdaCargo());
        destino.setConfCertFirmaIzquierdaNombre(origen.getConfCertFirmaIzquierdaNombre());
        destino.setConfCertFirmaDerechaCargo(origen.getConfCertFirmaDerechaCargo());
        destino.setConfCertFirmaDerechaNombre(origen.getConfCertFirmaDerechaNombre());

        destino.setConfCertTituloY(origen.getConfCertTituloY());
        destino.setConfCertTituloSize(origen.getConfCertTituloSize());
        destino.setConfCertTituloColor(origen.getConfCertTituloColor());

        destino.setConfCertOtorgadoY(origen.getConfCertOtorgadoY());
        destino.setConfCertOtorgadoSize(origen.getConfCertOtorgadoSize());
        destino.setConfCertOtorgadoColor(origen.getConfCertOtorgadoColor());

        destino.setConfCertEstudianteY(origen.getConfCertEstudianteY());
        destino.setConfCertEstudianteSize(origen.getConfCertEstudianteSize());
        destino.setConfCertEstudianteColor(origen.getConfCertEstudianteColor());

        destino.setConfCertCompletadoY(origen.getConfCertCompletadoY());
        destino.setConfCertCompletadoSize(origen.getConfCertCompletadoSize());
        destino.setConfCertCompletadoColor(origen.getConfCertCompletadoColor());

        destino.setConfCertCursoY(origen.getConfCertCursoY());
        destino.setConfCertCursoSize(origen.getConfCertCursoSize());
        destino.setConfCertCursoColor(origen.getConfCertCursoColor());

        destino.setConfCertFechasY(origen.getConfCertFechasY());
        destino.setConfCertFechasSize(origen.getConfCertFechasSize());
        destino.setConfCertFechasColor(origen.getConfCertFechasColor());

        destino.setConfCertQrX(origen.getConfCertQrX());
        destino.setConfCertQrY(origen.getConfCertQrY());
        destino.setConfCertQrSize(origen.getConfCertQrSize());
        destino.setConfCertQrActivo(origen.isConfCertQrActivo());

        destino.setConfCertFirmasY(origen.getConfCertFirmasY());
        destino.setConfCertFirmaIzqX(origen.getConfCertFirmaIzqX());
        destino.setConfCertFirmaDerX(origen.getConfCertFirmaDerX());
        destino.setConfCertFirmasActivo(origen.isConfCertFirmasActivo());
    }
}

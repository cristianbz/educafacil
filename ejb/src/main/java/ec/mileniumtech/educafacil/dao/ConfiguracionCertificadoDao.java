package ec.mileniumtech.educafacil.dao;

import java.util.List;
import java.util.Optional;

import ec.mileniumtech.educafacil.modelo.persistencia.entity.ConfiguracionCertificado;
import jakarta.ejb.Local;

/**
 * Interfaz DAO para la entidad ConfiguracionCertificado.
 * Define operaciones de acceso a datos para la parametrizacion de certificados.
 * 
 * @author Christian Baez
 */
@Local
public interface ConfiguracionCertificadoDao extends GenericoDao<ConfiguracionCertificado, Long> {

    List<ConfiguracionCertificado> listaConfiguraciones();

    Optional<ConfiguracionCertificado> buscarPorCurso(int cursId);

    Optional<ConfiguracionCertificado> buscarPorDefecto();

    void guardarConfiguracion(ConfiguracionCertificado configuracionCertificado);
}

/**
 * Este software esta protegido por derechos de autor CEIMSCAP
 */
package ec.mileniumtech.educafacil.dao.impl;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ec.mileniumtech.educafacil.dao.ConfiguracionCertificadoDao;
import ec.mileniumtech.educafacil.dao.excepciones.SystemException;
import ec.mileniumtech.educafacil.modelo.persistencia.entity.ConfiguracionCertificado;
import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

/**
 * Implementacion DAO para ConfiguracionCertificado.
 * 
 * @author Christian Baez
 */
@LocalBean
@Stateless
public class ConfiguracionCertificadoDaoImpl extends GenericoDaoImpl<ConfiguracionCertificado, Long> implements ConfiguracionCertificadoDao {

    private static final Logger log = LogManager.getLogger(ConfiguracionCertificadoDaoImpl.class);

    public ConfiguracionCertificadoDaoImpl() {
    }

    public ConfiguracionCertificadoDaoImpl(EntityManager em, Class<ConfiguracionCertificado> entityClass) {
        super(em, entityClass);
    }

    @Override
    public List<ConfiguracionCertificado> listaConfiguraciones() {
        try {
            TypedQuery<ConfiguracionCertificado> query = getEntityManager().createNamedQuery(
                ConfiguracionCertificado.LISTA_TODAS, ConfiguracionCertificado.class);
            return query.getResultList();
        } catch (Exception e) {
            log.error("Error al listar configuraciones de certificado", e);
            throw new SystemException("Error al listar configuraciones de certificado", "CONF-CERT-LIST-ERR", e);
        }
    }

    @Override
    public Optional<ConfiguracionCertificado> buscarPorCurso(int cursId) {
        try {
            TypedQuery<ConfiguracionCertificado> query = getEntityManager().createNamedQuery(
                ConfiguracionCertificado.BUSCAR_POR_CURSO, ConfiguracionCertificado.class);
            query.setParameter("cursId", cursId);
            List<ConfiguracionCertificado> results = query.getResultList();
            if (results != null && !results.isEmpty()) {
                return Optional.of(results.get(0));
            }
            return Optional.empty();
        } catch (NoResultException e) {
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error al buscar configuracion de certificado por curso: {}", cursId, e);
            throw new SystemException("Error al buscar configuracion de certificado por curso", "CONF-CERT-CURSO-ERR", e);
        }
    }

    @Override
    public Optional<ConfiguracionCertificado> buscarPorDefecto() {
        try {
            TypedQuery<ConfiguracionCertificado> query = getEntityManager().createNamedQuery(
                ConfiguracionCertificado.BUSCAR_POR_DEFECTO, ConfiguracionCertificado.class);
            List<ConfiguracionCertificado> results = query.getResultList();
            if (results != null && !results.isEmpty()) {
                return Optional.of(results.get(0));
            }
            return Optional.empty();
        } catch (NoResultException e) {
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error al buscar configuracion por defecto de certificado", e);
            throw new SystemException("Error al buscar configuracion por defecto", "CONF-CERT-DEF-ERR", e);
        }
    }

    @Override
    public void guardarConfiguracion(ConfiguracionCertificado configuracionCertificado) {
        try {
            configuracionCertificado.setConfCertFechaActualizacion(new Date());
            if (configuracionCertificado.getConfCertId() == 0) {
                guardar(configuracionCertificado);
            } else {
                actualizar(configuracionCertificado);
            }
        } catch (Exception e) {
            log.error("Error al guardar configuracion de certificado", e);
            throw new SystemException("Error al guardar configuracion de certificado", "CONF-CERT-SAVE-ERR", e);
        }
    }
}

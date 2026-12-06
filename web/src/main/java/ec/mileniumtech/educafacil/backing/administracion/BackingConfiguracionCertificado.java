/**
 * Este software esta protegido por derechos de autor CEIMSCAP
 */
package ec.mileniumtech.educafacil.backing.administracion;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

import ec.mileniumtech.educafacil.backing.MensajesBacking;
import ec.mileniumtech.educafacil.bean.administracion.BeanConfiguracionCertificado;
import ec.mileniumtech.educafacil.modelo.persistencia.entity.ConfiguracionCertificado;
import ec.mileniumtech.educafacil.modelo.persistencia.entity.Curso;
import ec.mileniumtech.educafacil.service.CertificadoService;
import ec.mileniumtech.educafacil.utilitario.GeneracionPdf;
import ec.mileniumtech.educafacil.utilitario.Mensaje;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;

/**
 * Backing Bean para la pantalla de administracion de configuracion de certificados.
 * 
 * @author Christian Baez
 */
@Named("backingConfiguracionCertificado")
@ViewScoped
public class BackingConfiguracionCertificado implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger log = LogManager.getLogger(BackingConfiguracionCertificado.class);

    @Inject
    @Getter
    private MensajesBacking mensajesBacking;

    @Inject
    @Getter
    private BeanConfiguracionCertificado beanConfiguracionCertificado;

    @EJB
    private CertificadoService certificadoService;

    @Getter
    private StreamedContent pdfPruebaDownload;

    @PostConstruct
    public void init() {
        try {
            cargarCursos();
            cargarConfiguracionActual();
        } catch (Exception e) {
            log.error("Error al inicializar BackingConfiguracionCertificado", e);
        }
    }

    public void cargarCursos() {
        getBeanConfiguracionCertificado().setListaCursos(certificadoService.listarCursos());
        getBeanConfiguracionCertificado().setListaConfiguraciones(certificadoService.listarTodasConfiguraciones());
    }

    private void sincronizarCursoSeleccionado() {
        Integer id = getBeanConfiguracionCertificado().getCursoIdSeleccionado();
        if (id == null || id <= 0 || getBeanConfiguracionCertificado().getListaCursos() == null) {
            getBeanConfiguracionCertificado().setCursoSeleccionado(null);
            return;
        }
        Curso encontrado = getBeanConfiguracionCertificado().getListaCursos().stream()
                .filter(c -> c.getCursId() == id)
                .findFirst()
                .orElse(null);
        getBeanConfiguracionCertificado().setCursoSeleccionado(encontrado);
    }

    public void cargarConfiguracionActual() {
        sincronizarCursoSeleccionado();
        Integer cursId = (getBeanConfiguracionCertificado().getCursoSeleccionado() != null &&
                          getBeanConfiguracionCertificado().getCursoSeleccionado().getCursId() > 0)
                          ? getBeanConfiguracionCertificado().getCursoSeleccionado().getCursId() : null;

        ConfiguracionCertificado conf = certificadoService.obtenerConfiguracionDirecta(cursId);
        getBeanConfiguracionCertificado().setConfiguracion(conf);
        actualizarUrlPlantilla();
    }

    public void onCursoChange() {
        try {
            cargarConfiguracionActual();
            Mensaje.verMensaje(FacesMessage.SEVERITY_INFO, "Configuración cargada",
                getBeanConfiguracionCertificado().getCursoSeleccionado() != null ?
                "Cargando diseño para el curso: " + getBeanConfiguracionCertificado().getCursoSeleccionado().getCursNombre() :
                "Cargando plantilla general por defecto.");
        } catch (Exception e) {
            log.error("Error al cambiar de curso", e);
            Mensaje.verMensaje(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo cargar la configuración del curso.");
        }
    }

    public void actualizarUrlPlantilla() {
        String plantilla = getBeanConfiguracionCertificado().getConfiguracion().getConfCertPlantillaImagen();
        if (plantilla == null || plantilla.trim().isEmpty()) {
            plantilla = "certificadoDigital.png";
        }
        getBeanConfiguracionCertificado().setUrlImagenPlantilla(
            "/imagenes/certificado/" + plantilla + "?t=" + System.currentTimeMillis()
        );
    }

    public void handleFileUpload(FileUploadEvent event) {
        try {
            ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
            String dirCertificados = servletContext.getRealPath("/") + "imagenes" + File.separator + "certificado";
            File dir = new File(dirCertificados);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String originalName = event.getFile().getFileName();
            String extension = originalName.substring(originalName.lastIndexOf("."));
            String fileName = "cert_bg_" + UUID.randomUUID().toString().substring(0, 8) + extension;
            String fullPath = dirCertificados + File.separator + fileName;

            try (InputStream in = event.getFile().getInputStream();
                 FileOutputStream out = new FileOutputStream(fullPath)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }

            getBeanConfiguracionCertificado().getConfiguracion().setConfCertPlantillaImagen(fileName);
            actualizarUrlPlantilla();

            Mensaje.verMensaje(FacesMessage.SEVERITY_INFO, "Diseño cargado", "La plantilla de imagen se ha cargado con éxito.");
        } catch (Exception e) {
            log.error("Error al subir diseño de certificado", e);
            Mensaje.verMensaje(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo guardar la imagen del certificado.");
        }
    }

    public void guardar() {
        try {
            sincronizarCursoSeleccionado();
            if (getBeanConfiguracionCertificado().getCursoSeleccionado() != null &&
                getBeanConfiguracionCertificado().getCursoSeleccionado().getCursId() > 0) {
                getBeanConfiguracionCertificado().getConfiguracion().setCurso(getBeanConfiguracionCertificado().getCursoSeleccionado());
            } else {
                getBeanConfiguracionCertificado().getConfiguracion().setCurso(null);
            }

            certificadoService.guardarConfiguracion(getBeanConfiguracionCertificado().getConfiguracion());
            cargarCursos();

            Mensaje.verMensaje(FacesMessage.SEVERITY_INFO, "Éxito", "La configuración del certificado se guardó correctamente.");
        } catch (Exception e) {
            log.error("Error al guardar la configuracion del certificado", e);
            Mensaje.verMensaje(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo guardar la configuración: " + e.getMessage());
        }
    }

    public void restablecerValoresPorDefecto() {
        ConfiguracionCertificado c = getBeanConfiguracionCertificado().getConfiguracion();
        c.setConfCertTitulo("CERTIFICADO DE FINALIZACIÓN");
        c.setConfCertTituloY(485);
        c.setConfCertTituloSize(13);
        c.setConfCertTituloColor("#2563eb");

        c.setConfCertTextoOtorgado("Se otorga a");
        c.setConfCertOtorgadoY(430);
        c.setConfCertOtorgadoSize(20);
        c.setConfCertOtorgadoColor("#1e293b");

        c.setConfCertEstudianteY(370);
        c.setConfCertEstudianteSize(28);
        c.setConfCertEstudianteColor("#0f172a");

        c.setConfCertTextoCompletado("Por haber completado satisfactoriamente el curso");
        c.setConfCertCompletadoY(310);
        c.setConfCertCompletadoSize(12);
        c.setConfCertCompletadoColor("#64748b");

        c.setConfCertCursoY(260);
        c.setConfCertCursoSize(22);
        c.setConfCertCursoColor("#0f172a");

        c.setConfCertFechasY(205);
        c.setConfCertFechasSize(11);
        c.setConfCertFechasColor("#475569");

        c.setConfCertQrX(660);
        c.setConfCertQrY(45);
        c.setConfCertQrSize(85);
        c.setConfCertQrActivo(true);

        c.setConfCertFirmasY(85);
        c.setConfCertFirmaIzqX(230);
        c.setConfCertFirmaDerX(610);
        c.setConfCertFirmasActivo(true);

        Mensaje.verMensaje(FacesMessage.SEVERITY_INFO, "Restablecido", "Se han restablecido las coordenadas y estilos a los valores estándar.");
    }

    public void descargarPdfPrueba() {
        try {
            sincronizarCursoSeleccionado();
            ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
            HttpServletResponse response = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();

            String estudiante = getBeanConfiguracionCertificado().getEjemploEstudiante();
            String curso = (getBeanConfiguracionCertificado().getCursoSeleccionado() != null &&
                            getBeanConfiguracionCertificado().getCursoSeleccionado().getCursNombre() != null)
                            ? getBeanConfiguracionCertificado().getCursoSeleccionado().getCursNombre()
                            : getBeanConfiguracionCertificado().getEjemploCurso();

            byte[] pdfBytes = GeneracionPdf.generarPdfPruebaBytes(
                getBeanConfiguracionCertificado().getConfiguracion(),
                estudiante,
                curso,
                getBeanConfiguracionCertificado().getEjemploFechaInicio(),
                getBeanConfiguracionCertificado().getEjemploFechaFin(),
                getBeanConfiguracionCertificado().getEjemploHoras(),
                servletContext
            );

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=\"certificado_vista_previa.pdf\"");
            response.getOutputStream().write(pdfBytes);
            response.getOutputStream().flush();
            response.getOutputStream().close();
            FacesContext.getCurrentInstance().responseComplete();

        } catch (Exception e) {
            log.error("Error al descargar PDF de prueba", e);
            Mensaje.verMensaje(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo generar la vista previa en PDF.");
        }
    }

    public void toggleDatosEjemplo() {
        boolean actual = getBeanConfiguracionCertificado().isMostrarDatosEjemplo();
        getBeanConfiguracionCertificado().setMostrarDatosEjemplo(!actual);
    }
}

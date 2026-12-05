/**
 * Este software esta protegido por derechos de autor CEIMSCAP
 */
package ec.mileniumtech.educafacil.modelo.persistencia.entity;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad que almacena la configuracion de diseño, parametros y ubicacion de textos
 * para la generacion del certificado PDF al culminar un curso.
 * 
 * @author Christian Baez
 */
@Entity
@Table(name = "configuracion_certificado")
@Getter
@Setter
@NamedQueries({
    @NamedQuery(name = ConfiguracionCertificado.LISTA_TODAS, query = "SELECT c FROM ConfiguracionCertificado c ORDER BY c.confCertId DESC"),
    @NamedQuery(name = ConfiguracionCertificado.BUSCAR_POR_CURSO, query = "SELECT c FROM ConfiguracionCertificado c WHERE c.curso.cursId = :cursId AND c.confCertActivo = true"),
    @NamedQuery(name = ConfiguracionCertificado.BUSCAR_POR_DEFECTO, query = "SELECT c FROM ConfiguracionCertificado c WHERE c.curso IS NULL AND c.confCertActivo = true")
})
public class ConfiguracionCertificado implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String LISTA_TODAS = "ConfiguracionCertificado.listaTodas";
    public static final String BUSCAR_POR_CURSO = "ConfiguracionCertificado.buscarPorCurso";
    public static final String BUSCAR_POR_DEFECTO = "ConfiguracionCertificado.buscarPorDefecto";

    @Id
    @SequenceGenerator(name = "confCertSeq", sequenceName = "configuracion_certificado_seq", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "confCertSeq")
    @Column(name = "conf_cert_id")
    private int confCertId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "curs_id", nullable = true)
    private Curso curso;

    @Column(name = "conf_cert_plantilla_imagen", length = 255)
    private String confCertPlantillaImagen = "certificadoDigital.png";

    @Column(name = "conf_cert_formato", length = 20)
    private String confCertFormato = "PDF";

    @Column(name = "conf_cert_idioma", length = 10)
    private String confCertIdioma = "ES";

    @Column(name = "conf_cert_envio_automatico")
    private boolean confCertEnvioAutomatico = false;

    // --- Textos del Certificado ---
    @Column(name = "conf_cert_titulo", length = 200)
    private String confCertTitulo = "CERTIFICADO DE FINALIZACIÓN";

    @Column(name = "conf_cert_texto_otorgado", length = 200)
    private String confCertTextoOtorgado = "Se otorga a";

    @Column(name = "conf_cert_texto_completado", length = 300)
    private String confCertTextoCompletado = "Por haber completado satisfactoriamente el curso";

    @Column(name = "conf_cert_firma_izq_cargo", length = 150)
    private String confCertFirmaIzquierdaCargo = "Dirección académica";

    @Column(name = "conf_cert_firma_izq_nombre", length = 150)
    private String confCertFirmaIzquierdaNombre = "";

    @Column(name = "conf_cert_firma_der_cargo", length = 150)
    private String confCertFirmaDerechaCargo = "Coordinación del curso";

    @Column(name = "conf_cert_firma_der_nombre", length = 150)
    private String confCertFirmaDerechaNombre = "";

    // --- Coordenadas y Estilo en PDF (Basado en A4 horizontal 842 x 595 pt) ---
    @Column(name = "conf_cert_titulo_y")
    private int confCertTituloY = 485;

    @Column(name = "conf_cert_titulo_size")
    private int confCertTituloSize = 13;

    @Column(name = "conf_cert_titulo_color", length = 20)
    private String confCertTituloColor = "#2563eb";

    @Column(name = "conf_cert_otorgado_y")
    private int confCertOtorgadoY = 430;

    @Column(name = "conf_cert_otorgado_size")
    private int confCertOtorgadoSize = 20;

    @Column(name = "conf_cert_otorgado_color", length = 20)
    private String confCertOtorgadoColor = "#1e293b";

    @Column(name = "conf_cert_estudiante_y")
    private int confCertEstudianteY = 370;

    @Column(name = "conf_cert_estudiante_size")
    private int confCertEstudianteSize = 28;

    @Column(name = "conf_cert_estudiante_color", length = 20)
    private String confCertEstudianteColor = "#0f172a";

    @Column(name = "conf_cert_completado_y")
    private int confCertCompletadoY = 310;

    @Column(name = "conf_cert_completado_size")
    private int confCertCompletadoSize = 12;

    @Column(name = "conf_cert_completado_color", length = 20)
    private String confCertCompletadoColor = "#64748b";

    @Column(name = "conf_cert_curso_y")
    private int confCertCursoY = 260;

    @Column(name = "conf_cert_curso_size")
    private int confCertCursoSize = 22;

    @Column(name = "conf_cert_curso_color", length = 20)
    private String confCertCursoColor = "#0f172a";

    @Column(name = "conf_cert_fechas_y")
    private int confCertFechasY = 205;

    @Column(name = "conf_cert_fechas_size")
    private int confCertFechasSize = 11;

    @Column(name = "conf_cert_fechas_color", length = 20)
    private String confCertFechasColor = "#475569";

    @Column(name = "conf_cert_qr_x")
    private int confCertQrX = 660;

    @Column(name = "conf_cert_qr_y")
    private int confCertQrY = 45;

    @Column(name = "conf_cert_qr_size")
    private int confCertQrSize = 85;

    @Column(name = "conf_cert_qr_activo")
    private boolean confCertQrActivo = true;

    @Column(name = "conf_cert_firmas_y")
    private int confCertFirmasY = 85;

    @Column(name = "conf_cert_firma_izq_x")
    private int confCertFirmaIzqX = 230;

    @Column(name = "conf_cert_firma_der_x")
    private int confCertFirmaDerX = 610;

    @Column(name = "conf_cert_firmas_activo")
    private boolean confCertFirmasActivo = true;

    @Column(name = "conf_cert_orientacion", length = 20)
    private String confCertOrientacion = "HORIZONTAL";

    @Column(name = "conf_cert_activo")
    private boolean confCertActivo = true;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "conf_cert_fecha_actualizacion")
    private Date confCertFechaActualizacion = new Date();
}

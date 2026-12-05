/**
 * Este software es propiedad de CEIMSCAP Cia.Ltda, el mismo que esta protegido por derechos de autor
 */

package ec.mileniumtech.educafacil.utilitario;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Hashtable;
import java.util.Locale;

import javax.imageio.ImageIO;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import ec.mileniumtech.educafacil.backing.MensajesBacking;
import ec.mileniumtech.educafacil.bean.usuarios.BeanLogin;
import ec.mileniumtech.educafacil.modelo.persistencia.entity.ConfiguracionCertificado;
import ec.mileniumtech.educafacil.modelo.persistencia.entity.Matricula;
import ec.mileniumtech.educafacil.utilitarios.fechas.FechaFormato;
import jakarta.faces.application.FacesMessage;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Utilidad para la generacion dinamica y parametrizada de certificados y documentos PDF.
 * 
 * @author Christian Baez
 */
public class GeneracionPdf {

    private static final Logger log = LogManager.getLogger(GeneracionPdf.class);

    private static final String[] MESES = {
        "enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
    };

    /**
     * Genera el certificado en formato PDF usando la configuracion parametrizada.
     */
    public static void generarCertificado(Matricula matricula,ConfiguracionCertificado configuracion, BeanLogin beanLogin, MensajesBacking mensajesBacking,
                                          ServletContext servletContext, HttpServletResponse httpResponse) {
    	
        generarCertificadoDinamico(matricula, configuracion, beanLogin, mensajesBacking, servletContext, httpResponse);
    }

    /**
     * Genera el certificado digital en PDF aplicando la configuracion dada o por defecto.
     */
    public static void generarCertificadoDinamico(Matricula matricula, ConfiguracionCertificado configuracion,
                                                  BeanLogin beanLogin, MensajesBacking mensajesBacking,
                                                  ServletContext servletContext, HttpServletResponse httpResponse) {

        if (configuracion == null) {
            configuracion = new ConfiguracionCertificado();
        }

        String directorioReportes = servletContext.getRealPath("") + File.separator + "reportes";
        File dir = new File(directorioReportes);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String directorioArchivoPDF = directorioReportes + File.separator + matricula.getMatrId() + ".pdf";
        String logoQR = servletContext.getRealPath("/") + File.separator + "imagenes" + File.separator + "logotipo" + File.separator + "logoQR.png";
        String codigoQR = servletContext.getRealPath("/") + File.separator + "imagenes" + File.separator + "logotipo" + File.separator + "codigoQR_" + matricula.getMatrId() + ".png";

        String nombrePlantilla = configuracion.getConfCertPlantillaImagen();
        if (nombrePlantilla == null || nombrePlantilla.trim().isEmpty()) {
            nombrePlantilla = "certificadoDigital.png";
        }
        String plantillaURL = servletContext.getRealPath("/") + File.separator + "imagenes" + File.separator + "certificado" + File.separator + nombrePlantilla;

        // Si la plantilla especifica no existe en disco, usar la por defecto
        File fPlantilla = new File(plantillaURL);
        if (!fPlantilla.exists()) {
            plantillaURL = servletContext.getRealPath("/") + File.separator + "imagenes" + File.separator + "certificado" + File.separator + "certificadoDigital.png";
        }

        try {
            Document document = new Document(null);
            document.setPageSize(PageSize.A4.rotate()); // 842 x 595 puntos
            document.setMargins(0, 0, 0, 0);

            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(directorioArchivoPDF));
            document.open();

            // 1. Imagen de Fondo / Plantilla
            if (new File(plantillaURL).exists()) {
                Image plantilla = Image.getInstance(plantillaURL);
                plantilla.scaleAbsolute(PageSize.A4.rotate());
                plantilla.setAbsolutePosition(0, 0);
                document.add(plantilla);
            }

            PdfContentByte cb = writer.getDirectContent();
            float centerX = PageSize.A4.rotate().getWidth() / 2f; // ~421 pt

            BaseFont bfHelvetica = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.EMBEDDED);
            BaseFont bfHelveticaBold = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.WINANSI, BaseFont.EMBEDDED);
            BaseFont bfTimesBoldItalic = BaseFont.createFont(BaseFont.TIMES_BOLDITALIC, BaseFont.WINANSI, BaseFont.EMBEDDED);

            // 2. Título ("CERTIFICADO DE FINALIZACIÓN")
            String titulo = configuracion.getConfCertTitulo();
            if (titulo != null && !titulo.trim().isEmpty()) {
                BaseColor colorTitulo = parseColor(configuracion.getConfCertTituloColor(), new BaseColor(37, 99, 235));
                showTextAligned(cb, bfHelveticaBold, configuracion.getConfCertTituloSize(), colorTitulo,
                                centerX, configuracion.getConfCertTituloY(), titulo.toUpperCase(Locale.ROOT));
            }

            // 3. Texto Otorgado ("Se otorga a")
            String textoOtorgado = configuracion.getConfCertTextoOtorgado();
            if (textoOtorgado != null && !textoOtorgado.trim().isEmpty()) {
                BaseColor colorOtorgado = parseColor(configuracion.getConfCertOtorgadoColor(), new BaseColor(30, 41, 59));
                showTextAligned(cb, bfHelveticaBold, configuracion.getConfCertOtorgadoSize(), colorOtorgado,
                                centerX, configuracion.getConfCertOtorgadoY(), textoOtorgado);
            }

            // 4. Nombre del Estudiante
            String nombreEstudiante = matricula.getEstudiante().getPersona().getPersApellidos() + " " + matricula.getEstudiante().getPersona().getPersNombres();
            BaseColor colorEstudiante = parseColor(configuracion.getConfCertEstudianteColor(), new BaseColor(15, 23, 42));
            showTextAligned(cb, bfTimesBoldItalic, configuracion.getConfCertEstudianteSize(), colorEstudiante,
                            centerX, configuracion.getConfCertEstudianteY(), nombreEstudiante);

            // 5. Línea decorativa o Texto de Cumplimiento ("Por haber completado satisfactoriamente el curso")
            String textoCompletado = configuracion.getConfCertTextoCompletado();
            if (textoCompletado != null && !textoCompletado.trim().isEmpty()) {
                BaseColor colorCompletado = parseColor(configuracion.getConfCertCompletadoColor(), new BaseColor(100, 116, 139));
                showTextAligned(cb, bfHelvetica, configuracion.getConfCertCompletadoSize(), colorCompletado,
                                centerX, configuracion.getConfCertCompletadoY(), textoCompletado);
            }

            // 6. Nombre del Curso
            String nombreCurso = matricula.getOfertaCursos().getOfertaCapacitacion().getCurso().getCursNombre();
            BaseColor colorCurso = parseColor(configuracion.getConfCertCursoColor(), new BaseColor(15, 23, 42));
            showTextAligned(cb, bfHelveticaBold, configuracion.getConfCertCursoSize(), colorCurso,
                            centerX, configuracion.getConfCertCursoY(), nombreCurso);

            // 7. Fechas y Duración
            Date fInicio = matricula.getOfertaCursos().getOcurFechaInicio();
            Date fFin = matricula.getOfertaCursos().getOcurFechaFin();
            int duracion = matricula.getOfertaCursos().getOcurDuracion();
            String fechasTexto = formatearFechasYHoras(fInicio, fFin, duracion);

            BaseColor colorFechas = parseColor(configuracion.getConfCertFechasColor(), new BaseColor(71, 85, 105));
            showTextAligned(cb, bfHelvetica, configuracion.getConfCertFechasSize(), colorFechas,
                            centerX, configuracion.getConfCertFechasY(), fechasTexto);

            // 8. Firmas
            if (configuracion.isConfCertFirmasActivo()) {
                int firmasY = configuracion.getConfCertFirmasY();
                int firmaIzqX = configuracion.getConfCertFirmaIzqX();
                int firmaDerX = configuracion.getConfCertFirmaDerX();

                BaseColor colorFirma = new BaseColor(71, 85, 105);

                // Línea y textos firma izquierda
//                dibujarLineaFirma(cb, firmaIzqX - 80, firmaIzqX + 80, firmasY + 18);
                if (configuracion.getConfCertFirmaIzquierdaNombre() != null && !configuracion.getConfCertFirmaIzquierdaNombre().trim().isEmpty()) {
                    showTextAligned(cb, bfHelveticaBold, 10, colorFirma, firmaIzqX, firmasY + 5, configuracion.getConfCertFirmaIzquierdaNombre());
                    showTextAligned(cb, bfHelvetica, 9, colorFirma, firmaIzqX, firmasY - 8, configuracion.getConfCertFirmaIzquierdaCargo());
                } else {
                    showTextAligned(cb, bfHelveticaBold, 10, colorFirma, firmaIzqX, firmasY, configuracion.getConfCertFirmaIzquierdaCargo());
                }

                // Línea y textos firma derecha
//                dibujarLineaFirma(cb, firmaDerX - 80, firmaDerX + 80, firmasY + 18);
                if (configuracion.getConfCertFirmaDerechaNombre() != null && !configuracion.getConfCertFirmaDerechaNombre().trim().isEmpty()) {
                    showTextAligned(cb, bfHelveticaBold, 10, colorFirma, firmaDerX, firmasY + 5, configuracion.getConfCertFirmaDerechaNombre());
                    showTextAligned(cb, bfHelvetica, 9, colorFirma, firmaDerX, firmasY - 8, configuracion.getConfCertFirmaDerechaCargo());
                } else {
                    showTextAligned(cb, bfHelveticaBold, 10, colorFirma, firmaDerX, firmasY, configuracion.getConfCertFirmaDerechaCargo());
                }
            }

            // 9. Código QR de validación
            if (configuracion.isConfCertQrActivo()) {
                String mensajeQR = nombreEstudiante + " | " + nombreCurso + " | " +
                                   FechaFormato.cambiarFormato(matricula.getMatrFechaRegistro(), "yyyy-MM-dd") +
                                   " | MATR-" + matricula.getMatrId();
                byte[] pngData = getQRCodeImage(mensajeQR, 100, 100, new File(logoQR).exists() ? logoQR : null);

                try (FileOutputStream fos = new FileOutputStream(codigoQR)) {
                    fos.write(pngData);
                }

                if (new File(codigoQR).exists()) {
                    Image imgQr = Image.getInstance(codigoQR);
                    imgQr.scaleAbsolute(configuracion.getConfCertQrSize(), configuracion.getConfCertQrSize());
                    imgQr.setAbsolutePosition(configuracion.getConfCertQrX(), configuracion.getConfCertQrY());
                    cb.addImage(imgQr);
                }
            }

            document.close();

            // Enviar archivo al navegador
            httpResponse.setContentType("application/pdf");
            httpResponse.setHeader("Content-Disposition", "attachment; filename=\"CERT-" +
                                   matricula.getEstudiante().getPersona().getPersApellidos() + ".pdf\"");
            httpResponse.getOutputStream().write(Utilitario.getBytesFromFile(new File(directorioArchivoPDF)));
            httpResponse.getOutputStream().flush();
            httpResponse.getOutputStream().close();

        } catch (DocumentException | IOException | WriterException e) {
            log.error("Error al generar certificado PDF dinámico", e);
            if (mensajesBacking != null) {
                Mensaje.verMensaje(FacesMessage.SEVERITY_ERROR, mensajesBacking.getPropiedad("error"), "Error al generar certificado PDF.");
            }
        }
    }

    /**
     * Genera un PDF en memoria para prueba / previsualización rápida según la configuración.
     */
    public static byte[] generarPdfPruebaBytes(ConfiguracionCertificado conf, String estudiante, String curso,
                                              String fechaInicio, String fechaFin, int duracionHoras,
                                              ServletContext servletContext) throws Exception {
        if (conf == null) {
            conf = new ConfiguracionCertificado();
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(null);
        document.setPageSize(PageSize.A4.rotate());
        document.setMargins(0, 0, 0, 0);

        PdfWriter writer = PdfWriter.getInstance(document, baos);
        document.open();

        String nombrePlantilla = conf.getConfCertPlantillaImagen();
        if (nombrePlantilla == null || nombrePlantilla.trim().isEmpty()) {
            nombrePlantilla = "certificadoDigital.png";
        }
        String plantillaURL = servletContext.getRealPath("/") + File.separator + "imagenes" + File.separator + "certificado" + File.separator + nombrePlantilla;

        if (new File(plantillaURL).exists()) {
            Image plantilla = Image.getInstance(plantillaURL);
            plantilla.scaleAbsolute(PageSize.A4.rotate());
            plantilla.setAbsolutePosition(0, 0);
            document.add(plantilla);
        }

        PdfContentByte cb = writer.getDirectContent();
        float centerX = PageSize.A4.rotate().getWidth() / 2f;

        BaseFont bfHelvetica = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.EMBEDDED);
        BaseFont bfHelveticaBold = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.WINANSI, BaseFont.EMBEDDED);
        BaseFont bfTimesBoldItalic = BaseFont.createFont(BaseFont.TIMES_BOLDITALIC, BaseFont.WINANSI, BaseFont.EMBEDDED);

        // 1. Título
        String titulo = conf.getConfCertTitulo();
        if (titulo != null && !titulo.trim().isEmpty()) {
            BaseColor colorTitulo = parseColor(conf.getConfCertTituloColor(), new BaseColor(37, 99, 235));
            showTextAligned(cb, bfHelveticaBold, conf.getConfCertTituloSize(), colorTitulo,
                            centerX, conf.getConfCertTituloY(), titulo.toUpperCase(Locale.ROOT));
        }

        // 2. Texto Otorgado
        String textoOtorgado = conf.getConfCertTextoOtorgado();
        if (textoOtorgado != null && !textoOtorgado.trim().isEmpty()) {
            BaseColor colorOtorgado = parseColor(conf.getConfCertOtorgadoColor(), new BaseColor(30, 41, 59));
            showTextAligned(cb, bfHelveticaBold, conf.getConfCertOtorgadoSize(), colorOtorgado,
                            centerX, conf.getConfCertOtorgadoY(), textoOtorgado);
        }

        // 3. Estudiante
        BaseColor colorEstudiante = parseColor(conf.getConfCertEstudianteColor(), new BaseColor(15, 23, 42));
        showTextAligned(cb, bfTimesBoldItalic, conf.getConfCertEstudianteSize(), colorEstudiante,
                        centerX, conf.getConfCertEstudianteY(), estudiante != null ? estudiante : "Nombre del estudiante");

        // 4. Texto Completado
        String textoCompletado = conf.getConfCertTextoCompletado();
        if (textoCompletado != null && !textoCompletado.trim().isEmpty()) {
            BaseColor colorCompletado = parseColor(conf.getConfCertCompletadoColor(), new BaseColor(100, 116, 139));
            showTextAligned(cb, bfHelvetica, conf.getConfCertCompletadoSize(), colorCompletado,
                            centerX, conf.getConfCertCompletadoY(), textoCompletado);
        }

        // 5. Curso
        BaseColor colorCurso = parseColor(conf.getConfCertCursoColor(), new BaseColor(15, 23, 42));
        showTextAligned(cb, bfHelveticaBold, conf.getConfCertCursoSize(), colorCurso,
                        centerX, conf.getConfCertCursoY(), curso != null ? curso : "Diseño de experiencias digitales");

        // 6. Fechas y Horas
        String textoFechas = fechaInicio + "  •  " + fechaFin + "  •  " + duracionHoras + " horas";
        BaseColor colorFechas = parseColor(conf.getConfCertFechasColor(), new BaseColor(71, 85, 105));
        showTextAligned(cb, bfHelvetica, conf.getConfCertFechasSize(), colorFechas,
                        centerX, conf.getConfCertFechasY(), textoFechas);

        // 7. Firmas
        if (conf.isConfCertFirmasActivo()) {
            int firmasY = conf.getConfCertFirmasY();
            int firmaIzqX = conf.getConfCertFirmaIzqX();
            int firmaDerX = conf.getConfCertFirmaDerX();
            BaseColor colorFirma = new BaseColor(71, 85, 105);

            dibujarLineaFirma(cb, firmaIzqX - 80, firmaIzqX + 80, firmasY + 18);
            showTextAligned(cb, bfHelveticaBold, 10, colorFirma, firmaIzqX, firmasY, conf.getConfCertFirmaIzquierdaCargo());

            dibujarLineaFirma(cb, firmaDerX - 80, firmaDerX + 80, firmasY + 18);
            showTextAligned(cb, bfHelveticaBold, 10, colorFirma, firmaDerX, firmasY, conf.getConfCertFirmaDerechaCargo());
        }

        // 8. QR
        if (conf.isConfCertQrActivo()) {
            byte[] pngData = getQRCodeImage("DEMO-CERTIFICADO | " + estudiante + " | " + curso, 100, 100, null);
            Image imgQr = Image.getInstance(pngData);
            imgQr.scaleAbsolute(conf.getConfCertQrSize(), conf.getConfCertQrSize());
            imgQr.setAbsolutePosition(conf.getConfCertQrX(), conf.getConfCertQrY());
            cb.addImage(imgQr);
        }

        document.close();
        return baos.toByteArray();
    }

    private static void showTextAligned(PdfContentByte cb, BaseFont bf, int size, BaseColor color, float x, float y, String text) {
        if (text == null || text.trim().isEmpty()) return;
        cb.saveState();
        cb.beginText();
        cb.setFontAndSize(bf, size);
        cb.setColorFill(color);
        cb.showTextAligned(PdfContentByte.ALIGN_CENTER, text, x, y, 0);
        cb.endText();
        cb.restoreState();
    }

    private static void dibujarLineaFirma(PdfContentByte cb, float x1, float x2, float y) {
        cb.saveState();
        cb.setColorStroke(new BaseColor(203, 213, 225));
        cb.setLineWidth(0.8f);
        cb.moveTo(x1, y);
        cb.lineTo(x2, y);
        cb.stroke();
        cb.restoreState();
    }

    private static String formatearFechasYHoras(Date inicio, Date fin, int duracion) {
        SimpleDateFormat sdf = new SimpleDateFormat("d 'de' MMMM 'de' yyyy", new Locale("es", "EC"));
        String strInicio = inicio != null ? sdf.format(inicio) : "";
        String strFin = fin != null ? sdf.format(fin) : "";
        String strHoras = duracion > 0 ? (duracion + " horas") : "";

        StringBuilder sb = new StringBuilder();
        if (!strInicio.isEmpty()) sb.append(strInicio);
        if (!strFin.isEmpty()) {
            if (sb.length() > 0) sb.append("  •  ");
            sb.append(strFin);
        }
        if (!strHoras.isEmpty()) {
            if (sb.length() > 0) sb.append("  •  ");
            sb.append(strHoras);
        }
        return sb.toString();
    }

    public static BaseColor parseColor(String hexColor, BaseColor defaultColor) {
        if (hexColor == null || hexColor.trim().isEmpty()) return defaultColor;
        try {
            String hex = hexColor.trim().replace("#", "");
            if (hex.length() == 6) {
                int r = Integer.parseInt(hex.substring(0, 2), 16);
                int g = Integer.parseInt(hex.substring(2, 4), 16);
                int b = Integer.parseInt(hex.substring(4, 6), 16);
                return new BaseColor(r, g, b);
            }
        } catch (Exception ignored) {
        }
        return defaultColor;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static byte[] getQRCodeImage(String text, int width, int height, String logoQR) throws WriterException, IOException {
        final Hashtable hints = new Hashtable();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF8");
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height, hints);

        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);

        ByteArrayOutputStream os = new ByteArrayOutputStream();
        byte[] pngData = pngOutputStream.toByteArray();
        if (logoQR != null && new File(logoQR).exists()) {
            InputStream in = new ByteArrayInputStream(pngData);
            BufferedImage qrImage = ImageIO.read(in);
            BufferedImage overly = getOverly(logoQR);
            int deltaHeight = qrImage.getHeight() - overly.getHeight();
            int deltaWidth = qrImage.getWidth() - overly.getWidth();
            BufferedImage combined = new BufferedImage(qrImage.getHeight(), qrImage.getWidth(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = (Graphics2D) combined.getGraphics();
            g.drawImage(qrImage, 0, 0, null);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
            g.drawImage(overly, (int) Math.round(deltaWidth / 2.0), (int) Math.round(deltaHeight / 2.0), null);
            ImageIO.write(combined, "png", os);
            return os.toByteArray();
        }
        return pngOutputStream.toByteArray();
    }

    private static BufferedImage getOverly(String logo) throws IOException {
        File file = new File(logo);
        return ImageIO.read(file);
    }

    public static String obtieneMes(int numeromes) {
        return (numeromes >= 0 && numeromes < MESES.length) ? MESES[numeromes] : "";
    }
}

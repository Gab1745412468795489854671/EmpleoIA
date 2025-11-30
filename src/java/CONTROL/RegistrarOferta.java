package CONTROL;

import MODELO.dbConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@MultipartConfig
@WebServlet(name = "RegistrarOferta", urlPatterns = {"/RegistrarOferta"})
public class RegistrarOferta extends HttpServlet {
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // 💼 Recibir datos del formulario de oferta
        String trabajo = request.getParameter("trabajo");
        String descripcion = request.getParameter("descripcion");
        String pago = request.getParameter("pago");
        String habilidad = request.getParameter("habilidad");
        String sector = request.getParameter("sector");
        String ubicacion = request.getParameter("ubicacion");
        String estudios = request.getParameter("estudios");

        // 📎 Recibir archivo adjunto
        Part archivo = request.getPart("archivo");
        String nombreArchivo = null;

        if (archivo != null && archivo.getSize() > 0) {
            nombreArchivo = archivo.getSubmittedFileName();

            // Carpeta destino dentro del proyecto
            String ruta = getServletContext().getRealPath("/uploads");
            File carpeta = new File(ruta);
            if (!carpeta.exists()) {
                carpeta.mkdirs();
            }

            // Guardar archivo
            archivo.write(ruta + File.separator + nombreArchivo);
        }
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        // 🔑 Recuperar el ID de la empresa desde la sesión
        HttpSession session = request.getSession();
        Integer idEmpresa = (Integer) session.getAttribute("idEmpresa");
        String nombreEmpresa = (String) session.getAttribute("nombreEmpresa");
        
        // ⚠️ Verificar que existe una empresa en sesión
        if (idEmpresa == null) {
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Error</title>");
            out.println("<link rel='stylesheet' href='vista/css/style.css'></head><body>");
            out.println("<div style='text-align:center; padding:50px;'>");
            out.println("<h3 style='color:#f44336;'>❌ Error: No hay empresa registrada</h3>");
            out.println("<p>Debes registrar primero los <strong>Detalles de la Empresa</strong>.</p>");
            out.println("<a href='index.html' class='btn primary'>Registrar Empresa</a>");
            out.println("</div></body></html>");
            return;
        }
        
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            con = dbConnection.conectar();
            
            if (con == null) {
                out.println("<!DOCTYPE html>");
                out.println("<html><head><title>Error</title>");
                out.println("<link rel='stylesheet' href='vista/css/style.css'></head><body>");
                out.println("<div style='text-align:center; padding:50px;'>");
                out.println("<h3>❌ No se pudo conectar con la base de datos.</h3>");
                out.println("<a href='index.html' class='btn ghost'>Volver</a>");
                out.println("</div></body></html>");
                return;
            }
            
            // ==========================================
            //  INSERTAR EN TABLA: ofertas
            // ==========================================
            String sql = "INSERT INTO ofertas (id_empresa, trabajo, descripcion, pago, habilidad, sector, ubicacion, estudios, archivo) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            
            ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            ps.setInt(1, idEmpresa);
            ps.setString(2, trabajo);
            ps.setString(3, descripcion);
            ps.setString(4, pago);
            ps.setString(5, habilidad);
            ps.setString(6, sector);
            ps.setString(7, ubicacion);
            ps.setString(8, estudios);
            ps.setString(9, nombreArchivo);  // 📎 Guardamos el archivo en la BD
            
            ps.executeUpdate();
            
            // Obtener ID de la oferta creada
            rs = ps.getGeneratedKeys();
            int idOferta = 0;
            if (rs.next()) {
                idOferta = rs.getInt(1);
            }
            
            // 🎉 Respuesta exitosa
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Oferta Publicada</title>");
            out.println("<link rel='stylesheet' href='vista/css/style.css'></head><body>");
            out.println("<div style='text-align:center; padding:50px; max-width:700px; margin:auto;'>");
            out.println("<h2 style='color:#4CAF50;'>🎉 ¡Oferta publicada con éxito!</h2>");
            
            out.println("<div style='background:#f9f9f9; padding:25px; border-radius:12px; margin:30px 0; text-align:left; box-shadow:0 2px 8px rgba(0,0,0,0.1);'>");
            out.println("<p style='font-size:18px; color:#333; margin-bottom:15px;'><strong>📋 Resumen de la oferta:</strong></p>");
            out.println("<p><strong>🏢 Empresa:</strong> " + nombreEmpresa + "</p>");
            out.println("<p><strong>💼 Puesto:</strong> " + trabajo + "</p>");
            out.println("<p><strong>📝 Descripción:</strong> " + descripcion + "</p>");
            out.println("<p><strong>💰 Salario:</strong> " + (pago != null && !pago.isEmpty() ? pago : "No especificado") + "</p>");
            out.println("<p><strong>🎯 Habilidades:</strong> " + (habilidad != null && !habilidad.isEmpty() ? habilidad : "No especificado") + "</p>");
            out.println("<p><strong>🏭 Sector:</strong> " + (sector != null && !sector.isEmpty() ? sector : "No especificado") + "</p>");
            out.println("<p><strong>📍 Ubicación:</strong> " + (ubicacion != null && !ubicacion.isEmpty() ? ubicacion : "No especificado") + "</p>");
            out.println("<p><strong>🎓 Estudios:</strong> " + (estudios != null && !estudios.isEmpty() ? estudios : "No especificado") + "</p>");
            out.println("<p><strong>📎 Archivo subido:</strong> " + (nombreArchivo != null ? nombreArchivo : "Ninguno") + "</p>");
            out.println("<p style='color:#666; font-size:14px; margin-top:15px;'><strong>🆔 ID Oferta:</strong> " + idOferta + "</p>");
            out.println("</div>");
            
            out.println("<a href='index.html' class='btn primary'>🏠 Ir al inicio</a>");
            out.println("<a href='index.html#empresa-publicar' class='btn ghost'>➕ Publicar otra oferta</a>");
            out.println("</div></body></html>");
            
        } catch (Exception e) {
            e.printStackTrace();
            
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Error</title>");
            out.println("<link rel='stylesheet' href='vista/css/style.css'></head><body>");
            out.println("<div style='text-align:center; padding:50px;'>");
            out.println("<h3 style='color:#f44336;'>❌ Error al publicar oferta</h3>");
            out.println("<p style='color:#666;'>" + e.getMessage() + "</p>");
            out.println("<a href='index.html' class='btn ghost'>🔙 Volver</a>");
            out.println("</div></body></html>");
            
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

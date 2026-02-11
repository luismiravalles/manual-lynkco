package com.miravalles;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

/** 
 * Junta las páginas recolectadas.
 */
public class Joiner {
	
	private void procesarArchivo(Path p, PrintWriter salida) {
		salida.println("<div class='pagina'>");
		try (Stream<String> lineas = Files.lines(p)) {
		    lineas.forEach(salida::println); 
		    // 'pw' es tu objeto PrintWriter
		} catch (IOException e) {
		    e.printStackTrace();
		}
		salida.println("</div>");
	}

	public void join(String carpeta, String salida) {
		try (PrintWriter out=new PrintWriter(new File(salida))) {
			
			out.println("<html>");
			out.println("<head>");
			out.println("<link rel=\"stylesheet\" href=\"web/estilos.css\">");
			out.println("</head>");
			out.println("<body>");
			
			try (Stream<Path> paths = Files.walk(Paths.get(carpeta))) {
	            paths
	                .filter(Files::isRegularFile) // Nos aseguramos de que sea un archivo y no una carpeta
	                .filter(p -> p.toString().endsWith(".html")) // Filtramos por extensión
	                .forEach(p -> {
	                    System.out.println("Procesando: " + p.getFileName());
	                    procesarArchivo(p, out);
	                });
	        } catch (IOException e) {
	            System.err.println("Error al acceder a la carpeta: " + e.getMessage());
	            throw new IllegalStateException(e);
	        }
			
			out.println("</body>");
			out.println("</html>");
		} catch (FileNotFoundException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
			throw new IllegalStateException(e1);
		}
	}
}

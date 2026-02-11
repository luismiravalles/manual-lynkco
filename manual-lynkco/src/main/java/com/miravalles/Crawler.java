package com.miravalles;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class Crawler {
	
	WebTest webTest=new WebTest();


	Set<Pagina> paginas;
	
	private boolean primeraVez=true;
	
	private void init() {
		this.paginas = new LinkedHashSet<Pagina>();
	}
					
	private void aceptarCookies() {
		webTest.clickContains("span", "Aceptar todas las cookies");
		
	}
	
	private List<WebElement> recolectarElementosEnlace() {
		List<WebElement> lista=new ArrayList<>();
		for(WebElement we:webTest.getDriver().findElements(By.className("topics"))) {
			lista.addAll(we.findElements(By.className("buttonText")));
		}
		for(WebElement we:webTest.getDriver().findElements(By.className("categories"))) {
			lista.addAll(we.findElements(By.className("buttonText")));
		}		
		return lista;
	}
	
	/**
	 * En una primera fase buscamos todos los enlaces
	 */
	private List<Enlace> recolectarEnlaces() {
		System.out.println("Recolectando enlaces...");
		List<Enlace> enlaces=new ArrayList<>();
		List<WebElement> elementos=recolectarElementosEnlace();
		for(WebElement elemento:elementos) {
			String texto=elemento.getText();
			Enlace enlace=new Enlace();
			enlace.setTexto(texto);
			enlace.setTipo("buttonText");
			enlaces.add(enlace);
			System.out.println("==> Encontrado enlace: " + enlace);
		}
		return enlaces;
	}
	
	private String recogerContenido() {
		List<WebElement> contenidos=webTest.getDriver().findElements(By.className("user-manual"));
		StringBuilder sb=new StringBuilder();
		for(WebElement e:contenidos) {
			sb.append(e.getAttribute("innerHTML"));
		}
		return sb.toString();
	}
	
	private String recogerTitulo() {
		List<WebElement> contenidos=webTest.getDriver().findElements(By.className("type-h1"));
		StringBuilder sb=new StringBuilder();
		for(WebElement e:contenidos) {
			sb.append(e.getAttribute("innerHTML"));
		}
		return sb.toString();
	}
	
	private void visitar(Pagina pagina, int profundidad, int maxProfundidad) {		
		if(pagina.isVisitada()) {
			return;
		}
		
		webTest.getDriver().get(pagina.getUrl());
		webTest.sleep(2);
		if(primeraVez) {			
			aceptarCookies();
			primeraVez=false;
		}
			
		System.out.println("Visitando página " + pagina.getIndice() + 
					" (Profundidad=" + profundidad + ")" +
					" : " + pagina.getUrl());
		pagina.setContenido(recogerContenido());
		pagina.setTitulo(recogerTitulo());
		pagina.setVisitada(true);
		paginas.add(pagina);		
		volcar(pagina);
		
		if(profundidad<maxProfundidad) {
			List<Enlace> enlaces=recolectarEnlaces();			
			Set<Pagina> nuevas=agregarPaginasEnlazadas(pagina, enlaces);
			for(Pagina nueva:nuevas) {
				visitar(nueva, profundidad+1, maxProfundidad);
			}
		}
		
	}

	private void visitarPaginasPendientes(int profundidad, int maxProfundidad) {
		List<Pagina> pendientes=
			paginas.stream()
				.filter(p -> !p.isVisitada())
				.collect(Collectors.toList());
		pendientes.stream()				
			.forEach(p -> visitar(p, profundidad+1, maxProfundidad));
	}
	

	private Set<Pagina> agregarPaginasEnlazadas(Pagina paginaOrigen ,List<Enlace> enlaces) {
		Set<Pagina> nuevas=new LinkedHashSet();
		for(int i=0; i<enlaces.size(); i++) {
			Enlace e=enlaces.get(i);
			if(!StringUtils.isBlank(e.getTexto())) {
				webTest.getDriver().get(paginaOrigen.getUrl());
				webTest.sleep(2);
				
				List<WebElement> enlacesRecargados=recolectarElementosEnlace();
				if(i>= enlacesRecargados.size()) {
					continue; // Esto no tiene sentido, pero sucede realmente... 
				}
				WebElement elemento=enlacesRecargados.get(i);
				elemento.click();
				webTest.sleep(5);
				String url=webTest.getDriver().getCurrentUrl();
				if(!paginas.contains(Pagina.temporal(url))) {
					Pagina nueva=Pagina.nueva(url);
					nueva.setVisitada(false);
					nuevas.add(nueva);
					System.out.println("Registrada página : " + nueva.getIndice() + "; " + nueva.getUrl());
				}
			}		
		}
		return nuevas;
	}
	
	
	public void crawl(String urlBase, int maxProfundidad)  {
		WebDriver driver;
		init();
		try {
			driver=webTest.initDriver();
		} catch(MalformedURLException e) {
			throw new IllegalStateException(e);
		}
		try  {
			// LA primera pagina asumimos que no tiene contenido y solo
			// contiene enlaces que vamos a acumular y visitarEnlaces.
			visitar(Pagina.nueva(urlBase), 0, maxProfundidad);
			webTest.sleep(1);			
			visitarPaginasPendientes(0, 0); // Por si quedaban se visitan sin profundizar mas
			webTest.closeAndQuit();
		} catch(Exception e) {
			e.printStackTrace();
		} finally {
			webTest.closeAndQuit();
		}		
	}
	
	public String toString() {
		StringBuilder sb=new StringBuilder();
		for(Pagina pagina: paginas) {
			sb.append("\nPagina: " + pagina);
		}

		return sb.toString();
	}
	
	public void volcar(Pagina pagina) {
		if(StringUtils.isBlank(pagina.getTitulo())) {
			System.out.println("No se vuelca la pagina pq no tiene titulo : " + pagina.getUrl());
			return;
		}
		
		if(pagina.getTitulo()==null && pagina.getContenido()==null) {
			System.out.println("No se ha volcado la pagina pq no tiene titulo ni contenido: " + pagina.getUrl());
			return;
		}
		System.out.println("Volcando " + pagina.getArchivo());
		try(PrintWriter salida=new PrintWriter(new File("datos/" + pagina.getArchivo() + ".html"))) {
			// salida.println("<h1>" + pagina.getTitulo() + "</h1>");
			salida.println("<div class='oculto'>" + pagina.getUrl() + "</div>");
			salida.println(pagina.getContenido());
		} catch(IOException e) {
			e.printStackTrace();
			throw new IllegalStateException(e);
		}
		
	}
	
	public void volcar() {
		for(Pagina pagina: paginas) {
			volcar(pagina);
		}
	}
	
	

}

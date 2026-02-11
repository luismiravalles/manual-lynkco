package com.miravalles;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(of = { "url" })
public class Pagina {
	
	String url;
	String titulo;
	String contenido;
	boolean visitada;
	int indice;
	
	private static int contador=1;
	
	public static Pagina temporal(String url) {
		Pagina p=new Pagina();
		p.setUrl(url);
		return p;
	}
	
	public static Pagina nueva(String url) {
		Pagina p=new Pagina();
		p.setUrl(url);
		p.setIndice(contador);
		contador++;
		return p;
	}
	
	private Pagina() {
		
	}

	private Pagina(String url) {
		this.url=url;
		indice=contador;
		contador++;
	}
	
	public String getArchivo() {
		String nombre=titulo==null?"":titulo;
		nombre=nombre.replaceAll("[\\\\/:*?\"<>|]", "_");
		return String.format("%03d-%s", indice, nombre);		
	}
	
}

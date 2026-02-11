package com.miravalles;

import org.junit.Test;

public class CrawlTest {
	
	
	@Test public void manualCompleto() {
		Crawler crawler=new Crawler();
		try  {
			crawler.crawl("https://www.lynkco.com/es-es/help/car-guide/----01", 6);
		} catch(Exception e) {
			throw e;
		} finally {
			Joiner joiner=new Joiner();
			joiner.join("datos", "manual.html");
		}
		
		
	}
	
	@Test public void unir() {
		Joiner joiner=new Joiner();
		joiner.join("datos", "manual.html");
	}
	
	@Test public void pruebaClimatizacion() {
		Crawler crawler=new Crawler();
		try  {
			crawler.crawl("https://www.lynkco.com/es-es/help/car-guide/----01/category:In-car%20apps/topic:climate-app"
					, 0);
		} catch(Exception e) {
			throw e;
		} finally {
			System.out.println(crawler.toString());
		}
		 
	}

}

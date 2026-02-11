package com.miravalles;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Representa un enlace pinchable de una página visitada o visitar. El enlace puede haber sido
 * visitado ya o no.
 */
@Data
@EqualsAndHashCode(of = { "tipo", "texto" })
public class Enlace {

	String tipo;
	String texto;	

}

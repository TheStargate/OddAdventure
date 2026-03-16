package RogueLikeRemake;

import java.util.Random;

import javax.swing.JOptionPane;

/**
 * 
 * Clase que contiene todos los datos del jugador
 * @author JaumeJH
 */
class Jugador extends Luchador {
	
	private int suerte, monedas, FCE, FCEMax;
	private long exp_requerida, experiencia;
	private boolean nivelSubido;

	private static boolean armorPiesE=false, armorPiernasE=false, armorPechoE=false, armorCabezaE=false, armorBrazosE=false, armorEspaldaE=false;

	private static Arma arma;
	private static Armadura armorPies, armorPiernas, armorPecho, armorCabeza, armorBrazos, armorEspalda;
	private static final Random aleatorio=new Random();

	Jugador() {
		
		super(null, 0, 20, 2, 0, 10, 5, 0);
		FCEMax=5;
		FCE=FCEMax;
		suerte=0;
		exp_requerida=10;
		monedas=100;
		nivelSubido=false;

	}
	
	int getFCE() {
		
		return FCE;
		
	}
	
	int getFCEMax() {
		
		return FCEMax;
		
	}
	
	int getSuerte() {
		
		return suerte;
		
	}
	
	long getExp() {
		
		return experiencia;
		
	}
	
	long getExpRequerida() {
		
		return exp_requerida;
		
	}
	
	int getMonedas() {
		
		return monedas;
		
	}
	
	void obtenerMonedas(int monedas) {
		
		this.monedas+=monedas;
		
	}
	
	void comprarObjeto(int precio) {
		
		this.monedas-=precio;
		
	}
	
	Arma getArma() {
		
		return arma;
		
	}
	
	void setArma(Arma a) {
		
		arma=a;
		
	}
	
	Armadura getArmadura(int parteCuerpo) {
		
		if(parteCuerpo==Armadura.PIES&&armorPiesE) {
			
			return armorPies;
			
		} else if(parteCuerpo==Armadura.PIERNAS&&armorPiernasE) {
			
			return armorPiernas;
			
		} else if(parteCuerpo==Armadura.PECHO&&armorPechoE) {
			
			return armorPecho;
			
		} else if(parteCuerpo==Armadura.CABEZA&&armorCabezaE) {
			
			return armorCabeza;
			
		} else if(parteCuerpo==Armadura.BRAZOS&&armorBrazosE) {
			
			return armorBrazos;
			
		} else if (parteCuerpo==Armadura.ESPALDA&&armorEspaldaE) {
			
			return armorEspalda;
			
		} else {
			
			return null;
			
		}
		
	}
	
	Armadura[] getArmaduras() {
		
		int contador=0, contador2=0;
		
		if(armorPiesE) {
			
			contador++;
			
		}
		
		if(armorPiernasE) {
			
			contador++;
			
		} 
		
		if(armorPechoE) {
			
			contador++;
			
		} 
		
		if(armorCabezaE) {
			
			contador++;
			
		} 
		
		if(armorBrazosE) {
			
			contador++;
			
		} 
		
		if(armorEspaldaE) {
			
			contador++;
			
		}
		
		Armadura[] armaduras=new Armadura[contador];

		if(armorPiesE) {
			
			armaduras[contador2]=armorPies;
			contador2++;
			
		}
		
		if(armorPiernasE) {
			
			armaduras[contador2]=armorPiernas;
			contador2++;
			
		} 
		
		if(armorPechoE) {
			
			armaduras[contador2]=armorPecho;
			contador2++;
			
		} 
		
		if(armorCabezaE) {
			
			armaduras[contador2]=armorCabeza;
			contador2++;
						
		} 
		
		if(armorBrazosE) {
			
			armaduras[contador2]=armorBrazos;
			contador2++;
						
		} 
		
		if(armorEspaldaE) {
			
			armaduras[contador2]=armorEspalda;
			contador2++;
						
		}
		
		return armaduras;
		
	}
	
	void setArmadura(Armadura a) {
		
		if(a.getZonaC()==Armadura.PIES) {

			armorPies=a;
			armorPiesE=true;
			
		} else if(a.getZonaC()==Armadura.PIERNAS) {
			
			armorPiernas=a;
			armorPiernasE=true;

		} else if(a.getZonaC()==Armadura.PECHO) {
			
			armorPecho=a;
			armorPechoE=true;

		} else if(a.getZonaC()==Armadura.CABEZA) {
			
			armorCabeza=a;
			armorCabezaE=true;

		} else if(a.getZonaC()==Armadura.BRAZOS) {
			
			armorBrazos=a;
			armorBrazosE=true;

		} else {
			
			armorEspalda=a;
			armorEspaldaE=true;

		}
				
	}
	
	void quitarArmadura(int zonaC) {
		
		if(zonaC==Armadura.PIES) {

			armorPies=null;
			armorPiesE=false;
			
		} else if(zonaC==Armadura.PIERNAS) {
			
			armorPiernas=null;
			armorPiernasE=false;

		} else if(zonaC==Armadura.PECHO) {
			
			armorPecho=null;
			armorPechoE=false;

		} else if(zonaC==Armadura.CABEZA) {
			
			armorCabeza=null;
			armorCabezaE=false;

		} else if(zonaC==Armadura.BRAZOS) {
			
			armorBrazos=null;
			armorBrazosE=false;

		} else {
			
			armorEspalda=null;
			armorEspaldaE=false;

		}
				
	}
	
	void reducirFCE(int i) {
		
		FCE-=i;
		
	}
	
	void recuperarFCE() {
		
		if (FCE<FCEMax) FCE++;

	}
	
	void obtenerExp(long exp, int cantidadE) {
		
		experiencia+=exp;
		
		while(experiencia>=exp_requerida) {
			
			nivelSubido=true;
			subirNivel(cantidadE);
			
		}
				
	}
	
	boolean nivelSubido() {
		
		if(nivelSubido) {
			
			nivelSubido=false;
			return true;
			
		} else return false;
		
	}
	
	void subirNivel(int cantidadE) {
		
		super.subirNivel();
		if((getNivel() % 2)==0) suerte++; //Esto detecta si la resta de la división del nivel entre 2 da 0
		FCEMax*=1.2;
		
		experiencia-=exp_requerida;
		exp_requerida=(long)Math.round(exp_requerida*1.4);
		
		if(cantidadE>0&&super.getNivel()>=5) dificultad+=cantidadE/((suerte+1)/(aleatorio.nextDouble() * (super.getNivel() * 1.4) + 1) + 1);
		else nivelSubido=false;
		
	}
	
	void subirZona() {
		
		super.subirZonaJ();
		setNombre(super.getNombre().substring(0, super.getNombre().length()));
		
	}
	
	static void resetear() {
		
		armorPiesE=false;
		armorPiernasE=false;
		armorPechoE=false;
		armorCabezaE=false;
		armorBrazosE=false;
		armorEspaldaE=false;
		
		arma=null;
		
		armorPies=null;
		armorPiernas=null;
		armorPecho=null;
		armorCabeza=null;
		armorBrazos=null;
		armorEspalda=null;

	}
	
	void restaurarDatos(String[] datos) {
		
		try {
			
			setNombre(datos[0]);
			for(int i=1; i<Integer.parseInt(datos[3]); i++) {
				
				obtenerExp(getExpRequerida(), 0);
				
			}
			
			curar(Integer.parseInt(datos[1])-getVidaMax());
			obtenerExp(Long.parseLong(datos[4]), 0);
			obtenerMonedas(Integer.parseInt(datos[5])-100);
			
			FCE=Integer.parseInt(datos[2]);

		} catch(Exception e) {
			
	    	JOptionPane.showMessageDialog(null, "No se han podido restaurar los datos correctamente, revise el archivo de guardado", "", JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
	    	System.exit(0);

		}
		
	}
	
	void restaurarDatos2(String[] datos) {
		
		try {
								
			curar(getVidaMax()-getVida());
			curar(Integer.parseInt(datos[1])-getVidaMax());
			
		} catch(Exception e) {
			
	    	JOptionPane.showMessageDialog(null, "No se han podido restaurar los datos correctamente, revise el archivo de guardado", "", JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
	    	System.exit(0);

		}
		
	}
	
}
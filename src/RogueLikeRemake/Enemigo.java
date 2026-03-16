package RogueLikeRemake;

import java.util.ArrayList;
import java.util.Random;

/**
 * 
 * Clase utilizada para crear enemigos
 * @author JaumeJH
 */
class Enemigo extends Luchador {
	
	private int dropExp, dropMonedas, rareza, zona;
	private boolean dropeaItem;
	
	private static int Id=0;
	
	private static final Random aleatorio=new Random();
	
	/**
	 * 
	 * @param dropExp cantidad de experiencia que da el enemigo al morir
	 * @param dropMonedas cantidad por defecto de monedas que da el enemigo al morir
	 * @param dropItem indica si el enemigo da un item al morir
	 * @param rareza rareza del enemigo, sirve para indicar su poder
	 */
	Enemigo(String nom, int gen, int vidaMax, int danyo, int def, int vel, int crit, int dropExp, int dropMonedas, boolean dropItem, int rareza, int zona) {
		
		super(nom, gen, vidaMax, danyo, def, vel, crit, Id);
		
		this.dropExp=dropExp;
		this.dropMonedas=dropMonedas;
		this.rareza=rareza;
		dropeaItem=dropItem;
		this.zona=zona;
		Id++;
		
	}
	
	int getZona() {
		
		return zona;
		
	}
	
	int getDropExp() {
		
		return dropExp;
		
	}
	
	int getDropMonedas() {
		
		return dropMonedas+(dropMonedas*(aleatorio.nextInt(41)-20))/100;
		
	}
	
	boolean getDropeaItem() {
		
		return dropeaItem;
		
	}
	
	int getRareza() {
		
		return rareza;
		
	}
	
	void subirNivel() {
		
		super.subirNivel();
		dropExp*=1.2;
		
	}
	
	void subirZona(int zNueva) {
		
		super.subirZona();
		dropExp*=3;
		dropExp+=1000*Math.pow(1.2, zNueva);
		dropMonedas*=3;
		dropMonedas+=1000*Math.pow(1.2, zNueva);
		if(rareza>0&&!super.getNombre().contains("Mímico")&&!super.getNombre().contains("Puerta")) rareza--;
		
	}
	
	static void resetear() {
		
		Id=0;
		
	}
	
}
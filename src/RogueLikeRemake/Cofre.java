package RogueLikeRemake;

import java.util.ArrayList;
import java.util.Random;

/**
 * 
 * Clase utilizada para crear cofres
 * @author JaumeJH
 */
public class Cofre {
	
	private String nombre;
	private int rareza;
	
	private static Random aleatorio=new Random();
	private static int rarezaSiguiente=0;
	static int monedas, arma, armadura, consumible, cantidadConsumible;
	
	Cofre(String nom) {
		
		nombre=nom;
		rareza=rarezaSiguiente;
		rarezaSiguiente++;
		
	}
	
	String getNombre() {
		
		return nombre;
		
	}
	
	int getRareza() {
		
		return rareza;
		
	}
	
	/**
	 * Genera todo el loot del cofre
	 * @param armas debe recibir la ArrayList de todas las armas del juego
	 * @param armaduras debe recibir la ArrayList de todas las armaduras del juego
	 * @param consumibles debe recibir la ArrayList de todos los consumibles del juego
	 */
	void abrir(ArrayList<Arma> armas, ArrayList<Armadura> armaduras, ArrayList<Consumible> consumibles, int suerteJ, int zona) {
					
		int bonusArma=0, bonusArmadura=0, bonusConsumible=0, bonusZ;
		
		arma=aleatorio.nextInt(armas.size());
		armadura=aleatorio.nextInt(armaduras.size());
		consumible=aleatorio.nextInt(consumibles.size());
		cantidadConsumible=aleatorio.nextInt(5)+1;

		while(aleatorio.nextInt(10+(suerteJ/2))>=10) bonusArma++;
		while(aleatorio.nextInt(10+(suerteJ/2))>=10) bonusArmadura++;
		while(aleatorio.nextInt(10+(suerteJ/2))>=10) bonusConsumible++;

		while(rareza+bonusArma>Item.GUCCI) bonusArma--;
		while(rareza+bonusArmadura>Item.GUCCI) bonusArmadura--;
		while(rareza+bonusConsumible>Item.GUCCI) bonusConsumible--;
		
		bonusZ=(int) Math.pow(zona, 3)*3;
		if(bonusZ==0) bonusZ=1;
		
		if(rareza==Item.COMUN) {
			
			monedas=(aleatorio.nextInt(100)+51)*bonusZ;
			while(armas.get(arma).getRareza()!=Item.COMUN+bonusArma||armas.get(arma).getZonaI()>zona) arma=aleatorio.nextInt(armas.size());
			while(armaduras.get(armadura).getRareza()!=Item.COMUN+bonusArmadura||armaduras.get(armadura).getZonaI()>zona) armadura=aleatorio.nextInt(armaduras.size());
			while(consumibles.get(consumible).getRareza()!=Item.COMUN+bonusConsumible||consumibles.get(consumible).getZonaI()>zona) consumible=aleatorio.nextInt(consumibles.size());
			
			
		} else if(rareza==Item.POCO_COMUN) {
			
			monedas=aleatorio.nextInt(200)+101*bonusZ;
			while(armas.get(arma).getRareza()!=Item.POCO_COMUN+bonusArma||armas.get(arma).getZonaI()>zona) arma=aleatorio.nextInt(armas.size());
			while(armaduras.get(armadura).getRareza()!=Item.POCO_COMUN+bonusArmadura||armaduras.get(armadura).getZonaI()>zona) armadura=aleatorio.nextInt(armaduras.size());
			while(consumibles.get(consumible).getRareza()!=Item.POCO_COMUN+bonusConsumible||consumibles.get(consumible).getZonaI()>zona) consumible=aleatorio.nextInt(consumibles.size());
			
		} else if(rareza==Item.RARO) {
			
			monedas=aleatorio.nextInt(500)+251*bonusZ;
			while(armas.get(arma).getRareza()!=Item.RARO+bonusArma||armas.get(arma).getZonaI()>zona) arma=aleatorio.nextInt(armas.size());
			while(armaduras.get(armadura).getRareza()!=Item.RARO+bonusArmadura||armaduras.get(armadura).getZonaI()>zona) armadura=aleatorio.nextInt(armaduras.size());
			while(consumibles.get(consumible).getRareza()!=Item.RARO+bonusConsumible||consumibles.get(consumible).getZonaI()>zona) consumible=aleatorio.nextInt(consumibles.size());
			
		} else if(rareza==Item.EPICO) {
			
			monedas=aleatorio.nextInt(800)+401*bonusZ;
			while(armas.get(arma).getRareza()!=Item.EPICO+bonusArma||armas.get(arma).getZonaI()>zona) arma=aleatorio.nextInt(armas.size());
			while(armaduras.get(armadura).getRareza()!=Item.EPICO+bonusArmadura||armaduras.get(armadura).getZonaI()>zona) armadura=aleatorio.nextInt(armaduras.size());
			while(consumibles.get(consumible).getRareza()!=Item.EPICO+bonusConsumible||consumibles.get(consumible).getZonaI()>zona) consumible=aleatorio.nextInt(consumibles.size());
			
		} else if(rareza==Item.LEGENDARIO) {
			
			monedas=aleatorio.nextInt(1200)+601*bonusZ;
			while(armas.get(arma).getRareza()!=Item.LEGENDARIO+bonusArma||armas.get(arma).getZonaI()>zona) arma=aleatorio.nextInt(armas.size());
			while(armaduras.get(armadura).getRareza()!=Item.LEGENDARIO+bonusArmadura||armaduras.get(armadura).getZonaI()>zona) armadura=aleatorio.nextInt(armaduras.size());
			while(consumibles.get(consumible).getRareza()!=Item.LEGENDARIO+bonusConsumible||consumibles.get(consumible).getZonaI()>zona) consumible=aleatorio.nextInt(consumibles.size());
			
		} else if(rareza==Item.MISTICO) {
			
			monedas=aleatorio.nextInt(1500)+751*bonusZ;
			while(armas.get(arma).getRareza()!=Item.MISTICO+bonusArma||armas.get(arma).getZonaI()>zona) arma=aleatorio.nextInt(armas.size());
			while(armaduras.get(armadura).getRareza()!=Item.MISTICO+bonusArmadura||armaduras.get(armadura).getZonaI()>zona) armadura=aleatorio.nextInt(armaduras.size());
			while(consumibles.get(consumible).getRareza()!=Item.MISTICO+bonusConsumible||consumibles.get(consumible).getZonaI()>zona) consumible=aleatorio.nextInt(consumibles.size());
			
		} else if(rareza==Item.DEMONIACO) {
			
			monedas=aleatorio.nextInt(2000)+1001*bonusZ;
			while(armas.get(arma).getRareza()!=Item.DEMONIACO+bonusArma||armas.get(arma).getZonaI()>zona) arma=aleatorio.nextInt(armas.size());
			while(armaduras.get(armadura).getRareza()!=Item.DEMONIACO+bonusArmadura||armaduras.get(armadura).getZonaI()>zona) armadura=aleatorio.nextInt(armaduras.size());
			while(consumibles.get(consumible).getRareza()!=Item.DEMONIACO+bonusConsumible||consumibles.get(consumible).getZonaI()>zona) consumible=aleatorio.nextInt(consumibles.size());
			
		} else {
			
			monedas=aleatorio.nextInt(3000)+1501*bonusZ;
			while(armas.get(arma).getRareza()!=Item.GUCCI||armas.get(arma).getZonaI()>zona) arma=aleatorio.nextInt(armas.size());
			while(armaduras.get(armadura).getRareza()!=Item.GUCCI||armaduras.get(armadura).getZonaI()>zona) armadura=aleatorio.nextInt(armaduras.size());
			while(consumibles.get(consumible).getRareza()!=Item.GUCCI||consumibles.get(consumible).getZonaI()>zona) consumible=aleatorio.nextInt(consumibles.size());
			
		}
		
		if(zona>0) monedas+=1000*Math.pow(1.2, Math.pow(zona, 2));
		
	}
	
	static void resetear() {
		
		rarezaSiguiente=0;
		
	}
	
}

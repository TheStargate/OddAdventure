package RogueLikeRemake;

/**
 * 
 * Clase utilizada para crear objetos que el jugador pueda equiparse
 * @author JaumeJH
 */
public class Equipable extends Item{
	
	private int danyo, defensa, velocidad, critico;
	private String info;
	
	/**
	 * 
	 * @param danyo cantidad de daño que otorga el arma
	 * @param def cantidad de defensa que otorga el arma
	 * @param vel cantidad de velocidad que otorga el arma
	 * @param crit cantidad de probabilidad de crítico que otorga el arma
	 */
	Equipable(String nom, String desc, int rar, int precio, int danyo, int def, int vel, int crit, int tipo, int zona, int Id) {
		
		super(nom, desc, rar, precio, tipo, zona, Id);
		this.danyo=danyo;
		defensa=def;
		velocidad=vel;
		critico=crit;
		
		setInfo();
		
	}
	
	int getDanyo() {
		
		return danyo;
		
	}
	
	int getDefensa() {
		
		return defensa;
		
	}
	
	int getVelocidad() {
		
		return velocidad;
		
	}
	
	int getCritico() {
		
		return critico;
		
	}
	
	String getInfo() {
		
		return info;
		
	}
	
	void setInfo() {
		
		if(danyo>=0) info=("+" + danyo + " daño");
		else info=(danyo + " daño");
		
		if(defensa>=0) info=(info + "\n+" + defensa + " defensa");
		else info=(info + "\n" + defensa + " defensa");
		
		if(velocidad>=0) info=(info + "\n+" + velocidad + " velocidad");
		else info=(info + "\n" + velocidad + " velocidad");
		
		if(critico>=0) info=(info + "\n+" + critico + "% crítico");
		else info=(info + "\n" + critico + "% crítico");
		
	}
	
	void subirZona(int zNueva) {
		
		super.subirZona(zNueva);
		
		danyo*=3;
		defensa*=2;
		velocidad*=2;
		critico*=1.5;
		
		setInfo();

	}
	
}
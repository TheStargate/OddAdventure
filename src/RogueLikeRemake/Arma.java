package RogueLikeRemake;

/**
 * 
 * Clase utilizada para crear armas
 * @author JaumeJH
 */
public class Arma extends Equipable {
		
	private static int Id;
	
	Arma(String nom, String desc, int rar, int precio, int danyo, int def, int vel, int crit, int zona) {
		
		super(nom, desc, rar, precio, danyo, def, vel, crit, Item.ARMA, zona, Id);
		Id++;

	}
	
	Arma(String nom, String desc, int rar, int precio, int danyo, int def, int vel, int crit, int zona, int Id) {
		
		super(nom, desc, rar, precio, danyo, def, vel, crit, Item.ARMA, zona, Id);

	}
	
	static void resetear() {
		
		Id=0;
		
	}
	
}
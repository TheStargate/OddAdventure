package RogueLikeRemake;

/**
 * 
 * Clase utilizada para crear armaduras
 * @author JaumeJH
 */
public class Armadura extends Equipable {

	private int zonaCuerpo;
	
	private static int Id;
	static final int PIES=0, PIERNAS=1, PECHO=2, CABEZA=3, BRAZOS=4, ESPALDA=5;

	Armadura(String nom, String desc, int rar, int precio, int def, int danyo, int vel, int crit, int zonaC, int zona) {
		
		super(nom, desc, rar, precio, danyo, def, vel, crit, Item.ARMADURA, zona, Id);
		zonaCuerpo=zonaC;
		Id++;

	}
	
	Armadura(String nom, String desc, int rar, int precio, int def, int danyo, int vel, int crit, int zonaC, int zona, int Id) {
		
		super(nom, desc, rar, precio, danyo, def, vel, crit, Item.ARMADURA, zona, Id);
		zonaCuerpo=zonaC;

	}
	
	int getZonaC() {
		
		return zonaCuerpo;
		
	}
	
	static void resetear() {
		
		Id=0;
		
	}
	
}
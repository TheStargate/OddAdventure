package RogueLikeRemake;

import java.awt.Color;
import java.util.Random;

/**
 * 
 * Clase utilizada como base para crear los diferentes tipos de objetos del juego
 * @author JaumeJH
 */
abstract class Item {
	
	private static Random aleatorio=new Random();
	
	private int rareza, precio, tipo, Id, zona;
	private String nombre, descripcion;
	private final int zonaI;
	
	static final Color[] coloresR=new Color[8];
	
	static final int COMUN=0, POCO_COMUN=1, RARO=2, EPICO=3, LEGENDARIO=4, MISTICO=5, DEMONIACO=6, GUCCI=7;
	static final int ARMA=0, ARMADURA=1, CONSUMIBLE=2;
		
	/**
	 * 
	 * @param nom nombre del item
	 * @param desc descripción del item
	 * @param rar rareza del item
	 * @param precio precio por defecto del item
	 * @param tipo tipo de item
	 * @param Id posicion en la ArrayList que tiene el item
	 */
	Item(String nom, String desc, int rar, int precio, int tipo, int zona, int Id) {
		
		nombre=nom;
		descripcion=desc;
		rareza=rar;
		this.precio=precio;
		this.tipo=tipo;
		this.Id=Id;
		this.zona=zona;
		zonaI=zona;
		
	}
	
	/**
	 * 
	 * Genera un color distintivo para cada rareza
	 */
	static void generarColor() {
		
		coloresR[0]=Color.darkGray;
		coloresR[1]=new Color(0,100,0);
		coloresR[2]=Color.blue;
		coloresR[3]=Color.magenta;
		coloresR[4]=new Color(255,140,0);
		coloresR[5]=new Color(231,84,128);
		coloresR[6]=new Color(139,0,0);
		coloresR[7]=new Color(150,75,0);
						
	}
	
	/**
	 * 
	 * Devuelve un nivel de rareza aleatorio (cuanto mayor sea la rareza, menos probabilidades de que toque)
	 */
	static int generarRareza(int bonus, int zona) {
		
		int rareza=aleatorio.nextInt(100);
		
		if(rareza<50) rareza=Item.COMUN;
		else if(rareza<70) rareza=Item.POCO_COMUN;
		else if(rareza<82) rareza=Item.RARO;
		else if(rareza<90) rareza=Item.EPICO;
		else if(rareza<94) rareza=Item.LEGENDARIO;
		else if(rareza<97) rareza=Item.MISTICO;
		else if(rareza<99) rareza=Item.DEMONIACO;
		else rareza=Item.GUCCI;
		
		bonus-=zona*20;
		if(bonus<0) bonus=0;
		
		while(aleatorio.nextInt(10+(bonus/2))>=10&&rareza<Item.GUCCI) rareza++;
		
		return rareza;
						
	}
	
	String getNombre() {
		
		return nombre;
		
	}
	
	String getDesc() {
		
		return "\"" + descripcion + "\"";
		
	}
	
	String getDescSimple() {
		
		return descripcion;
		
	}
	
	int getPrecio() {
		
		return precio;
		
	}
	
	int getTipo() {
		
		return tipo;
		
	}
	
	int getId() {
		
		return Id;
		
	}
	
	int getRareza() {
		
		return rareza;
		
	}
	
	int getZonaI() {
		
		return zonaI;
		
	}
	
	int getZona() {
		
		return zona;
		
	}
	
	void setZona(int z) {
		
		zona=z;
		
	}
	
	void subirZona(int zNueva) {
		
		if(zNueva>zona) {
			
			nombre=nombre + "+";
			zona++;
			
		}
		
		precio*=3;
		precio+=1000*Math.pow(1.2, zNueva);
		
	}
	
}
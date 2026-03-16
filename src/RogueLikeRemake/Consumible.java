package RogueLikeRemake;

import java.util.Random;

import javax.swing.JLabel;

/**
 * 
 * Clase utilizada para crear objetos consumibles
 * @author JaumeJH
 */
public class Consumible extends Item {

	private int curacion, cantidad, stock, turnosMax, turnosH;
	private boolean prolongado, revive;
	private static int Id;
	
	private static final Random aleatorio=new Random();
	
	/**
	 * 
	 * @param curacion cantidad de vida que cura el consumible
	 */
	Consumible(String nom, String desc, int rar, int precio, int curacion, boolean prolongado, boolean revive, int turnos, int zona) {
		
		super(nom, desc, rar, precio, Item.CONSUMIBLE, zona, Id);
		this.curacion=curacion;
		cantidad=0;
		this.prolongado=prolongado;
		this.revive=revive;
		turnosMax=turnos;
		turnosH=0;
		Id++;
		
	}
	
	Consumible(String nom, String desc, int rar, int precio, int curacion, int cantidad, boolean prolongado, boolean revive, int turnos, int zona, int Id) {
		
		super(nom, desc, rar, precio, Item.CONSUMIBLE, zona, Id);
		this.curacion=curacion;
		this.cantidad=cantidad;
		this.prolongado=prolongado;
		this.revive=revive;
		turnosMax=turnos;
		turnosH=0;


	}
	
	void aumentarUnidad() {
		
		cantidad++;
		
	}
		
	int consumir() {
		
		cantidad--;
		
		if(revive) return 0;
		else return curacion;
		
	}
	
	boolean getProlongado() {
		
		return prolongado;
		
	}
	
	boolean getRevive() {
		
		return revive;
		
	}
	
	int getTurnos() {
		
		return turnosH;
		
	}
	
	int getCantidad() {
		
		return cantidad;
		
	}
	
	int getCuracion() {
		
		return curacion;
		
	}
	
	int getStock() {
		
		return stock;
		
	}
	
	void setStock() {
		
		stock=10-getRareza()+(aleatorio.nextInt(5)-2);
		
	}
	
	void setTurnosMax() {
		
		turnosH=turnosMax;
		
	}
	
	void restablecerTurnos() {
		
		turnosH=0;
		
	}
	
	void reducirStock() {
		
		stock--;
		
	}
	
	void reducirCantidad() {
		
		cantidad--;
		
	}
	
	void reducirTurnos() {
		
		turnosH--;
		
	}
	
	void subirZona(int zNueva) {
		
		super.subirZona(zNueva);
		curacion*=3;
		
	}
	
	static void resetear() {
		
		Id=0;
		
	}
	
}
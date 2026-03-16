package RogueLikeRemake;

import java.util.ArrayList;
import java.util.Random;

/**
 * 
 * Clase utilizada para generar vendedores y establecer sus comercios
 * @author JaumeJH
 */
public class Vendedor {
	
	private int[] IdObjetos=new int[5];
	private int[] rarezaObjeto=new int[5];
	private boolean[] objetoIlegal;
	
	private int Cobjetos;
	
	private static final Random aleatorio=new Random();
	
	/**
	 * Genera los comercios que ofrece el vendedor
	 * @param objetos debe recibir la ArrayList de todos los objetos del juego
	 */
	void setObjetos(ArrayList<Item> objetos, int suerteJ, int zona) {
		
		objetoIlegal=new boolean[objetos.size()];
		
		for(int i=0;i<objetoIlegal.length;i++) {
			
			objetoIlegal[i]=false;
			
		}
		
		Cobjetos=aleatorio.nextInt(5)+1;
		
		for(int i=0; i<Cobjetos; i++) {
					
			rarezaObjeto[i]=Item.generarRareza(suerteJ, zona);
			
			while(true) {
				
				int objeto=aleatorio.nextInt(objetos.size());
				if(objetoIlegal[objeto]==false&&objetos.get(objeto).getRareza()==rarezaObjeto[i]&&objetos.get(objeto).getZonaI()<=zona) {
					
					objetoIlegal[objeto]=true;
					IdObjetos[i]=objeto;

					break;
					
				}
				
			}
			
		}
		
	}
	
	int getCantidadObjetos() {
		
		return Cobjetos;
		
	}
	
	int getObjeto(int obj) {
		
		return IdObjetos[obj];
		
	}
	
}

package RogueLikeRemake;

import java.util.Random;

import javax.swing.JOptionPane;

/**
 * 
 * Clase utilizada como base para crear los enemigos y el jugador
 * @author JaumeJH
 */
class Luchador {
	
	private int genero, vida, vidaMax, danyo, danyo_ataque, defensa, velocidad, movimientos, prob_critico, nivel, Id;
	private int  vidaMaxT, bonusVida, danyoT, bonusDanyo, defensaT, bonusDefensa, velocidadT, bonusVelocidad;
	private String nombre;
	
	static boolean esquivado, critico;
	static int dificultad, nivelCrit;
	private static final Random aleatorio=new Random();

	/**
	 * 
	 * @param nom nombre del luchador
	 * @param gen genero del luchador
	 * @param vidaMax vida máxima del jugador
	 * @param danyo danyo base del jugador
	 * @param def defensa base del jugador
	 * @param vel velocidad base del jugador
	 */
	Luchador(String nom, int gen, int vidaMax, int danyo, int def, int vel, int crit, int Id) {
		
		nombre=nom;
		genero=gen;
		vidaMaxT=vidaMax;
		this.vidaMax=vidaMax;
		bonusVida=0;
		vida=vidaMax;
		danyoT=danyo;
		this.danyo=danyo;
		bonusDanyo=0;
		defensaT=def;
		defensa=def;
		bonusDefensa=0;
		velocidadT=vel;
		velocidad=vel;
		bonusVelocidad=0;
		movimientos=vel;
		prob_critico=crit;
		nivel=1;
		this.Id=Id;

	}
	
	String getNombre() {
		
		return nombre;
		
	}
	
	int getGenero() {
		
		return genero;
		
	}
	
	int getVida() {
		
		return vida;
		
	}
	
	int getVidaMax() {
		
		return vidaMaxT;
		
	}
	
	int getDanyo() {
		
		return danyoT;
		
	}
	
	int getDanyoAtaque() {
		
		return danyo_ataque;
		
	}
	
	int getDefensa() {
		
		return defensaT;
		
	}
	
	int getVelocidad() {
		
		return velocidadT;
		
	}
	
	int getCritico() {
		
		return prob_critico;
		
	}
	
	int getNivel() {
		
		return nivel;
		
	}
	
	int getMovimientos() {
		
		return movimientos;

	}
	
	int getId() {
		
		return Id;
		
	}
	
	void setNombre(String nom) {
		
		nombre=nom;
		
	}
	
	void setMovimientos(int bonusVel) {
		
		movimientos=velocidadT+bonusVel;

	}
	
	void reducirMovimientos(int velE) {
				
		if(velE>0) movimientos-=velE;
		else movimientos--;
		
	}
	
	/**
	 * Calcula el daño que hace el luchador con su ataque
	 * @param danyo danyo total del luchador
	 * @param bonusVel velocidad añadida al luchadador
	 * @param bonusCrit probabilidad de crítico añadida al luchador
	 * @param defensaE defensa total del enemigo
	 * @param velE velocidad total del enemigo
	 */
	void setDanyo(int danyo, int bonusVel, int bonusCrit, int defensaE, int velE) {
		
		danyo_ataque=Math.round((danyo)/(defensaE/4+1));
		
		int prob_evasionE=velE-velocidad-bonusVel;
		int probCrit=prob_critico+bonusCrit;
		
		nivelCrit=0;
		critico=false;
		esquivado=false;

		if(danyo_ataque==0) {
			
			danyo_ataque++;
			
		}
		
		if(prob_evasionE>=0&&aleatorio.nextInt(100)<=prob_evasionE) {
			
			if(aleatorio.nextBoolean()) {
				
				danyo_ataque=0;
				esquivado=true;
				
			}
			
			else {
				
				while(aleatorio.nextInt(100)<probCrit&&probCrit>100) {
					
					danyo_ataque++;
					danyo_ataque*=1.5;
					nivelCrit++;
					probCrit-=100;
					
				}
				
				if(aleatorio.nextInt(100)<probCrit) {
					
					danyo_ataque*=2;
					nivelCrit++;
					probCrit-=100;
					
					critico=true;
					
				}
				
			}
			
		} else {
			
			while(aleatorio.nextInt(100)<probCrit&&probCrit>100) {
				
				danyo_ataque++;
				danyo_ataque*=1.5;
				nivelCrit++;
				probCrit-=100;
				
			}
			
			if(aleatorio.nextInt(100)<probCrit) {
				
				danyo_ataque*=2;
				nivelCrit++;
				probCrit-=100;
				
				critico=true;
				
			}
			
		}
		
	}
	
	void setDanyos(int ataqueE) {
		
		vida-=ataqueE;
		
	}
	
	
	void recuperar() {
		
		danyoT=danyo+bonusDanyo;
		defensaT=defensa+bonusDefensa;
		velocidadT=velocidad+bonusVelocidad;
		
		vidaMaxT=vidaMax+bonusVida;
		vida=vidaMaxT;
		
	}
	
	void curar(int curacion) {
		
		vida+=curacion;
		
		if(vida>vidaMaxT) {
			
			vida-=vida-vidaMaxT;
			
		}
		
	}
	
	/**
	 * 
	 * Sube de nivel al luchador y mejora sus estadísticas
	 */
	void subirNivel() {
		
		nivel++;
		
		bonusVida+=nivel;
		bonusDanyo+=Math.round(nivel/2);
		defensa+=Math.round(nivel/4);
		velocidad+=nivel;
	
		recuperar();
				
	}
	
	void subirZona() {
		
		vidaMax*=2;
		danyo*=2;
		defensa*=1.2;
		velocidad*=1.2;
		prob_critico*=1.5;
		setNombre(nombre + "+");
		
		recuperar();
				
	}
	
	void subirZonaJ() {
		
		vidaMax*=4;
		danyo*=3;
		defensa*=1.5;
		velocidad*=1.5;
		prob_critico*=2;
		
		recuperar();
		
	}
	
}
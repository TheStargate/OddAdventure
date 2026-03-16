package RogueLikeRemake;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
/**
 * Clase main
 * @author JaumeJH
 * @version 0.18.0
 */

public class Juego {
	
	public static MarcoJuego marco;
	public static int res, pantallaCompleta;
	
	/**
	 * 
	 * Método main
	 */
	public static void main(String[] args) {
		
		
		String estilo="";
		pantallaCompleta=JOptionPane.showConfirmDialog(null, "¿Quieres jugar en pantalla completa?", "", JOptionPane.YES_NO_OPTION);
				
		if(pantallaCompleta==1) {
			
			res=Integer.parseInt(JOptionPane.showInputDialog(null, "Introduce la resolución a la que quieres jugar (Recomendado: " + Toolkit.getDefaultToolkit().getScreenSize().height/2 + ")"));
			
		} else if(pantallaCompleta==-1) System.exit(0);
		  
		marco=new MarcoJuego(res, pantallaCompleta, true, null);
		
	}
	
	/**
	 * 
	 * Método ejecutado cuando muere el jugador que resetea todos los datos del juego
	 */
	static void muerto() {
		
		int muerte=JOptionPane.showConfirmDialog(marco, "¿Quieres seguir jugando?", "", JOptionPane.YES_NO_OPTION);
		
		if(muerte==0) {
			
			String ruta=marco.rutaGuardado;
			marco.dispose();
			
			Arma.resetear();
			Armadura.resetear();
			Cofre.resetear();
			Consumible.resetear();
			Jugador.resetear();
			Enemigo.resetear();
			Luchador.dificultad=0;
			
			marco=new MarcoJuego(res, pantallaCompleta, false, ruta);
			
		} else System.exit(0);
				
	}

}

/**
 * 
 * Clase principal que contiene casi todos los datos del programa.
 * @author JaumeJH
 */
class MarcoJuego extends JFrame {
	
	private Toolkit herramientas;
	private Dimension resolucion;
	private double relacionAspecto;
	private int anchura, altura;
		
	private LaminaMenu laminaM;
	private LaminaNombre laminaN;
	private LaminaJuego laminaJ;
	
	private Font fuentePequenyita, fuentePequenya, fuenteMediana, fuenteGrande, fuenteNegra;
	
	private Color colorPrincipal=Color.LIGHT_GRAY;
	
	private boolean jugando, primeraPartida;
	
	public  String rutaGuardado, rutaArchivo;
	
	private Timer temporizador, detectorCanciones;
	
	private boolean muteado=true;
	private FloatControl volumen, volumen2;
	private Clip clip, clip2;
	
	private Jugador jugador;
	
	private Random aleatorio=new Random();
	
	private static int r, cargarPartida;
	
	private static FileReader lector;
	public static String[] datos=new String[6];
	public static String[] datos2=new String[7];
	public static String[] datos3=new String[7];
	
	/**
	 * Marco principal en el que se muestra toda la interfaz gráfica del juego
	 * @param res resolución introducida por el usuario
	 * @param pCompleta indica si el usuario quiere jugar en pantalla completa
	 * @param primera indica si es la primera partida que se juega desde que se ha abierto el juego
	 * @param ruta indica la ruta de guardado de los objetos
	 */
	public MarcoJuego(int res, int pCompleta, boolean primera, String ruta) {
				
		r=0;
		cargarPartida=-1;
		
		primeraPartida=primera;
		rutaGuardado=ruta;
		
 		herramientas=Toolkit.getDefaultToolkit();
		resolucion=herramientas.getScreenSize();
			
        try {
        	
			clip = AudioSystem.getClip();
			clip2 = AudioSystem.getClip();
			
			URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Golpeado.wav");
			AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
			clip2.open(audioIn);
			clip2.start();
			
			volumen2 = (FloatControl) clip2.getControl(FloatControl.Type.MASTER_GAIN);
			volumen2.setValue(-80.0f);
			
		} catch (LineUnavailableException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		} catch (MalformedURLException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		} catch (UnsupportedAudioFileException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		} catch (IOException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
        
		if(pCompleta==0) {
			
			anchura=resolucion.width;
			altura=resolucion.height;
			
			setExtendedState(JFrame.MAXIMIZED_BOTH); 
			setUndecorated(true);
			
		} else {
			
			relacionAspecto=(double)Math.round((double)resolucion.width / (double)resolucion.height * 1000000.0) / 1000000.0;
			
			altura=res;
			anchura=(int) Math.round(altura * relacionAspecto);
			
			setBounds(resolucion.width/2-anchura/2,resolucion.height/2-altura/2,anchura,altura);

		}
		
		fuentePequenyita=new Font("Default", Font.PLAIN, anchura/90);
		fuentePequenya=new Font("Default", Font.PLAIN, anchura/80);
		fuenteMediana=new Font("Default", Font.PLAIN, anchura/60);
		fuenteGrande=new Font("Default", Font.PLAIN, anchura/50);
		fuenteNegra=new Font("Default", Font.BOLD, anchura/40);
		
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
			
			public void windowClosing(WindowEvent e) {
				
				int salir=JOptionPane.showConfirmDialog(MarcoJuego.this, "¿Seguro que quieres salir? (Perderás todos los datos no guardados)", "", JOptionPane.YES_NO_OPTION);
				if(salir==0) System.exit(0);
				
			}
		
		});
		
		setResizable(false);

		setTitle("Odd's Adventure");		
		setIconImage(herramientas.getImage(this.getClass().getResource("/RogueLikeRemake/Imagenes/logo.png")));
		laminaM=new LaminaMenu();
		add(laminaM);
		laminaN=new LaminaNombre();		
		laminaJ=new LaminaJuego();
		
		setVisible(true);

	}
	
	/**
	 * 
	 * Hace visible la laminaNombre
	 */
	public void MostrarLaminaN() {
		
		add(laminaN);
		laminaN.setVisible(true);
		if(cargarPartida==0) laminaN.comienzo();
		
	}
	
	/**
	 * 
	 * Hace visible la laminaJuego
	 */
	public void MostrarLaminaJ() {
		
		add(laminaJ);
		laminaJ.setVisible(true);
		laminaJ.generarTemporizador();
		
	}
	
	/**
	 * 
	 * Lamina que contiene el menú principal del juego
	 */
	private class LaminaMenu extends JPanel {
		
		private JPanel laminaCentral, laminaSur;
		private JLabel texto;
		private JLabel[] creditos;
		private JButton[] botones;
						
		public LaminaMenu() {

			setBackground(colorPrincipal);
			setLayout(new BorderLayout());
			
			texto=new JLabel("Odd's Adventure", JLabel.CENTER);
			texto.setForeground(Color.orange);
			texto.setFont(new Font("Berlin Sans FB", Font.BOLD, anchura/10));
			
			add(texto, BorderLayout.NORTH);
			
			botones=new JButton[4];
			
			botones[0]=new JButton("Jugar");
			botones[1]=new JButton("Activar sonido");
			botones[2]=new JButton("Mostrar créditos");
			botones[3]=new JButton("Salir del juego");
			laminaCentral=new JPanel();
			laminaCentral.setBackground(colorPrincipal);
						
			add(laminaCentral, BorderLayout.CENTER);
			
			for(JButton b:botones) {
				
				laminaCentral.add(b);
				b.addActionListener(new EventoBotones());
				b.setFont(fuenteGrande);
				
			}
			
			creditos=new JLabel[7];

			creditos[0]=new JLabel("Desarrollador - JaumeJH", JLabel.CENTER);
			creditos[1]=new JLabel("Distribuidor - JaumeJH", JLabel.CENTER);
			creditos[2]=new JLabel("Director - JaumeJH", JLabel.CENTER);
			creditos[3]=new JLabel("Productor - JaumeJH", JLabel.CENTER);
			creditos[4]=new JLabel("Programador - JaumeJH", JLabel.CENTER);
			creditos[5]=new JLabel("Creador - JaumeJH", JLabel.CENTER);
			creditos[6]=new JLabel("Diseñador - JaumeJH", JLabel.CENTER);
			
			laminaSur=new JPanel();
			laminaSur.setLayout(new GridLayout(7,0));
			laminaSur.setBackground(colorPrincipal);

			add(laminaSur, BorderLayout.SOUTH);
			
			for(JLabel l:creditos) {
				
				l.setForeground(Color.gray);
				l.setVisible(false);
				l.setFont(fuenteGrande);
				laminaSur.add(l);
				
			}
			
		}
		
		private class EventoBotones implements ActionListener {
			
			private boolean pulsado=false;

			public void actionPerformed(ActionEvent e) {
				
				if (e.getActionCommand()=="Jugar"||e.getActionCommand()=="Seguir jugando") {
					
					setVisible(false);
					clip.stop();

					if(jugando) MostrarLaminaJ();
					else MostrarLaminaN();
					
					botones[0].setText("Seguir jugando");
					
				}
				
				else if(e.getActionCommand()=="Activar sonido"||e.getActionCommand()=="Desactivar sonido") {
											
					if(!muteado) {
						
						botones[1].setText("Activar sonido");
						muteado=true;
						
						volumen.setValue(-80.0f);
						volumen2.setValue(-80.0f);
						
					} else {
						
						botones[1].setText("Desactivar sonido");
						muteado=false;

						volumen.setValue(0.0f);
						volumen2.setValue(0.0f);
						
					}
										
				}
				
				else if(e.getActionCommand()=="Mostrar créditos"||e.getActionCommand()=="Ocultar créditos") {
										
					if(pulsado) {
						
						botones[2].setText("Mostrar créditos");
						pulsado=false;
						
					} else {
						
						botones[2].setText("Ocultar créditos");
						pulsado=true;
						
					}
					
					for(JLabel l:creditos) l.setVisible(pulsado?true:false);
					
				} 
				
				else {
					
					int salir=JOptionPane.showConfirmDialog(MarcoJuego.this, "¿Seguro que quieres salir? (Perderás todos los datos no guardados)", "", JOptionPane.YES_NO_OPTION);
					if(salir==0) System.exit(0);
					
				}
				
			}
			
		}
		
	}
	
	/**
	 * 
	 * Lamina que se usa para introducir un nombre al jugador
	 */
	private class LaminaNombre extends JPanel {
		
		private JLabel textoNombre, textoImpar;
		private JTextField nombre;
		private JButton aceptar, botonMenu;
		
		private JPanel laminaCentralN, laminaCentralJ;
		
		public LaminaNombre() {
			
			setLayout(new BorderLayout());
			setBackground(colorPrincipal);
			
			botonMenu=new JButton("Abrir menú");
			botonMenu.setFont(fuenteMediana);

			botonMenu.addActionListener(new ActionListener() {

				public void actionPerformed(ActionEvent e) {
										
					laminaM.setVisible(true);
					setVisible(false);
					
					try {

						URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Menu.wav");
						AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
						clip.close();
				        clip.open(audioIn);
				        clip.start();
				        
					} catch (UnsupportedAudioFileException e1) {
						e1.printStackTrace();
					} catch (IOException e2) {
						e2.printStackTrace();
					} catch (LineUnavailableException e3) {
						e3.printStackTrace();
					}
					
				}
				
			});
			
			add(botonMenu, BorderLayout.NORTH);
						
			laminaCentralN=new JPanel();
			laminaCentralN.setBackground(colorPrincipal);
			
			add(laminaCentralN, BorderLayout.CENTER);
			
			textoNombre=new JLabel("Introduce tu nombre:", JLabel.CENTER);
			textoNombre.setFont(fuenteGrande);
			
			laminaCentralN.add(textoNombre);
			
			nombre=new JTextField(20);
			nombre.setFont(fuenteGrande);
			laminaCentralN.add(nombre);
			
			aceptar=new JButton("Aceptar");

			laminaCentralN.add(aceptar);
			aceptar.addActionListener(new ActionListener() {
				
				public void actionPerformed(ActionEvent e) {
					
					comienzo();
				
				}
			
			});
			
			aceptar.setFont(fuenteGrande);
			
			laminaCentralJ=new JPanel();
			laminaCentralJ.setBackground(colorPrincipal);
						
		}
		
		private void comienzo() {
			
			laminaCentralN.setVisible(false);
			
			if(nombre.getText().contentEquals("")) nombre.setText("Odd");
			
			if(cargarPartida==0) textoImpar=new JLabel(jugador.getNombre() + " continúa su aventura infinita...");
			else {
				
				jugador.setNombre(nombre.getText());
				textoImpar=new JLabel(jugador.getNombre() + " comienza su aventura infinita...");
				
			}
				
			textoImpar.setFont(fuenteNegra);
			textoImpar.setForeground(Color.darkGray);
			laminaCentralJ.add(textoImpar);
			
			add(laminaCentralJ, BorderLayout.CENTER);
			
			botonMenu.setVisible(false);
			
			temporizador=new Timer(2000, new ActionListener() {

				public void actionPerformed(ActionEvent e) {
					
					temporizador.stop();
					
					setVisible(false);
					MostrarLaminaJ();
					jugando=true;
					
				}
				
			});
			
			temporizador.start();
			
		}
		
	}
	
	/**
	 * 
	 * Lamina principal del juego que contiene toda la interfaz que se muestra mientras se juega
	 */
	private class LaminaJuego extends JPanel {
		
		private boolean TurnoJ, guardando=false, informando=false, maldicion=false, caminoPuro=true;
		
		private BufferedImage IEnemigo;
				
		private JButton botonMenu, botonInventario, Atacar, Consumible, Habilidad;
		private JLabel textoEnemigo, textoExp, textoVida, textoFCE;
		private JProgressBar VidaE, VidaJ, Exp, FCE;
		private JTextPane textoCombate;
		
		private JPanel laminaCentral, laminaAcciones, laminaSur, laminaNorte, laminaBotones, contenedor;
		
		private LaminaInventario laminaI;
		private LaminaConsumibles laminaC;
		private LaminaEvento laminaE;
		private LaminaCofre laminaCofre;
		private LaminaVendedor laminaVendedor;
		private LaminaHerrero laminaHerrero;
		private LaminaComprador laminaComprador;
		private LaminaGuardar laminaG;
		private LaminaInformacion laminaInfo;
		private JScrollPane laminaScroll;
		
		private Arma armaJ;
		private Armadura armorPies, armorPiernas, armorPecho, armorCabeza, armorBrazos, armorEspalda;

		private ArrayList<Arma> armas=new ArrayList<Arma>();
		private ArrayList<Armadura> armaduras=new ArrayList<Armadura>();
		private ArrayList<Consumible> consumibles=new ArrayList<Consumible>();
		private ArrayList<Item> objetos=new ArrayList<Item>();
		
		private Cofre[] cofres=new Cofre[8];
		
		private ArrayList<Enemigo> enemigos=new ArrayList<Enemigo>();
		private ArrayList<Enemigo> mimicos=new ArrayList<Enemigo>();

		private ArrayList<JButton> habilidades=new ArrayList<JButton>();

		private int zona=0, habilidadC=1;

		private int evento=-1, COFRE=0, VENDEDOR=1, EVENTO=2, HERRERO=3, COMPRADOR=4;
		
		public LaminaJuego() {

			jugador=new Jugador();
			
			//Armas
			armas.add(new Arma("Palo de madera", "Un simple palo de madera", Item.COMUN, 50, 1, 0, 0, 0, 0));
			
			armas.add(new Arma("Espada de madera", "Un espada hecha con madera refinada, no es muy fiable", Item.COMUN, 100, 2, 0, 0, 0, 0));
			armas.add(new Arma("Hacha de piedra", "Un palo enganchado a una roca algo afilada", Item.COMUN, 180, 4, 0, 0, 0, 0));
			
			armas.add(new Arma("Gladius", "Espada corta que utilizan los gladiadores para luchar", Item.POCO_COMUN, 250, 5, 0, 0, 0, 0));
			armas.add(new Arma("Arco", "Arma a distancia que lanza flechas", Item.POCO_COMUN, 350, 7, 0, 4, 0, 0));
			armas.add(new Arma("Espada de hierro", "Arma básica, pero muy resistente y fiable", Item.POCO_COMUN, 400, 10, 0, -2, 0, 0));
			armas.add(new Arma("Machete", "Arma versatil y afilada muy útil para cualquier situación", Item.POCO_COMUN, 550, 8, 0, 0, 0, 0));
			
			armas.add(new Arma("Mazo de hierro", "Una herramienta difícil de controlar, pero muy potente", Item.RARO, 700, 14, 0, -5, 0, 0));
			armas.add(new Arma("Espada y escudo", "Un equipamiento esencial para cualquier batalla", Item.RARO, 750, 8, 4, -3, 0, 0));
			armas.add(new Arma("Ballesta", "Arma a distancia de alta tecnología que lanza flechas", Item.RARO, 900, 12, 0, 8, 2, 0));
			
			armas.add(new Arma("Kusarigama", "Arma muy versatil y muy peligrosa, es una espécie de latigo con una hoja en forma de guadaña que tiene mucho alcance", Item.EPICO, 1600, 24, 0, 10, 4, 0));
			
			armas.add(new Arma("Escudo con espinas", "Tiene tanto los beneficios de los escudos como de las espadas, pero es muy pesado", Item.LEGENDARIO, 2400, 20, 20, -16, 0, 0));
			armas.add(new Arma("Ballesta explosiva", "Arma a distancia que permite disparar 3 flechas al mismo tiempo, las cuales causan una explosión devastadora", Item.LEGENDARIO, 2700, 30, 0, 14, 5, 0));
		
			armas.add(new Arma("Arkhalis", "Una espada que permite a su portador atacar a la velocidad del sonido", Item.MISTICO, 3400, 20, 0, 40, 5, 0));
			
			armas.add(new Arma("Parca de sangre", "Versión mejorada y mucho más peligrosa de la kusarigama", Item.DEMONIACO, 3900, 42, 0, 12, 8, 0));
			
			armas.add(new Arma("Botella Gucci", "El arma definitiva, capaz de partir cráneos sin problemas", Item.GUCCI, 5000, 50, 20, 10, 15, 0));
			
			armas.add(new Arma("Botella Gucci Primigenia", "Una versión ancestral y espacial de la Botella Gucci. Su existencia era completamente desconocida, pero se puede apreciar el gran poder que otorga a su portador", Item.GUCCI, 12000, 80, 20, 20, 35, 2));

			//Armaduras
			armaduras.add(new Armadura("Sombrero de paja", "Sirve más como estorbo que como armadura", Item.COMUN, 25, 1, 0, 0, 0, Armadura.CABEZA, 0));
			armaduras.add(new Armadura("Ropaje de tela", "Sirve para no tener frío y poco más", Item.COMUN, 25, 1, 0, 0, 0, Armadura.PECHO, 0));
			armaduras.add(new Armadura("Taparrabos", "Sirve para tapar rabos", Item.COMUN, 25, 1, 0, 0, 0, Armadura.PIERNAS, 0));
			armaduras.add(new Armadura("Zapatillas", "Con esto ya no volverás a clavarte piedras y otras cosas en los pies", Item.COMUN, 25, 1, 0, 0, 0, Armadura.PIES, 0));
			
			armaduras.add(new Armadura("Casco de cuero", "No protege mucho, pero ayuda", Item.COMUN, 80, 2, 0, 0, 0, Armadura.CABEZA, 0));
			armaduras.add(new Armadura("Pechera de cuero", "No protege mucho, pero ayuda", Item.COMUN, 80, 2, 0, 0, 0, Armadura.PECHO, 0));
			armaduras.add(new Armadura("Pantalones de cuero", "No protege mucho, pero ayuda", Item.COMUN, 80, 2, 0, 0, 0, Armadura.PIERNAS, 0));
			armaduras.add(new Armadura("Botas de cuero", "No protege mucho, pero ayuda", Item.COMUN, 80, 2, 0, 0, 0, Armadura.PIES, 0));
			
			armaduras.add(new Armadura("Casco de metal", "Un casco básico, pero muy resistente y fiable", Item.POCO_COMUN, 250, 4, 0, -3, 0, Armadura.CABEZA, 0));
			armaduras.add(new Armadura("Pechera de metal", "Una pechera básica, pero muy resistente y fiable", Item.POCO_COMUN, 250, 4, 0, -3, 0, Armadura.PECHO, 0));
			armaduras.add(new Armadura("Perneras de metal", "Unas perneras básicas, pero muy resistentes y fiables", Item.POCO_COMUN, 250, 4, 0, -3, 0, Armadura.PIERNAS, 0));
			armaduras.add(new Armadura("Botas de metal", "Unas botas básicas, pero muy resistentes y fiables", Item.POCO_COMUN, 250, 4, 0, -3, 0, Armadura.PIES, 0));
			armaduras.add(new Armadura("Guanteletes de metal", "Unos guantes básicos, pero muy resistentes y fiables", Item.POCO_COMUN, 300, 3, 3, -3, 0, Armadura.BRAZOS, 0));
			
			armaduras.add(new Armadura("Casco de huesos", "Un casco hecho de huesos con un aspecto escalofriante", Item.RARO, 600, 5, 1, 0, 1, Armadura.CABEZA, 0));
			armaduras.add(new Armadura("Pechera de huesos", "Una pechera hecha de huesos con un aspecto escalofriante", Item.RARO, 600, 5, 1, 0, 1, Armadura.PECHO, 0));
			armaduras.add(new Armadura("Perneras de huesos", "Unas perneras hechas de huesos con un aspecto escalofriante", Item.RARO, 600, 5, 1, 0, 1, Armadura.PIERNAS, 0));
			armaduras.add(new Armadura("Botas de huesos", "Unas botas hechas de huesos con un aspecto escalofriante", Item.RARO, 600, 5, 1, 0, 1, Armadura.PIES, 0));
			
			armaduras.add(new Armadura("Casco de diamante", "Un casco que fue considerado el mejor durante mucho tiempo", Item.EPICO, 900, 10, 0, 0, 0, Armadura.CABEZA, 0));
			armaduras.add(new Armadura("Pechera de diamante", "Una pechera que fue considerada la mejor durante mucho tiempo", Item.EPICO, 900, 10, 0, 0, 0, Armadura.PECHO, 0));
			armaduras.add(new Armadura("Perneras de diamante", "Unas perneras que fueron consideradas las mejores durante mucho tiempo", Item.EPICO, 900, 10, 0, 0, 0, Armadura.PIERNAS, 0));
			armaduras.add(new Armadura("Botas de diamante", "Unas botas que fueron consideradas las mejores durante mucho tiempo", Item.EPICO, 900, 10, 0, 0, 0, Armadura.PIES, 0));
			
			armaduras.add(new Armadura("Gafas de visión nocturna", "Ofrecen una visión perfecta en prácticamente cualquier circunstancia, pero no son muy resistentes", Item.LEGENDARIO, 2100, 5, 5, 0, 10, Armadura.CABEZA, 0));
			armaduras.add(new Armadura("Mochila gamer", "Una mochila que incluye todo lo que un verdadero gamer necesita: lucecitas", Item.LEGENDARIO, 2400, 15, 0, -5, 4, Armadura.ESPALDA, 0));

			armaduras.add(new Armadura("Poronga de luz", "???", Item.MISTICO, 2500, 0, 30, 0, 15, Armadura.PIERNAS, 0));
			armaduras.add(new Armadura("Mochila táctica", "Una mochila blindada con la peculiaridad de que puede transformarse en un minitanque que destroza todo a su alrededor", Item.MISTICO, 2600, 10, 20, -12, 2, Armadura.ESPALDA, 0));
			armaduras.add(new Armadura("Guantes de spectrite", "Unos guantes que han sido fabricados por los Dioses Impares después de su batalla contra el Dios Spectrite", Item.MISTICO, 2700, 15, 15, 10, 10, Armadura.BRAZOS, 0));

			armaduras.add(new Armadura("Chanclas de mamá", "Huye de ellas", Item.DEMONIACO, 2400, 5, 15, 0, 10, Armadura.PIES, 0));
			
			armaduras.add(new Armadura("Casco de netherita", "Un casco fabricado con materiales completamente desconocidos. Algunas personas creen que provienen de otra dimensión", Item.DEMONIACO, 2800, 20, 5, -4, 2, Armadura.CABEZA, 0));
			armaduras.add(new Armadura("Pechera de netherita", "Una pechera fabricada con materiales completamente desconocidos. Algunas personas creen que provienen de otra dimensión", Item.DEMONIACO, 2800, 20, 5, -4, 2, Armadura.PECHO, 0));
			armaduras.add(new Armadura("Perneras de netherita", "Unas perneras fabricadas con materiales completamente desconocidos. Algunas personas creen que provienen de otra dimensión", Item.DEMONIACO, 2800, 20, 5, -4, 2, Armadura.PIERNAS, 0));
			armaduras.add(new Armadura("Botas de netherita", "Unas botas fabricadas con materiales completamente desconocidos. Algunas personas creen que provienen de otra dimensión", Item.DEMONIACO, 2800, 20, 5, -4, 2, Armadura.PIES, 0));
						
			armaduras.add(new Armadura("Buff", "Una prenda indispensable utilizada por los antiguos Dioses Impares. Protege del frío y tiene propiedades que permiten concentrar a su portador durante el combate", Item.GUCCI, 3000, 30, 0, 0, 20, Armadura.CABEZA, 0));
			armaduras.add(new Armadura("Mochila de bob esponja", "La mochila definitiva, aparentemente es muy pequeña, pero en ella puedes meter todo lo que te puedas imaginar gracias a su agujero negro incorporado fabricado por Xiaomi", Item.GUCCI, 4000, 40, 0, 0, 5, Armadura.ESPALDA, 0));
			armaduras.add(new Armadura("Chaqueta Gucci lite", "Versión anterior de la Chaqueta Gucci. No protege tanto del frío, pero también es muy útil y muchísimo más ligera", Item.GUCCI, 4500, 25, 0, 20, 5, Armadura.PECHO, 0));
			armaduras.add(new Armadura("Botas Gucci", "Las botas definitivas, permiten partir cualquier hueso facilmente, además de resistir a cualquier situación", Item.GUCCI, 9000, 40, 40, 20, 10, Armadura.PIES, 0));
			
			armaduras.add(new Armadura("Chaqueta Gucci", "La chaqueta definitiva, te protege de climas extremos y tiene una gran cantidad de zonas diferentes donde meter tus armas y consumibles para sorprender a tu enemigo", Item.GUCCI, 6000, 50, 0, -5, 5, Armadura.PECHO, 1));

			armaduras.add(new Armadura("Chaqueta Gucci (forma oddicron)", "La Chaqueta Gucci ha despertado esta forma gracias a un microorganismo desconocido. Ahora ha perdido algo de protección debido a que no tiene pelaje, pero a cambio otorga mucha más movilidad", Item.GUCCI, 8000, 35, 0, 30, 5, Armadura.PECHO, 2));
			armaduras.add(new Armadura("Botas Gucci primigenias", "Una versión ancestral de las Botas Gucci. Su existencia era completamente desconocida, pero se puede apreciar el gran poder que otorga a su portador", Item.GUCCI, 14000, 55, 55, 30, 15, Armadura.PIES, 2));

			//Consumibles
			consumibles.add(new Consumible("Bezoya", "No la bebas", Item.COMUN, 5, -10, false, false, 0, 0));
			consumibles.add(new Consumible("Lanjarón", "Es importante hidratarse", Item.COMUN, 150, 8, false, false, 0, 0));

			consumibles.add(new Consumible("Veneno [p-50]", "¿Para qué ibas a beberte esto?", Item.POCO_COMUN, 250, -2, true, false, 50, 0));
			consumibles.add(new Consumible("Poción de curación", "Es una poción típica que regenera vida", Item.POCO_COMUN, 300, 20, false, false, 0, 0));

			consumibles.add(new Consumible("Caramelos", "Nunca serán suficientes", Item.RARO, 400, 25, false, false, 0, 0));
			consumibles.add(new Consumible("Amanita muscaria", "Champiñón que por algún extraño motivo te vuelve más grande", Item.RARO, 600, 40, false, false, 0, 0));
						
			consumibles.add(new Consumible("Seachem Prime", "Acondicionador completo y concentrado para agua dulce y salada. Elimina cloro, cloramina y amoníaco", Item.EPICO, 850, 60, false, false, 0, 0));
			consumibles.add(new Consumible("Amanita phalloides [r-8]", "Champiñón verde que por algún extraño motivo te protege durante varios turnos de la muerte", Item.EPICO, 1000, 40, true, true, 8, 0));

			consumibles.add(new Consumible("Poción de Oddín", "Una poción creada por el Dios Oddín. Solo los elegidos por este dios desterrado serán capaces de consumirla sin problemas", Item.LEGENDARIO, 1000, -100, false, false, 0, 2));
			consumibles.add(new Consumible("Manzana dorada encantada", "Este alimento fue creado por las antiguas civilizaciones y otorga un gran poder a quien lo ingiere", Item.LEGENDARIO, 1100, 80, false, false, 0, 0));
			
			consumibles.add(new Consumible("Vinagre", "Te dara la energía suficiente como para practicamente ignorar la primera ley de la termodinámica", Item.MISTICO, 1200, 90, false, false, 0, 0));
			consumibles.add(new Consumible("Poción de regeneración [p-5]", "Esta poción te permite regenerar vida durante varios turnos", Item.MISTICO, 1300, 16, true, false, 5, 0));

			consumibles.add(new Consumible("Bendición maldita [r-100]", "El propósito de esta bendición debería ser proteger a su portador de la muerte, sin embargo, hace más bien lo contrario", Item.DEMONIACO, 1500, -200, true, true, 100, 2));
			consumibles.add(new Consumible("Senyorets", "Alimento excepcional que dependiendo de su método de creación es capaz de superar incluso a los Dinosaurus", Item.DEMONIACO, 1600, 100, false, false, 0, 0));

			consumibles.add(new Consumible("Bacterias nitrificantes [p-30]", "Bacterias indispensables para realizar el ciclo del nitrógeno. Tienen una duración de un mes", Item.GUCCI, 1800, 5, true, false, 30, 0));
			consumibles.add(new Consumible("Dinosaurus", "Es el consumible definitivo, te dará toda la fuerza que necesites para poder usar las botas gucci y la botella gucci", Item.GUCCI, 2000, 120, false, false, 0, 0));
			consumibles.add(new Consumible("Bendición divina [r-100]", "Bendición portable otorgada por el Dios Oddium que te otorga protección durante un combate", Item.GUCCI, 5000, 200, true, true, 100, 1));

			//Todos los items
			for(Arma i:armas) objetos.add(i);
			for(Armadura i:armaduras) objetos.add(i);
			for(Consumible i:consumibles) objetos.add(i);
			
			//Enemigos
			enemigos.add(new Enemigo("Slime", 1, 8, 3, 0, 8, 3, 10, 20, false, Item.COMUN, 0));
			enemigos.add(new Enemigo("Rata", 2, 5, 1, 0, 15, 5, 4, 10, false, Item.COMUN, 0));
			enemigos.add(new Enemigo("Zombie", 1, 25, 5, 3, 5, 2, 15, 30, false, Item.COMUN, 0));
			
			enemigos.add(new Enemigo("Goblin", 1, 18, 6, 4, 12, 5, 16, 40, false, Item.POCO_COMUN, 0));
			
			enemigos.add(new Enemigo("Araña", 2, 12, 7, 6, 14, 6, 18, 50, false, Item.RARO, 0));

			enemigos.add(new Enemigo("Esqueleto", 1, 25, 7, 16, 16, 5, 40, 60, false, Item.EPICO, 0));
			enemigos.add(new Enemigo("Caballero", 1, 30, 9, 20, 10, 6, 50, 80, false,  Item.EPICO, 0));
			
			enemigos.add(new Enemigo("Caballero oscuro", 1, 45, 11, 32, 10, 8, 90, 140, false, Item.LEGENDARIO, 0));
			
			enemigos.add(new Enemigo("Muro", 1, 150, 4, 80, 4, 1, 150, 200, false, Item.MISTICO, 0));
						
			enemigos.add(new Enemigo("Dragón africano", 1, 180, 30, 15, 60, 12, 500, 1000, true, Item.DEMONIACO, 0));
			
			enemigos.add(new Enemigo("Zoddus, el dios del rayo impar", 1, 1111, 55, 33, 99, 17, 3333, 3333, true, Item.GUCCI, 0));

			enemigos.add(new Enemigo("Argentino", 1, 200, 50, 12, 40, 10, 250, 1600, false, Item.EPICO, 1));
			enemigos.add(new Enemigo("Impostor", 1, 900, 500, 140, 6500, 30, 12000, 12000, true, Item.GUCCI, 1));

			enemigos.add(new Enemigo("Mosquito", 1, 1, 1, 500, 10000, 90, 34000, 92000, true, Item.DEMONIACO, 2));
			enemigos.add(new Enemigo("Puerta de Oddium", 2, 19000, 5000, 180, 1, 400, 150000, 100000, true, Item.GUCCI, 2));
			enemigos.add(new Enemigo("Puerta de Oddín", 2, 19000, 25, 180, 1, 700, 100000, 150000, true, Item.GUCCI, 2));

			//Mimicos
			mimicos.add(new Enemigo("Mímico común", 1, 10, 5, 2, 6, 1, 10, 100, true, Item.COMUN, 0));
			mimicos.add(new Enemigo("Mímico poco común", 1, 20, 10, 4, 10, 2, 25, 200, true, Item.POCO_COMUN, 0));
			mimicos.add(new Enemigo("Mímico raro", 1, 30, 14, 8, 15, 4, 60, 500, true, Item.RARO, 0));
			mimicos.add(new Enemigo("Mímico épico", 1, 60, 20, 14, 20, 8, 100, 800, true, Item.EPICO, 0));
			mimicos.add(new Enemigo("Mímico legendario", 1, 100, 25, 20, 30, 16, 250, 1200, true, Item.LEGENDARIO, 0));
			mimicos.add(new Enemigo("Mímico místico", 1, 180, 30, 35, 40, 32, 400, 1500, true, Item.MISTICO, 0));
			mimicos.add(new Enemigo("Mímico demoníaco", 1, 300, 50, 40, 50, 64, 750, 2000, true, Item.DEMONIACO, 0));
			mimicos.add(new Enemigo("Mímico gucci", 1, 500, 60, 50, 60, 128, 1000, 3000, true, Item.GUCCI, 0));
			
			for(Enemigo m:mimicos) enemigos.add(m);
			
			enemigos.add(new Enemigo("Vendedor enfurecido", 1, 50, 20, 10, 5, 10, 100, 500, false, Item.GUCCI, 0));
			
			cofres[0]=new Cofre("Cofre común");
			cofres[1]=new Cofre("Cofre poco común");
			cofres[2]=new Cofre("Cofre raro");
			cofres[3]=new Cofre("Cofre épico");
			cofres[4]=new Cofre("Cofre legendario");
			cofres[5]=new Cofre("Cofre místico");
			cofres[6]=new Cofre("Cofre demoníaco");
			cofres[7]=new Cofre("Cofre gucci");
			
			Item.generarColor();
			
			textoVida=new JLabel("", SwingConstants.CENTER);
			textoFCE=new JLabel("", SwingConstants.CENTER);
			textoExp=new JLabel("", SwingConstants.CENTER);
					    
		    if(primeraPartida) {
		    	
			    cargarPartida=JOptionPane.showConfirmDialog(null, "¿Quieres cargar una partida?", "", JOptionPane.YES_NO_OPTION);

		    	if(cargarPartida==0) {
					
					JOptionPane.showMessageDialog(null, "Elige el archivo que quieras restaurar");
					
				    JFileChooser selector2 = new JFileChooser();
				    
				    FileNameExtensionFilter filtro = new FileNameExtensionFilter("Documentos de texto", "txt");
				    selector2.setFileFilter(filtro);	  
				    
				    int returnVal2 = selector2.showOpenDialog(null);
				    
				    if(returnVal2 == JFileChooser.APPROVE_OPTION) {
				    	
				    	rutaArchivo=selector2.getSelectedFile().getAbsolutePath();
				    	
				    	if(rutaArchivo.substring(rutaArchivo.length()-20, rutaArchivo.length()).contentEquals("OddAdventureData.txt")) {
				    		
					    	rutaGuardado=rutaArchivo.substring(0, rutaArchivo.length()-21);
					    	JOptionPane.showMessageDialog(null, "Se van a restaurar los datos de " + rutaArchivo);	 	
				    		
				    	} else {
				    		
					    	JOptionPane.showMessageDialog(null, "El nombre del archivo no es correcto", "", JOptionPane.ERROR_MESSAGE);
					    	System.exit(0);
				    		
				    	}
				    	
				    }
				    
				    try {
				    	
						lector=new FileReader(rutaArchivo);
						
						BufferedReader buffer=new BufferedReader(lector);

						for(int i=0;i<=5;i++) {
							
							datos[i]=buffer.readLine();
							System.out.println(datos[i]);
						
						}
						
						buffer.readLine();
						System.out.println();
						
						for(int i=0;i<=6;i++) {
							
							datos2[i]=buffer.readLine();
							System.out.println(datos2[i]);
												
						}

						jugador.restaurarDatos(datos);
						
						try {
							jugador.setArma(armas.get(Integer.parseInt(datos2[0])));
						} catch(NumberFormatException e) {}
						try {
							jugador.setArmadura(armaduras.get(Integer.parseInt(datos2[1])));
						} catch(NumberFormatException e) {}
						try {
							jugador.setArmadura(armaduras.get(Integer.parseInt(datos2[2])));
						} catch(NumberFormatException e) {}
						try {
							jugador.setArmadura(armaduras.get(Integer.parseInt(datos2[3])));
						} catch(NumberFormatException e) {}
						try {
							jugador.setArmadura(armaduras.get(Integer.parseInt(datos2[4])));
						} catch(NumberFormatException e) {}
						try {
							jugador.setArmadura(armaduras.get(Integer.parseInt(datos2[5])));
						} catch(NumberFormatException e) {}
						try {
							jugador.setArmadura(armaduras.get(Integer.parseInt(datos2[6])));
						} catch(NumberFormatException e) {}
						
						buffer.readLine();
						System.out.println();
						
						for(Consumible c:consumibles) {
							
							for(int i=Integer.parseInt(buffer.readLine()); i>0; i--) c.aumentarUnidad();
							System.out.println(c.getCantidad());
							
						}
						
						buffer.readLine();
						System.out.println();
						
						for(Enemigo e:enemigos) {
							
							for(int i=Integer.parseInt(buffer.readLine()); i>1; i--) e.subirNivel();
							System.out.println(e.getNivel());
							
						}
						
						buffer.readLine();
						System.out.println();
							
						for(int i=Integer.parseInt(buffer.readLine()); i>0; i--) Luchador.dificultad++;
						System.out.println(Luchador.dificultad);
						
						r=Integer.parseInt(buffer.readLine());
						System.out.println(r);
						
						buffer.readLine();
						System.out.println();
						
						int zonaG=Integer.parseInt(buffer.readLine());
						System.out.println(zonaG);
						
						for(int i=zonaG;i>0;i--) nuevaZona();
						
						for(int i=0;i<=6;i++) {
							
							datos3[i]=buffer.readLine();
							System.out.println(datos3[i]);
												
						}
						
						try {
							for(int i=Integer.parseInt(datos3[0]);i>0;i--) jugador.getArma().subirZona(1-i+Integer.parseInt(datos3[0]));
						} catch(NumberFormatException e) {}
						try {
							for(int i=Integer.parseInt(datos3[1]);i>0;i--) jugador.getArmadura(Armadura.BRAZOS).subirZona(1-i+Integer.parseInt(datos3[1]));
						} catch(NumberFormatException e) {}
						try {
							for(int i=Integer.parseInt(datos3[2]);i>0;i--) jugador.getArmadura(Armadura.ESPALDA).subirZona(1-i+Integer.parseInt(datos3[2]));
						} catch(NumberFormatException e) {}
						try {
							for(int i=Integer.parseInt(datos3[3]);i>0;i--) jugador.getArmadura(Armadura.CABEZA).subirZona(1-i+Integer.parseInt(datos3[3]));
						} catch(NumberFormatException e) {}
						try {
							for(int i=Integer.parseInt(datos3[4]);i>0;i--) jugador.getArmadura(Armadura.PECHO).subirZona(1-i+Integer.parseInt(datos3[4]));
						} catch(NumberFormatException e) {}
						try {
							for(int i=Integer.parseInt(datos3[5]);i>0;i--) jugador.getArmadura(Armadura.PIERNAS).subirZona(1-i+Integer.parseInt(datos3[5]));
						} catch(NumberFormatException e) {}
						try {
							for(int i=Integer.parseInt(datos3[6]);i>0;i--) jugador.getArmadura(Armadura.PIES).subirZona(1-i+Integer.parseInt(datos3[6]));
						} catch(NumberFormatException e) {}						
					
						buffer.readLine();
						System.out.println();
						
						if(Integer.parseInt(buffer.readLine())==1) {
							
							maldicion=true;
							System.out.println("1");

						} else {
							
							maldicion=false;
							System.out.println("0");
						
						}
						
						if(Integer.parseInt(buffer.readLine())==1) {
							
							caminoPuro=true;
							System.out.println("1");

						} else {
							
							caminoPuro=false;
							System.out.println("0");
						
						}
				    
				    } catch (IOException e) {
					
						e.printStackTrace();
					
					}
				    
					jugador.restaurarDatos2(datos);
					
				} else if(cargarPartida==1) {
					
					JOptionPane.showMessageDialog(null, "Elige donde quieres guardar los datos de la partida");
					
				    JFileChooser selector = new JFileChooser();
				    selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
				    
				    int returnVal = selector.showOpenDialog(null);
				    
				    if(returnVal == JFileChooser.APPROVE_OPTION) {
				    	
				    	rutaGuardado=selector.getSelectedFile().getAbsolutePath();
				    	JOptionPane.showMessageDialog(null, "Se guardarán los datos en " + rutaGuardado);
				    	
				    } else System.exit(0);
					
					consumibles.get(0).aumentarUnidad();
					consumibles.get(0).aumentarUnidad();
					consumibles.get(0).aumentarUnidad();
					consumibles.get(1).aumentarUnidad();
					consumibles.get(1).aumentarUnidad();
					consumibles.get(1).aumentarUnidad();
					consumibles.get(1).aumentarUnidad();
					consumibles.get(1).aumentarUnidad();
					consumibles.get(1).aumentarUnidad();
										
				} else System.exit(0);
		    	
		    } else {
				
				consumibles.get(0).aumentarUnidad();
				consumibles.get(0).aumentarUnidad();
				consumibles.get(0).aumentarUnidad();
				consumibles.get(1).aumentarUnidad();
				consumibles.get(1).aumentarUnidad();
				consumibles.get(1).aumentarUnidad();
				consumibles.get(1).aumentarUnidad();
				consumibles.get(1).aumentarUnidad();
				consumibles.get(1).aumentarUnidad();
		    	
		    };

			try {

				URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Menu.wav");
				AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
				clip.close();
		        clip.open(audioIn);
		        clip.start();
		        
			} catch (UnsupportedAudioFileException e1) {
				e1.printStackTrace();
			} catch (IOException e2) {
				e2.printStackTrace();
			} catch (LineUnavailableException e3) {
				e3.printStackTrace();
			}
			
			volumen = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
			volumen.setValue(-80.0f);
		    
			setLayout(new BorderLayout());
			setBackground(colorPrincipal);
			
			laminaC=new LaminaConsumibles();
			laminaI=new LaminaInventario();
			laminaCofre=new LaminaCofre();			
			laminaVendedor=new LaminaVendedor();
			laminaE=new LaminaEvento(-1);
			laminaG=new LaminaGuardar();
			
			laminaBotones=new JPanel();
			laminaBotones.setBackground(colorPrincipal);
			laminaBotones.setLayout(new GridLayout(2,0));
			
			add(laminaBotones, BorderLayout.NORTH);
			
			botonMenu=new JButton("Abrir menú");
			botonMenu.setFont(fuenteMediana);

			botonMenu.addActionListener(new ActionListener() {

				public void actionPerformed(ActionEvent e) {
					
					laminaM.setVisible(true);
					setVisible(false);
					
					try {

						URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Menu.wav");
						AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
						clip.close();
				        clip.open(audioIn);
				        clip.start();
				        
					} catch (UnsupportedAudioFileException e1) {
						e1.printStackTrace();
					} catch (IOException e2) {
						e2.printStackTrace();
					} catch (LineUnavailableException e3) {
						e3.printStackTrace();
					}
					
				}
				
			});
			
			laminaBotones.add(botonMenu);
			
			botonInventario=new JButton("Abrir inventario");
			botonInventario.setFont(fuenteMediana);

			botonInventario.addActionListener(new ActionListener() {

				public void actionPerformed(ActionEvent e) {
					
					if(botonInventario.getText().contentEquals("Abrir inventario")) {
						
						botonInventario.setText("Cerrar inventario");
						
						laminaCentral.setVisible(false);
						laminaC.setVisible(false);
						
						if(evento==COFRE) laminaCofre.setVisible(false);
						else if(evento==VENDEDOR) laminaVendedor.setVisible(false);
						else if(evento==EVENTO) laminaE.setVisible(false);
						else if(evento==HERRERO) laminaHerrero.setVisible(false);
						else if(evento==COMPRADOR) laminaComprador.setVisible(false);
						else if(guardando) laminaG.setVisible(false);
						else if(informando) laminaInfo.setVisible(false);

						laminaI=new LaminaInventario();
						laminaI.setVisible(true);
						
						add(laminaI, BorderLayout.CENTER);
						
					} else {
						
						botonInventario.setText("Abrir inventario");

						laminaI.setVisible(false);
						laminaC.setVisible(false);
						
						if(evento==COFRE) laminaCofre.setVisible(true);
						else if(evento==VENDEDOR) laminaVendedor.setVisible(true);
						else if(evento==EVENTO) laminaE.setVisible(true);
						else if(evento==HERRERO) laminaHerrero.setVisible(true);
						else if(evento==COMPRADOR) laminaComprador.setVisible(true);
						else if(guardando) laminaG.setVisible(true);
						else if(informando) laminaInfo.setVisible(true);
						else laminaCentral.setVisible(true);
																		
					}
					
				}
				
			});
			
			laminaBotones.add(botonInventario);
			
			laminaCentral=new JPanel();
			laminaCentral.setBackground(colorPrincipal);
			laminaCentral.setLayout(new BorderLayout());
			
			add(laminaCentral, BorderLayout.CENTER);

			laminaNorte=new JPanel();
			laminaNorte.setBackground(colorPrincipal);
			laminaNorte.setLayout(new GridLayout(2,0));
			
			laminaCentral.add(laminaNorte, BorderLayout.NORTH);
			
			textoCombate=new JTextPane();
			textoCombate.setEditable(false);
			textoCombate.setBackground(Color.darkGray);
						
			SimpleAttributeSet atributos = new SimpleAttributeSet();
			StyleConstants.setAlignment(atributos, StyleConstants.ALIGN_CENTER);
			StyleConstants.setFontSize(atributos, fuenteMediana.getSize());
			textoCombate.setParagraphAttributes(atributos, true);
			
			laminaScroll=new JScrollPane(textoCombate);

			contenedor = new JPanel(new FlowLayout());
			contenedor.setBackground(colorPrincipal);
			contenedor.add(laminaScroll);
			
			laminaScroll.setPreferredSize(new Dimension(anchura/2,altura/6));
			
			laminaCentral.add(contenedor, BorderLayout.SOUTH);
			
			if(enemigos.get(r).getGenero()==1) anyadirTextoC("¡Has encontrado un " + enemigos.get(r).getNombre() + " nivel " + enemigos.get(r).getNivel() + "!", Color.magenta);
			else anyadirTextoC("¡Has encontrado una " + enemigos.get(r).getNombre() + " nivel " + enemigos.get(r).getNivel() + "!", Color.magenta);
			
			textoEnemigo=new JLabel(enemigos.get(r).getNombre() + " (Nivel " + enemigos.get(r).getNivel() + ")", SwingConstants.CENTER);
			textoEnemigo.setForeground(Item.coloresR[enemigos.get(r).getRareza()]);
			textoEnemigo.setFont(fuenteNegra);
			
			laminaNorte.add(textoEnemigo);

			Atacar=new JButton("Atacar");
			Atacar.setFont(fuenteNegra);
			Atacar.addMouseListener(new MouseAdapter() {
				
				public void mousePressed(MouseEvent e) {
					
					AtaqueJ(0);
					jugador.recuperarFCE();
					
					textoFCE.setText("FCE (" + jugador.getFCE() + "/" + jugador.getFCEMax() + ")");
					FCE.setMaximum(jugador.getFCEMax());
					FCE.setValue(jugador.getFCE());

				}
				
			});
						
			Habilidad=new JButton("Habilididad especial");
			Habilidad.setFont(fuenteNegra);
			Habilidad.addActionListener(new ActionListener() {
				
				public void actionPerformed(ActionEvent e) {
					
					Atacar.setVisible(false);
					Habilidad.setVisible(false);
					Consumible.setVisible(false);
										
					for(int i=0;i<habilidades.size();i++) if(i>0) habilidades.get(i).setVisible(true);
					habilidades.get(0).setVisible(true);
				
				}
		
			});
			
			Consumible=new JButton("Consumibles");
			Consumible.setFont(fuenteNegra);
			Consumible.addActionListener(new UsarConsumible());

			generarLaminaAcciones();
			
			laminaAcciones.setBackground(colorPrincipal);						

			laminaCentral.add(laminaAcciones, BorderLayout.CENTER);
			
			laminaAcciones.add(Atacar);
			laminaAcciones.add(Habilidad);	
			laminaAcciones.add(Consumible);
			
			habilidades.add(new JButton("Volver"));
			habilidades.add(new JButton("Ataque+ (Coste: 5 FCE)"));
			habilidades.add(new JButton("Consumible+ (Coste: 10 FCE)"));

			for(int i=1;i<habilidades.size();i++) {
				
				laminaAcciones.add(habilidades.get(i));
				habilidades.get(i).setFont(fuenteNegra);
				habilidades.get(i).setVisible(false);
			
			}
						
			laminaAcciones.add(habilidades.get(0));
			habilidades.get(0).setFont(fuenteNegra);
			habilidades.get(0).setVisible(false);
			
			habilidadesFCE();
			
			VidaE=new JProgressBar(0,enemigos.get(r).getVidaMax());
			VidaE.setValue(enemigos.get(r).getVida());
			
			VidaE.setForeground(Color.red);
			VidaE.setBackground(Color.pink);
			
			laminaNorte.add(VidaE);
			
			laminaSur=new JPanel();
			laminaSur.setBackground(colorPrincipal);
			laminaSur.setLayout(new GridLayout(2,3));

			add(laminaSur, BorderLayout.SOUTH);
			
			VidaJ=new JProgressBar(0,jugador.getVidaMax());
			VidaJ.setValue(jugador.getVida());
			
			VidaJ.setForeground(Color.red);
			VidaJ.setBackground(Color.pink);
			
			FCE=new JProgressBar(0,jugador.getFCEMax());
			FCE.setValue(jugador.getFCE());
			
			FCE.setForeground(Color.blue);
			FCE.setBackground(Color.cyan);
			
			Exp=new JProgressBar(0,(int) jugador.getExpRequerida());
			Exp.setValue((int) jugador.getExp());
			
			Exp.setForeground(Color.orange);
			Exp.setBackground(Color.yellow);
			
			textoVida.setText("Puntos de vida (" + jugador.getVida() + "/" + jugador.getVidaMax() + ")");
			textoFCE.setText("FCE (" + jugador.getFCE() + "/" + jugador.getFCEMax() + ")");
			textoExp.setText("Experiencia (Nivel " + jugador.getNivel() + ") (" + jugador.getExp() + "/" + jugador.getExpRequerida() + ")");
			
			textoVida.setFont(fuenteGrande);
			textoFCE.setFont(fuenteGrande);
			textoExp.setFont(fuenteGrande);
						
			laminaSur.add(textoVida);
			laminaSur.add(textoFCE);
			laminaSur.add(textoExp);
			laminaSur.add(VidaJ);
			laminaSur.add(FCE);
			laminaSur.add(Exp);
			
			detectorCanciones=new Timer(1000, new ActionListener() {

				public void actionPerformed(ActionEvent e) {
												
					if(laminaAcciones.isVisible()&&!clip.isActive()) {
												
						clip.stop();
						if(enemigos.get(r).getNombre().contains("Zoddus, el dios del rayo impar")) {
							
							try {

								URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Zoddus.wav");
								AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
								clip.close();
						        clip.open(audioIn);
						        clip.start();
						        
							} catch (UnsupportedAudioFileException e1) {
								e1.printStackTrace();
							} catch (IOException e2) {
								e2.printStackTrace();
							} catch (LineUnavailableException e3) {
								e3.printStackTrace();
							}
							
						} else if(enemigos.get(r).getNombre().contains("Dragón africano")) {
							
							try {

								URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Africano.wav");
								AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
								clip.close();
								clip.open(audioIn);
						        clip.start();
						        
							} catch (UnsupportedAudioFileException e1) {
								e1.printStackTrace();
							} catch (IOException e2) {
								e2.printStackTrace();
							} catch (LineUnavailableException e3) {
								e3.printStackTrace();
							}
							
						} else if(enemigos.get(r).getNombre().contains("Mímico demoníaco")||enemigos.get(r).getNombre().contains("Mímico gucci")) {
							
							try {

								URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Mimico.wav");
								AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
								clip.close();
								clip.open(audioIn);
							    clip.start();
							        
							} catch (UnsupportedAudioFileException e1) {
								e1.printStackTrace();
							} catch (IOException e2) {
								e2.printStackTrace();
							} catch (LineUnavailableException e3) {
								e3.printStackTrace();
							}
							
						} else if(enemigos.get(r).getNombre().contains("Impostor")) {
							
							try {

								URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Amogus.wav");
								AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
								clip.close();
								clip.open(audioIn);
							    clip.start();
							        
							} catch (UnsupportedAudioFileException e1) {
								e1.printStackTrace();
							} catch (IOException e2) {
								e2.printStackTrace();
							} catch (LineUnavailableException e3) {
								e3.printStackTrace();
							}
							
						} else if(enemigos.get(r).getNombre().contains("Mosquito")) {
							
							try {

								URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Mosquito.wav");
								AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
								clip.close();
								clip.open(audioIn);
							    clip.start();
							        
							} catch (UnsupportedAudioFileException e1) {
								e1.printStackTrace();
							} catch (IOException e2) {
								e2.printStackTrace();
							} catch (LineUnavailableException e3) {
								e3.printStackTrace();
							}
							
						} else if(enemigos.get(r).getNombre().contains("Puerta")) {
							
							try {

								URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Puerta.wav");
								AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
								clip.close();
								clip.open(audioIn);
							    clip.start();
							        
							} catch (UnsupportedAudioFileException e1) {
								e1.printStackTrace();
							} catch (IOException e2) {
								e2.printStackTrace();
							} catch (LineUnavailableException e3) {
								e3.printStackTrace();
							}
							
						}
						
					}
					
				}
				
			});
			
			detectorCanciones.start();

		}
		
		private void habilidadesFCE() {
			
			for(int i=0;i<habilidades.size();i++) {
				
				
				habilidades.get(i).addActionListener(new ActionListener() {
					
					public void actionPerformed(ActionEvent e) {

						Atacar.setVisible(true);
						Habilidad.setVisible(true);
						Consumible.setVisible(true);
						for(int i=0;i<habilidades.size();i++) habilidades.get(i).setVisible(false);
						
					}
				
				});
				
			}
			
			habilidades.get(1).addActionListener(new ActionListener() {
				
				public void actionPerformed(ActionEvent e) {
					
					if(jugador.getFCE()>=5) {
						
						AtaqueJ(1);
						jugador.reducirFCE(5);
						
						textoFCE.setText("FCE (" + jugador.getFCE() + "/" + jugador.getFCEMax() + ")");
						FCE.setMaximum(jugador.getFCEMax());
						FCE.setValue(jugador.getFCE());

					} else JOptionPane.showMessageDialog(MarcoJuego.this, "No tienes suficiente FCE", "", JOptionPane.ERROR_MESSAGE);		
				
				}
		
			});
			
			habilidades.get(2).addActionListener(new ActionListener() {
				
				public void actionPerformed(ActionEvent e) {
					
					if(jugador.getFCE()>=10) {
						
						habilidadC=3;
						jugador.reducirFCE(10);
						
						textoFCE.setText("FCE (" + jugador.getFCE() + "/" + jugador.getFCEMax() + ")");
						FCE.setMaximum(jugador.getFCEMax());
						FCE.setValue(jugador.getFCE());

					} else JOptionPane.showMessageDialog(MarcoJuego.this, "No tienes suficiente FCE", "", JOptionPane.ERROR_MESSAGE);		
				
				}
		
			});
			
		}
		
	    private void anyadirTextoC(String texto, Color c) {
	    	
	        AttributeSet atributos = new SimpleAttributeSet(textoCombate.getInputAttributes());
	        StyleConstants.setForeground((MutableAttributeSet) atributos, c);
	        try {
	        	textoCombate.getStyledDocument().insertString(textoCombate.getDocument().getLength(), texto, atributos);
	        } catch (BadLocationException e) { }
	        
	    }

		private void generarLaminaAcciones() {
						
			laminaAcciones=new JPanel() {
								
				public void paintComponent(Graphics g) {
					
					super.paintComponent(g);

					try {
						
						IEnemigo=ImageIO.read(this.getClass().getResource("/RogueLikeRemake/Imagenes/Enemigo (" + (r+1) + ").png"));

					} catch(IOException e) {
						
						e.printStackTrace();
						
					}
					
					if(temporizador.isRunning()) {
												
						for (int x = 0; x < IEnemigo.getWidth(); x++) {
					        for (int y = 0; y < IEnemigo.getHeight(); y++) {
					            Color pixelColor = new Color(IEnemigo.getRGB(x, y), true);
					            int r = (pixelColor.getRed() + Color.red.getRed()) / 2;
					            int gr = (pixelColor.getGreen() + Color.red.getGreen()) / 2;
					            int b = (pixelColor.getBlue() + Color.red.getBlue()) / 2;
					            int a = pixelColor.getAlpha();
					            int rgba = (a << 24) | (r << 16) | (gr << 8) | b;
					            IEnemigo.setRGB(x, y, rgba);
					        }					        
					    
						}
						
					}
					
					g.drawImage(IEnemigo, anchura/4, 0, anchura/2, altura/2, null);
					repaint();
					
				}
				
			};
								
		}
		
		private void generarLaminaGuardar() {
			
			System.out.println("enemigo " + r);
			if(enemigos.get(r).getNombre().contentEquals("Zoddus, el dios del rayo impar")||enemigos.get(r).getNombre().contentEquals("Puerta de Oddium")||enemigos.get(r).getNombre().contentEquals("Puerta de Oddín")||enemigos.get(r).getNombre().contentEquals("Impostor")) {
				System.out.println("susussususuus " + r);

				evento=EVENTO;
				laminaE=new LaminaEvento(4);
				laminaJ.add(laminaE, BorderLayout.CENTER);
							
			} else {
				
				evento=5000;
				laminaG=new LaminaGuardar();
				add(laminaG);
				laminaG.setVisible(true);
				guardando=true;
				
			}
			
		}
		
		private void generarLaminaInfo(Equipable e, boolean objetoPropio) {
			
			laminaE.setVisible(false);
			laminaCofre.setVisible(false);
			laminaVendedor.setVisible(false);
			laminaI.setVisible(false);
			botonInventario.setVisible(false);
			
			laminaInfo=new LaminaInformacion(e, objetoPropio);
			add(laminaInfo);
			laminaInfo.setVisible(true);
			informando=true;

		}
		
		private void generarTemporizador() {
			
			temporizador=new Timer(150, new ActionListener() {

				public void actionPerformed(ActionEvent e) {
					
					if(Atacar.getModel().isPressed()) {
						
						AtaqueJ(0);
						jugador.recuperarFCE();
					
						textoFCE.setText("FCE (" + jugador.getFCE() + "/" + jugador.getFCEMax() + ")");
						FCE.setMaximum(jugador.getFCEMax());
						FCE.setValue(jugador.getFCE());
						
					} else temporizador.stop();
					
				}
				
			});
			
		}
		
		private void nuevaZona() {
			
			zona++;

			textoVida.setForeground(Item.coloresR[zona]);
			textoFCE.setForeground(Item.coloresR[zona]);
			textoExp.setForeground(Item.coloresR[zona]);
			
			try {
				armaJ=new Arma(jugador.getArma().getNombre(), jugador.getArma().getDescSimple(), jugador.getArma().getRareza(), jugador.getArma().getPrecio(), jugador.getArma().getDanyo(), jugador.getArma().getDefensa(), jugador.getArma().getVelocidad(), jugador.getArma().getCritico(), jugador.getArma().getZona(), jugador.getArma().getId());
				jugador.setArma(armaJ);
			} catch(NullPointerException e1) {}
			try {
				armorPies=new Armadura(jugador.getArmadura(Armadura.PIES).getNombre(), jugador.getArmadura(Armadura.PIES).getDescSimple(), jugador.getArmadura(Armadura.PIES).getRareza(), jugador.getArmadura(Armadura.PIES).getPrecio(), jugador.getArmadura(Armadura.PIES).getDefensa(), jugador.getArmadura(Armadura.PIES).getDanyo(), jugador.getArmadura(Armadura.PIES).getVelocidad(), jugador.getArmadura(Armadura.PIES).getCritico(), Armadura.PIES, jugador.getArmadura(Armadura.PIES).getZona(), jugador.getArmadura(Armadura.PIES).getId());
				jugador.setArmadura(armorPies);
			} catch(NullPointerException e1) {}
			try {
				armorPiernas=new Armadura(jugador.getArmadura(Armadura.PIERNAS).getNombre(), jugador.getArmadura(Armadura.PIERNAS).getDescSimple(), jugador.getArmadura(Armadura.PIERNAS).getRareza(), jugador.getArmadura(Armadura.PIERNAS).getPrecio(), jugador.getArmadura(Armadura.PIERNAS).getDefensa(), jugador.getArmadura(Armadura.PIERNAS).getDanyo(), jugador.getArmadura(Armadura.PIERNAS).getVelocidad(), jugador.getArmadura(Armadura.PIERNAS).getCritico(), Armadura.PIERNAS, jugador.getArmadura(Armadura.PIERNAS).getZona(), jugador.getArmadura(Armadura.PIERNAS).getId());
				jugador.setArmadura(armorPiernas);
			} catch(NullPointerException e1) {}
			try {
				armorPecho=new Armadura(jugador.getArmadura(Armadura.PECHO).getNombre(), jugador.getArmadura(Armadura.PECHO).getDescSimple(), jugador.getArmadura(Armadura.PECHO).getRareza(), jugador.getArmadura(Armadura.PECHO).getPrecio(), jugador.getArmadura(Armadura.PECHO).getDefensa(), jugador.getArmadura(Armadura.PECHO).getDanyo(), jugador.getArmadura(Armadura.PECHO).getVelocidad(), jugador.getArmadura(Armadura.PECHO).getCritico(), Armadura.PECHO, jugador.getArmadura(Armadura.PECHO).getZona(), jugador.getArmadura(Armadura.PECHO).getId());
				jugador.setArmadura(armorPecho);
			} catch(NullPointerException e1) {}
			try {
				armorCabeza=new Armadura(jugador.getArmadura(Armadura.CABEZA).getNombre(), jugador.getArmadura(Armadura.CABEZA).getDescSimple(), jugador.getArmadura(Armadura.CABEZA).getRareza(), jugador.getArmadura(Armadura.CABEZA).getPrecio(), jugador.getArmadura(Armadura.CABEZA).getDefensa(), jugador.getArmadura(Armadura.CABEZA).getDanyo(), jugador.getArmadura(Armadura.CABEZA).getVelocidad(), jugador.getArmadura(Armadura.CABEZA).getCritico(), Armadura.CABEZA, jugador.getArmadura(Armadura.CABEZA).getZona(), jugador.getArmadura(Armadura.CABEZA).getId());
				jugador.setArmadura(armorCabeza);
			} catch(NullPointerException e1) {}
			try {
				armorBrazos=new Armadura(jugador.getArmadura(Armadura.BRAZOS).getNombre(), jugador.getArmadura(Armadura.BRAZOS).getDescSimple(), jugador.getArmadura(Armadura.BRAZOS).getRareza(), jugador.getArmadura(Armadura.BRAZOS).getPrecio(), jugador.getArmadura(Armadura.BRAZOS).getDefensa(), jugador.getArmadura(Armadura.BRAZOS).getDanyo(), jugador.getArmadura(Armadura.BRAZOS).getVelocidad(), jugador.getArmadura(Armadura.BRAZOS).getCritico(), Armadura.BRAZOS, jugador.getArmadura(Armadura.BRAZOS).getZona(), jugador.getArmadura(Armadura.BRAZOS).getId());
				jugador.setArmadura(armorBrazos);
			} catch(NullPointerException e1) {}
			try {
				armorEspalda=new Armadura(jugador.getArmadura(Armadura.ESPALDA).getNombre(), jugador.getArmadura(Armadura.ESPALDA).getDescSimple(), jugador.getArmadura(Armadura.ESPALDA).getRareza(), jugador.getArmadura(Armadura.ESPALDA).getPrecio(), jugador.getArmadura(Armadura.ESPALDA).getDefensa(), jugador.getArmadura(Armadura.ESPALDA).getDanyo(), jugador.getArmadura(Armadura.ESPALDA).getVelocidad(), jugador.getArmadura(Armadura.ESPALDA).getCritico(), Armadura.ESPALDA, jugador.getArmadura(Armadura.ESPALDA).getZona(), jugador.getArmadura(Armadura.ESPALDA).getId());
				jugador.setArmadura(armorEspalda);
			} catch(NullPointerException e1) {}
										
			jugador.subirZona();
			for(Enemigo en:enemigos) {
				
				if(en.getZona()<zona) en.subirZona(zona);
			
			}
			for(Arma a:armas) a.subirZona(zona);
			for(Armadura a:armaduras) a.subirZona(zona);
			for(Consumible c:consumibles) c.subirZona(zona);
			
			textoVida.setText("Puntos de vida (" + jugador.getVida() + "/" + jugador.getVidaMax() + ")");
						
		}
		
		private void turnoE() {
			
			TurnoJ=false;
			
			enemigos.get(r).setMovimientos(0);
			
			int contador=0, contador2=0, danyoTotal=0;
			
			while(!TurnoJ&&jugador.getVida()>0) {
				
				int defensaArma=0, defensaArmor=0, bonusVel=0;
				if(jugador.getArma()!=null) {
					
					defensaArma=jugador.getArma().getDefensa();
					bonusVel=jugador.getArma().getVelocidad();
							
				}
				for(Armadura a:jugador.getArmaduras()) {
					
					defensaArmor+=a.getDefensa();
					bonusVel+=a.getVelocidad();
				
				}
				
				int defJugador=jugador.getDefensa()+defensaArma+defensaArmor;
								
				enemigos.get(r).setDanyo(enemigos.get(r).getDanyo(), 0, 0, defJugador, jugador.getVelocidad()+bonusVel);
				jugador.setDanyos(enemigos.get(r).getDanyoAtaque());
				VidaJ.setValue(jugador.getVida());
				textoVida.setText("Puntos de vida (" + jugador.getVida() + "/" + jugador.getVidaMax() + ")");
				
				enemigos.get(r).reducirMovimientos(jugador.getVelocidad()+bonusVel);
				
				danyoTotal+=enemigos.get(r).getDanyoAtaque();
				
				contador++;
				
				if(Luchador.critico) contador2++;

				if(enemigos.get(r).getMovimientos()<=0) {
					
					TurnoJ=true;
					jugador.setMovimientos(bonusVel);
										
					if(contador>1) anyadirTextoC("\n¡" + enemigos.get(r).getNombre() + " ha atacado " + contador + " veces!", new Color(255,255,153));
					else anyadirTextoC("\n¡" + enemigos.get(r).getNombre() + " ha atacado!", Color.white);
					
					if(contador2>1) anyadirTextoC("\n¡" + enemigos.get(r).getNombre() + " ha realizado " + contador2 + " golpes críticos!", new Color(255,140,0));
					else if(Luchador.critico) anyadirTextoC("\n¡" + enemigos.get(r).getNombre() + " ha realizado un golpe crítico!", Color.orange);
					
					if(Luchador.esquivado) anyadirTextoC("\n¡" + jugador.getNombre() + " ha esquivado el ataque!", new Color(173,216,230));
					else {
						
						/*try {

							URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Golpeado.wav");
							AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
							clip2.close();
							clip2.open(audioIn);
							clip2.start();
					        
						} catch (UnsupportedAudioFileException e1) {
							e1.printStackTrace();
						} catch (IOException e2) {
							e2.printStackTrace();
						} catch (LineUnavailableException e3) {
							e3.printStackTrace();
						}*/
						
					}
					
					if(danyoTotal>1) anyadirTextoC("\nHas perdido " + danyoTotal + " puntos de vida", Color.red);
					else if(danyoTotal==1) anyadirTextoC("\nHas perdido " + danyoTotal + " punto de vida", new Color(255,114,118));
						
				}
				
			}
			
		}
		
		private void generarEnemigo(int i) {
			
			textoCombate.setText("");
			
			r=i;
			if(enemigos.get(r).getNombre().contains("Oddium")&&!caminoPuro) r++;
			else if(enemigos.get(r).getNombre().contains("Oddín")&&caminoPuro) r--;
			
			
			if(enemigos.get(r).getGenero()==1) anyadirTextoC("¡Has encontrado un " + enemigos.get(r).getNombre() + " nivel " + enemigos.get(r).getNivel() + "!", Color.magenta);
			else anyadirTextoC("¡Has encontrado una " + enemigos.get(r).getNombre() + " nivel " + enemigos.get(r).getNivel() + "!", Color.magenta);
			textoEnemigo.setText(enemigos.get(r).getNombre() + " (Nivel " + enemigos.get(r).getNivel() + ")");
			textoEnemigo.setForeground(Item.coloresR[enemigos.get(r).getRareza()]);

			VidaE.setMaximum(enemigos.get(r).getVidaMax());
			VidaE.setValue(enemigos.get(r).getVida());
			
		}
		
		private int generadorE() {
			
			int rarezaE;
			
			if(jugador.getNivel()-zona*5>=5) rarezaE=Item.generarRareza(jugador.getNivel()*2, zona);
			else {
				rarezaE=Item.generarRareza(jugador.getNivel(), zona)+jugador.getNivel()-5;
				if(rarezaE<0)rarezaE=Item.COMUN;
			}
			
			int enemigo=aleatorio.nextInt(enemigos.size()-mimicos.size()-1);
			
			do { //Esto por algún motivo tiene que ser un do while, si no se buguea
				
				enemigo=aleatorio.nextInt(enemigos.size()-mimicos.size()-1);				
				while(enemigos.get(enemigo).getRareza()!=rarezaE) enemigo=aleatorio.nextInt(enemigos.size()-mimicos.size()-1);
								
			} while(enemigos.get(enemigo).getZona()>zona);
					
			return enemigo;
			
		}
		
		private void habilidadConsumible(Consumible c) {
			
			c.reducirTurnos();

			if(c.getTurnos()>0) {
				
				/*try {

					URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Consumir.wav");
					AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
					clip2.close();
			        clip2.open(audioIn);
			        clip2.start();
			        
				} catch (UnsupportedAudioFileException e1) {
					e1.printStackTrace();
				} catch (IOException e2) {
					e2.printStackTrace();
				} catch (LineUnavailableException e3) {
					e3.printStackTrace();
				}*/
				
				anyadirTextoC("\n" + jugador.getNombre() + " sigue experimentando los efectos de " + c.getNombre(), Color.pink);
				
				if(!c.getRevive()) {
					
					if (!maldicion) jugador.curar(c.getCuracion()*habilidadC);
					else jugador.curar(-c.getCuracion()*habilidadC);
					
				}
				
				VidaJ.setValue(jugador.getVida());
				textoVida.setText("Puntos de vida (" + jugador.getVida() + "/" + jugador.getVidaMax() + ")");
				
				if(jugador.getVida()<=0) muerte();
								
			}
			
		}
		
		private void revivido(int vida) {
			
			int bonusVel=0;
			if(jugador.getArma()!=null) bonusVel=jugador.getArma().getVelocidad();
			for(Armadura a:jugador.getArmaduras()) bonusVel+=a.getVelocidad();
			
			evento=EVENTO;
			laminaAcciones.setVisible(false);
			laminaE=new LaminaEvento(6);
			laminaJ.add(laminaE, BorderLayout.CENTER);
			jugador.curar(-jugador.getVida()+vida);
								
			laminaI.actualizarInventario();
			
			Exp.setValue((int) jugador.getExp());
			Exp.setMaximum((int) jugador.getExpRequerida());
			
			textoExp.setText("Experiencia (Nivel " + jugador.getNivel() + ") (" + jugador.getExp() + "/" + jugador.getExpRequerida() + ")");
			textoVida.setText("Puntos de vida (" + jugador.getVida() + "/" + jugador.getVidaMax() + ")");
			textoFCE.setText("FCE (" + jugador.getFCE() + "/" + jugador.getFCEMax() + ")");
			
			VidaJ.setMaximum(jugador.getVidaMax());
			VidaJ.setValue(jugador.getVida());
			
			laminaCentral.setVisible(false);
			
			jugador.setMovimientos(bonusVel);
			enemigos.get(r).setMovimientos(0);
			
			enemigos.get(r).recuperar();
			
			textoCombate.setText("");
			
		}
		
		private void muerte() {
			
			try {

				URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Rip.wav");
				AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
				clip2.close();
		        clip2.open(audioIn);
		        clip2.start();
		        
			} catch (UnsupportedAudioFileException e1) {
				e1.printStackTrace();
			} catch (IOException e2) {
				e2.printStackTrace();
			} catch (LineUnavailableException e3) {
				e3.printStackTrace();
			}
			
			enemigos.get(r).recuperar();
			
			boolean resucitado=false;
			int curacion=0;
			
			for(Consumible c:consumibles) {
				
				if(c.getTurnos()>0&&c.getRevive()) {
					
					if(!maldicion) curacion+=c.getCuracion()*habilidadC;
					else curacion-=c.getCuracion()*habilidadC;
					
				}
			
			}
			
			if (curacion>0) {
				
				resucitado=true;
				revivido(curacion);
				
			}
			
			if(!resucitado) {
				
				if(aleatorio.nextBoolean()&&aleatorio.nextInt(100+(jugador.getSuerte()))>=100) revivido(1);
				else {
					
					detectorCanciones.stop();
					if(clip.isRunning()) clip.stop();
					JOptionPane.showMessageDialog(MarcoJuego.this, "Has muerto...", "", JOptionPane.ERROR_MESSAGE);
					laminaG.eliminarDatos();
					Juego.muerto();
					
				}
				
			}
			
		}
		
		private class LaminaInventario extends JPanel {
		
			private JPanel laminaObjetos, laminaJugador;
			private JButton consumible;
			
			private Box[] cajas=new Box[8];
			private TitledBorder[] bordes=new TitledBorder[8];
			private JTextPane[] textos=new JTextPane[8];
			private JButton[] botonesInfo=new JButton[8];
			private JLabel[] datosJugador=new JLabel[6];
			
			LaminaInventario() {
				
				setLayout(new BorderLayout());
				
			    bordes[0]=BorderFactory.createTitledBorder("Monedas");
			    bordes[1]=BorderFactory.createTitledBorder("Arma");
			    bordes[2]=BorderFactory.createTitledBorder("Brazos");
			    bordes[3]=BorderFactory.createTitledBorder("Espalda");
			    bordes[4]=BorderFactory.createTitledBorder("Cabeza");
			    bordes[5]=BorderFactory.createTitledBorder("Pecho");
			    bordes[6]=BorderFactory.createTitledBorder("Piernas");
			    bordes[7]=BorderFactory.createTitledBorder("Pies");
			    
				actualizarInventario();
				
				consumible=new JButton("Usar consumible");
				consumible.setFont(fuenteGrande);
				consumible.addActionListener(new UsarConsumible());
				
				add(consumible, BorderLayout.SOUTH);
				
				setVisible(true);
				
			}
			
			void actualizarInventario() {
				
				laminaObjetos=new JPanel();
				laminaObjetos.setLayout(new GridLayout(2,4));				
				add(laminaObjetos, BorderLayout.CENTER);
				
				laminaJugador=new JPanel();
				laminaJugador.setLayout(new GridLayout(2,3));				
				add(laminaJugador, BorderLayout.NORTH);

				for(int i=0;i<cajas.length;i++) {
					
					cajas[i]=Box.createVerticalBox();
				    cajas[i].setBorder(bordes[i]);
					
				    textos[i]=new JTextPane();
					textos[i].setFont(fuentePequenya);
					textos[i].setBackground(this.getBackground());
					textos[i].setEditable(false);
					
					botonesInfo[i]=new JButton("Información");
					botonesInfo[i].setFont(fuentePequenya);
					botonesInfo[i].setVisible(false);

					laminaObjetos.add(cajas[i]);
					cajas[i].add(textos[i]);
					cajas[i].add(botonesInfo[i]);
					
				}
				
				textos[0].setText(jugador.getMonedas() + "");
				textos[0].setFont(fuenteNegra);
				textos[0].setForeground(new Color(255,215,0));
				if(jugador.getArma()!=null) {
					
				    textos[1].setText(jugador.getArma().getNombre() + "\n" + jugador.getArma().getDesc());
					textos[1].setForeground(Item.coloresR[jugador.getArma().getRareza()]);
					
					botonesInfo[1].setVisible(true);
					botonesInfo[1].addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							generarLaminaInfo(jugador.getArma(), true);

						}
					
					});
					
				} if(jugador.getArmadura(Armadura.BRAZOS)!=null) {
			    	
				    textos[2].setText(jugador.getArmadura(Armadura.BRAZOS).getNombre() + "\n" + jugador.getArmadura(Armadura.BRAZOS).getDesc());
					textos[2].setForeground(Item.coloresR[jugador.getArmadura(Armadura.BRAZOS).getRareza()]);
					
					botonesInfo[2].setVisible(true);
					botonesInfo[2].addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							generarLaminaInfo(jugador.getArmadura(Armadura.BRAZOS), true);

						}
					
					});
					
			    } if(jugador.getArmadura(Armadura.ESPALDA)!=null) {
			    	
				    textos[3].setText(jugador.getArmadura(Armadura.ESPALDA).getNombre() + "\n" + jugador.getArmadura(Armadura.ESPALDA).getDesc());
					textos[3].setForeground(Item.coloresR[jugador.getArmadura(Armadura.ESPALDA).getRareza()]);
					
					botonesInfo[3].setVisible(true);
					botonesInfo[3].addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							generarLaminaInfo(jugador.getArmadura(Armadura.ESPALDA), true);

						}
					
					});
					
			    } if(jugador.getArmadura(Armadura.CABEZA)!=null) {
			    	
				    textos[4].setText(jugador.getArmadura(Armadura.CABEZA).getNombre() + "\n" + jugador.getArmadura(Armadura.CABEZA).getDesc());
					textos[4].setForeground(Item.coloresR[jugador.getArmadura(Armadura.CABEZA).getRareza()]);
					
					botonesInfo[4].setVisible(true);
					botonesInfo[4].addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							generarLaminaInfo(jugador.getArmadura(Armadura.CABEZA), true);

						}
					
					});
					
			    } if(jugador.getArmadura(Armadura.PECHO)!=null) {
			    	
				    textos[5].setText(jugador.getArmadura(Armadura.PECHO).getNombre() + "\n" + jugador.getArmadura(Armadura.PECHO).getDesc());
					textos[5].setForeground(Item.coloresR[jugador.getArmadura(Armadura.PECHO).getRareza()]);
					
					botonesInfo[5].setVisible(true);
					botonesInfo[5].addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							generarLaminaInfo(jugador.getArmadura(Armadura.PECHO), true);

						}
					
					});
					
			    } if(jugador.getArmadura(Armadura.PIERNAS)!=null) {
			    	
				    textos[6].setText(jugador.getArmadura(Armadura.PIERNAS).getNombre() + "\n" + jugador.getArmadura(Armadura.PIERNAS).getDesc());
					textos[6].setForeground(Item.coloresR[jugador.getArmadura(Armadura.PIERNAS).getRareza()]);
					
					botonesInfo[6].setVisible(true);
					botonesInfo[6].addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							generarLaminaInfo(jugador.getArmadura(Armadura.PIERNAS), true);

						}
					
					});
					
			    } if(jugador.getArmadura(Armadura.PIES)!=null) {
			    	
				    textos[7].setText(jugador.getArmadura(Armadura.PIES).getNombre() + "\n" + jugador.getArmadura(Armadura.PIES).getDesc());
					textos[7].setForeground(Item.coloresR[jugador.getArmadura(Armadura.PIES).getRareza()]);
					
					botonesInfo[7].setVisible(true);
					botonesInfo[7].addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							generarLaminaInfo(jugador.getArmadura(Armadura.PIES), true);

						}
					
					});
					
			    }
				
				int danyoArma=0, danyoArmor=0, defensaArma=0, defensaArmor=0, velArma=0, velArmor=0, critArma=0, critArmor=0;
				if(jugador.getArma()!=null) {
					
					danyoArma=jugador.getArma().getDanyo();
					defensaArma=jugador.getArma().getDefensa();
					velArma=jugador.getArma().getVelocidad();
					critArma=jugador.getArma().getCritico();
					
				}
				
				for(Armadura a:jugador.getArmaduras()) {
					
					danyoArmor+=a.getDanyo();
					defensaArmor+=a.getDefensa();
					velArma+=a.getVelocidad();
					critArma+=a.getCritico();
				
				}
				
				int danyoJugador=jugador.getDanyo()+danyoArma+danyoArmor;
				int defJugador=jugador.getDefensa()+defensaArma+defensaArmor;
				int velJugador=jugador.getVelocidad()+velArma+velArmor;
				int critJugador=jugador.getCritico()+critArma+critArmor;
				int suerteJugador=jugador.getSuerte();

				datosJugador[0]=new JLabel("Daño: " + danyoJugador, JLabel.CENTER);
				datosJugador[1]=new JLabel(jugador.getNombre(), JLabel.CENTER);
				datosJugador[2]=new JLabel("Defensa: " + defJugador, JLabel.CENTER);
				datosJugador[3]=new JLabel("Velocidad: " + velJugador, JLabel.CENTER);
				datosJugador[4]=new JLabel("Suerte: " + suerteJugador, JLabel.CENTER);
				datosJugador[5]=new JLabel("Probabilidad crítico: " + critJugador + "%", JLabel.CENTER);

				for(JLabel l:datosJugador) l.setFont(fuenteMediana);
				
				datosJugador[1].setFont(fuenteGrande);
				datosJugador[1].setForeground(Item.coloresR[zona]);

				laminaJugador.add(datosJugador[0]);
				laminaJugador.add(datosJugador[1]);
				laminaJugador.add(datosJugador[2]);
				laminaJugador.add(datosJugador[3]);
				laminaJugador.add(datosJugador[4]);
				laminaJugador.add(datosJugador[5]);
			    
			}
			
		}
		
		private void AtaqueJ(int habilidad) {
			
			if(jugador.getMovimientos()>=enemigos.get(r).getMovimientos()) TurnoJ=true;
										
			int danyoArma=0, danyoArmor=0, bonusVel=0, bonusCrit=0;
			if(jugador.getArma()!=null) {
				
				danyoArma=jugador.getArma().getDanyo();
				bonusVel=jugador.getArma().getVelocidad();
				bonusCrit=jugador.getArma().getCritico();
				
			}
			
			for(Armadura a:jugador.getArmaduras()) {
				
				danyoArmor+=a.getDanyo();
				bonusVel+=a.getVelocidad();
				bonusCrit+=a.getCritico();
			
			}
			
			int danyoJugador=jugador.getDanyo()+danyoArma+danyoArmor;
			
			if (habilidad==0) jugador.setDanyo(danyoJugador, bonusVel, bonusCrit, enemigos.get(r).getDefensa(), enemigos.get(r).getVelocidad());
			else jugador.setDanyo(danyoJugador*5, bonusVel, bonusCrit, enemigos.get(r).getDefensa(), 0);
			enemigos.get(r).setDanyos(jugador.getDanyoAtaque());
			VidaE.setValue(enemigos.get(r).getVida());
				
			jugador.reducirMovimientos(enemigos.get(r).getVelocidad());
				
			if(habilidad==0) anyadirTextoC("\n¡" + jugador.getNombre() + " ha atacado!", Color.white);
			else anyadirTextoC("\n¡" + jugador.getNombre() + " ha realizado un ataque especial!", Color.white);
			
			if(Luchador.esquivado) anyadirTextoC("\n¡" + enemigos.get(r).getNombre() + " ha esquivado el ataque!", Color.cyan);
			else if(Luchador.critico) anyadirTextoC("\n¡" + jugador.getNombre() + " ha realizado un golpe crítico!", Color.yellow);
							
			if(jugador.getMovimientos()<=0&&enemigos.get(r).getVida()>0) turnoE();
			for(Consumible c:consumibles) habilidadConsumible(c);
			
			if(enemigos.get(r).getVida()<=0) {
				
				habilidadC=1;
				evento=EVENTO;
				laminaAcciones.setVisible(false);
				laminaE=new LaminaEvento(0);
				laminaJ.add(laminaE, BorderLayout.CENTER);
									
				laminaI.actualizarInventario();
				
				Exp.setValue((int) jugador.getExp());
				Exp.setMaximum((int) jugador.getExpRequerida());
				textoExp.setText("Experiencia (Nivel " + jugador.getNivel() + ") (" + jugador.getExp() + "/" + jugador.getExpRequerida() + ")");
				
				textoVida.setText("Puntos de vida (" + jugador.getVida() + "/" + jugador.getVidaMax() + ")");
				VidaJ.setMaximum(jugador.getVidaMax());
				VidaJ.setValue(jugador.getVida());
				
				textoFCE.setText("FCE (" + jugador.getFCE() + "/" + jugador.getFCEMax() + ")");
				FCE.setMaximum(jugador.getFCEMax());
				FCE.setValue(jugador.getFCE());

				laminaCentral.setVisible(false);
				
				jugador.setMovimientos(bonusVel);
				enemigos.get(r).setMovimientos(0);
				
				enemigos.get(r).recuperar();
				
				textoCombate.setText("");
				
			} else if(jugador.getVida()<=0) muerte();
			else temporizador.start();
						
		}
		
		private class UsarConsumible implements ActionListener {
						
			public void actionPerformed(ActionEvent e) {
								
				laminaCentral.setVisible(false);
				laminaI.setVisible(false);
				laminaG.setVisible(false);
				
				botonInventario.setText("Abrir inventario");
				
				laminaC=new LaminaConsumibles();
				
				laminaJ.add(laminaC, BorderLayout.CENTER);
				laminaC.setVisible(true);
				
			}
			
		}
		
		private class LaminaConsumibles extends JPanel {
			
			private int contador=0;
			
			private JButton botonV;
			private JButton[] botonesC=new JButton[consumibles.size()];
			
			LaminaConsumibles() {

				setBackground(colorPrincipal);
				contador=0;
				
				for(Consumible c:consumibles) {

					if(c.getCantidad()>0) {
						
						if(!maldicion) botonesC[contador]=new JButton(c.getNombre() + " (" + c.getDesc() + ") " + "(Regenera " + c.getCuracion()*habilidadC + " puntos de vida) (Unidades: " + c.getCantidad() + ")");
						else botonesC[contador]=new JButton(c.getNombre() + " (" + c.getDesc() + ") " + "(Regenera " + -c.getCuracion()*habilidadC + " puntos de vida) (Unidades: " + c.getCantidad() + ")");
					
						botonesC[contador].setFont(fuentePequenyita);
						botonesC[contador].setForeground(Item.coloresR[c.getRareza()]);
						
						botonesC[contador].addActionListener(new ActionListener() {
							
							public void actionPerformed(ActionEvent e) {
								
								jugador.recuperarFCE();
								
								textoFCE.setText("FCE (" + jugador.getFCE() + "/" + jugador.getFCEMax() + ")");
								FCE.setMaximum(jugador.getFCEMax());
								FCE.setValue(jugador.getFCE());
								
								if(!maldicion) jugador.curar(c.consumir()*habilidadC);
								else jugador.curar(-c.consumir()*habilidadC);
								
								VidaJ.setValue(jugador.getVida());
								textoVida.setText("Puntos de vida (" + jugador.getVida() + "/" + jugador.getVidaMax() + ")");
								
								setVisible(false);

								if(evento==-1) {
									
									/*try {

										URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Consumir.wav");
										AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
										clip2.close();
								        clip2.open(audioIn);
								        clip2.start();
								        
									} catch (UnsupportedAudioFileException e1) {
										e1.printStackTrace();
									} catch (IOException e2) {
										e2.printStackTrace();
									} catch (LineUnavailableException e3) {
										e3.printStackTrace();
									}*/
									
									anyadirTextoC("\n" + jugador.getNombre() + " ha consumido " + c.getNombre(), Color.pink);
									laminaCentral.setVisible(true);
									jugador.reducirMovimientos(enemigos.get(r).getVelocidad());
									if(jugador.getMovimientos()<=0&&jugador.getVida()>0) turnoE();

									for(Consumible c1:consumibles) {
										
										if(!c.getNombre().contentEquals(c1.getNombre())) habilidadConsumible(c1);
									
									}

									if(c.getProlongado()) c.setTurnosMax();
									
								} else {
									
									laminaC=new LaminaConsumibles();									
									laminaJ.add(laminaC, BorderLayout.CENTER);
									laminaC.setVisible(true);
									
								}
								
								habilidadC=1;
								if(jugador.getVida()<=0) muerte();
								
							}
						
						});
						
						add(botonesC[contador]);
											
					}
					
					contador++;
					
				}
				
				botonV=new JButton("Volver");
				botonV.setFont(fuenteMediana);
				
				botonV.addActionListener(new ActionListener() {
					
					public void actionPerformed(ActionEvent e) {
						
						setVisible(false);
						
						if(evento==COFRE) laminaCofre.setVisible(true);
						else if(evento==VENDEDOR) laminaVendedor.setVisible(true);
						else if(evento==EVENTO) laminaE.setVisible(true);
						else if(evento==COMPRADOR) laminaComprador.setVisible(true);
						else if(guardando) laminaG.setVisible(true);
						else if(informando) laminaInfo.setVisible(true);
						else laminaCentral.setVisible(true);
						
					}
					
				});
				
				add(botonV);
				
			}
			
		}
		
		private class LaminaCofre extends JPanel {
			
			private Cofre cofre;
			
			private JPanel laminaNorte, laminaAbierto, laminaAccionesC;
			private JLabel textoCofre, textoObtencion, textoMonedas, textoArma, textoArmadura, textoConsumible;
			private JButton botonAbrir, botonDejar, botonSi, botonNo, botonInfo;
			
			private ActionListener oyenteArmas, oyenteInfoArma, oyenteInfoArmor;
			
			LaminaCofre() {
				
				setBackground(colorPrincipal);
				setLayout(new BorderLayout());
				
				laminaNorte=new JPanel();
				laminaAbierto=new JPanel();
				
				cofre=cofres[Item.generarRareza(jugador.getSuerte(), zona)];

				laminaAccionesC=new JPanel() {
					
					public void paintComponent(Graphics g) {
						
						super.paintComponent(g);

						try {

							Image ICofre=ImageIO.read(this.getClass().getResource("/RogueLikeRemake/Imagenes/Cofre" + (cofre.getRareza()+1) + ".png"));
							g.drawImage(ICofre, anchura/4, 0, anchura/2, altura/2, null);

						}
						
						catch(IOException e) {
							
							e.printStackTrace();
							
						}
									
					}
					
				};

				laminaNorte.setBackground(colorPrincipal);
				laminaAccionesC.setBackground(colorPrincipal);
				laminaAbierto.setBackground(colorPrincipal);

				laminaAbierto.setLayout(new GridLayout(5,0));
				
				textoCofre=new JLabel("¡Has encontrado un " + cofre.getNombre() + "!");
				textoCofre.setFont(fuenteNegra);
				textoCofre.setForeground(Item.coloresR[cofre.getRareza()]);
								
				botonAbrir=new JButton("Abrir");
				botonAbrir.setFont(fuenteMediana);
				
				botonAbrir.addActionListener(new ActionListener() {
					
					public void actionPerformed(ActionEvent e) {
						
						if(aleatorio.nextInt(100)+jugador.getSuerte()<25) {
							
							generarEnemigo(enemigos.size()-mimicos.size()-1+cofre.getRareza());
								
							setVisible(false);
							laminaAcciones.setVisible(true);
							laminaCentral.setVisible(true);
							
							if(enemigos.get(r).getNombre().contains("Mímico demoníaco")||enemigos.get(r).getNombre().contains("Mímico gucci")) {
								
								try {

									URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Mimico.wav");
									AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
									clip.close();
								    clip.open(audioIn);
								    clip.start();
								        
								} catch (UnsupportedAudioFileException e1) {
									e1.printStackTrace();
								} catch (IOException e2) {
									e2.printStackTrace();
								} catch (LineUnavailableException e3) {
									e3.printStackTrace();
								}
								
							}
							
							evento=-1;
							
						} else {
							
							generarEnemigo(generadorE());
							
							laminaNorte.setVisible(false);
							
							botonAbrir.setVisible(false);
							botonDejar.setVisible(false);
							
							cofre.abrir(armas, armaduras, consumibles, jugador.getSuerte(), zona);
							
							textoObtencion=new JLabel("Has obtenido:", JLabel.CENTER);
							textoObtencion.setFont(fuenteGrande);

							textoMonedas=new JLabel(Cofre.monedas + " monedas", JLabel.CENTER);
							textoMonedas.setFont(fuenteMediana);
							textoMonedas.setForeground(new Color(255,215,0));
							
							textoArma=new JLabel("-x1 " + armas.get(Cofre.arma).getNombre(), JLabel.CENTER);
							textoArma.setFont(fuenteMediana);
							textoArma.setForeground(Item.coloresR[armas.get(Cofre.arma).getRareza()]);

							textoArmadura=new JLabel("-x1 " + armaduras.get(Cofre.armadura).getNombre(), JLabel.CENTER);
							textoArmadura.setFont(fuenteMediana);
							textoArmadura.setForeground(Item.coloresR[armaduras.get(Cofre.armadura).getRareza()]);

							textoConsumible=new JLabel("-x" + Cofre.cantidadConsumible + " " + consumibles.get(Cofre.consumible).getNombre(), JLabel.CENTER);
							textoConsumible.setFont(fuenteMediana);
							textoConsumible.setForeground(Item.coloresR[consumibles.get(Cofre.consumible).getRareza()]);
			
							add(laminaAbierto, BorderLayout.NORTH);
							laminaAbierto.add(textoObtencion);
							laminaAbierto.add(textoMonedas);
							laminaAbierto.add(textoArma);
							laminaAbierto.add(textoArmadura);
							laminaAbierto.add(textoConsumible);
							
							JButton botonAceptar=new JButton("Aceptar");
							botonAceptar.setFont(fuenteMediana);

							botonAceptar.addActionListener(new ActionListener() {
								
								public void actionPerformed(ActionEvent e) {
									
									textoMonedas.setVisible(false);
									textoArma.setVisible(false);
									textoArmadura.setVisible(false);
									textoConsumible.setVisible(false);
									
									botonAceptar.setVisible(false);
									
									jugador.obtenerMonedas(Cofre.monedas);
									
									for(int i=0;i<Cofre.cantidadConsumible;i++) consumibles.get(Cofre.consumible).aumentarUnidad();
									
									laminaI.actualizarInventario();

									botonInfo=new JButton("Información");
									botonInfo.setFont(fuenteGrande);
									botonSi=new JButton("Sí");
									botonSi.setFont(fuenteGrande);
									botonNo=new JButton("No");
									botonNo.setFont(fuenteGrande);
									
									laminaAccionesC.add(botonSi);
									laminaAccionesC.add(botonInfo);
									laminaAccionesC.add(botonNo);
									
									textoObtencion.setText("¿Quieres equiparte " + armas.get(Cofre.arma).getNombre() + "?");
									textoObtencion.setForeground(Item.coloresR[armas.get(Cofre.arma).getRareza()]);
									
									oyenteArmas=new escuchaArmas();
									oyenteInfoArma=new escuchaInfoArmas();
									oyenteInfoArmor=new escuchaInfoArmor();
									
									botonInfo.addActionListener(oyenteInfoArma);
									botonSi.addActionListener(oyenteArmas);
									botonNo.addActionListener(new ActionListener() {
										
										public void actionPerformed(ActionEvent e) {

											textoObtencion.setText("¿Quieres equiparte " + armaduras.get(Cofre.armadura).getNombre() + "?");
											textoObtencion.setForeground(Item.coloresR[armaduras.get(Cofre.armadura).getRareza()]);
											
											botonInfo.removeActionListener(oyenteInfoArma);
											botonInfo.addActionListener(oyenteInfoArmor);
											botonSi.removeActionListener(oyenteArmas);
											botonSi.addActionListener(new escuchaArmaduras());
											botonNo.addActionListener(new escuchaNo());
											
										}
									
									});
																										
								}
							
							});
							
							laminaAccionesC.add(botonAceptar);
							
						}
						
					}
					
				});
								
				botonDejar=new JButton("Dejar");
				botonDejar.setFont(fuenteMediana);
				
				botonDejar.addActionListener(new ActionListener() {
					
					public void actionPerformed(ActionEvent e) {
						
						generarEnemigo(generadorE());

						setVisible(false);
						generarLaminaGuardar();

					}
					
				});
				
				add(laminaNorte, BorderLayout.NORTH);
				add(laminaAccionesC, BorderLayout.CENTER);
				
				laminaNorte.add(textoCofre);
				laminaAccionesC.add(botonAbrir);
				laminaAccionesC.add(botonDejar);
				
				setVisible(true);
				
			}
			
			private class escuchaInfoArmas implements ActionListener {

				public void actionPerformed(ActionEvent e) {
					
					generarLaminaInfo(armas.get(Cofre.arma), false);
					
				}
				
			}
			
			private class escuchaInfoArmor implements ActionListener {

				public void actionPerformed(ActionEvent e) {
					
					generarLaminaInfo(armaduras.get(Cofre.armadura), false);
					
				}
				
			}
			
			private class escuchaArmas implements ActionListener {

				public void actionPerformed(ActionEvent e) {
					
					jugador.setArma(armas.get(Cofre.arma));
					laminaI.actualizarInventario();

					textoObtencion.setText("¿Quieres equiparte " + armaduras.get(Cofre.armadura).getNombre() + "?");
					textoObtencion.setForeground(Item.coloresR[armaduras.get(Cofre.armadura).getRareza()]);

					botonInfo.removeActionListener(oyenteInfoArma);
					botonInfo.addActionListener(oyenteInfoArmor);
					botonSi.removeActionListener(oyenteArmas);
					botonSi.addActionListener(new escuchaArmaduras());
					botonNo.addActionListener(new escuchaNo());
					
				}
				
			}
			
			private class escuchaArmaduras implements ActionListener {

				public void actionPerformed(ActionEvent e) {
					
					jugador.setArmadura(armaduras.get(Cofre.armadura));
					laminaI.actualizarInventario();

					setVisible(false);
					generarLaminaGuardar();
					
				}
				
			}
			
			private class escuchaNo implements ActionListener {

				public void actionPerformed(ActionEvent e) {

					setVisible(false);
					generarLaminaGuardar();
					
				}
				
			}
			
		}
		
		private class LaminaVendedor extends JPanel {
			
			private Vendedor vendedor;
			
			private JPanel laminaNorte, laminaTienda, laminaAccionesV;
			
			private JLabel textoVendedor, textoTienda, textoMonedas, texto7;
			private JButton botonComprar, botonIgnorar, botonSalir;
			
			private JButton[] botonObjetos, botonRobar, botonInfo;
			
			private Item[] objetosVendedor;
			private int[] precioObjetos;
			
			LaminaVendedor() {
				
				setBackground(colorPrincipal);
				setLayout(new BorderLayout());
				
				vendedor=new Vendedor();
				
				laminaNorte=new JPanel();
				laminaTienda=new JPanel();
				
				laminaAccionesV=new JPanel() {
					
					public void paintComponent(Graphics g) {
						
						super.paintComponent(g);

						try {

							Image IVendedir=ImageIO.read(this.getClass().getResource("/RogueLikeRemake/Imagenes/Vendedor.png"));
							g.drawImage(IVendedir, anchura/4, 0, anchura/2, altura/2, null);

						} catch(IOException e) {
							
							e.printStackTrace();
							
						}
									
					}
					
				};

				laminaNorte.setBackground(colorPrincipal);
				laminaAccionesV.setBackground(colorPrincipal);
				laminaTienda.setBackground(colorPrincipal);

				laminaTienda.setLayout(new GridLayout(6,2));
								
				textoVendedor=new JLabel("¡Has encontrado un vendedor deambulante!");
				textoVendedor.setFont(fuenteNegra);
				textoVendedor.setForeground(Color.green);
								
				botonComprar=new JButton("Comprar");
				botonComprar.setFont(fuenteMediana);
				
				vendedor.setObjetos(objetos, jugador.getSuerte(), zona);
				
				objetosVendedor=new Item[vendedor.getCantidadObjetos()];
				precioObjetos=new int[vendedor.getCantidadObjetos()];
				botonObjetos=new JButton[5];
				botonRobar=new JButton[5];
				botonInfo=new JButton[5];
				
				for(int i=0; i<objetosVendedor.length; i++) {
					
					objetosVendedor[i]=objetos.get(vendedor.getObjeto(i));
					precioObjetos[i]=objetosVendedor[i].getPrecio()+(objetosVendedor[i].getPrecio()*(aleatorio.nextInt(41)-20))/100;
					
				}
				
				botonComprar.addActionListener(new ActionListener() {
										
					public void actionPerformed(ActionEvent e) {
						
						laminaNorte.setVisible(false);
						
						botonComprar.setVisible(false);
						botonIgnorar.setVisible(false);
												
						textoTienda=new JLabel("Elige que quieres comprar:", JLabel.CENTER);
						textoTienda.setFont(fuenteGrande);
						textoMonedas=new JLabel("Tienes " + jugador.getMonedas() + " monedas", JLabel.CENTER);
						textoMonedas.setFont(fuenteGrande);
						textoMonedas.setForeground(new Color(255,215,0));
						texto7=new JLabel("7", JLabel.CENTER);

						add(laminaTienda, BorderLayout.NORTH);
						laminaTienda.add(textoTienda);
						laminaTienda.add(textoMonedas);
						laminaTienda.add(texto7);

						for(int i=0; i<vendedor.getCantidadObjetos(); i++) {
							
							Item objeto=objetos.get(vendedor.getObjeto(i));
							int precio=precioObjetos[i];
							int idBoton=i;
							
							botonObjetos[i]=new JButton(objeto.getNombre() + " (" +  precio + " monedas)");
							botonObjetos[i].setFont(fuentePequenya);
							botonObjetos[i].setForeground(Item.coloresR[objeto.getRareza()]);
							
							if(objeto.getTipo()==Item.ARMA||objeto.getTipo()==Item.ARMADURA) {
								
								botonObjetos[i].setText(botonObjetos[i].getText());
								
								botonInfo[i]=new JButton("Información");
								botonInfo[i].setFont(fuenteMediana);
								botonInfo[i].addActionListener(new ActionListener() {
									
									public void actionPerformed(ActionEvent e) {
										
										generarLaminaInfo((Equipable) objeto, false);
										
									}
								
								});
								
							} else if(objeto.getTipo()==Item.CONSUMIBLE) {
								
								Consumible consumible=(Consumible) objeto;
								consumible.setStock();
								
								if(!maldicion) botonInfo[i]=new JButton("(Regenera " + consumibles.get(objeto.getId()).getCuracion() + " puntos de vida) (Stock: " + consumible.getStock() + ")");
								else botonInfo[i]=new JButton("(Regenera " + -consumibles.get(objeto.getId()).getCuracion() + " puntos de vida) (Stock: " + consumible.getStock() + ")");
								botonInfo[i].setFont(fuentePequenya);
								
							}
							
							botonObjetos[i].addActionListener(new ActionListener() {
								
								public void actionPerformed(ActionEvent e) {

									if(jugador.getMonedas()>precio) {
										
										JOptionPane.showMessageDialog(MarcoJuego.this, "¡Has comprado " + objeto.getNombre() + "!", "", JOptionPane.INFORMATION_MESSAGE);
										
										jugador.comprarObjeto(precio);
										
										if(objeto.getTipo()==Item.ARMA) {
											
											jugador.setArma(armas.get(objeto.getId()));
											laminaVendedor.botonObjetos[idBoton].setVisible(false);
											laminaVendedor.botonRobar[idBoton].setVisible(false);
											laminaVendedor.botonInfo[idBoton].setVisible(false);

										} else if(objeto.getTipo()==Item.ARMADURA) {
											
											jugador.setArmadura(armaduras.get(objeto.getId()));
											laminaVendedor.botonObjetos[idBoton].setVisible(false);
											laminaVendedor.botonRobar[idBoton].setVisible(false);
											laminaVendedor.botonInfo[idBoton].setVisible(false);

										} else {
											
											consumibles.get(objeto.getId()).aumentarUnidad();
											
											Consumible consumible=(Consumible) objeto;
											consumible.reducirStock();
											
											if(consumible.getStock()>0) {
												
												if(!maldicion) laminaVendedor.botonInfo[idBoton].setText("(Regenera " + consumibles.get(objeto.getId()).getCuracion() + " puntos de vida) (Stock: " + consumible.getStock() + ")");
												else laminaVendedor.botonInfo[idBoton].setText("(Regenera " + -consumibles.get(objeto.getId()).getCuracion() + " puntos de vida) (Stock: " + consumible.getStock() + ")");
											} else {
												
												laminaVendedor.botonObjetos[idBoton].setVisible(false);
												laminaVendedor.botonRobar[idBoton].setVisible(false);
												laminaVendedor.botonInfo[idBoton].setVisible(false);

											}
											
										}
										
										textoMonedas.setText("Tienes " + jugador.getMonedas() + " monedas");
										laminaI.actualizarInventario();
										
									}
									
									else JOptionPane.showMessageDialog(MarcoJuego.this, "No tienes dinero suficiente para comprar este objeto", "", JOptionPane.ERROR_MESSAGE);
									
								}
							
							});
							
							laminaTienda.add(botonObjetos[i]);
							laminaTienda.add(botonInfo[i]);
							
							botonRobar[i]=new JButton("Robar");
							botonRobar[i].setFont(fuenteMediana);
							botonRobar[i].setForeground(new Color(139,0,0));
							
							botonRobar[i].addActionListener(new ActionListener() {
								
								public void actionPerformed(ActionEvent e) {
									
									JOptionPane.showMessageDialog(MarcoJuego.this, "¡Has robado " + objeto.getNombre() + "!", "", JOptionPane.INFORMATION_MESSAGE);
									laminaAcciones.setVisible(true);

									try {

										URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Pillager.wav");
										AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
										clip.close();
								        clip.open(audioIn);
								        clip.start();
								        
									} catch (UnsupportedAudioFileException e1) {
										e1.printStackTrace();
									} catch (IOException e2) {
										e2.printStackTrace();
									} catch (LineUnavailableException e3) {
										e3.printStackTrace();
									}
													
									if(objeto.getTipo()==Item.ARMA) jugador.setArma(armas.get(objeto.getId()));
									else if(objeto.getTipo()==Item.ARMADURA) jugador.setArmadura(armaduras.get(objeto.getId()));
									else {
										
										Consumible consumible=(Consumible) objeto;
										while(consumible.getStock()>0) {
											
											consumibles.get(objeto.getId()).aumentarUnidad();
											consumible.reducirStock();
											
										}
									
									}
									
									laminaI.actualizarInventario();
									
									for(int i=objeto.getRareza();i>=0;i--) enemigos.get(enemigos.size()-1).subirNivel();
									generarEnemigo(enemigos.size()-1);
									
									setVisible(false);
									laminaAcciones.setVisible(true);
									laminaCentral.setVisible(true);
									evento=-1;
								
								}
							
							});
							
							laminaTienda.add(botonRobar[i]);

						} for(int i=vendedor.getCantidadObjetos(); i<5; i++) {
							
							botonObjetos[i]=new JButton("");
							botonObjetos[i].setVisible(false);
							laminaTienda.add(botonObjetos[i]);
							
							botonRobar[i]=new JButton("");
							botonRobar[i].setVisible(false);
							laminaTienda.add(botonRobar[i]);

						}

												
						botonSalir=new JButton("Salir");
						botonSalir.setFont(fuenteMediana);

						botonSalir.addActionListener(new ActionListener() {
							
							public void actionPerformed(ActionEvent e) {
								
								generarEnemigo(generadorE());

								setVisible(false);
								generarLaminaGuardar();
							
							}
						
						});
						
						laminaAccionesV.add(botonSalir);
						
					}
					
				});
								
				botonIgnorar=new JButton("Ignorar");
				botonIgnorar.setFont(fuenteMediana);
				
				botonIgnorar.addActionListener(new ActionListener() {
					
					public void actionPerformed(ActionEvent e) {
						
						generarEnemigo(generadorE());

						setVisible(false);
						generarLaminaGuardar();

					}
					
				});
				
				add(laminaNorte, BorderLayout.NORTH);
				add(laminaAccionesV, BorderLayout.CENTER);
				
				laminaNorte.add(textoVendedor);
				laminaAccionesV.add(botonComprar);
				laminaAccionesV.add(botonIgnorar);
				
				setVisible(true);
				
			}
		
		}
		
		private class LaminaHerrero extends JPanel {
						
			private JPanel laminaNorte, laminaHerreria, laminaAccionesH;
			
			private JLabel textoHerrero, textoHerreria, textoMonedas;
			private JButton botonMejorar, botonIgnorar, botonSalir;
			
			private JButton[] botonObjetos;
			
			private Equipable[] objetosHerrero;
			private int[] precioObjetos;
			
			LaminaHerrero() {
				
				setBackground(colorPrincipal);
				setLayout(new BorderLayout());
								
				laminaNorte=new JPanel();
				laminaHerreria=new JPanel();
				
				laminaAccionesH=new JPanel() {
					
					public void paintComponent(Graphics g) {
						
						super.paintComponent(g);

						try {

							Image IVendedir=ImageIO.read(this.getClass().getResource("/RogueLikeRemake/Imagenes/Herrero.png"));
							g.drawImage(IVendedir, anchura/4, 0, anchura/2, altura/2, null);

						} catch(IOException e) {
							
							e.printStackTrace();
							
						}
									
					}
					
				};

				laminaNorte.setBackground(colorPrincipal);
				laminaAccionesH.setBackground(colorPrincipal);
				laminaHerreria.setBackground(colorPrincipal);

				laminaHerreria.setLayout(new GridLayout(5,1));
								
				textoHerrero=new JLabel("¡Has encontrado un herrero!");
				textoHerrero.setFont(fuenteNegra);
				textoHerrero.setForeground(Color.darkGray);
								
				botonMejorar=new JButton("Mejorar");
				botonMejorar.setFont(fuenteMediana);
				botonMejorar.addActionListener(new ActionListener() {
										
					public void actionPerformed(ActionEvent e) {
						
						laminaNorte.setVisible(false);
						
						botonMejorar.setVisible(false);
						botonIgnorar.setVisible(false);
												
						textoHerreria=new JLabel("Elige que quieres mejorar:", JLabel.CENTER);
						textoHerreria.setFont(fuenteGrande);
						textoMonedas=new JLabel("Tienes " + jugador.getMonedas() + " monedas", JLabel.CENTER);
						textoMonedas.setFont(fuenteGrande);
						textoMonedas.setForeground(new Color(255,215,0));

						add(laminaHerreria, BorderLayout.NORTH);
						laminaHerreria.add(textoHerreria);
						laminaHerreria.add(textoMonedas);

						botonObjetos=new JButton[7];
						objetosHerrero=new Equipable[7];
						precioObjetos=new int[7];
						
						try {
							objetosHerrero[0]=jugador.getArma();
						} catch(NullPointerException e1) {}
						try {
							objetosHerrero[1]=jugador.getArmadura(Armadura.PIES);
						} catch(NullPointerException e1) {}
						try {
							objetosHerrero[2]=jugador.getArmadura(Armadura.PIERNAS);
						} catch(NullPointerException e1) {}
						try {
							objetosHerrero[3]=jugador.getArmadura(Armadura.PECHO);
						} catch(NullPointerException e1) {}
						try {
							objetosHerrero[4]=jugador.getArmadura(Armadura.CABEZA);
						} catch(NullPointerException e1) {}
						try {
							objetosHerrero[5]=jugador.getArmadura(Armadura.BRAZOS);
						} catch(NullPointerException e1) {}
						try {
							objetosHerrero[6]=jugador.getArmadura(Armadura.ESPALDA);
						} catch(NullPointerException e1) {}
							
						for(int i=0; i<objetosHerrero.length; i++) {
							
							try {
								precioObjetos[i]=(int) ((objetosHerrero[i].getPrecio()+(objetosHerrero[i].getPrecio()*(aleatorio.nextInt(41)-20))/100) * 1.2);
							} catch(NullPointerException e1) {}
						
						}
						
						for(int i=0; i<7; i++) {
							
							try {
								Item objeto=objetosHerrero[i];
								int precio=precioObjetos[i];
								int idBoton=i;
								
								botonObjetos[i]=new JButton(objeto.getNombre() + " (" +  precio + " monedas)");
								botonObjetos[i].setFont(fuentePequenya);
								botonObjetos[i].setForeground(Item.coloresR[objeto.getRareza()]);
								
								botonObjetos[i].addActionListener(new ActionListener() {
									
									public void actionPerformed(ActionEvent e) {

										if(jugador.getMonedas()>precio) {
											
											JOptionPane.showMessageDialog(MarcoJuego.this, "¡Has mejorado " + objeto.getNombre() + "!", "", JOptionPane.INFORMATION_MESSAGE);
											jugador.obtenerMonedas(-precio);
											
											if(objeto.getTipo()==Item.ARMA) {
												
												Arma arma=new Arma(jugador.getArma().getNombre(), jugador.getArma().getDescSimple(), jugador.getArma().getRareza(), jugador.getArma().getPrecio(), jugador.getArma().getDanyo(), jugador.getArma().getDefensa(), jugador.getArma().getVelocidad(), jugador.getArma().getCritico(), jugador.getArma().getZona(), jugador.getArma().getId());
												arma.subirZona(jugador.getArma().getZona()+1);
												jugador.setArma(arma);
												laminaHerrero.botonObjetos[idBoton].setVisible(false);

											} else {
												
												Armadura armor=(Armadura) objeto;
												int zona=armor.getZonaC();
												armor=new Armadura(jugador.getArmadura(zona).getNombre(), jugador.getArmadura(zona).getDescSimple(), jugador.getArmadura(zona).getRareza(), jugador.getArmadura(zona).getPrecio(), jugador.getArmadura(zona).getDefensa(), jugador.getArmadura(zona).getDanyo(), jugador.getArmadura(zona).getVelocidad(), jugador.getArmadura(zona).getCritico(), zona, jugador.getArmadura(zona).getZona(), jugador.getArmadura(zona).getId());
												armor.subirZona(jugador.getArma().getZona()+1);
												jugador.setArmadura(armor);
												laminaHerrero.botonObjetos[idBoton].setVisible(false);
												
											}
											
											textoMonedas.setText("Tienes " + jugador.getMonedas() + " monedas");
											laminaI.actualizarInventario();
											
										}
										
										else JOptionPane.showMessageDialog(MarcoJuego.this, "No tienes dinero suficiente para mejorar este objeto", "", JOptionPane.ERROR_MESSAGE);
										
									}
								
								});
								
								laminaHerreria.add(botonObjetos[i]);
								
							} catch(NullPointerException e1) {}
							


						} for(int i=7; i<5; i++) {
							
							botonObjetos[i]=new JButton("");
							botonObjetos[i].setVisible(false);
							laminaHerreria.add(botonObjetos[i]);

						}
												
						botonSalir=new JButton("Salir");
						botonSalir.setFont(fuenteMediana);

						botonSalir.addActionListener(new ActionListener() {
							
							public void actionPerformed(ActionEvent e) {
								
								generarEnemigo(generadorE());

								setVisible(false);
								generarLaminaGuardar();
							
							}
						
						});
						
						laminaAccionesH.add(botonSalir);
						
					}
					
				});
								
				botonIgnorar=new JButton("Ignorar");
				botonIgnorar.setFont(fuenteMediana);
				
				botonIgnorar.addActionListener(new ActionListener() {
					
					public void actionPerformed(ActionEvent e) {
						
						generarEnemigo(generadorE());

						setVisible(false);
						generarLaminaGuardar();

					}
					
				});
				
				add(laminaNorte, BorderLayout.NORTH);
				add(laminaAccionesH, BorderLayout.CENTER);
				
				laminaNorte.add(textoHerrero);
				laminaAccionesH.add(botonMejorar);
				laminaAccionesH.add(botonIgnorar);
				
				setVisible(true);
				
			}
		
		}
		
		private class LaminaComprador extends JPanel {
			
			private JPanel laminaNorte, laminaClientela, laminaAccionesC;
			
			private JLabel textoComprador, textoClientela, textoMonedas;
			private JButton botonVender, botonIgnorar, botonSalir;
			
			private JButton[] botonObjetos;
			
			private Equipable[] objetosComprador;
			private int[] precioObjetos;
			
			LaminaComprador() {
				
				setBackground(colorPrincipal);
				setLayout(new BorderLayout());
								
				laminaNorte=new JPanel();
				laminaClientela=new JPanel();
				
				laminaAccionesC=new JPanel() {
					
					public void paintComponent(Graphics g) {
						
						super.paintComponent(g);

						try {

							Image IVendedir=ImageIO.read(this.getClass().getResource("/RogueLikeRemake/Imagenes/Comprador.png"));
							g.drawImage(IVendedir, anchura/4, 0, anchura/2, altura/2, null);

						} catch(IOException e) {
							
							e.printStackTrace();
							
						}
									
					}
					
				};

				laminaNorte.setBackground(colorPrincipal);
				laminaAccionesC.setBackground(colorPrincipal);
				laminaClientela.setBackground(colorPrincipal);

				laminaClientela.setLayout(new GridLayout(5,1));
								
				textoComprador=new JLabel("¡Has encontrado un comprador!");
				textoComprador.setFont(fuenteNegra);
				textoComprador.setForeground(Color.darkGray);
								
				botonVender=new JButton("Vender");
				botonVender.setFont(fuenteMediana);
				botonVender.addActionListener(new ActionListener() {
										
					public void actionPerformed(ActionEvent e) {
						
						laminaNorte.setVisible(false);
						
						botonVender.setVisible(false);
						botonIgnorar.setVisible(false);
												
						textoClientela=new JLabel("Elige que quieres vender:", JLabel.CENTER);
						textoClientela.setFont(fuenteGrande);
						textoMonedas=new JLabel("Tienes " + jugador.getMonedas() + " monedas", JLabel.CENTER);
						textoMonedas.setFont(fuenteGrande);
						textoMonedas.setForeground(new Color(255,215,0));

						add(laminaClientela, BorderLayout.NORTH);
						laminaClientela.add(textoClientela);
						laminaClientela.add(textoMonedas);

						botonObjetos=new JButton[7];
						objetosComprador=new Equipable[7];
						precioObjetos=new int[7];
						
						try {
							objetosComprador[0]=jugador.getArma();
						} catch(NullPointerException e1) {}
						try {
							objetosComprador[1]=jugador.getArmadura(Armadura.PIES);
						} catch(NullPointerException e1) {}
						try {
							objetosComprador[2]=jugador.getArmadura(Armadura.PIERNAS);
						} catch(NullPointerException e1) {}
						try {
							objetosComprador[3]=jugador.getArmadura(Armadura.PECHO);
						} catch(NullPointerException e1) {}
						try {
							objetosComprador[4]=jugador.getArmadura(Armadura.CABEZA);
						} catch(NullPointerException e1) {}
						try {
							objetosComprador[5]=jugador.getArmadura(Armadura.BRAZOS);
						} catch(NullPointerException e1) {}
						try {
							objetosComprador[6]=jugador.getArmadura(Armadura.ESPALDA);
						} catch(NullPointerException e1) {}
							
						for(int i=0; i<objetosComprador.length; i++) {
							
							try {
								precioObjetos[i]=objetosComprador[i].getPrecio()+(objetosComprador[i].getPrecio()*(aleatorio.nextInt(501)))/100;
								if(caminoPuro) precioObjetos[i]*=100;
										
							} catch(NullPointerException e1) {}
						
						}
						
						for(int i=0; i<7; i++) {
							
							try {
								Item objeto=objetosComprador[i];
								int precio=precioObjetos[i];
								int idBoton=i;
								
								if(!caminoPuro) botonObjetos[i]=new JButton(objeto.getNombre() + " (" +  precio + " monedas)");
								else botonObjetos[i]=new JButton(objeto.getNombre() + " (" +  precio + " puntos de experiencia)");
									
								botonObjetos[i].setFont(fuentePequenya);
								botonObjetos[i].setForeground(Item.coloresR[objeto.getRareza()]);
								
								botonObjetos[i].addActionListener(new ActionListener() {
									
									public void actionPerformed(ActionEvent e) {

										JOptionPane.showMessageDialog(MarcoJuego.this, "¡Has vendido " + objeto.getNombre() + "!", "", JOptionPane.INFORMATION_MESSAGE);
										if(!caminoPuro) jugador.obtenerMonedas(precio);
										else jugador.obtenerExp(precio, enemigos.size());
										
										if(objeto.getTipo()==Item.ARMA) {
											
											jugador.setArma(null);
											laminaComprador.botonObjetos[idBoton].setVisible(false);

										} else {
											
											Armadura armor=(Armadura) objeto;
											int zona=armor.getZonaC();
											jugador.quitarArmadura(zona);
											laminaComprador.botonObjetos[idBoton].setVisible(false);
											
										} 
										
										textoMonedas.setText("Tienes " + jugador.getMonedas() + " monedas");
										textoExp.setText("Experiencia (Nivel " + jugador.getNivel() + ") (" + jugador.getExp() + "/" + jugador.getExpRequerida() + ")");
										Exp.setValue((int) jugador.getExp());
										Exp.setMaximum((int) jugador.getExpRequerida());
										laminaI.actualizarInventario();
										
									}
								
								});
								
								laminaClientela.add(botonObjetos[i]);
								
							} catch(NullPointerException e1) {}
							


						} for(int i=7; i<5; i++) {
							
							botonObjetos[i]=new JButton("");
							botonObjetos[i].setVisible(false);
							laminaClientela.add(botonObjetos[i]);

						}
												
						botonSalir=new JButton("Salir");
						botonSalir.setFont(fuenteMediana);

						botonSalir.addActionListener(new ActionListener() {
							
							public void actionPerformed(ActionEvent e) {
								
								generarEnemigo(generadorE());

								setVisible(false);
								generarLaminaGuardar();
							
							}
						
						});
						
						laminaAccionesC.add(botonSalir);
						
					}
					
				});
								
				botonIgnorar=new JButton("Ignorar");
				botonIgnorar.setFont(fuenteMediana);
				
				botonIgnorar.addActionListener(new ActionListener() {
					
					public void actionPerformed(ActionEvent e) {
						
						generarEnemigo(generadorE());

						setVisible(false);
						generarLaminaGuardar();

					}
					
				});
				
				add(laminaNorte, BorderLayout.NORTH);
				add(laminaAccionesC, BorderLayout.CENTER);
				
				laminaNorte.add(textoComprador);
				laminaAccionesC.add(botonVender);
				laminaAccionesC.add(botonIgnorar);
				
				setVisible(true);
				
			}
			
		}
		
		private class LaminaEvento extends JPanel {
			
			private JPanel laminaAccionesE, laminaAccionesN;
			private JLabel textoEvento, textoLoot, textoLMonedas, textoLItem, textoLExtra;
			private JButton botonAceptar, botonNegar, botonInfo;
			private Item objeto;
			
			private boolean objetoAceptado;
			
			LaminaEvento(int nEvento) {
				
				setBackground(colorPrincipal);
				setLayout(new BorderLayout());
				
				objetoAceptado=true;
				
				laminaAccionesE=new JPanel();
				laminaAccionesE.setBackground(colorPrincipal);
				laminaAccionesN=new JPanel(new GridLayout(5,0));
				laminaAccionesN.setBackground(colorPrincipal);

				textoEvento=new JLabel("", JLabel.CENTER);
				textoEvento.setFont(fuenteNegra);
				textoLoot=new JLabel("", JLabel.CENTER);
				textoLoot.setFont(fuenteNegra);
				textoLMonedas=new JLabel("", JLabel.CENTER);
				textoLMonedas.setFont(fuenteGrande);
				textoLItem=new JLabel("", JLabel.CENTER);
				textoLItem.setFont(fuenteGrande);
				textoLExtra=new JLabel("", JLabel.CENTER);
				textoLExtra.setFont(fuenteGrande);
				
				botonAceptar=new JButton("Aceptar");
				botonAceptar.setFont(fuenteGrande);
				botonNegar=new JButton("No");
				botonNegar.setFont(fuenteGrande);
				botonInfo=new JButton("Información");
				botonInfo.setFont(fuenteGrande);
				
				add(laminaAccionesE);
				add(laminaAccionesN, BorderLayout.NORTH);
				laminaAccionesN.add(textoEvento);
				laminaAccionesN.add(textoLoot);
				laminaAccionesN.add(textoLMonedas);
				laminaAccionesN.add(textoLItem);
				laminaAccionesN.add(textoLExtra);
				laminaAccionesE.add(botonAceptar);
				
				if(nEvento==0) {
					
					if(clip.isRunning()) clip.stop();
					
					if(enemigos.get(r).getNombre().contentEquals("Zoddus, el dios del rayo impar")||enemigos.get(r).getNombre().contentEquals("Puerta de Oddium")||enemigos.get(r).getNombre().contentEquals("Puerta de Oddín")||enemigos.get(r).getNombre().contentEquals("Impostor"))  {
						
						try {

							URL url = this.getClass().getResource("/RogueLikeRemake/Audios/NuevaZona.wav");
							AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
							clip2.close();
							clip2.open(audioIn);
							clip2.start();
					        
						} catch (UnsupportedAudioFileException e1) {
							e1.printStackTrace();
						} catch (IOException e2) {
							e2.printStackTrace();
						} catch (LineUnavailableException e3) {
							e3.printStackTrace();
						}
						
					}
					
					int monedasObtenidas=enemigos.get(r).getDropMonedas();
					objeto=objetos.get(aleatorio.nextInt(objetos.size()));
					while(objeto.getRareza()!=enemigos.get(r).getRareza()||objeto.getZonaI()>zona) objeto=objetos.get(aleatorio.nextInt(objetos.size()));

					textoEvento.setText("¡Has ganado!");
					textoEvento.setForeground(Color.orange);
					
					textoLoot.setText("Has obtenido: ");
					
					textoLMonedas.setText(monedasObtenidas + " monedas");
					textoLMonedas.setForeground(new Color(255,215,0));
					
					jugador.obtenerExp(enemigos.get(r).getDropExp(), enemigos.size());
					jugador.obtenerMonedas(monedasObtenidas);
					
					Luchador.dificultad++;
					
					if(Luchador.dificultad>=15) {
						
						enemigos.get(aleatorio.nextInt(enemigos.size())).subirNivel();
						for(int i=0;i<enemigos.size()-1;i++) enemigos.get(i).subirNivel();
						
						Jugador.dificultad-=15;
						
					}
					
					if(enemigos.get(r).getDropeaItem()) {
						
						textoLItem.setForeground(Item.coloresR[objeto.getRareza()]);

						if(objeto.getTipo()==Item.ARMA) {
							
							textoLItem.setText("-x1 " + objeto.getNombre());
							
							botonAceptar.addActionListener(new ActionListener() {
								
								public void actionPerformed(ActionEvent e) {
									
									botonAceptar.removeActionListener(this);

									textoLoot.setVisible(false);
									textoLMonedas.setVisible(false);
									textoLItem.setVisible(false);
									textoEvento.setText("¿Quieres equiparte " + objeto.getNombre() + "?");
									textoEvento.setForeground(Item.coloresR[objeto.getRareza()]);
									
									botonAceptar.setText("Sí");
									botonAceptar.addActionListener(new ActionListener() {
										
										public void actionPerformed(ActionEvent e) {
											
											if(objetoAceptado) jugador.setArma(armas.get(objeto.getId()));

										}
									
									});
									
									botonNegar.addActionListener(new ActionListener() {
										
										public void actionPerformed(ActionEvent e) {
											
											objetoAceptado=false;

										}
									
									});
									
									botonInfo.addActionListener(new escuchaInfoArmas());

									laminaAccionesE.add(botonInfo);
									laminaAccionesE.add(botonNegar);
									detectarSubidaLvl();

								}
							
							});
							
						} else if(objeto.getTipo()==Item.ARMADURA) {
							
							
							textoLItem.setText("-x1 " + objeto.getNombre());
							
							botonAceptar.addActionListener(new ActionListener() {
								
								public void actionPerformed(ActionEvent e) {
									
									botonAceptar.removeActionListener(this);

									textoLoot.setVisible(false);
									textoLMonedas.setVisible(false);
									textoLItem.setVisible(false);
									textoEvento.setText("¿Quieres equiparte " + objeto.getNombre() + "?");
									textoEvento.setForeground(Item.coloresR[objeto.getRareza()]);
									
									botonAceptar.setText("Sí");
									botonAceptar.addActionListener(new ActionListener() {
										
										public void actionPerformed(ActionEvent e) {
											
											if(objetoAceptado) jugador.setArmadura(armaduras.get(objeto.getId()));

										}
									
									});
									
									botonNegar.addActionListener(new ActionListener() {
										
										public void actionPerformed(ActionEvent e) {
											
											objetoAceptado=false;

										}
									
									});
									
									botonInfo.addActionListener(new escuchaInfoArmor());
									
									laminaAccionesE.add(botonInfo);
									laminaAccionesE.add(botonNegar);
									detectarSubidaLvl();

								}
							
							});
						
						} else {
							
							consumibles.get(objeto.getId()).setStock();
							textoLItem.setText("-x" + consumibles.get(objeto.getId()).getStock() + " " + objeto.getNombre());
							for(int i=consumibles.get(objeto.getId()).getStock();i>0;i--) consumibles.get(objeto.getId()).aumentarUnidad();
							
							detectarSubidaLvl();
							
						}
						
						laminaI.actualizarInventario();
						
					} else detectarSubidaLvl();
															
				} else if(nEvento==2) {
					
					textoEvento.setText("Te has tropezado y has perdido " + Math.round(jugador.getVidaMax()/10) + " puntos de vida");
					textoEvento.setForeground(Color.red);
										
					botonAceptar.addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							if(jugador.getVida()<=0) muerte();
							else generarLaminaGuardar();
							
							generarEnemigo(generadorE());

							setVisible(false);

						}
											
					});
					
				} else if(nEvento==3) {
										
					if(Math.round(jugador.getVidaMax()/5)+jugador.getVida()>jugador.getVidaMax()) {
						
						if(jugador.getVidaMax()-jugador.getVida()!=1) {
							
							textoEvento.setText("Has descansado en una hoguera y has recuperado " + (jugador.getVidaMax()-jugador.getVida()) + " puntos de vida");
						
						} else textoEvento.setText("Has descansado en una hoguera y has recuperado " + (jugador.getVidaMax()-jugador.getVida()) + " punto de vida");
													
					} else textoEvento.setText("Has descansado en una hoguera y has recuperado " + Math.round(jugador.getVidaMax()/5) + " puntos de vida");
					
					textoEvento.setForeground(new Color(255,215,0));
					generarEnemigo(generadorE());
					
					botonAceptar.addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							setVisible(false);
							generarLaminaGuardar();

						}
					
					});
					
				} else if(nEvento==4) {
					
					if(enemigos.get(r).getNombre().contentEquals("Zoddus, el dios del rayo impar")) {
						
						textoEvento.setText("Crees que una presencia maligna te está observando...");
						textoEvento.setForeground(new Color(139,0,0));
						textoLoot.setText("¿Quieres continuar por este camino?");
						textoLoot.setForeground(new Color(139,0,0));
						
					} else if (enemigos.get(r).getNombre().contentEquals("Impostor")) {
						
						textoEvento.setText("De repente, aparece la figura del Dios Oddium enfrente de ti");
						textoEvento.setForeground(Color.red);
						textoLoot.setText("Mereces un descanso, él se encargará de protegerte. ¿Quieres descansar?");
						textoLoot.setForeground(Color.red);
						
					} else {
						
						textoEvento.setText("Has encontrado un grabado en piedra con dos puertas a los lados");
						textoEvento.setForeground(Color.darkGray);
						textoLoot.setText("Ha llegado la hora de que el futuro Dios Impar tome una decisión");
						textoLoot.setForeground(Color.gray);
						textoLMonedas.setText("A la izquierda, empieza el verdadero camino de la peregrinación impar");
						textoLMonedas.setForeground(Color.gray);
						textoLMonedas.setFont(fuenteNegra);
						textoLItem.setText("A la derecha, se encuentra la más par de las oscuridades");
						textoLItem.setForeground(Color.gray);
						textoLItem.setFont(fuenteNegra);
						textoLExtra.setText("¿Qué puerta vas a cerrar?");
						textoLExtra.setForeground(new Color(139,0,0));
						textoLExtra.setFont(fuenteNegra);

					}
	
					laminaAccionesE.add(botonNegar);
					
					if(!enemigos.get(r).getNombre().contains("Puerta")) {
						
						botonAceptar.setText("Sí");
						botonAceptar.addActionListener(new ActionListener() {
							
							public void actionPerformed(ActionEvent e) {
								
								laminaE.setVisible(false);
								evento=5000;
								laminaG=new LaminaGuardar();
								laminaJ.add(laminaG);
								laminaG.setVisible(true);
								guardando=true;
							}
												
						});
						
						botonNegar.addActionListener(new ActionListener() {
							
							public void actionPerformed(ActionEvent e) {
								
								do {
									
									generarEnemigo(generadorE());
									
								} while (enemigos.get(r).getNombre().contentEquals("Zoddus, el dios del rayo impar")||enemigos.get(r).getNombre().contentEquals("Puerta de Oddium")||enemigos.get(r).getNombre().contentEquals("Puerta de Oddín")||enemigos.get(r).getNombre().contentEquals("Impostor"));
								
								setVisible(false);
								generarLaminaGuardar();

							}
												
						});
						
					} else {
						
						botonAceptar.setText("Ir a la izquierda");
						botonNegar.setText("Ir a la derecha");
						
						if(enemigos.get(r).getNombre().contains("Oddium")) {
							
							botonAceptar.addActionListener(new ActionListener() {
								
								public void actionPerformed(ActionEvent e) {
									
									caminoPuro=true;
									laminaE.setVisible(false);
									evento=5000;
									laminaG=new LaminaGuardar();
									laminaJ.add(laminaG);
									laminaG.setVisible(true);
									guardando=true;
								}
													
							});
							
							botonNegar.addActionListener(new ActionListener() {
								
								public void actionPerformed(ActionEvent e) {
									
									caminoPuro=false;
									generarEnemigo(r+1);
									laminaE.setVisible(false);
									evento=5000;
									laminaG=new LaminaGuardar();
									laminaJ.add(laminaG);
									laminaG.setVisible(true);
									guardando=true;
								}
													
							});
							
						} else {
							
							botonAceptar.addActionListener(new ActionListener() {
								
								public void actionPerformed(ActionEvent e) {
									
									caminoPuro=true;
									generarEnemigo(r-1);
									laminaE.setVisible(false);
									evento=5000;
									laminaG=new LaminaGuardar();
									laminaJ.add(laminaG);
									laminaG.setVisible(true);
									guardando=true;
								}
													
							});
							
							botonNegar.addActionListener(new ActionListener() {
								
								public void actionPerformed(ActionEvent e) {
									
									caminoPuro=false;
									laminaE.setVisible(false);
									evento=5000;
									laminaG=new LaminaGuardar();
									laminaJ.add(laminaG);
									laminaG.setVisible(true);
									guardando=true;
								}
													
							});
							
						}
						
					}
					
				} else if(nEvento==5) {
					
					textoEvento.setText("¡Has descubierto una nueva zona!");
					textoEvento.setForeground(Color.orange);
					textoLoot.setText("Ahora aparecerán nuevos items y enemigos");
					textoLoot.setForeground(new Color(255,215,0));
					textoLMonedas.setText("Tu poder también ha aumentado");
					textoLMonedas.setForeground(new Color(255,215,0));
					
					botonAceptar.addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							nuevaZona();
							VidaJ.setMaximum(jugador.getVidaMax());
							VidaJ.setValue(jugador.getVida());
							
							FCE.setMaximum(jugador.getFCEMax());
							FCE.setValue(jugador.getFCE());

							setVisible(false);
							generarLaminaGuardar();
							generarEnemigo(generadorE());
							
						}
					
					});
					
				} else if(nEvento==6) {
							
					int rReal=r;
					if(r==0) r=1;
					else r=0;
					
					if(clip.isRunning()) clip.stop();

					textoEvento.setText("No sabes muy bien cómo, pero has conseguido escapar de una muerte segura");
					textoEvento.setForeground(Color.green);
					
					Luchador.dificultad++;
					
					if(Luchador.dificultad>=15) {
						
						enemigos.get(aleatorio.nextInt(enemigos.size())).subirNivel();
						for(int i=0;i<enemigos.size()-1;i++) enemigos.get(i).subirNivel();
						
						Jugador.dificultad-=15;
						
					}
					
					if(enemigos.get(rReal).getNombre().contains("Vendedor enfurecido")) {
						
						botonAceptar.addActionListener(new ActionListener() {
							
							public void actionPerformed(ActionEvent e) {
								
								try {

									URL url = this.getClass().getResource("/RogueLikeRemake/Audios/Pillager.wav");
									AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
									clip.close();
							        clip.open(audioIn);
							        clip.start();
							        
								} catch (UnsupportedAudioFileException e1) {
									e1.printStackTrace();
								} catch (IOException e2) {
									e2.printStackTrace();
								} catch (LineUnavailableException e3) {
									e3.printStackTrace();
								}
								
								for(Consumible c:consumibles) c.restablecerTurnos();
								r=rReal;
								laminaJ.add(laminaE, BorderLayout.CENTER);

								setVisible(false);
								laminaAcciones.setVisible(true);
								laminaCentral.setVisible(true);
								evento=-1;
								
								anyadirTextoC("¡Te has vuelto a encontrar con " + enemigos.get(r).getNombre() + "!", Color.magenta);

							}
						
						});
						
					} else detectarSubidaLvl();
															
				} else if(nEvento==7) {
					
					if(caminoPuro) textoEvento.setText("El Dios Oddín te ha condenado con una maldición");
					else textoEvento.setText("El Dios Oddín te ha otorgado una bendición");
					textoEvento.setForeground(new Color(139,0,0));
					textoLoot.setText("A partir de ahora, los consumibles te quitarán vida en vez de regenerarte");
					textoLoot.setForeground(new Color(139,0,0));
					
					maldicion=true;
					
					botonAceptar.addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							generarLaminaGuardar();
							generarEnemigo(generadorE());

							setVisible(false);

						}
											
					});
					
				} else if(nEvento==8) {
					
					textoEvento.setText("De repente, aparece la figura del Dios Oddium enfrente de ti");
					textoEvento.setForeground(Color.pink);
					if(caminoPuro) textoLoot.setText("Te ha dado la oportunidad de deshacerte de tu maldición. ¿Aceptas?");
					else textoLoot.setText("Te ha dado la oportunidad de deshacerte de tu bendición. ¿Aceptas?");
					textoLoot.setForeground(Color.pink);
					
					laminaAccionesE.add(botonNegar);
					botonAceptar.setText("Sí");
										
					botonAceptar.addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							maldicion=false;

							generarLaminaGuardar();
							generarEnemigo(generadorE());

							setVisible(false);

						}
											
					});
					
					botonNegar.addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							generarLaminaGuardar();
							generarEnemigo(generadorE());

							setVisible(false);

						}
											
					});
					
				} 
				
			}
			
			private class escuchaInfoArmas implements ActionListener {

				public void actionPerformed(ActionEvent e) {
					
					generarLaminaInfo((Equipable)objeto, false);
					
				}
				
			}
			
			private class escuchaInfoArmor implements ActionListener {

				public void actionPerformed(ActionEvent e) {
					
					generarLaminaInfo((Equipable)objeto, false);
					
				}
				
			}
			
			private void detectarSubidaLvl() {
				
				if(jugador.nivelSubido()) {
					
					botonAceptar.addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							botonAceptar.setText("Aceptar");
							botonAceptar.addActionListener(new AccionEventos());

							textoLoot.setVisible(false);
							textoLMonedas.setVisible(false);
							textoLItem.setVisible(false);
							textoEvento.setText("¡Has subido a nivel " + jugador.getNivel() + "!");
							textoEvento.setForeground(Color.orange);
							
							botonInfo.setVisible(false);
							botonNegar.setVisible(false);

						}
					
					});
					
					botonNegar.addActionListener(new ActionListener() {
						
						public void actionPerformed(ActionEvent e) {
							
							botonAceptar.setText("Aceptar");
							botonAceptar.addActionListener(new AccionEventos());

							textoLoot.setVisible(false);
							textoLMonedas.setVisible(false);
							textoLItem.setVisible(false);
							textoEvento.setText("¡Has subido a nivel " + jugador.getNivel() + "!");
							textoEvento.setForeground(Color.orange);
							
							botonInfo.setVisible(false);
							botonNegar.setVisible(false);
							
						}
					
					});
					
				} else {
					
					botonAceptar.addActionListener(new AccionEventos());
					botonNegar.addActionListener(new AccionEventos());
				
				}
				
			}
			
			private class AccionEventos implements ActionListener {

				public void actionPerformed(ActionEvent e) {
					
					setVisible(false);

					for(Consumible c:consumibles) c.restablecerTurnos();

					if(enemigos.get(r).getNombre().contentEquals("Zoddus, el dios del rayo impar")||enemigos.get(r).getNombre().contentEquals("Puerta de Oddium")||enemigos.get(r).getNombre().contentEquals("Puerta de Oddín")||enemigos.get(r).getNombre().contentEquals("Impostor")) {
						
						evento=EVENTO;
						laminaE=new LaminaEvento(5);
						laminaJ.add(laminaE, BorderLayout.CENTER);
						jugador.curar(jugador.getVidaMax());
						
					} else {

						switch(aleatorio.nextInt(3)) {

						case 0:
							
							evento=COFRE;
							laminaCofre=new LaminaCofre();
							laminaJ.add(laminaCofre, BorderLayout.CENTER);

							break;

						case 1:
							
							if(aleatorio.nextInt(2)==0&&zona>2) {
								
								evento=COMPRADOR;
								laminaComprador=new LaminaComprador();
								laminaJ.add(laminaComprador, BorderLayout.CENTER);
								
							} else {
								
								evento=VENDEDOR;
								laminaVendedor=new LaminaVendedor();
								laminaJ.add(laminaVendedor, BorderLayout.CENTER);
								
							}
							
							break;
						
						case 2:
							
							if(aleatorio.nextInt(3)==0&&zona>0) {
								
								evento=HERRERO;
								laminaHerrero=new LaminaHerrero();
								laminaJ.add(laminaHerrero, BorderLayout.CENTER);
								
							} else {
								
								if(aleatorio.nextInt(jugador.getNivel())-jugador.getSuerte()<0) {
									
									if(aleatorio.nextBoolean()&&maldicion&&zona>1) {
										
										evento=EVENTO;
										laminaE=new LaminaEvento(8);
										laminaJ.add(laminaE, BorderLayout.CENTER);
										
									} else {
										
										evento=EVENTO;
										laminaE=new LaminaEvento(3);
										laminaJ.add(laminaE, BorderLayout.CENTER);
										jugador.curar(jugador.getVidaMax()/5);
										
									}
									
								} else {
									
									if(aleatorio.nextBoolean()&&!maldicion&&zona>1) {
										
										evento=EVENTO;
										laminaE=new LaminaEvento(7);
										laminaJ.add(laminaE, BorderLayout.CENTER);
										
									} else {

										evento=EVENTO;
										laminaE=new LaminaEvento(2);
										laminaJ.add(laminaE, BorderLayout.CENTER);
										jugador.setDanyos(Math.round(jugador.getVidaMax()/10));
										
									}
									
								}	
								
							}
							
							break;

						}
						
					}
					
					textoVida.setText("Puntos de vida (" + jugador.getVida() + "/" + jugador.getVidaMax() + ")");
					
					VidaJ.setMaximum(jugador.getVidaMax());
					VidaJ.setValue(jugador.getVida());

				}
			
			}
			
		}
		
		private class LaminaGuardar extends JPanel {
			
			private JPanel laminaBotones;
			private JLabel textoGuardar;
			private JButton botonAceptar;
						
			private File archivoDatos;
			private String arma, brazos, mochila, cabeza, pecho, piernas, pies;
			private String Zarma, Zbrazos, Zmochila, Zcabeza, Zpecho, Zpiernas, Zpies;

			LaminaGuardar() {
				
				setBackground(colorPrincipal);
				setLayout(new BorderLayout());

				laminaBotones=new JPanel();
				laminaBotones.setBackground(colorPrincipal);

				textoGuardar=new JLabel("Se ha guardado la partida en " + rutaGuardado, JLabel.CENTER);
				archivoDatos=new File(rutaGuardado + File.separator + "OddAdventureData.txt");
				
				try {
					
					archivoDatos.createNewFile();
					
					try {
						arma=String.valueOf(jugador.getArma().getId());
						Zarma=String.valueOf(jugador.getArma().getZona());
					} catch(NullPointerException e) {
						arma="";
						Zarma="";
					} try {
						brazos=String.valueOf(jugador.getArmadura(Armadura.BRAZOS).getId());
						Zbrazos=String.valueOf(jugador.getArmadura(Armadura.BRAZOS).getZona());
					} catch(NullPointerException e) {
						brazos="";
						Zbrazos="";
					} try {
						mochila=String.valueOf(jugador.getArmadura(Armadura.ESPALDA).getId());
						Zmochila=String.valueOf(jugador.getArmadura(Armadura.ESPALDA).getZona());
					} catch(NullPointerException e) {
						mochila="";
						Zmochila="";
					} try {
						cabeza=String.valueOf(jugador.getArmadura(Armadura.CABEZA).getId());
						Zcabeza=String.valueOf(jugador.getArmadura(Armadura.CABEZA).getZona());
					} catch(NullPointerException e) {
						cabeza="";
						Zcabeza="";
					} try {
						pecho=String.valueOf(jugador.getArmadura(Armadura.PECHO).getId());
						Zpecho=String.valueOf(jugador.getArmadura(Armadura.PECHO).getZona());
					} catch(NullPointerException e) {
						pecho="";
						Zpecho="";
					} try {
						piernas=String.valueOf(jugador.getArmadura(Armadura.PIERNAS).getId());
						Zpiernas=String.valueOf(jugador.getArmadura(Armadura.PIERNAS).getZona());
					} catch(NullPointerException e) {
						piernas="";
						Zpiernas="";
					} try {
						pies=String.valueOf(jugador.getArmadura(Armadura.PIES).getId());
						Zpies=String.valueOf(jugador.getArmadura(Armadura.PIES).getZona());
					} catch(NullPointerException e) {
						pies="";
						Zpies="";
					}
					
					String datos=jugador.getNombre() + "\n" + jugador.getVida() + "\n" + jugador.getFCE() + "\n" + jugador.getNivel() + "\n" + jugador.getExp() + "\n" + jugador.getMonedas() + "\n";
					String datos2="\n" + arma + "\n" + brazos + "\n" + mochila + "\n" + cabeza + "\n" + pecho + "\n" + piernas + "\n" + pies + "\n";
					String datos3="\n" + Zarma + "\n" + Zbrazos + "\n" + Zmochila + "\n" + Zcabeza + "\n" + Zpecho + "\n" + Zpiernas + "\n" + Zpies + "\n";
					
					FileWriter escritor=new FileWriter(archivoDatos);

					for(int i=0;i<datos.length();i++) escritor.write(datos.charAt(i));
					for(int i=0;i<datos2.length();i++) escritor.write(datos2.charAt(i));
					for(Consumible c:consumibles) escritor.write("\n" + c.getCantidad());
					escritor.write("\n");
					for(Enemigo e:enemigos) escritor.write("\n" + e.getNivel());
					escritor.write("\n\n" + Luchador.dificultad);
					escritor.write("\n" + r);
					escritor.write("\n\n" + zona);
					for(int i=0;i<datos3.length();i++) escritor.write(datos3.charAt(i));
					if(maldicion) escritor.write("\n1");
					else escritor.write("\n0");
					if(caminoPuro) escritor.write("\n1");
					else escritor.write("\n0");

					escritor.close();
				
				} catch (IOException e) {
					e.printStackTrace();
				}

				textoGuardar.setFont(fuenteGrande);
				
				botonAceptar=new JButton("Aceptar");
				botonAceptar.setFont(fuenteGrande);
								
				botonAceptar.addActionListener(new ActionListener() {
					
					public void actionPerformed(ActionEvent e) {
					    
						guardando=false;
						setVisible(false);
						laminaAcciones.setVisible(true);
						laminaCentral.setVisible(true);
						evento=-1;
												
					}
				
				});
				
				add(laminaBotones);
				add(textoGuardar, BorderLayout.NORTH);
				laminaBotones.add(botonAceptar);
				
				setVisible(true);
								
			}
			
			private void eliminarDatos() {
				
				archivoDatos.delete();
								
			}
			
		}
		
		private class LaminaInformacion extends JPanel {
			
			private JPanel laminaInfoN;
			private JLabel nombreObjeto;
			private JTextPane infoObjeto;
			private JButton botonVolver;
			
			private JPanel laminaGrid;
			private JPanel laminaSubInfo, laminaSubInfo2;
			private JPanel laminaInfoN2;
			private JLabel nombreObjeto2;
			private JTextPane infoObjeto2;
			
			LaminaInformacion(Equipable objeto, boolean objetoPropio) {

				setBackground(colorPrincipal);
				setLayout(new BorderLayout());

				laminaInfoN=new JPanel();
				laminaInfoN.setBackground(colorPrincipal);

				nombreObjeto=new JLabel(objeto.getNombre(), JLabel.CENTER);
				nombreObjeto.setFont(fuenteNegra);
				nombreObjeto.setForeground(Item.coloresR[objeto.getRareza()]);
				
				infoObjeto=new JTextPane();
				infoObjeto.setEditable(false);
				infoObjeto.setBackground(colorPrincipal);
				
				SimpleAttributeSet atributos = new SimpleAttributeSet();
				StyleConstants.setAlignment(atributos, StyleConstants.ALIGN_CENTER);
				StyleConstants.setFontSize(atributos, fuenteNegra.getSize());
				StyleConstants.setBold(atributos, true);
				infoObjeto.setParagraphAttributes(atributos, true);
				infoObjeto.setText(objeto.getInfo());
				
				botonVolver=new JButton("Volver");
				botonVolver.setFont(fuenteNegra);
				botonVolver.addActionListener(new ActionListener() {
					
					public void actionPerformed(ActionEvent e) {
					    
						informando=false;
						setVisible(false);
						botonInventario.setVisible(true);
												
						if(botonInventario.getText().contentEquals("Cerrar inventario")) laminaI.setVisible(true);
						else if(evento==COFRE) laminaCofre.setVisible(true);
						else if(evento==VENDEDOR) laminaVendedor.setVisible(true);
						else if(evento==HERRERO) laminaHerrero.setVisible(true);
						else if(evento==COMPRADOR) laminaComprador.setVisible(true);
						else laminaE.setVisible(true);
						
					}
					
				});
				
				Equipable objetoP;
				
				if(objeto.getTipo()==Item.ARMA) objetoP=jugador.getArma();
				else if(objeto.getTipo()==Item.ARMADURA) objetoP=jugador.getArmadura(((Armadura) objeto).getZonaC());
				else objetoP=null;
				
				if(!objetoPropio&&objetoP!=null) {
					
					laminaGrid=new JPanel();
					laminaGrid.setLayout(new GridLayout(0,2));
					
					laminaSubInfo=new JPanel();
					laminaSubInfo.setBackground(colorPrincipal);
					laminaSubInfo.setLayout(new BorderLayout());
					
					laminaSubInfo2=new JPanel();
					laminaSubInfo2.setBackground(colorPrincipal);
					laminaSubInfo2.setLayout(new BorderLayout());
					
					laminaInfoN2=new JPanel();
					laminaInfoN2.setBackground(colorPrincipal);

					nombreObjeto2=new JLabel(objetoP.getNombre() + " (Equipado)", JLabel.CENTER);
					nombreObjeto2.setFont(fuenteNegra);
					nombreObjeto2.setForeground(Item.coloresR[objetoP.getRareza()]);
					
					infoObjeto2=new JTextPane();
					infoObjeto2.setEditable(false);
					infoObjeto2.setBackground(colorPrincipal);
					infoObjeto2.setParagraphAttributes(atributos, true);
					infoObjeto2.setText(objetoP.getInfo());
					
					add(laminaGrid);
					laminaGrid.add(laminaSubInfo2);
					laminaGrid.add(laminaSubInfo);

					laminaSubInfo.add(infoObjeto);
					laminaSubInfo.add(laminaInfoN, BorderLayout.NORTH);
					laminaInfoN.add(nombreObjeto);

					laminaSubInfo2.add(infoObjeto2);
					laminaSubInfo2.add(laminaInfoN2, BorderLayout.NORTH);
					laminaInfoN2.add(nombreObjeto2);

				} else {
					
					add(infoObjeto);
					add(laminaInfoN, BorderLayout.NORTH);
					laminaInfoN.add(nombreObjeto);
					
				}
					
				add(botonVolver, BorderLayout.SOUTH);
				
			}
			
		}
		
	}
	
}
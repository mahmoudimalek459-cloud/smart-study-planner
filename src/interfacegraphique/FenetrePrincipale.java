package interfacegraphique;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JFrame;
import java.time.LocalDate;
import java.time.LocalTime;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import gestion.GestionSubjects;
import gestion.GestionExam;
import gestion.GestionTasks;
import modele.Availability;
import modele.Exam;
import modele.Subject;
import modele.Task;

public class FenetrePrincipale extends JFrame {
	private static final long serialVersionUID = 1L;
	private GestionSubjects gs;
	private GestionExam ge;
	private GestionTasks gt;

	private PanneauMatieres panneauMatieres;
	private PanneauExamens panneauExamens;
	private PanneauTaches panneauTaches;
	private PanneauPlanning panneauPlanning;
	private PanneauProgression panneauProgression;
	private PanneauTableauDeBord panneauTableauDeBord;

	public FenetrePrincipale() {
		gs = new GestionSubjects();
		ge = new GestionExam();
		gt = new GestionTasks();

		setTitle("Smart Study Planner");
		setSize(950, 650);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		JLabel titre = new JLabel("Smart Study Planner", SwingConstants.CENTER);
		titre.setFont(new Font("Arial", Font.BOLD, 24));

		panneauMatieres = new PanneauMatieres(gs, ge, gt);
		panneauExamens = new PanneauExamens(gs, ge);
		panneauTaches = new PanneauTaches(gs, gt);
		panneauPlanning = new PanneauPlanning(gt);
		panneauProgression = new PanneauProgression(gt);
		panneauTableauDeBord = new PanneauTableauDeBord(gs, ge, gt, panneauPlanning);

		JTabbedPane onglets = new JTabbedPane();
		onglets.addTab("Tableau de bord", panneauTableauDeBord);
		onglets.addTab("Matieres", panneauMatieres);
		onglets.addTab("Examens", panneauExamens);
		onglets.addTab("Taches", panneauTaches);
		onglets.addTab("Planning", panneauPlanning);
		onglets.addTab("Progression", panneauProgression);

		onglets.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				panneauMatieres.rafraichir();
				panneauExamens.rafraichir();
				panneauTaches.rafraichir();
				panneauProgression.rafraichir();
				panneauTableauDeBord.rafraichir();
			}
		});

		setLayout(new BorderLayout());
		add(titre, BorderLayout.NORTH);
		add(onglets, BorderLayout.CENTER);
	}

	public void chargerDonneesTest() {
		LocalDate auj = LocalDate.now();

		Subject maths = new Subject("Mathematiques", 3, 3);
		Subject poo = new Subject("POO Java", 2, 2);
		Subject anglais = new Subject("Anglais", 1, 1);
		Subject bd = new Subject("Bases de donnees", 2, 3);
		gs.ajouter(maths);
		gs.ajouter(poo);
		gs.ajouter(anglais);
		gs.ajouter(bd);

		ge.ajouter(new Exam(auj.plusDays(6), LocalTime.of(9, 0), maths));
		ge.ajouter(new Exam(auj.plusDays(10), LocalTime.of(14, 0), poo));
		ge.ajouter(new Exam(auj.plusDays(15), LocalTime.of(10, 30), anglais));
		ge.ajouter(new Exam(auj.plusDays(20), LocalTime.of(8, 30), bd));

		gt.ajouter(new Task("Exercices integrales", "serie 2 et 3", maths, auj.plusDays(5), 4, 3));
		gt.ajouter(new Task("Projet POO", "finir le menu et les tests", poo, auj.plusDays(9), 6, 3));
		Task heritage = new Task("Revoir heritage", "cours chapitre 4", poo, auj.plusDays(8), 2, 2);
		heritage.setEtat("en cours");
		gt.ajouter(heritage);
		gt.ajouter(new Task("Vocabulaire", "liste 1 a 5", anglais, auj.plusDays(14), 1.5, 1));
		gt.ajouter(new Task("Requetes SQL", "jointures et group by", bd, auj.plusDays(18), 3, 2));
		Task algebre = new Task("Serie algebre", "serie 1", maths, auj.plusDays(3), 2, 2);
		algebre.setEtat("terminee");
		gt.ajouter(algebre);

		panneauPlanning.setDisponibilites(new Availability(LocalTime.of(18, 0), LocalTime.of(21, 0), 3));

		panneauMatieres.rafraichir();
		panneauExamens.rafraichir();
		panneauTaches.rafraichir();
		panneauPlanning.generer();
		panneauProgression.rafraichir();
		panneauTableauDeBord.rafraichir();
	}

	public static void main(String[] args) {
		String[] options = { "Commencer avec un planner vide", "Essayer avec des donnees d'exemple", "Quitter" };
		int choix = JOptionPane.showOptionDialog(null,
				"Bienvenue dans Smart Study Planner !\nComment voulez-vous commencer ?",
				"Bienvenue", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
		if (choix == 0 || choix == 1) {
			FenetrePrincipale f = new FenetrePrincipale();
			if (choix == 1)
				f.chargerDonneesTest();
			f.setVisible(true);
		}
	}
}

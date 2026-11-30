package interfacegraphique;

import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import gestion.GestionExam;
import gestion.GestionSubjects;
import gestion.GestionTasks;
import gestion.ProgressTracker;
import gestion.StudyPlanner;
import modele.Exam;
import modele.StudySession;
import modele.Subject;
import modele.Task;

public class PanneauTableauDeBord extends JPanel {
	private static final long serialVersionUID = 1L;
	private GestionSubjects gs;
	private GestionExam ge;
	private GestionTasks gt;
	private PanneauPlanning panneauPlanning;

	private JTextArea zoneMatieres;
	private JTextArea zoneExamens;
	private JTextArea zoneTaches;
	private JTextArea zoneJour;

	public PanneauTableauDeBord(GestionSubjects gs, GestionExam ge, GestionTasks gt, PanneauPlanning panneauPlanning) {
		this.gs = gs;
		this.ge = ge;
		this.gt = gt;
		this.panneauPlanning = panneauPlanning;
		setLayout(new GridLayout(2, 2, 10, 10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		zoneMatieres = creerZone("Mes matieres");
		zoneExamens = creerZone("Prochains examens");
		zoneTaches = creerZone("Taches prioritaires");
		zoneJour = creerZone("Planning d'aujourd'hui");

		rafraichir();
	}

	private JTextArea creerZone(String titre) {
		JTextArea zone = new JTextArea();
		zone.setEditable(false);
		zone.setLineWrap(true);
		zone.setWrapStyleWord(true);
		zone.setFont(new Font("Arial", Font.PLAIN, 14));
		JScrollPane defilement = new JScrollPane(zone);
		defilement.setBorder(BorderFactory.createTitledBorder(titre));
		add(defilement);
		return zone;
	}

	public void rafraichir() {
		afficherMatieres();
		afficherExamens();
		afficherTaches();
		afficherJour();
	}

	private void afficherMatieres() {
		ProgressTracker pt = new ProgressTracker(gt.getList());
		String texte = gs.getList().size() + " matiere(s), " + gt.getList().size() + " tache(s), " + ge.getList().size() + " examen(s)\n";
		texte = texte + "Taux de realisation : " + Math.round(pt.tauxRealisation()) + " %\n\n";
		for (int i = 0; i < gs.getList().size(); i++) {
			Subject m = gs.getList().get(i);
			int nb = 0;
			for (int j = 0; j < gt.getList().size(); j++)
				if (gt.getList().get(j).getSubject() == m && !gt.getList().get(j).getEtat().equals("terminee"))
					nb++;
			texte = texte + "- " + m.getName() + " (coef " + m.getCoefficient() + ", difficulte " + m.getDifficulte() + ") : " + nb + " tache(s) a faire\n";
		}
		if (gs.getList().isEmpty())
			texte = texte + "aucune matiere";
		zoneMatieres.setText(texte);
	}

	private void afficherExamens() {
		ArrayList<Exam> avenir = new ArrayList<Exam>();
		for (int i = 0; i < ge.getList().size(); i++)
			if (ge.getList().get(i).estAvenir())
				avenir.add(ge.getList().get(i));
		for (int i = 0; i < avenir.size() - 1; i++) {
			for (int j = 0; j < avenir.size() - 1 - i; j++) {
				Exam a = avenir.get(j);
				Exam b = avenir.get(j + 1);
				if (a.getDate().isAfter(b.getDate()) || (a.getDate().equals(b.getDate()) && a.getHeure().isAfter(b.getHeure()))) {
					avenir.set(j, b);
					avenir.set(j + 1, a);
				}
			}
		}
		String texte = "";
		for (int i = 0; i < avenir.size() && i < 5; i++) {
			Exam e = avenir.get(i);
			texte = texte + "- " + e.getSubject().getName() + " : " + e.getDate() + " a " + e.getHeure() + " (dans " + e.joursRestants() + " jours)\n";
		}
		if (avenir.isEmpty())
			texte = "aucun examen a venir";
		zoneExamens.setText(texte);
	}

	private void afficherTaches() {
		StudyPlanner planner = panneauPlanning.getPlanner();
		if (planner == null) {
			zoneTaches.setText("generez le planning (onglet Planning)\npour voir les taches prioritaires");
			return;
		}
		String texte = "";
		for (int i = 0; i < planner.getTaches().size() && i < 5; i++) {
			Task t = planner.getTaches().get(i);
			texte = texte + (i + 1) + ". " + t.getTitre() + " (" + t.getSubject().getName() + ") : score " + planner.calculerScore(t) + ", limite " + t.getDateLimite() + "\n";
		}
		if (planner.getTaches().isEmpty())
			texte = "aucune tache a faire";
		zoneTaches.setText(texte);
	}

	private void afficherJour() {
		StudyPlanner planner = panneauPlanning.getPlanner();
		if (planner == null) {
			zoneJour.setText("generez le planning (onglet Planning)\npour voir les revisions du jour");
			return;
		}
		LocalDate auj = LocalDate.now();
		String texte = "";
		double total = 0;
		for (int i = 0; i < planner.getPlanning().size(); i++) {
			StudySession s = planner.getPlanning().get(i);
			if (s.getDate().equals(auj)) {
				texte = texte + "- " + s.getHeureDebut() + " : " + s.getTask().getTitre() + " (" + s.getTask().getSubject().getName() + "), " + s.getDuree() + "h\n";
				total = total + s.getDuree();
			}
		}
		if (texte.isEmpty())
			texte = "aucune revision prevue aujourd'hui";
		else
			texte = "Total : " + total + "h de revision\n\n" + texte;
		zoneJour.setText(texte);
	}
}

package interfacegraphique;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import gestion.GestionTasks;
import gestion.StudyPlanner;
import modele.Availability;
import modele.StudySession;
import modele.Task;

public class PanneauPlanning extends JPanel {
	private static final long serialVersionUID = 1L;
	private GestionTasks gt;
	private Availability dispo;
	private StudyPlanner planner;

	private JTextField champDebut;
	private JTextField champFin;
	private JTextField champMax;
	private JLabel labelDispo;
	private JComboBox<String> choixVue;
	private JTextField champDateVue;
	private DefaultTableModel modele;
	private JTextArea zoneRemarques;

	public PanneauPlanning(GestionTasks gt) {
		this.gt = gt;
		setLayout(new BorderLayout());

		JPanel panneauDispo = new JPanel(new GridLayout(2, 4, 5, 5));
		panneauDispo.setBorder(BorderFactory.createTitledBorder("1. Mes disponibilites"));
		champDebut = new JTextField("18:00");
		champFin = new JTextField("21:00");
		champMax = new JTextField("3");
		JButton boutonDispo = new JButton("Enregistrer");
		panneauDispo.add(new JLabel("Debut (HH:MM)"));
		panneauDispo.add(new JLabel("Fin (HH:MM)"));
		panneauDispo.add(new JLabel("Max heures / jour"));
		labelDispo = new JLabel("pas encore enregistrees");
		panneauDispo.add(labelDispo);
		panneauDispo.add(champDebut);
		panneauDispo.add(champFin);
		panneauDispo.add(champMax);
		panneauDispo.add(boutonDispo);

		JPanel panneauVue = new JPanel();
		panneauVue.setBorder(BorderFactory.createTitledBorder("2. Planning"));
		JButton boutonGenerer = new JButton("Generer le planning");
		String[] vues = { "Tout le planning", "Un jour", "Une semaine" };
		choixVue = new JComboBox<String>(vues);
		champDateVue = new JTextField(LocalDate.now().toString(), 10);
		JButton boutonAfficher = new JButton("Afficher");
		panneauVue.add(boutonGenerer);
		panneauVue.add(new JLabel("   Voir :"));
		panneauVue.add(choixVue);
		panneauVue.add(new JLabel("a partir du (AAAA-MM-JJ) :"));
		panneauVue.add(champDateVue);
		panneauVue.add(boutonAfficher);

		JPanel haut = new JPanel(new BorderLayout());
		haut.add(panneauDispo, BorderLayout.NORTH);
		haut.add(panneauVue, BorderLayout.SOUTH);
		add(haut, BorderLayout.NORTH);

		String[] colonnes = { "Date", "Heure", "Duree (h)", "Tache", "Matiere" };
		modele = new DefaultTableModel(colonnes, 0) {
			private static final long serialVersionUID = 1L;
			public boolean isCellEditable(int ligne, int colonne) {
				return false;
			}
		};
		add(new JScrollPane(new JTable(modele)), BorderLayout.CENTER);

		zoneRemarques = new JTextArea(7, 40);
		zoneRemarques.setEditable(false);
		JScrollPane defilement = new JScrollPane(zoneRemarques);
		defilement.setBorder(BorderFactory.createTitledBorder("Priorites et remarques"));
		add(defilement, BorderLayout.SOUTH);

		boutonDispo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				enregistrerDisponibilites();
			}
		});
		boutonGenerer.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				generer();
			}
		});
		boutonAfficher.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				afficherVue();
			}
		});
	}

	private void message(String texte) {
		JOptionPane.showMessageDialog(this, texte);
	}

	public void setDisponibilites(Availability a) {
		dispo = a;
		champDebut.setText(a.getHeureDebut().toString());
		champFin.setText(a.getHeureFin().toString());
		champMax.setText("" + a.getMaxHeuresParJours());
		labelDispo.setText("OK : " + a.heureDisponibles() + "h par jour");
	}

	private void enregistrerDisponibilites() {
		LocalTime debut;
		LocalTime fin;
		double max;
		try {
			debut = LocalTime.parse(champDebut.getText().trim());
			fin = LocalTime.parse(champFin.getText().trim());
		} catch (DateTimeException ex) {
			message("heure invalide, exemple : 18:00");
			return;
		}
		if (!fin.isAfter(debut)) {
			message("l'heure de fin doit etre apres l'heure de debut");
			return;
		}
		try {
			max = Double.parseDouble(champMax.getText().trim().replace(',', '.'));
		} catch (NumberFormatException ex) {
			message("le maximum doit etre un nombre");
			return;
		}
		if (max <= 0) {
			message("le maximum doit etre > 0");
			return;
		}
		setDisponibilites(new Availability(debut, fin, max));
		planner = null;
		modele.setRowCount(0);
		message("disponibilites enregistrees : " + dispo.heureDisponibles() + "h par jour");
	}

	public StudyPlanner getPlanner() {
		return planner;
	}

	public void generer() {
		if (dispo == null) {
			message("enregistrez d'abord vos disponibilites");
			return;
		}
		if (gt.getList().isEmpty()) {
			message("aucune tache : ajoutez d'abord des taches");
			return;
		}
		planner = new StudyPlanner(gt.getList(), dispo);
		planner.planifier();
		choixVue.setSelectedIndex(0);
		remplirTableau(null, null);
		ecrireRemarques();
	}

	private void ecrireRemarques() {
		String texte = "Taches classees par score (la plus prioritaire d'abord) :\n";
		for (int i = 0; i < planner.getTaches().size(); i++) {
			Task t = planner.getTaches().get(i);
			texte = texte + "  " + (i + 1) + ". " + t.getTitre() + " (" + t.getSubject().getName() + ") : score " + planner.calculerScore(t) + "\n";
		}
		texte = texte + "\nRemarques :\n";
		boolean rien = true;
		for (int i = 0; i < gt.getList().size(); i++) {
			Task t = gt.getList().get(i);
			if (!t.getEtat().equals("terminee") && t.joursRestants() <= 0) {
				texte = texte + "  - " + t.getTitre() + " : date limite atteinte, impossible a planifier\n";
				rien = false;
			}
		}
		for (int i = 0; i < planner.getTaches().size(); i++) {
			Task t = planner.getTaches().get(i);
			double planifie = 0;
			for (int j = 0; j < planner.getPlanning().size(); j++)
				if (planner.getPlanning().get(j).getTask() == t)
					planifie = planifie + planner.getPlanning().get(j).getDuree();
			if (planifie < t.getDureeEstimee()) {
				texte = texte + "  - " + t.getTitre() + " : " + (t.getDureeEstimee() - planifie) + "h non planifiees (pas assez de temps avant la date limite)\n";
				rien = false;
			}
		}
		if (rien)
			texte = texte + "  toutes les taches sont planifiees\n";
		zoneRemarques.setText(texte);
		zoneRemarques.setCaretPosition(0);
	}

	private void afficherVue() {
		if (planner == null) {
			message("generez d'abord le planning");
			return;
		}
		if (choixVue.getSelectedIndex() == 0) {
			remplirTableau(null, null);
			return;
		}
		LocalDate debut;
		try {
			debut = LocalDate.parse(champDateVue.getText().trim());
		} catch (DateTimeException ex) {
			message("date invalide, exemple : 2026-12-15");
			return;
		}
		if (choixVue.getSelectedIndex() == 1)
			remplirTableau(debut, debut.plusDays(1));
		else
			remplirTableau(debut, debut.plusDays(7));
		if (modele.getRowCount() == 0)
			message("aucune seance pour cette periode");
	}

	private void remplirTableau(LocalDate debut, LocalDate fin) {
		modele.setRowCount(0);
		for (int i = 0; i < planner.getPlanning().size(); i++) {
			StudySession s = planner.getPlanning().get(i);
			boolean garder = debut == null || (!s.getDate().isBefore(debut) && s.getDate().isBefore(fin));
			if (garder) {
				Object[] ligne = { s.getDate(), s.getHeureDebut(), s.getDuree(), s.getTask().getTitre(), s.getTask().getSubject().getName() };
				modele.addRow(ligne);
			}
		}
	}
}

package interfacegraphique;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.DateTimeException;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import gestion.GestionSubjects;
import gestion.GestionTasks;
import modele.Subject;
import modele.Task;

public class PanneauTaches extends JPanel {
	private GestionSubjects gs;
	private GestionTasks gt;

	private DefaultTableModel modele;
	private JTable table;
	private JComboBox<String> choixMatiere;
	private JTextField champTitre;
	private JTextField champDescription;
	private JTextField champDate;
	private JTextField champDuree;
	private JComboBox<Integer> choixPriorite;
	private JComboBox<String> choixEtat;
	private JComboBox<String> filtreMatiere;
	private JComboBox<String> filtreEtat;

	public PanneauTaches(GestionSubjects gs, GestionTasks gt) {
		this.gs = gs;
		this.gt = gt;
		setLayout(new BorderLayout());

		filtreMatiere = new JComboBox<String>();
		String[] etatsFiltre = { "Tous", "a faire", "en cours", "terminee" };
		filtreEtat = new JComboBox<String>(etatsFiltre);
		JPanel filtres = new JPanel();
		filtres.add(new JLabel("Filtrer par matiere :"));
		filtres.add(filtreMatiere);
		filtres.add(new JLabel("par etat :"));
		filtres.add(filtreEtat);
		add(filtres, BorderLayout.NORTH);

		String[] colonnes = { "Id", "Titre", "Matiere", "Date limite", "Duree (h)", "Priorite", "Etat" };
		modele = new DefaultTableModel(colonnes, 0) {
			public boolean isCellEditable(int ligne, int colonne) {
				return false;
			}
		};
		table = new JTable(modele);
		add(new JScrollPane(table), BorderLayout.CENTER);

		JPanel formulaire = new JPanel(new GridLayout(7, 2, 5, 5));
		choixMatiere = new JComboBox<String>();
		champTitre = new JTextField();
		champDescription = new JTextField();
		champDate = new JTextField();
		champDuree = new JTextField();
		Integer[] niveaux = { 1, 2, 3 };
		choixPriorite = new JComboBox<Integer>(niveaux);
		String[] etats = { "a faire", "en cours", "terminee" };
		choixEtat = new JComboBox<String>(etats);
		formulaire.add(new JLabel("Matiere :"));
		formulaire.add(choixMatiere);
		formulaire.add(new JLabel("Titre :"));
		formulaire.add(champTitre);
		formulaire.add(new JLabel("Description :"));
		formulaire.add(champDescription);
		formulaire.add(new JLabel("Date limite (AAAA-MM-JJ) :"));
		formulaire.add(champDate);
		formulaire.add(new JLabel("Duree estimee (heures) :"));
		formulaire.add(champDuree);
		formulaire.add(new JLabel("Priorite (1 a 3) :"));
		formulaire.add(choixPriorite);
		formulaire.add(new JLabel("Etat :"));
		formulaire.add(choixEtat);

		JButton boutonAjouter = new JButton("Ajouter");
		JButton boutonModifier = new JButton("Modifier");
		JButton boutonSupprimer = new JButton("Supprimer");
		JPanel boutons = new JPanel();
		boutons.add(boutonAjouter);
		boutons.add(boutonModifier);
		boutons.add(boutonSupprimer);

		JPanel bas = new JPanel(new BorderLayout());
		bas.add(formulaire, BorderLayout.CENTER);
		bas.add(boutons, BorderLayout.SOUTH);
		add(bas, BorderLayout.SOUTH);

		boutonAjouter.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ajouter();
			}
		});
		boutonModifier.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				modifier();
			}
		});
		boutonSupprimer.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				supprimer();
			}
		});
		ActionListener filtrer = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				remplirTableau();
			}
		};
		filtreMatiere.addActionListener(filtrer);
		filtreEtat.addActionListener(filtrer);
		table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent e) {
				remplirFormulaire();
			}
		});

		rafraichir();
	}

	public void rafraichir() {
		choixMatiere.removeAllItems();
		filtreMatiere.removeAllItems();
		filtreMatiere.addItem("Toutes");
		for (int i = 0; i < gs.getList().size(); i++) {
			choixMatiere.addItem(gs.getList().get(i).getName());
			filtreMatiere.addItem(gs.getList().get(i).getName());
		}
		remplirTableau();
	}

	private void remplirTableau() {
		modele.setRowCount(0);
		Object fm = filtreMatiere.getSelectedItem();
		Object fe = filtreEtat.getSelectedItem();
		for (int i = 0; i < gt.getList().size(); i++) {
			Task t = gt.getList().get(i);
			boolean okMatiere = fm == null || fm.equals("Toutes") || t.getSubject().getName().equals(fm);
			boolean okEtat = fe == null || fe.equals("Tous") || t.getEtat().equals(fe);
			if (okMatiere && okEtat) {
				Object[] ligne = { t.getId(), t.getTitre(), t.getSubject().getName(), t.getDateLimite(), t.getDureeEstimee(), t.getPriorite(), t.getEtat() };
				modele.addRow(ligne);
			}
		}
	}

	private void remplirFormulaire() {
		int ligne = table.getSelectedRow();
		if (ligne != -1) {
			Task t = gt.rechercherParId((Integer) modele.getValueAt(ligne, 0));
			choixMatiere.setSelectedItem(t.getSubject().getName());
			champTitre.setText(t.getTitre());
			champDescription.setText(t.getDescription());
			champDate.setText(t.getDateLimite().toString());
			champDuree.setText("" + t.getDureeEstimee());
			choixPriorite.setSelectedItem(t.getPriorite());
			choixEtat.setSelectedItem(t.getEtat());
		}
	}

	private void viderFormulaire() {
		champTitre.setText("");
		champDescription.setText("");
		champDate.setText("");
		champDuree.setText("");
		choixPriorite.setSelectedIndex(0);
		choixEtat.setSelectedIndex(0);
		table.clearSelection();
	}

	private void message(String texte) {
		JOptionPane.showMessageDialog(this, texte);
	}

	private Subject lireMatiere() {
		if (choixMatiere.getSelectedItem() == null) {
			message("ajoutez d'abord une matiere (onglet Matieres)");
			return null;
		}
		return gs.rechercherParNom(choixMatiere.getSelectedItem().toString());
	}

	private LocalDate lireDate() {
		try {
			LocalDate d = LocalDate.parse(champDate.getText().trim());
			if (!d.isAfter(LocalDate.now())) {
				message("la date limite doit etre apres aujourd'hui");
				return null;
			}
			return d;
		} catch (DateTimeException ex) {
			message("date invalide, exemple : 2026-12-15");
			return null;
		}
	}

	private double lireDuree() {
		try {
			double d = Double.parseDouble(champDuree.getText().trim().replace(',', '.'));
			if (d <= 0) {
				message("la duree doit etre > 0");
				return -1;
			}
			return d;
		} catch (NumberFormatException ex) {
			message("la duree doit etre un nombre (exemple 1.5)");
			return -1;
		}
	}

	private Task tacheSelectionnee() {
		int ligne = table.getSelectedRow();
		if (ligne == -1) {
			message("selectionnez d'abord une tache dans le tableau");
			return null;
		}
		return gt.rechercherParId((Integer) modele.getValueAt(ligne, 0));
	}

	private void ajouter() {
		Subject m = lireMatiere();
		if (m == null)
			return;
		String titre = champTitre.getText().trim();
		if (titre.isEmpty()) {
			message("le titre ne peut pas etre vide");
			return;
		}
		LocalDate date = lireDate();
		if (date == null)
			return;
		double duree = lireDuree();
		if (duree == -1)
			return;
		int priorite = (Integer) choixPriorite.getSelectedItem();
		Task t = new Task(titre, champDescription.getText().trim(), m, date, duree, priorite);
		t.setEtat(choixEtat.getSelectedItem().toString());
		gt.ajouter(t);
		rafraichir();
		viderFormulaire();
		message("tache ajoutee");
	}

	private void modifier() {
		Task t = tacheSelectionnee();
		if (t == null)
			return;
		Subject m = lireMatiere();
		if (m == null)
			return;
		String titre = champTitre.getText().trim();
		if (titre.isEmpty()) {
			message("le titre ne peut pas etre vide");
			return;
		}
		LocalDate date = lireDate();
		if (date == null)
			return;
		double duree = lireDuree();
		if (duree == -1)
			return;
		t.setSubject(m);
		t.setTitre(titre);
		t.setDescription(champDescription.getText().trim());
		t.setDateLimite(date);
		t.setDureeEstimee(duree);
		t.setPriorite((Integer) choixPriorite.getSelectedItem());
		t.setEtat(choixEtat.getSelectedItem().toString());
		rafraichir();
		viderFormulaire();
		message("tache modifiee");
	}

	private void supprimer() {
		Task t = tacheSelectionnee();
		if (t == null)
			return;
		int reponse = JOptionPane.showConfirmDialog(this, "supprimer la tache " + t.getTitre() + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
		if (reponse == JOptionPane.YES_OPTION) {
			gt.supprimer(t.getId());
			rafraichir();
			viderFormulaire();
		}
	}
}

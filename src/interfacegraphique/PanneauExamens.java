package interfacegraphique;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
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
import gestion.GestionExam;
import gestion.GestionSubjects;
import modele.Exam;
import modele.Subject;

public class PanneauExamens extends JPanel {
	private GestionSubjects gs;
	private GestionExam ge;

	private DefaultTableModel modele;
	private JTable table;
	private JComboBox<String> choixMatiere;
	private JTextField champDate;
	private JTextField champHeure;

	public PanneauExamens(GestionSubjects gs, GestionExam ge) {
		this.gs = gs;
		this.ge = ge;
		setLayout(new BorderLayout());

		String[] colonnes = { "Id", "Matiere", "Date", "Heure", "Jours restants" };
		modele = new DefaultTableModel(colonnes, 0) {
			public boolean isCellEditable(int ligne, int colonne) {
				return false;
			}
		};
		table = new JTable(modele);
		add(new JScrollPane(table), BorderLayout.CENTER);

		JPanel formulaire = new JPanel(new GridLayout(3, 2, 5, 5));
		choixMatiere = new JComboBox<String>();
		champDate = new JTextField();
		champHeure = new JTextField();
		formulaire.add(new JLabel("Matiere :"));
		formulaire.add(choixMatiere);
		formulaire.add(new JLabel("Date (AAAA-MM-JJ) :"));
		formulaire.add(champDate);
		formulaire.add(new JLabel("Heure (HH:MM) :"));
		formulaire.add(champHeure);

		JButton boutonAjouter = new JButton("Ajouter");
		JButton boutonModifier = new JButton("Modifier");
		JButton boutonSupprimer = new JButton("Supprimer");
		JButton boutonTrier = new JButton("Trier par date");
		JPanel boutons = new JPanel();
		boutons.add(boutonAjouter);
		boutons.add(boutonModifier);
		boutons.add(boutonSupprimer);
		boutons.add(boutonTrier);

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
		boutonTrier.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ge.trierParDate();
				rafraichir();
			}
		});
		table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent e) {
				remplirFormulaire();
			}
		});

		rafraichir();
	}

	public void rafraichir() {
		choixMatiere.removeAllItems();
		for (int i = 0; i < gs.getList().size(); i++)
			choixMatiere.addItem(gs.getList().get(i).getName());

		modele.setRowCount(0);
		for (int i = 0; i < ge.getList().size(); i++) {
			Exam e = ge.getList().get(i);
			String jours;
			if (e.estAvenir())
				jours = "dans " + e.joursRestants() + " jours";
			else
				jours = "examen passe";
			Object[] ligne = { e.getId(), e.getSubject().getName(), e.getDate(), e.getHeure(), jours };
			modele.addRow(ligne);
		}
	}

	private void remplirFormulaire() {
		int ligne = table.getSelectedRow();
		if (ligne != -1) {
			choixMatiere.setSelectedItem(modele.getValueAt(ligne, 1));
			champDate.setText(modele.getValueAt(ligne, 2).toString());
			champHeure.setText(modele.getValueAt(ligne, 3).toString());
		}
	}

	private void viderFormulaire() {
		champDate.setText("");
		champHeure.setText("");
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
				message("la date doit etre apres aujourd'hui");
				return null;
			}
			return d;
		} catch (DateTimeException ex) {
			message("date invalide, exemple : 2026-12-15");
			return null;
		}
	}

	private LocalTime lireHeure() {
		try {
			return LocalTime.parse(champHeure.getText().trim());
		} catch (DateTimeException ex) {
			message("heure invalide, exemple : 09:30");
			return null;
		}
	}

	private Exam examenSelectionne() {
		int ligne = table.getSelectedRow();
		if (ligne == -1) {
			message("selectionnez d'abord un examen dans le tableau");
			return null;
		}
		int id = (Integer) modele.getValueAt(ligne, 0);
		return ge.rechercherParId(id);
	}

	private void ajouter() {
		Subject m = lireMatiere();
		if (m == null)
			return;
		LocalDate date = lireDate();
		if (date == null)
			return;
		LocalTime heure = lireHeure();
		if (heure == null)
			return;
		if (ge.existeConflit(date, heure)) {
			message("impossible : un examen existe deja a cette date et cette heure");
			return;
		}
		ge.ajouter(new Exam(date, heure, m));
		rafraichir();
		viderFormulaire();
		message("examen ajoute");
	}

	private void modifier() {
		Exam e = examenSelectionne();
		if (e == null)
			return;
		Subject m = lireMatiere();
		if (m == null)
			return;
		LocalDate date = lireDate();
		if (date == null)
			return;
		LocalTime heure = lireHeure();
		if (heure == null)
			return;
		boolean memeCreneau = date.equals(e.getDate()) && heure.equals(e.getHeure());
		if (!memeCreneau && ge.existeConflit(date, heure)) {
			message("impossible : un examen existe deja a cette date et cette heure");
			return;
		}
		e.setSubject(m);
		e.setDate(date);
		e.setHeure(heure);
		rafraichir();
		viderFormulaire();
		message("examen modifie");
	}

	private void supprimer() {
		Exam e = examenSelectionne();
		if (e == null)
			return;
		int reponse = JOptionPane.showConfirmDialog(this, "supprimer l'examen de " + e.getSubject().getName() + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
		if (reponse == JOptionPane.YES_OPTION) {
			ge.supprimer(e.getId());
			rafraichir();
			viderFormulaire();
		}
	}
}

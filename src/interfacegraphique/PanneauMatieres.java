package interfacegraphique;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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
import gestion.GestionTasks;
import modele.Subject;

public class PanneauMatieres extends JPanel {
	private GestionSubjects gs;
	private GestionExam ge;
	private GestionTasks gt;

	private DefaultTableModel modele;
	private JTable table;
	private JTextField champNom;
	private JTextField champCoef;
	private JComboBox<Integer> choixDifficulte;

	public PanneauMatieres(GestionSubjects gs, GestionExam ge, GestionTasks gt) {
		this.gs = gs;
		this.ge = ge;
		this.gt = gt;
		setLayout(new BorderLayout());

		String[] colonnes = { "Id", "Nom", "Coefficient", "Difficulte" };
		modele = new DefaultTableModel(colonnes, 0) {
			public boolean isCellEditable(int ligne, int colonne) {
				return false;
			}
		};
		table = new JTable(modele);
		add(new JScrollPane(table), BorderLayout.CENTER);

		JPanel formulaire = new JPanel(new GridLayout(3, 2, 5, 5));
		champNom = new JTextField();
		champCoef = new JTextField();
		Integer[] niveaux = { 1, 2, 3 };
		choixDifficulte = new JComboBox<Integer>(niveaux);
		formulaire.add(new JLabel("Nom :"));
		formulaire.add(champNom);
		formulaire.add(new JLabel("Coefficient :"));
		formulaire.add(champCoef);
		formulaire.add(new JLabel("Difficulte (1 a 3) :"));
		formulaire.add(choixDifficulte);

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
		table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent e) {
				remplirFormulaire();
			}
		});

		rafraichir();
	}

	public void rafraichir() {
		modele.setRowCount(0);
		for (int i = 0; i < gs.getList().size(); i++) {
			Subject m = gs.getList().get(i);
			Object[] ligne = { m.getId(), m.getName(), m.getCoefficient(), m.getDifficulte() };
			modele.addRow(ligne);
		}
	}

	private void remplirFormulaire() {
		int ligne = table.getSelectedRow();
		if (ligne != -1) {
			champNom.setText(modele.getValueAt(ligne, 1).toString());
			champCoef.setText(modele.getValueAt(ligne, 2).toString());
			choixDifficulte.setSelectedItem(modele.getValueAt(ligne, 3));
		}
	}

	private void viderFormulaire() {
		champNom.setText("");
		champCoef.setText("");
		choixDifficulte.setSelectedIndex(0);
		table.clearSelection();
	}

	private void message(String texte) {
		JOptionPane.showMessageDialog(this, texte);
	}

	private double lireCoefficient() {
		try {
			double c = Double.parseDouble(champCoef.getText().trim().replace(',', '.'));
			if (c <= 0) {
				message("le coefficient doit etre > 0");
				return -1;
			}
			return c;
		} catch (NumberFormatException ex) {
			message("le coefficient doit etre un nombre (exemple 1.5)");
			return -1;
		}
	}

	private Subject matiereSelectionnee() {
		int ligne = table.getSelectedRow();
		if (ligne == -1) {
			message("selectionnez d'abord une matiere dans le tableau");
			return null;
		}
		int id = (Integer) modele.getValueAt(ligne, 0);
		return gs.rechercherParId(id);
	}

	private void ajouter() {
		String nom = champNom.getText().trim();
		if (nom.isEmpty()) {
			message("le nom ne peut pas etre vide");
			return;
		}
		if (gs.rechercherParNom(nom) != null) {
			message("une matiere avec ce nom existe deja");
			return;
		}
		double coef = lireCoefficient();
		if (coef == -1)
			return;
		int diff = (Integer) choixDifficulte.getSelectedItem();
		gs.ajouter(new Subject(nom, coef, diff));
		rafraichir();
		viderFormulaire();
		message("matiere ajoutee");
	}

	private void modifier() {
		Subject m = matiereSelectionnee();
		if (m == null)
			return;
		String nom = champNom.getText().trim();
		if (nom.isEmpty()) {
			message("le nom ne peut pas etre vide");
			return;
		}
		Subject autre = gs.rechercherParNom(nom);
		if (autre != null && autre.getId() != m.getId()) {
			message("une matiere avec ce nom existe deja");
			return;
		}
		double coef = lireCoefficient();
		if (coef == -1)
			return;
		m.setName(nom);
		m.setCoefficient(coef);
		m.setDifficulte((Integer) choixDifficulte.getSelectedItem());
		rafraichir();
		viderFormulaire();
		message("matiere modifiee");
	}

	private void supprimer() {
		Subject m = matiereSelectionnee();
		if (m == null)
			return;
		boolean utilisee = false;
		for (int i = 0; i < gt.getList().size(); i++)
			if (gt.getList().get(i).getSubject().getId() == m.getId())
				utilisee = true;
		for (int i = 0; i < ge.getList().size(); i++)
			if (ge.getList().get(i).getSubject().getId() == m.getId())
				utilisee = true;
		if (utilisee) {
			message("impossible : cette matiere est utilisee par une tache ou un examen");
			return;
		}
		int reponse = JOptionPane.showConfirmDialog(this, "supprimer la matiere " + m.getName() + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
		if (reponse == JOptionPane.YES_OPTION) {
			gs.supprimer(m.getId());
			rafraichir();
			viderFormulaire();
		}
	}
}

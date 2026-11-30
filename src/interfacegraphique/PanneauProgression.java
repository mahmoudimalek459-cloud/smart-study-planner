package interfacegraphique;

import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import gestion.GestionTasks;
import gestion.ProgressTracker;

public class PanneauProgression extends JPanel {
	private static final long serialVersionUID = 1L;
	private GestionTasks gt;

	private JLabel labelTotal;
	private JLabel labelTerminees;
	private JLabel labelRestantes;
	private JLabel labelRetard;
	private JProgressBar barre;

	public PanneauProgression(GestionTasks gt) {
		this.gt = gt;
		setLayout(new GridLayout(6, 1, 10, 10));
		setBorder(BorderFactory.createEmptyBorder(30, 100, 30, 100));

		Font police = new Font("Arial", Font.PLAIN, 18);
		labelTotal = new JLabel();
		labelTerminees = new JLabel();
		labelRestantes = new JLabel();
		labelRetard = new JLabel();
		labelTotal.setFont(police);
		labelTerminees.setFont(police);
		labelRestantes.setFont(police);
		labelRetard.setFont(police);

		barre = new JProgressBar(0, 100);
		barre.setStringPainted(true);
		barre.setFont(police);

		JLabel titre = new JLabel("Ma progression");
		titre.setFont(new Font("Arial", Font.BOLD, 22));

		add(titre);
		add(labelTotal);
		add(labelTerminees);
		add(labelRestantes);
		add(labelRetard);
		add(barre);

		rafraichir();
	}

	public void rafraichir() {
		ProgressTracker pt = new ProgressTracker(gt.getList());
		labelTotal.setText("Nombre total de taches : " + gt.getList().size());
		labelTerminees.setText("Taches terminees : " + pt.nbTerminees());
		labelRestantes.setText("Taches restantes : " + pt.nbRestantes());
		labelRetard.setText("Taches en retard : " + pt.nbEnRetard());
		int taux = (int) Math.round(pt.tauxRealisation());
		barre.setValue(taux);
		barre.setString("Taux de realisation : " + taux + " %");
	}
}

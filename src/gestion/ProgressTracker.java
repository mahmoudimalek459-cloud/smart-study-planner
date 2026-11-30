package gestion;
import modele.Task;
import java.util.ArrayList;
public class ProgressTracker {
	private ArrayList<Task> taches;
	public ProgressTracker(ArrayList<Task> taches) {
		this.taches=taches;
	}
	public int nbTerminees() {
		int nb=0;
		for(int i=0 ; i<taches.size();i++) {
			if (taches.get(i).getEtat().equalsIgnoreCase("terminee")) {
				nb++;
			}
		}
		return nb;
	}
		public int nbRestantes() {
			return taches.size()-nbTerminees();
		}
		public int nbEnRetard() {
			int nbRetard=0;	
			for(int i=0 ; i<taches.size();i++) {
				if(taches.get(i).estEnRetard()) {
					nbRetard++;
				}
			}
			return nbRetard;
		}
		
		public double tauxRealisation() {
			if (taches.isEmpty())
				return 0;
			return(nbTerminees()*100.0/taches.size());
		}
		public void afficherStatistiques() {
			System.out.println("Taches terminees : "+nbTerminees());
			System.out.println("Taches restantes : "+nbRestantes());
			System.out.println("Taches en retard : "+nbEnRetard());
			System.out.println("Taux de realisation : "+Math.round(tauxRealisation())+" %");
		}
}
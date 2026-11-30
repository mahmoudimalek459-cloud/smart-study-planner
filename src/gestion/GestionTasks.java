package gestion;
import java.util.ArrayList;
import java.time.LocalDate;
import modele.Task;
public class GestionTasks {
	private ArrayList<Task> list;
	public GestionTasks() {
		list = new ArrayList<Task>();
		
	}
	public void ajouter(Task e) {
		list.add(e);
	}
	public Task rechercherParId(int id) {
		int pos=-1;
		int i=0;
		while (i<list.size() && pos==-1) {
			if (list.get(i).getId()==id) {
				pos=i;
			}
			i++;
		}
		if (pos==-1)
			return null; 
		return list.get(pos);
	}
	public void supprimer(int id) {
		Task e = rechercherParId(id);
		if(e==null) {
			System.out.println("la tache n'existe pas");
		}
		else {
			list.remove(e);
		}
	}
	public void afficherTout() {
		if(list.isEmpty()) {//list.size()==0
			System.out.println("la liste est vide : aucune tache");
		}
		else {
			System.out.println("les taches sont :");
			for(int i=0 ; i<list.size();i++ ) {
				list.get(i).afficher();
			}
		}
	}
	public ArrayList<Task> getList() {
		return list;
	}
	public void filtrerParPriorite(int p) {
		boolean trouve=false;
		for(int i=0 ; i<list.size(); i++) {
			if (list.get(i).getPriorite()==p) {
				list.get(i).afficher();
				trouve=true;
			}
		}
		if (!trouve)
			System.out.println("aucune tache trouvee");
	}
	public void filtrerParEtat(String etat) {
		boolean trouve=false;
		for(int i=0 ; i<list.size(); i++) {
			if (list.get(i).getEtat().equalsIgnoreCase(etat)) {
				list.get(i).afficher();
				trouve=true;
			}
		}
		if (!trouve)
			System.out.println("aucune tache trouvee");
	}
			
	public void filtrerParMatiere(String nom) {
	boolean trouve=false;
	for(int i=0 ; i<list.size(); i++) {
		if (list.get(i).getSubject().getName().equalsIgnoreCase(nom)) {
			list.get(i).afficher();
			trouve=true;
		}
	}
	if (!trouve)
		System.out.println("aucune tache trouvee");
	}
	public void filtrerParDateLimite(LocalDate d) {//afficher les dates avant d
		boolean trouve=false;
		for(int i=0 ; i<list.size(); i++) {
			if (!list.get(i).getDateLimite().isAfter(d)) {
				list.get(i).afficher();
				trouve=true;
			}
		}
		if (!trouve)
			System.out.println("aucune tache trouvee");
		}
		
}


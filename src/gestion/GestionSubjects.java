package gestion;
import java.util.ArrayList;
import modele.Subject;
public class GestionSubjects {
	private ArrayList<Subject> list ;
	public GestionSubjects() {
		list = new ArrayList<Subject>();
		
	}
	public ArrayList<Subject> getList() {
		return list;
	}
	public void ajouter(Subject m) {
		list.add(m);
	}
	public Subject rechercherParId(int id){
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
	public Subject rechercherParNom(String nom) {
	int pos=-1;
	int i=0;
	while (i<list.size() && pos==-1) {
		if (list.get(i).getName().equalsIgnoreCase(nom)){
			pos=i;
		}
		i++;
	}
	if (pos==-1)
		return null; 
	return list.get(pos);
	}
	public void supprimer(int id) {
		Subject m = rechercherParId(id);
		if(m==null) {
			System.out.println("la matiere n'existe pas");
		}
		else {
			list.remove(m);
		}
	}
	public void afficherTout() {
		if(list.isEmpty()) {//list.size()==0
			System.out.println("la liste est vide : aucune matiere");
		}
		else {
			System.out.println("les matieres sont :");
			for(int i=0 ; i<list.size();i++ ) {
				list.get(i).afficher();
			}
		}
	}
	
	
	
	
	
}



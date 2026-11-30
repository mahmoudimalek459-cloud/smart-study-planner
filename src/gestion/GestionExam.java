package gestion;

import java.util.ArrayList;
import modele.Exam;
import java.time.LocalTime;
import java.time.LocalDate;

public class GestionExam {
	private ArrayList<Exam> list ;
	public GestionExam() {
		list = new ArrayList<Exam>();
		
	}
	public void ajouter(Exam e) {
		list.add(e);
	}
	public Exam rechercherParId(int id) {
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
		Exam e = rechercherParId(id);
		if(e==null) {
			System.out.println("l'examen n'existe pas");
		}
		else {
			list.remove(e);
		}
	}
	public void afficherTout() {
		if(list.isEmpty()) {//list.size()==0
			System.out.println("la liste est vide : aucun examen ");
		}
		else {
			System.out.println("les examens sont :");
			for(int i=0 ; i<list.size();i++ ) {
				list.get(i).afficher();
			}
		}
	}
	public ArrayList<Exam> getList() {
		return list;
	}
	
	public void trierParDate() {
		for (int i = 0; i < list.size() - 1; i++) {
			for (int j = 0; j < list.size() - 1 - i; j++) {
				Exam a = list.get(j);
				Exam b = list.get(j+1);
				if (a.getDate().isAfter(b.getDate()) || (a.getDate().equals(b.getDate()) && a.getHeure().isAfter(b.getHeure()))) {
					Exam temp = list.get(j);
					list.set(j, list.get(j+1));
					list.set(j+1, temp);
				}
			}
		}
	}	public boolean existeConflit(LocalDate date, LocalTime heure) {
		for (int i = 0; i < list.size(); i++) {
			Exam e = list.get(i);
			if (e.getDate().equals(date) && e.getHeure().equals(heure))
				return true;
		}
		return false;
	}
	public void afficherAVenir() {
		boolean trouve=false;
		for(int i=0;i<list.size();i++) {
			if (list.get(i).estAvenir()) {
				list.get(i).afficher();
				trouve=true;
			}
		}
		if(!trouve)
			System.out.println("aucun examen a venir");
	}
	
}

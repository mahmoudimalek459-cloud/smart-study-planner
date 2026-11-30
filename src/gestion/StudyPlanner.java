package gestion;
import java.time.LocalTime;

import java.time.LocalDate;
import java.util.ArrayList;
import modele.Task;
import modele.Availability;
import modele.StudySession;

public class StudyPlanner {
	private ArrayList<Task> taches;
	private Availability dispo ;
	private ArrayList<StudySession> planning;
	public StudyPlanner(ArrayList<Task> toutes, Availability dispo) {
		taches=new ArrayList<Task>();
		planning= new ArrayList<StudySession>();
		this.dispo=dispo;
		for(int i=0; i<toutes.size();i++) {
			Task t = toutes.get(i);
			if (!t.getEtat().equals("terminee") && t.joursRestants() > 0)
				taches.add(t);
			else if (!t.getEtat().equals("terminee"))
				System.out.println("tache " + t.getTitre() + " : date limite atteinte, impossible a planifier");
		}
	}
	public ArrayList<StudySession> getPlanning() {
		return planning;
	}
	public ArrayList<Task> getTaches() {
		return taches;
	}
	public double calculerScore(Task task) {
		int urgence;
		long nb = task.joursRestants();
		if (nb <= 3)
			urgence = 3;
		else if (nb <= 7)
			urgence = 2;
		else
			urgence = 1;
		double score = 3 * urgence + 2 * task.getSubject().getDifficulte()
				+ task.getSubject().getCoefficient()
				+ task.getPriorite();
		return score;
	}
	public void afficherTaches() {
		for(int i=0;i<taches.size();i++) {
			System.out.print("score " + calculerScore(taches.get(i)) + " -> ");
			taches.get(i).afficher();
		}
	}
	public void trierParScore() {
		for (int i = 0; i < taches.size() - 1; i++) {
			for (int j = 0; j < taches.size() - 1 - i; j++) {
				if (calculerScore(taches.get(j)) < calculerScore(taches.get(j+1))) {
					Task temp = taches.get(j);
					taches.set(j, taches.get(j+1));
					taches.set(j+1, temp);
				}
			}
		}
	}
	public void planifier() {
		planning.clear();
		trierParScore();
		double [] reste= new double[taches.size()];
		for(int i=0;i<taches.size();i++) {
			reste[i]=taches.get(i).getDureeEstimee();
		}
		LocalDate dernier=LocalDate.now();
		for(int i=0;i<taches.size();i++) {
			if(taches.get(i).getDateLimite().isAfter(dernier))
				dernier=taches.get(i).getDateLimite();
		}
		LocalDate jours=LocalDate.now();
		while(jours.isBefore(dernier)) {
			double heuresLibres=dispo.heureDisponibles();
			LocalTime heure=dispo.getHeureDebut();
			for(int i=0;i<taches.size() && heuresLibres>0;i++) {
				if(reste[i]>0 && jours.isBefore(taches.get(i).getDateLimite())) {
					double d=Math.min(reste[i], heuresLibres);
					planning.add(new StudySession(jours, heure, d, taches.get(i)));
					reste[i]=reste[i]-d;
					heuresLibres=heuresLibres-d;
					heure=heure.plusMinutes((long)(d*60));
				}
			}
			jours=jours.plusDays(1);
		}
		for(int i=0;i<taches.size();i++) {
			if(reste[i]>0)
				System.out.println("tache "+taches.get(i).getTitre()+" : "+reste[i]+"h non planifiees");
		}
	}

	public void afficherPlanning() {
		if (planning.isEmpty())
			System.out.println("aucune seance planifiee");
		for(int i=0;i<planning.size();i++) {
			planning.get(i).afficher();
		}
	}
	public void afficheParJour(LocalDate d) {
		boolean trouver=false;
		for(int i=0;i<planning.size();i++) {
			if(planning.get(i).getDate().equals(d)) {
			planning.get(i).afficher();
			trouver=true;
			}
		}
			if(!trouver)
				System.out.println("aucun planning trouvé pour cette date");
		}
	public void afficherParSemaine(LocalDate debut) {
		LocalDate fin = debut.plusDays(7);
		boolean trouver=false;
		for(int i=0;i<planning.size();i++) {
			if (planning.get(i).getDate().isBefore(fin)&&!planning.get(i).getDate().isBefore(debut)) {
				planning.get(i).afficher();//on fait !isbefore bech ne5dhou el nhar lowel
				trouver=true;
				}
			}
		if(!trouver)
			System.out.println("aucune seance trouvee entre "+debut+" et "+fin);
		}
	}

package modele;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
public class Task {
	private int id; 
	private static int compteur=0;
	private String titre;
	private String description ;
	private Subject subject ;
	private LocalDate dateLimite;
	private double dureeEstimee;
	private int priorite ;
	private String etat;
	public Task(String titre, String description, Subject subject, LocalDate dateLimite, double dureeEstimee, int priorite) {
		compteur++;
		id=compteur;
		this.titre=titre;
		this.description=description;
		this.subject=subject ;
		this.dateLimite=dateLimite;
		this.dureeEstimee=dureeEstimee;
		if(priorite>=1 && priorite<=3)
			this.priorite=priorite;
		else {
			System.out.println("priorite invalide, priorite 1 par defaut");
			this.priorite=1;
		}
		etat="a faire";
	}
	public String getTitre() {
		return titre;
	}
	public void setTitre(String titre) {
		this.titre = titre;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public Subject getSubject() {
		return subject;
	}
	public void setSubject(Subject subject) {
		this.subject = subject;
	}
	public LocalDate getDateLimite() {
		return dateLimite;
	}
	public void setDateLimite(LocalDate dateLimite) {
		if(!dateLimite.isBefore(LocalDate.now())) {
		this.dateLimite = dateLimite;
		}
		else
			System.out.println("la date limite est deja passee");
	}
	public double getDureeEstimee() {
		return dureeEstimee;
	}
	public void setDureeEstimee(double dureeEstimee) {
		if( dureeEstimee>0) {
		this.dureeEstimee = dureeEstimee;
		}
		else
			System.out.println("la duree est invalide");
	}
	public int getPriorite() {
		return priorite;
	}
	public void setPriorite(int priorite) {
		if(priorite>=1 && priorite <=3) {
		this.priorite = priorite;
		}
		else 
			System.out.println("priorite invalide");
	}
	public String getEtat() {
		return etat;
	}
	public void setEtat(String etat) {
		if(etat.equalsIgnoreCase("a faire")||etat.equalsIgnoreCase("en cours")||etat.equalsIgnoreCase("terminee")) {
		this.etat = etat.toLowerCase();
		}
		else 
			System.out.println("etat invalide");
	}
	 public long joursRestants() {
		    return ChronoUnit.DAYS.between(LocalDate.now(), dateLimite);
	    }
	 public boolean estEnRetard() {
			return joursRestants() < 0 && !etat.equals("terminee");
		}
	 

		public int getId() {
		return id;
	}
		public void afficher() {
			System.out.println("tache " + id + " : " + titre + " | " + subject.getName() + " | limite " + dateLimite + " | " + dureeEstimee + "h | priorité " + priorite + " | " + etat);
		}
	 
		 }
	 

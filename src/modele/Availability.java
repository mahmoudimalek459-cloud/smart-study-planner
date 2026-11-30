package modele;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
public class Availability {
	private LocalTime heureDebut;
	private LocalTime heureFin;
	private double maxHeuresParJours;
	public Availability(LocalTime heureDebut ,LocalTime heureFin ,double maxHeuresParJours) {
		this.heureDebut=heureDebut;
		this.heureFin=heureFin;
		this.maxHeuresParJours=maxHeuresParJours;
	}
	public LocalTime getHeureDebut() {
		return heureDebut;
	}
	public void setHeureDebut(LocalTime heureDebut) {
		this.heureDebut = heureDebut;
	}
	public LocalTime getHeureFin() {
		return heureFin;
	}
	public void setHeureFin(LocalTime heureFin) {
		this.heureFin = heureFin;
	}
	public double getMaxHeuresParJours() {
		return maxHeuresParJours;
	}
	public void setMaxHeuresParJours(double maxHeuresParJours) {
		if(maxHeuresParJours>0) {
		this.maxHeuresParJours = maxHeuresParJours;
		}
		else
			System.out.println("nombre d'heures invalide");
	}
	
	public double heureDisponibles() {
		double duree=ChronoUnit.MINUTES.between(heureDebut, heureFin) / 60.0 ;
		return (Math.min(duree, maxHeuresParJours));
	}
	
}
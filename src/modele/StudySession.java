package modele;
import java.time.LocalTime;
import java.time.LocalDate; 
public class StudySession {
	private LocalDate date;
	private LocalTime heureDebut;
	private double duree;
	private Task task;
	public StudySession(LocalDate date, LocalTime heureDebut , double duree , Task task) {
		this.date=date;
		this.heureDebut=heureDebut;
		this.duree=duree; 
		this.task=task;
	
	}
	public LocalDate getDate() {
		return date;
	}
	public LocalTime getHeureDebut() {
		return heureDebut;
	}
	public double getDuree() {
		return duree;
	}
	public Task getTask() {
		return task;
	}
	
	public void afficher() {
		System.out.println(date+" | "+heureDebut+" | "+duree+"h | "+task.getTitre()+" | "+task.getSubject().getName());	}
	
}

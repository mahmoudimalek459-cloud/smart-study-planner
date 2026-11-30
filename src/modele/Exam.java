package modele;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public class Exam {
    private int id;
    private LocalDate date;
    private LocalTime heure;
    private Subject subject;
    private static int compteur = 0;

    public Exam(LocalDate date, LocalTime heure, Subject subject) {
        compteur++;
        this.id = compteur;
        this.date = date;
        this.heure = heure;
        this.subject = subject;
    }

    public int getId() {
        return id;
    }
    public LocalDate getDate() {
        return date;
    }
    public LocalTime getHeure() {
        return heure;
    }
    public Subject getSubject() {
        return subject;
    }

    public void setDate(LocalDate date) {
        if (date.isBefore(LocalDate.now()))
            System.out.println("Erreur : la date de l'examen est déjà passée");
        else
            this.date = date;
    }
    public void setHeure(LocalTime heure) {
        this.heure = heure;
    }
    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public long joursRestants() {
        return ChronoUnit.DAYS.between(LocalDate.now(), date);
    }

    public boolean estAvenir() {
        return !date.isBefore(LocalDate.now());
    }

    public void afficher() {
        if (estAvenir())
            System.out.println("examen " + id + " : " + subject.getName() + " | " + date + " à " + heure + " | dans " + joursRestants() + " jours");
        else
            System.out.println("examen " + id + " : " + subject.getName() + " | " + date + " à " + heure + " | examen passe");
    }
}
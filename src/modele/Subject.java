package modele;

public class Subject {
    private int id;
    private String name ;
    private  double coefficient;
    private int difficulte;
    private static int compteur=0;
    public Subject(String name, double coefficient, int difficulte) {
        compteur++;
        this.id=compteur;
        this.name=name;
        this.coefficient=coefficient ;
        this.difficulte=difficulte;
    }
    public void afficher() {
        System.out.println("matiere "+id+" : "+name+" | coefficient : "+coefficient+" | difficulté : "+difficulte);
    }
    public int getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public static int getCompteur() {
        return compteur;
    }
    public double getCoefficient() {
        return coefficient;
    }
    public int  getDifficulte() {
        return difficulte;
    }
    public void setName(String name) {
        this.name = name;
    }
    public void setCoefficient(double coefficient) {
        if (coefficient > 0)
            this.coefficient = coefficient;
        else
            System.out.println("Erreur : le coefficient doit être supérieur à 0");
    }
    public void setDifficulte(int difficulte) {
        if (difficulte >= 1 && difficulte <= 3)
            this.difficulte = difficulte;
        else
            System.out.println("Erreur : la difficulté doit être entre 1 et 3");
    }
} 
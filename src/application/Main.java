package application;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Scanner;
import modele.Subject;
import modele.Exam;
import modele.Task;
import modele.Availability;
import gestion.GestionSubjects;
import gestion.GestionExam;
import gestion.GestionTasks;
import gestion.StudyPlanner;
import gestion.ProgressTracker;

public class Main {
	static Scanner s = new Scanner(System.in);
	static GestionSubjects gs = new GestionSubjects();
	static GestionExam ge = new GestionExam();
	static GestionTasks gt = new GestionTasks();
	static Availability dispo = null;
	static StudyPlanner planner = null;

	public static void main(String[] args) {
		if (menuBienvenue()) {
			menuPrincipal();
		}
		System.out.println("Au revoir et bonnes revisions !");
	}

	static boolean menuBienvenue() {
		int choix;
		do {
			effacerEcran();
			System.out.println("==============================================");
			System.out.println("      BIENVENUE DANS SMART STUDY PLANNER");
			System.out.println("==============================================");
			System.out.println("1. Commencer avec un planner vide (je saisis mes propres donnees)");
			System.out.println("2. Essayer le programme avec des donnees d'exemple");
			System.out.println("0. Quitter");
			System.out.print("Votre choix : ");
			choix = lireEntier();
			switch (choix) {
			case 1:
				System.out.println("planner vide pret, commencez par ajouter vos matieres");
				pause();
				return true;
			case 2:
				chargerDonneesTest();
				pause();
				return true;
			case 0:
				return false;
			default:
				System.out.println("choix invalide, choisissez 1, 2 ou 0");
				pause();
			}
		} while (true);
	}

	static void menuPrincipal() {
		int choix;
		do {
			effacerEcran();
			System.out.println("===== SMART STUDY PLANNER =====");
			System.out.println("1. Gerer les matieres");
			System.out.println("2. Gerer les examens");
			System.out.println("3. Gerer les taches");
			System.out.println("4. Planning de revision");
			System.out.println("5. Voir ma progression");
			System.out.println("0. Quitter");
			System.out.print("Votre choix : ");
			choix = lireEntier();
			switch (choix) {
			case 1:
				menuMatieres();
				break;
			case 2:
				menuExamens();
				break;
			case 3:
				menuTaches();
				break;
			case 4:
				menuPlanning();
				break;
			case 5:
				effacerEcran();
				System.out.println("----- MA PROGRESSION -----");
				ProgressTracker pt = new ProgressTracker(gt.getList());
				pt.afficherStatistiques();
				pause();
				break;
			case 0:
				break;
			default:
				System.out.println("choix invalide");
				pause();
			}
		} while (choix != 0);
	}

	static void chargerDonneesTest() {
		LocalDate auj = LocalDate.now();

		Subject maths = new Subject("Mathematiques", 3, 3);
		Subject poo = new Subject("POO Java", 2, 2);
		Subject anglais = new Subject("Anglais", 1, 1);
		Subject bd = new Subject("Bases de donnees", 2, 3);
		gs.ajouter(maths);
		gs.ajouter(poo);
		gs.ajouter(anglais);
		gs.ajouter(bd);

		ge.ajouter(new Exam(auj.plusDays(6), LocalTime.of(9, 0), maths));
		ge.ajouter(new Exam(auj.plusDays(10), LocalTime.of(14, 0), poo));
		ge.ajouter(new Exam(auj.plusDays(15), LocalTime.of(10, 30), anglais));
		ge.ajouter(new Exam(auj.plusDays(20), LocalTime.of(8, 30), bd));

		gt.ajouter(new Task("Exercices integrales", "serie 2 et 3", maths, auj.plusDays(5), 4, 3));
		gt.ajouter(new Task("Projet POO", "finir le menu et les tests", poo, auj.plusDays(9), 6, 3));
		Task heritage = new Task("Revoir heritage", "cours chapitre 4", poo, auj.plusDays(8), 2, 2);
		heritage.setEtat("en cours");
		gt.ajouter(heritage);
		gt.ajouter(new Task("Vocabulaire", "liste 1 a 5", anglais, auj.plusDays(14), 1.5, 1));
		gt.ajouter(new Task("Requetes SQL", "jointures et group by", bd, auj.plusDays(18), 3, 2));
		Task algebre = new Task("Serie algebre", "serie 1", maths, auj.plusDays(3), 2, 2);
		algebre.setEtat("terminee");
		gt.ajouter(algebre);

		dispo = new Availability(LocalTime.of(18, 0), LocalTime.of(21, 0), 3);

		System.out.println("donnees d'exemple chargees :");
		System.out.println("- 4 matieres, 4 examens, 6 taches");
		System.out.println("- disponibilites : de 18:00 a 21:00, 3h maximum par jour");
		System.out.println("allez dans 4. Planning de revision puis 2. Generer le planning");
	}

	static void effacerEcran() {
		for (int i = 0; i < 40; i++)
			System.out.println();
	}

	static void pause() {
		System.out.print("appuyez sur Entree pour continuer...");
		s.nextLine();
	}

	static int lireEntier() {
		while (true) {
			String texte = s.nextLine().trim();
			try {
				return Integer.parseInt(texte);
			} catch (NumberFormatException e) {
				System.out.print("entrez un nombre entier : ");
			}
		}
	}

	static double lireReel() {
		while (true) {
			String texte = s.nextLine().trim().replace(',', '.');
			try {
				return Double.parseDouble(texte);
			} catch (NumberFormatException e) {
				System.out.print("entrez un nombre (exemple 1.5) : ");
			}
		}
	}

	static String lireTexte() {
		String texte = s.nextLine().trim();
		while (texte.isEmpty()) {
			System.out.print("ce champ ne peut pas etre vide : ");
			texte = s.nextLine().trim();
		}
		return texte;
	}

	static int lireEntierEntre(int min, int max) {
		int n = lireEntier();
		while (n < min || n > max) {
			System.out.print("valeur invalide, donnez une valeur entre " + min + " et " + max + " : ");
			n = lireEntier();
		}
		return n;
	}

	static double lireReelPositif() {
		double n = lireReel();
		while (n <= 0) {
			System.out.print("valeur invalide, donnez une valeur > 0 : ");
			n = lireReel();
		}
		return n;
	}

	static LocalDate lireDate() {
		LocalDate d = null;
		while (d == null) {
			System.out.print("annee : ");
			int a = lireEntier();
			System.out.print("mois : ");
			int m = lireEntier();
			System.out.print("jour : ");
			int j = lireEntier();
			try {
				d = LocalDate.of(a, m, j);
			} catch (DateTimeException e) {
				System.out.println("date invalide, recommencez");
			}
		}
		return d;
	}

	static LocalDate lireDateFuture() {
		LocalDate d = lireDate();
		while (!d.isAfter(LocalDate.now())) {
			System.out.println("la date doit etre apres aujourd'hui, recommencez");
			d = lireDate();
		}
		return d;
	}

	static LocalTime lireHeure() {
		LocalTime h = null;
		while (h == null) {
			System.out.print("heure (0 a 23) : ");
			int hh = lireEntier();
			System.out.print("minutes (0 a 59) : ");
			int mm = lireEntier();
			try {
				h = LocalTime.of(hh, mm);
			} catch (DateTimeException e) {
				System.out.println("heure invalide, recommencez");
			}
		}
		return h;
	}

	static Subject lireMatiere() {
		if (gs.getList().isEmpty()) {
			System.out.println("aucune matiere : ajoutez d'abord une matiere");
			return null;
		}
		gs.afficherTout();
		System.out.print("id de la matiere : ");
		int id = lireEntier();
		Subject m = gs.rechercherParId(id);
		if (m == null)
			System.out.println("la matiere n'existe pas");
		return m;
	}

	static String lireEtat() {
		System.out.println("1. a faire");
		System.out.println("2. en cours");
		System.out.println("3. terminee");
		System.out.print("votre choix : ");
		int c = lireEntierEntre(1, 3);
		if (c == 1)
			return "a faire";
		else if (c == 2)
			return "en cours";
		else
			return "terminee";
	}

	static boolean matiereUtilisee(int id) {
		for (int i = 0; i < gt.getList().size(); i++)
			if (gt.getList().get(i).getSubject().getId() == id)
				return true;
		for (int i = 0; i < ge.getList().size(); i++)
			if (ge.getList().get(i).getSubject().getId() == id)
				return true;
		return false;
	}

	static void menuMatieres() {
		int choix;
		do {
			effacerEcran();
			System.out.println("----- MATIERES -----");
			System.out.println("1. Ajouter une matiere");
			System.out.println("2. Modifier une matiere");
			System.out.println("3. Supprimer une matiere");
			System.out.println("4. Afficher les matieres");
			System.out.println("5. Rechercher une matiere par nom");
			System.out.println("0. Retour au menu principal");
			System.out.print("Votre choix : ");
			choix = lireEntier();
			switch (choix) {
			case 1:
				System.out.print("nom : ");
				String nom = lireTexte();
				if (gs.rechercherParNom(nom) != null)
					System.out.println("impossible : une matiere avec ce nom existe deja");
				else {
					System.out.print("coefficient : ");
					double coef = lireReelPositif();
					System.out.print("difficulte (1 a 3) : ");
					int diff = lireEntierEntre(1, 3);
					gs.ajouter(new Subject(nom, coef, diff));
					System.out.println("matiere ajoutee");
				}
				break;
			case 2:
				System.out.print("id de la matiere a modifier : ");
				int id = lireEntier();
				Subject m = gs.rechercherParId(id);
				if (m == null)
					System.out.println("la matiere n'existe pas");
				else {
					System.out.print("nouveau nom : ");
					String nouveauNom = lireTexte();
					Subject autre = gs.rechercherParNom(nouveauNom);
					if (autre != null && autre.getId() != m.getId())
						System.out.println("impossible : une matiere avec ce nom existe deja");
					else {
						m.setName(nouveauNom);
						System.out.print("nouveau coefficient : ");
						m.setCoefficient(lireReelPositif());
						System.out.print("nouvelle difficulte (1 a 3) : ");
						m.setDifficulte(lireEntierEntre(1, 3));
						System.out.println("matiere modifiee");
					}
				}
				break;
			case 3:
				System.out.print("id de la matiere a supprimer : ");
				int idSup = lireEntier();
				if (gs.rechercherParId(idSup) == null)
					System.out.println("la matiere n'existe pas");
				else if (matiereUtilisee(idSup))
					System.out.println("impossible : cette matiere est utilisee par une tache ou un examen");
				else {
					gs.supprimer(idSup);
					System.out.println("matiere supprimee");
				}
				break;
			case 4:
				gs.afficherTout();
				break;
			case 5:
				System.out.print("nom a rechercher : ");
				Subject r = gs.rechercherParNom(lireTexte());
				if (r == null)
					System.out.println("matiere introuvable");
				else
					r.afficher();
				break;
			case 0:
				break;
			default:
				System.out.println("choix invalide");
			}
			if (choix != 0)
				pause();
		} while (choix != 0);
	}

	static void menuExamens() {
		int choix;
		do {
			effacerEcran();
			System.out.println("----- EXAMENS -----");
			System.out.println("1. Ajouter un examen");
			System.out.println("2. Modifier un examen");
			System.out.println("3. Supprimer un examen");
			System.out.println("4. Afficher tous les examens");
			System.out.println("5. Afficher les examens a venir");
			System.out.println("6. Trier les examens par date");
			System.out.println("0. Retour au menu principal");
			System.out.print("Votre choix : ");
			choix = lireEntier();
			switch (choix) {
			case 1:
				Subject m = lireMatiere();
				if (m != null) {
					System.out.println("date de l'examen :");
					LocalDate date = lireDateFuture();
					System.out.println("heure de l'examen :");
					LocalTime heure = lireHeure();
					if (ge.existeConflit(date, heure))
						System.out.println("impossible : un examen existe deja a cette date et cette heure");
					else {
						ge.ajouter(new Exam(date, heure, m));
						System.out.println("examen ajoute");
					}
				}
				break;
			case 2:
				System.out.print("id de l'examen a modifier : ");
				int id = lireEntier();
				Exam e = ge.rechercherParId(id);
				if (e == null)
					System.out.println("l'examen n'existe pas");
				else {
					System.out.println("nouvelle date :");
					LocalDate nDate = lireDateFuture();
					System.out.println("nouvelle heure :");
					LocalTime nHeure = lireHeure();
					boolean memeCreneau = nDate.equals(e.getDate()) && nHeure.equals(e.getHeure());
					if (!memeCreneau && ge.existeConflit(nDate, nHeure))
						System.out.println("impossible : un examen existe deja a cette date et cette heure");
					else {
						e.setDate(nDate);
						e.setHeure(nHeure);
						System.out.println("examen modifie");
					}
				}
				break;
			case 3:
				System.out.print("id de l'examen a supprimer : ");
				int idSup = lireEntier();
				if (ge.rechercherParId(idSup) == null)
					System.out.println("l'examen n'existe pas");
				else {
					ge.supprimer(idSup);
					System.out.println("examen supprime");
				}
				break;
			case 4:
				ge.afficherTout();
				break;
			case 5:
				ge.afficherAVenir();
				break;
			case 6:
				ge.trierParDate();
				ge.afficherTout();
				break;
			case 0:
				break;
			default:
				System.out.println("choix invalide");
			}
			if (choix != 0)
				pause();
		} while (choix != 0);
	}

	static void menuTaches() {
		int choix;
		do {
			effacerEcran();
			System.out.println("----- TACHES -----");
			System.out.println("1. Ajouter une tache");
			System.out.println("2. Modifier une tache");
			System.out.println("3. Changer l'etat d'une tache");
			System.out.println("4. Supprimer une tache");
			System.out.println("5. Afficher toutes les taches");
			System.out.println("6. Rechercher une tache par id");
			System.out.println("7. Filtrer par matiere");
			System.out.println("8. Filtrer par priorite");
			System.out.println("9. Filtrer par etat");
			System.out.println("10. Filtrer par date limite");
			System.out.println("0. Retour au menu principal");
			System.out.print("Votre choix : ");
			choix = lireEntier();
			switch (choix) {
			case 1:
				Subject m = lireMatiere();
				if (m != null) {
					System.out.print("titre : ");
					String titre = lireTexte();
					System.out.print("description : ");
					String description = s.nextLine();
					System.out.println("date limite :");
					LocalDate dateLimite = lireDateFuture();
					System.out.print("duree estimee (en heures) : ");
					double duree = lireReelPositif();
					System.out.print("priorite (1 a 3) : ");
					int priorite = lireEntierEntre(1, 3);
					gt.ajouter(new Task(titre, description, m, dateLimite, duree, priorite));
					System.out.println("tache ajoutee");
				}
				break;
			case 2:
				System.out.print("id de la tache a modifier : ");
				int id = lireEntier();
				Task t = gt.rechercherParId(id);
				if (t == null)
					System.out.println("la tache n'existe pas");
				else {
					System.out.print("nouveau titre : ");
					t.setTitre(lireTexte());
					System.out.print("nouvelle description : ");
					t.setDescription(s.nextLine());
					System.out.println("nouvelle date limite :");
					t.setDateLimite(lireDateFuture());
					System.out.print("nouvelle duree estimee : ");
					t.setDureeEstimee(lireReelPositif());
					System.out.print("nouvelle priorite (1 a 3) : ");
					t.setPriorite(lireEntierEntre(1, 3));
					System.out.println("tache modifiee");
				}
				break;
			case 3:
				System.out.print("id de la tache : ");
				int idE = lireEntier();
				Task te = gt.rechercherParId(idE);
				if (te == null)
					System.out.println("la tache n'existe pas");
				else {
					System.out.println("nouvel etat :");
					te.setEtat(lireEtat());
					System.out.println("etat modifie : " + te.getEtat());
				}
				break;
			case 4:
				System.out.print("id de la tache a supprimer : ");
				int idSup = lireEntier();
				if (gt.rechercherParId(idSup) == null)
					System.out.println("la tache n'existe pas");
				else {
					gt.supprimer(idSup);
					System.out.println("tache supprimee");
				}
				break;
			case 5:
				gt.afficherTout();
				break;
			case 6:
				System.out.print("id de la tache : ");
				Task tr = gt.rechercherParId(lireEntier());
				if (tr == null)
					System.out.println("tache introuvable");
				else
					tr.afficher();
				break;
			case 7:
				System.out.print("nom de la matiere : ");
				gt.filtrerParMatiere(lireTexte());
				break;
			case 8:
				System.out.print("priorite (1 a 3) : ");
				gt.filtrerParPriorite(lireEntierEntre(1, 3));
				break;
			case 9:
				System.out.println("quel etat ?");
				gt.filtrerParEtat(lireEtat());
				break;
			case 10:
				System.out.println("afficher les taches a finir avant le :");
				gt.filtrerParDateLimite(lireDate());
				break;
			case 0:
				break;
			default:
				System.out.println("choix invalide");
			}
			if (choix != 0)
				pause();
		} while (choix != 0);
	}

	static void menuPlanning() {
		int choix;
		do {
			effacerEcran();
			System.out.println("----- PLANNING DE REVISION -----");
			if (dispo != null)
				System.out.println("(disponibilites : " + dispo.getHeureDebut() + " - " + dispo.getHeureFin() + ", " + dispo.heureDisponibles() + "h par jour)");
			System.out.println("1. Definir mes disponibilites");
			System.out.println("2. Generer le planning");
			System.out.println("3. Afficher le planning d'un jour");
			System.out.println("4. Afficher le planning d'une semaine");
			System.out.println("5. Afficher les taches triees par priorite");
			System.out.println("0. Retour au menu principal");
			System.out.print("Votre choix : ");
			choix = lireEntier();
			switch (choix) {
			case 1:
				System.out.println("heure de debut des revisions :");
				LocalTime debut = lireHeure();
				System.out.println("heure de fin des revisions :");
				LocalTime fin = lireHeure();
				while (!fin.isAfter(debut)) {
					System.out.println("l'heure de fin doit etre apres l'heure de debut, recommencez");
					fin = lireHeure();
				}
				System.out.print("nombre maximal d'heures par jour : ");
				double max = lireReelPositif();
				dispo = new Availability(debut, fin, max);
				planner = null;
				System.out.println("disponibilites enregistrees : " + dispo.heureDisponibles() + "h par jour");
				break;
			case 2:
				if (dispo == null)
					System.out.println("definissez d'abord vos disponibilites (choix 1)");
				else if (gt.getList().isEmpty())
					System.out.println("aucune tache : ajoutez d'abord des taches");
				else {
					planner = new StudyPlanner(gt.getList(), dispo);
					planner.planifier();
					planner.afficherPlanning();
				}
				break;
			case 3:
				if (planner == null)
					System.out.println("generez d'abord le planning (choix 2)");
				else {
					System.out.println("quel jour ?");
					planner.afficheParJour(lireDate());
				}
				break;
			case 4:
				if (planner == null)
					System.out.println("generez d'abord le planning (choix 2)");
				else {
					System.out.println("premier jour de la semaine :");
					planner.afficherParSemaine(lireDate());
				}
				break;
			case 5:
				if (planner == null)
					System.out.println("generez d'abord le planning (choix 2)");
				else
					planner.afficherTaches();
				break;
			case 0:
				break;
			default:
				System.out.println("choix invalide");
			}
			if (choix != 0)
				pause();
		} while (choix != 0);
	}
}

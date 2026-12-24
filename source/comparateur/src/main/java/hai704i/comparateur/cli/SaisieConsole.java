package hai704i.comparateur.cli;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class SaisieConsole {

    private final Scanner scanner;

    public SaisieConsole(Scanner scanner) {
        this.scanner = scanner;
    }

    // Lecture d'un texte obligatoire
    public String lireTexte(String message) {

        while (true) {

            System.out.print(message);
            String valeur = scanner.nextLine().trim();

            if (!valeur.isEmpty()) {
                return valeur;
            }

            System.out.println("Une valeur est obligatoire.");
        }
    }

    // Lecture d'un entier dans un intervalle
    public int lireEntier(
            String message,
            int minimum,
            int maximum
    ) {

        while (true) {

            System.out.print(message);

            try {

                int valeur = Integer.parseInt(
                        scanner.nextLine().trim()
                );

                if (valeur >= minimum && valeur <= maximum) {
                    return valeur;
                }

            } catch (NumberFormatException e) {
                // Nouvelle saisie
            }

            System.out.println(
                    "Veuillez saisir un entier entre "
                            + minimum + " et " + maximum + "."
            );
        }
    }

    // Lecture d'une date de sejour
    public LocalDate lireDate(String message) {

        while (true) {

            System.out.print(message);

            try {

                return LocalDate.parse(
                        scanner.nextLine().trim()
                );

            } catch (DateTimeParseException e) {

                System.out.println(
                        "Format attendu : AAAA-MM-JJ"
                );
            }
        }
    }

    // Lecture d'un budget facultatif en centimes
    public Long lireBudget(String message) {

        while (true) {

            System.out.print(message);

            String valeur = scanner.nextLine()
                    .trim()
                    .replace(',', '.');

            if (valeur.isEmpty()) {
                return null;
            }

            try {

                BigDecimal montant = new BigDecimal(valeur);

                if (montant.signum() >= 0) {

                    return montant
                            .movePointRight(2)
                            .longValueExact();
                }

            } catch (NumberFormatException | ArithmeticException e) {
                // Nouvelle saisie
            }

            System.out.println(
                    "Veuillez saisir un budget valide en euros."
            );
        }
    }

    // Confirmation d'une operation
    public boolean confirmer(String message) {

        while (true) {

            System.out.print(message + " (o/n) : ");

            String valeur = scanner.nextLine().trim();

            if (valeur.equalsIgnoreCase("o")) {
                return true;
            }

            if (valeur.equalsIgnoreCase("n")) {
                return false;
            }

            System.out.println("Veuillez repondre par o ou n.");
        }
    }
}
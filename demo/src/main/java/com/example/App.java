package com.example;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

import java.util.*;

public class App {

    private static final String MODEL = "gemini-2.5-flash";
    private static final Scanner scanner = new Scanner(System.in);

    // Guardamos los datasets en memoria
    private static final Map<String, List<String>> datasets = new HashMap<>();

    public static void main(String[] args) {

        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            System.err.println("Error: falta la variable d'entorn GEMINI_API_KEY");
            return;
        }

        Client client = Client.builder()
                .apiKey(apiKey)
                .build();

        boolean sortir = false;

        while (!sortir) {
            System.out.println("------------------------------");
            System.out.println("Generador de Sets de Dades");
            System.out.println("------------------------------");
            System.out.println("1. Generar un nou set de dades");
            System.out.println("2. Visualitzar un o tots els sets de dades");
            System.out.println("3. Esborrar un o tots els sets de dades");
            System.out.println("4. Sortir");
            System.out.print("Tria una opció: ");

            String opcio = scanner.nextLine();

            switch (opcio) {
                case "1":
                    generarSet(client);
                    break;
                case "2":
                    visualitzarSets();
                    break;
                case "3":
                    esborrarSets();
                    break;
                case "4":
                    sortir = true;
                    System.out.println("Tancant el programa. Fins aviat!");
                    break;
                default:
                    System.out.println("Opció no vàlida.");
            }
        }
    }

    private static void generarSet(Client client) {
        System.out.println("------------------------------");
        System.out.println("Generació d’un nou set");
        System.out.println("------------------------------");

        System.out.print("Introdueix un nom per al set de dades: ");
        String nomSet = scanner.nextLine();

        if (datasets.containsKey(nomSet)) {
            System.out.println("Ja existeix un set amb aquest nom.");
            return;
        }

        System.out.println("Quin tipus de dada vols que sigui?");
        System.out.println("1 - Enters");
        System.out.println("2 - Decimals");
        System.out.println("3 - Text");
        System.out.print("Tipus de dada: ");
        String tipus = scanner.nextLine();

        System.out.print("Quants elements vols? ");
        int quantitat;
        try {
            quantitat = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Quantitat no vàlida.");
            return;
        }

        System.out.println("Quines dades necessites que et generi?");
        String descripcio = scanner.nextLine();

        String tipusText;
        switch (tipus) {
            case "1":
                tipusText = "números enters";
                break;
            case "2":
                tipusText = "números decimals";
                break;
            case "3":
                tipusText = "text";
                break;
            default:
                System.out.println("Tipus de dada no vàlid.");
                return;
        }

        String prompt =
            "Ets una eina que només genera llistes Java vàlides. " +
            "NO afegeixis cap text, explicació ni comentari. " +
            "Genera una llista Java de " + quantitat + " elements de tipus " + tipusText + ". " +
            "Les dades han de ser: " + descripcio + ". " +
            "La resposta HA de començar amb [ i acabar amb ].";


        try {
            System.out.println("Generant dades... si us plau, espera.");

            GenerateContentResponse response =
                    client.models.generateContent(MODEL, prompt, null);

            String text = response.text().trim();

            // Validació mínima de llista
            if (!text.startsWith("[") || !text.endsWith("]")) {
                System.out.println("Error: la resposta no és una llista vàlida.");
                return;
            }

            // Convertim la resposta en una llista simple
            text = text.substring(1, text.length() - 1);
            String[] parts = text.split(",");

            List<String> dades = new ArrayList<>();
            for (String p : parts) {
                dades.add(p.trim());
            }

            datasets.put(nomSet, dades);
            System.out.println("Set \"" + nomSet + "\" guardat correctament!");

        } catch (Exception e) {
            System.out.println("Error cridant a Gemini.");
        }
    }

    private static void visualitzarSets() {
        if (datasets.isEmpty()) {
            System.out.println("No hi ha cap set guardat.");
            return;
        }

        System.out.println("------------------------------");
        System.out.println("Visualitzar Sets de Dades");
        System.out.println("------------------------------");
        System.out.println("1 - Visualitzar un set concret");
        System.out.println("2 - Visualitzar tots els sets");
        System.out.print("Opció: ");

        String opcio = scanner.nextLine();

        if (opcio.equals("1")) {
            System.out.println("Sets disponibles:");
            for (String nom : datasets.keySet()) {
                System.out.println("- " + nom);
            }

            System.out.print("Quin vols visualitzar? ");
            String nom = scanner.nextLine();

            List<String> dades = datasets.get(nom);
            if (dades == null) {
                System.out.println("Set no trobat.");
                return;
            }

            System.out.println("Set: " + nom);
            System.out.println("Dades: " + dades);
            System.out.println("Nombre d’elements: " + dades.size());

        } else if (opcio.equals("2")) {
            for (Map.Entry<String, List<String>> entry : datasets.entrySet()) {
                System.out.println("Set: " + entry.getKey());
                System.out.println("Dades: " + entry.getValue());
                System.out.println("Nombre d’elements: " + entry.getValue().size());
                System.out.println();
            }
        } else {
            System.out.println("Opció no vàlida.");
        }
    }

    private static void esborrarSets() {
        if (datasets.isEmpty()) {
            System.out.println("No hi ha cap set per esborrar.");
            return;
        }

        System.out.println("------------------------------");
        System.out.println("Esborrar Sets de Dades");
        System.out.println("------------------------------");
        System.out.println("1 - Esborrar un set concret");
        System.out.println("2 - Esborrar tots els sets");
        System.out.print("Opció: ");

        String opcio = scanner.nextLine();

        if (opcio.equals("1")) {
            System.out.println("Sets disponibles:");
            for (String nom : datasets.keySet()) {
                System.out.println("- " + nom);
            }

            System.out.print("Quin vols esborrar? ");
            String nom = scanner.nextLine();

            if (datasets.remove(nom) != null) {
                System.out.println("Set esborrat correctament.");
            } else {
                System.out.println("Set no trobat.");
            }

        } else if (opcio.equals("2")) {
            datasets.clear();
            System.out.println("Tots els sets han estat esborrats.");
        } else {
            System.out.println("Opció no vàlida.");
        }
    }
}

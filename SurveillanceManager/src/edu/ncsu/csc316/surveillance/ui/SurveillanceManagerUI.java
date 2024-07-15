package edu.ncsu.csc316.surveillance.ui;

import java.io.FileNotFoundException;
import java.util.Scanner;
import edu.ncsu.csc316.surveillance.manager.ReportManager;
import edu.ncsu.csc316.surveillance.dsa.DataStructure;

/**
 * The user interface for the Surveillance Manager application.
 * Provides a command-line interface for interacting with the ReportManager.
 */
public class SurveillanceManagerUI {

    /**
     * The main method that launches the Surveillance Manager UI.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ReportManager manager = null;

        System.out.println("Welcome to the Surveillance Manager");
        System.out.print("Enter the path for the people file: ");
        String peopleFile = scanner.nextLine();

        System.out.print("Enter the path for the call file: ");
        String callFile = scanner.nextLine();

        try {
            manager = new ReportManager(peopleFile, callFile, DataStructure.UNORDEREDLINKEDMAP);
        } catch (FileNotFoundException e) {
            System.out.println("Error: One or both files were not found.");
            scanner.close();
            return;
        }

        while (true) {
            System.out.println("\nMenu:");
            System.out.println("1. Get Calls by Person");
            System.out.println("2. Get People Covered by Warrant");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();  // Consume newline

            switch (choice) {
                case 1:
                    System.out.println("Calls by Person:");
                    System.out.println(manager.getCallsByPerson());
                    break;
                case 2:
                    System.out.print("Enter the origin phone number: ");
                    String originPhoneNumber = scanner.nextLine();
                    System.out.print("Enter the number of hops: ");
                    int hops = scanner.nextInt();
                    scanner.nextLine();  // Consume newline
                    System.out.println(manager.getPeopleCoveredByWarrant(hops, originPhoneNumber));
                    break;
                case 3:
                    System.out.println("Exiting...");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}


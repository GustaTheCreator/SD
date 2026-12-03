package com.example.meta1;

import java.io.Serializable;
import java.rmi.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.*;


/*
* RMIClient class

* This class is responsible for managing the communication between the barrels and the clients.
*
*
*/


public class RMIClient implements Serializable, Remote{
    
    static GatewayInterface gateway;
    
    /*
     * Main method
     * 
     * @param args
     * @throws Exception
     */
    public static void main(String[] args) throws Exception {

        try{
            RMIClient client = new RMIClient();
            try {
                gateway = (GatewayInterface) LocateRegistry.getRegistry(2100).lookup("Gateway");
                gateway.subscribeClient(client);
            } catch (Exception e) {
                System.err.println("Couldn't find Gateway!");
                //exit
                System.exit(0);
            }
            
    
            boolean isAuthenticated = false;
    
            System.out.println("                 ");
            System.out.println(" _  _  _  _  _  /");
            System.out.println("/_//_//_//_//_//");
            System.out.println("_/       _/     ");
            System.out.println("                 ");
    
            //loop menu
            while (true) {
    
                menu(isAuthenticated);
    
                System.out.print("Option:");
    
                Scanner menuScanner = new Scanner(System.in);
                int option = 0;
    
                while (true) {
    
                    if (menuScanner.hasNextInt()) {
                        option = menuScanner.nextInt();
                        break; 
                    } else {
                        System.out.println("Invalid value!");
                        menuScanner.next(); 
                    }
                }
                System.out.print("\n");
    
                switch (option) {
    
                    case 0: //leave
                        System.out.println("Bye!");
                        System.exit(0);
    
                    case 1: //log in/log out
                        if(!isAuthenticated){
    
                            System.out.print("Enter your username: ");
                            String username = menuScanner.next();
    
                            System.out.print("Enter your password: ");
                            String password = menuScanner.next();
    
                            isAuthenticated = authenticate(username, password);
                        }
                        else{
                            System.out.println("Logging out...");
                            isAuthenticated = false;
                        }
    
                        break;
    
                    case 2: //add new URL
    
                        System.out.print("URL: ");
                        String url = menuScanner.next();
                        gateway.addUrl(url);
    
                        break;
    
                    case 3: //Googol search
    
                        System.out.print("Enter: ");
                        menuScanner.nextLine(); // resto da linha da opção
                        String text = menuScanner.nextLine().trim();
    
                        String[] words = text.split("\\s+"); //split by space
    
                        ArrayList<String[]> lista = new ArrayList<String[]>();

                        lista = gateway.sendAnswer(words);
                        
                        //order by relevance
                        // Collections.sort(lista, new Comparator<String[]>() {
                        //     public int compare(String[] strings, String[] otherStrings) {
                        //         return Integer.parseInt(otherStrings[0]) - Integer.parseInt(strings[0]);
                        //     }
                        // });
                        
                        printList(lista);
    
                        break;
    
                    case 4: //Consultar as páginas com ligação para uma página específica
                        if(isAuthenticated){
                            System.out.print("URL:");
                            String desiredURL = menuScanner.next();
                            desiredURL = desiredURL.trim();
        
                            if (gateway.sendUrlConnections(desiredURL) == null){
                                System.out.println("Couldn´t find desired URL!");
                            }
                            else {
                                printArrayString(gateway.sendUrlConnections(desiredURL));
                            }
                        }
                        else{
                            System.out.println("\nPlease Log in!\n");
                        }
    
                        break;
    
                    case 5: //System state
    
                        Boolean aux = true;
    
                        while(aux){
    
                            System.out.println("\n\n ____________________________");
                            System.out.println("|           Status          |");
                            System.out.println(" ____________________________\n");
        
                            System.out.println("\nActive Barrels\n"); 
    
                            System.out.println(gateway.statusBarrels());
    
    
                            if (gateway.sendTop10() != null){
    
                                System.out.println("\nTop 10 results\n");
    
                                printArrayList(gateway.sendTop10());
                            }
                            else{
                                System.out.println("Could not find top 10 results list!");
                            }
    
    
                            int response = gateway.avgResponse();
                            System.out.println("\nAverage response time: \n" + response +"ms");
    
                   
                            System.out.println("\n");
    
                            System.out.println("1. Refresh");
                            System.out.println("2. Back");
                            System.out.println("\n");
    
                            System.out.print("Option:");
                            String optionStatus = menuScanner.next();
                            if(optionStatus.equals("2")) aux = false;
                        }
    
                        break;
    
                    default:
                        System.out.println("Invalid option!");
                        break;
                }
            
            }
        }
        catch (Exception e) {
            System.err.println("Client exception: " + e.toString());
            e.printStackTrace();
        }
        catch (Throwable e) {
            System.err.println("Client exception: " + e.toString());
            e.printStackTrace();
        }
    }
        
    /*
     * Method to print the menu
     * 
     * @param isAuthenticated
     */
    public static void menu(boolean isAuthenticated ) {

        System.out.print("\nSelect an option:");
        if(!isAuthenticated) System.out.print("                 [GUEST]\n");
        if(isAuthenticated) System.out.print("                 [USER]\n");
        System.out.println("\n");
        if(!isAuthenticated) System.out.println("1. Log in");
        if(isAuthenticated) System.out.println("1. Log out");
        System.out.println("2. Add new URL");
        System.out.println("3. Search");
        System.out.println("4. Find linked URLs");
        System.out.println("5. System state");
        System.out.println("0. Leave");
        System.out.println("\n");


    }

    /*
     * Method to print an ArrayList
     * 
     * @param list
     */
    public static void printArrayList(String[] list) {

        for (int i = 0; i < list.length; i++) {
            System.out.println(list[i]);
        }
    }
    /**
     * 
     * @param list
     */
    public static void printArrayString(ArrayList<String> list) {

        for (int i = 0; i < list.size(); i++) {
            System.out.println(list.get(i));
        }
    }

    /*
     * Method to print a list
     * 
     * @param lista
     */
    public static void printList(ArrayList<String[]> lista) {
        int count = 1;
        for (String[] elementos : lista) {
            if (count > 10) {
                break;
            }
            System.out.println(count + " : " + elementos[1]);
            System.out.println("[ " + elementos[0] + " ]");
            for (int i = 2; i < elementos.length; i++) {
                System.out.println(elementos[i]);
            }
            System.out.println();
            count++;
        }
    }
    
    /*
     * Method to authenticate the user
     * 
     * @param username
     * @param password
     * @return
     */
    private static boolean authenticate(String username, String password) {
        
        if(username.equals("user") && password.equals("password")) return true;
        return false;
        
    }

}

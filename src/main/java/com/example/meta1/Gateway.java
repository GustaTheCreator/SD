package com.example.meta1;

import java.io.*;
import java.rmi.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.net.*;


/*
* Gateway class
*
* This class is responsible for managing the communication between the barrels and the clients.
* 
*
*/

public class Gateway extends UnicastRemoteObject implements Serializable, GatewayInterface{

    public static Socket s;
    public ArrayList<BarrelInterface> barrels;
    public static ArrayList<RMIClient> clients;
    public ArrayList<Integer> avgArray = new ArrayList<>();; 
    public int avgCount;

    /*
     * Constructor
     * 
     * @throws RemoteException
     */
    public Gateway() throws RemoteException {
        super();
        barrels = new ArrayList<>();
        clients = new ArrayList<>();
    }

    /*
     * Main method
     * 
     * @param args
     * @throws Exception
     */
    public static void main(String[] args) throws Exception {

        try {

            Gateway g = new Gateway();
            LocateRegistry.createRegistry(2100).rebind("Gateway", g);
            System.out.println("____________________________");
            System.out.println("\nGateway started");
     

        } 
        catch (RemoteException re) {
            System.out.println("Remote Exception in Gateway (Main): " + re);
        }
    }

    /*
     * Method to subscribe a barrel
     * 
     * @param c
     * @throws RemoteException
     */
    public void subscribeBarrel(BarrelInterface c) throws RemoteException {
		System.out.println("Barrel " + c.getName() + " subscribed");
		barrels.add(c);
	}

    /*
     * Method to unsubscribe a barrel
     * 
     * @param c
     * @throws RemoteException
     */

    public void unsubscribeBarrel(BarrelInterface c) throws RemoteException {
        System.out.println("Barrel " + c.getName() + " unsubscribed");
        barrels.remove(c);
    }

    /*
     * Method to subscribe a client
     * 
     * @param c
     * @throws RemoteException
     */
    public void subscribeClient(RMIClient c) throws RemoteException {
        System.out.println("Client subscribed");
        clients.add(c);
    }

    /*
     * Method to send a message to the barrels
     * 
     * @param answer
     * @throws Exception
     */
    public ArrayList<String[]> sendAnswer(String[] answer) throws RemoteException {
        ArrayList<String[]> searchResult = new ArrayList<>();
        long startTime = System.currentTimeMillis(); 

        String[] keywords = new String[0];

        for (String words : answer) {
            keywords = Arrays.copyOf(keywords, keywords.length + 1);
            keywords[keywords.length - 1] = words;
        } 

        System.out.println("Searching for: ");
        for (String word : answer) {
            System.out.println(word + " ");
        }

        try {
            // uma entrada por url, mesmo que a página corresponda a várias palavras ou esteja em vários barrels
            Map<String, String[]> pages = new LinkedHashMap<>();
            for (BarrelInterface barrel : barrels) {
                for (String[] page : barrel.search(keywords)) {
                    pages.putIfAbsent(page[0], page);
                }
            }
            searchResult.addAll(pages.values());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        long endTime = System.currentTimeMillis(); 

        int avgAll = (int) ((endTime - startTime));
        avgArray.add(avgAll);

        System.out.println("Search completed, sending results to client");

        //print only the first result
        if (searchResult.size() > 0) {
            System.out.println(searchResult.get(0)[0]);
        } else {
            System.out.println("No results found");
            
        }
        

        return searchResult;
    }

    /*
     * Method to send the top 10 results to the client
     * 
     * @throws Exception
     */
    public String[] sendTop10() throws RemoteException {

        long startTime = System.currentTimeMillis(); 
        String[] top10 = new String[10];
        
        try{
            for (BarrelInterface barrel : barrels) {
                top10 = barrel.listTop10();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        long endTime = System.currentTimeMillis(); 

        int avgAll = (int) ((endTime - startTime));
        avgArray.add(avgAll);

        return top10;
    }

    /*
     * Method to send the url connections to the client
     * 
     * @param url
     * @throws Exception
     */
    public ArrayList<String> sendUrlConnections(String url) throws RemoteException {

        System.out.println("Searching for url connections of: " + url);

        long startTime = System.currentTimeMillis(); 
        ArrayList<String> urlConnections = new ArrayList<>();

        try{
            for (BarrelInterface barrel : barrels) {
                urlConnections = barrel.urlsLigados(url);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        long endTime = System.currentTimeMillis(); 

        int avgAll = (int) ((endTime - startTime));
        avgArray.add(avgAll);


        //if no results found
        if (urlConnections.size() == 0) {
            System.out.println("No results found");
        }
        else {
            System.out.println("Results found");
        }

        return urlConnections;
    }

    /*
     * Method to send the average response time to the client
     * 
     * @throws Exception
     */
    public int avgResponse() throws RemoteException {

        int totalResponseTime = 0;
    
        for (int time : avgArray) {
            totalResponseTime += time;
        }
        
        if (avgArray.size() == 0) {
            return 0;
        }

        int avgTime = totalResponseTime / avgArray.size();

        return avgTime;
    }

    /*
     * Method to add a url to the barrels
     * 
     * @param s
     * @throws Exception
     */
    public void addUrl(String s) throws RemoteException{
        try {
            Socket socket = new Socket("localhost", 6500);
            PrintWriter outToServer = new PrintWriter(socket.getOutputStream(), true);

            outToServer.println(s);
            System.out.println("Recieved message: " + s);

            socket.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /*
     * Method to verify if the barrels are online
     * 
     * @param flag
     * @throws RemoteException
     */
    public boolean verifyBarrels(boolean flag) throws RemoteException{
        if(barrels.size() == 0){
            flag = false;
        }
        return flag;
    }

    /*
     * Method to return the status of the barrels
     * 
     * @throws RemoteException
     */
    public String statusBarrels() throws RemoteException{
        
        String s = "";

        if(barrels.size() == 0){
            s += "No barrels online\n";
            return s;
        }

        for (BarrelInterface barrel : barrels) {
            s += "Barrel "+barrel.getName()+" is online\n";
        }

        return s;
    }

}






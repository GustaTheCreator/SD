package com.example.meta1;


import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Array;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.rmi.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;

//generate javadoc

/**
 * Barrel
 * 
 * This class is responsible for storing the data received from the Gateway and
 * processing the search requests from the clients.
 *
 */
public class Barrel extends UnicastRemoteObject implements BarrelInterface, Serializable {

    /* 
    * GatewayInterface variable
    * 
    * This variable is responsible for the connection between the Barrel and the Gateway.
    */
    static GatewayInterface gateway;

    /*
     * String variable
     * 
     * This variable is responsible for storing the name of the Barrel.
     */
    public static String name;

    /*
     * String variable
     * 
     * This variable is responsible for storing the name of the word file.
     */
    static String arquivoWord;

    /*
     * String variable
     * 
     * This variable is responsible for storing the name of the url file.
     */
    static String arquivoUrl;

    /*
     * String variable
     * 
     * This variable is responsible for storing the name of the top 10 words file.
     */
    static String arquivo10;

    /*
     * int variable
     * 
     * This variable is responsible for storing the port number.
     */
    public static int port;

    /*
     * InetAddress variable
     * 
     * This variable is responsible for storing the group address.
     */
    public static InetAddress group;

    /*
     * MulticastSocket variable
     * 
     * This variable is responsible for storing the MulticastSocket.
     */
    public static MulticastSocket socket;

    /**
     * Constructor
     * 
     * @throws RemoteException RMI usage
     */

    Barrel() throws RemoteException {
        super();
    }

    /**
     * Returns the name of the Barrel
     * 
     * This method returns the name of the Barrel.
     * 
     * @return name
     * @throws RemoteException RMI usage
     */
    
     public String getName() throws RemoteException {
        return name;
    }

    /*
     *  Main method
     * 
     * @param args
     * @throws IOException
     */
    public static void main(String args[]) throws IOException {
        name = args[0];
        arquivoWord = "Pages.obj";
        arquivoUrl = "urlList.obj";
        arquivo10 = "top_10_palavras.obj";
        port = 5001;
        group = InetAddress.getByName("224.0.0.1");

        try {
            Barrel barrel = new Barrel();
            System.out.println("____________________________");

            System.out.println("Barrel started!");

            //conexão cliente - gateway
            try {
                
                gateway = (GatewayInterface) LocateRegistry.getRegistry(2100).lookup("Gateway");
                gateway.subscribeBarrel(barrel);
            } catch (Exception e) {
                System.out.println("Couldn´t connect Gateway!");
                System.out.println("Exception in Barrel (Main): " + e);
            }

            try{
                socket = new MulticastSocket(port);
                socket.joinGroup(group);
            }catch (IOException e){
                System.out.println("Couldn´t connect Multicast!");
                System.out.println("Exception in Barrel (Main): " + e);
                System.exit(0);
            }

            Runtime runtime = Runtime.getRuntime();
            runtime.addShutdownHook(new Thread() {
                public void run() {
                    try {
                        gateway.unsubscribeBarrel(barrel);
                        System.out.println("Barrel stopped!");
                    } catch (Exception e) {
                        System.out.println("Exception in Barrel (Main): " + e);
                    }
                }
            });
            
            while(true){
                try {
                    
                    escreverHashMap(arquivoWord, arquivoUrl, socket);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        } catch (java.rmi.ConnectException e) {
            System.out.println("Couldn´t connect Barrel!");
            System.out.println("Exception in Barrel (Main): " + e);
        } catch (Exception e) {
            System.out.println("Exception in Barrel (Main): " + e); 
        }
        
    }

    /**
     * Writes the data received from the Gateway to the HashMaps
     * 
     * This method receives the data from the Gateway and writes it to the HashMaps.
     * 
     * @param arquivoWord word file
     * @param arquivoUrl url file
     * @param socket MulticastSocket
     */
    
     public static void escreverHashMap(String arquivoWord, String arquivoUrl, MulticastSocket socket) {

        try {
            String url = "";
            String title = "";
            String citacao = "";
            HashSet<String> words = new HashSet<String>();
            HashSet<String> links = new HashSet<String>();

            // String send = "URL | " + currentURL + " ; TITLE | " + doc.title() + " ; QUOTE | "
            //             + quote + " ; WORDS | " +  words + " ; LINKS | " + l + "\0";

            String input = readMulticast(socket);

            String[] parts = input.split(";");

            for (String part : parts) {
                String[] keyValue = part.split("\\|");
                if (keyValue[0].equals("URL ")) {
                    url = keyValue[1].trim();
                } else if (keyValue[0].equals(" TITLE ")) {
                    title = keyValue[1].trim();
                } else if (keyValue[0].equals(" QUOTE ")) {
                    citacao = keyValue[1].trim();
                } else if (keyValue[0].equals(" WORDS ")) {
                    String[] wordsArray = keyValue[1].split(",");
                    for (String word : wordsArray) {
                        words.add(word.trim());
                    }
                } else if (keyValue[0].equals(" LINKS ")) {
                    String[] linksArray = keyValue[1].split(",");
                    for (String link : linksArray) {
                        links.add(link.trim());
                    }
                }
            }
            HashMap<String, HashSet<String[]>> wordMap = new HashMap<String, HashSet<String[]>>();
            HashMap<String, HashSet<String>> urlMap = new HashMap<String, HashSet<String>>();

            try{
                wordMap = lerArquivoWord(arquivoWord);
                urlMap = lerArquivoUrls(arquivoUrl);
            }catch (Exception e){
                e.printStackTrace();
            }

            String[] info = { url, title, citacao };

            for (String word : words) {
                if (wordMap.get(word) == null)
                    wordMap.put(word, new HashSet<String[]>());
                wordMap.get(word).add(info);
            }

            if (urlMap.get(url) == null)
                urlMap.put(url, new HashSet<String>());

            for (String link : links) {
                urlMap.get(url).add(link);
            }

            try{
                escreverArquivoWord(arquivoWord, wordMap);
                escreverArquivoUrls(arquivoUrl, urlMap);
            }
            catch (Exception e){
                e.printStackTrace();
            }

            System.out.println(title + " [" + url + "] successfully saved!");
  
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Returns the data from the urls file to the urls HashMap
     * 
     * This method reads the data from the urls file to the HashMap.
     *  
     * @param fileName urls file
     * @return data
     * @throws Exception exception
     */

     public static HashMap<String, HashSet<String>> lerArquivoUrls(String fileName) throws Exception {

        File file = new File(fileName);
        if (file.length() == 0) {
            System.out.println("File is empty!");
            return new HashMap<String, HashSet<String>>();
        }

        FileInputStream fileIn = new FileInputStream(fileName);
        ObjectInputStream objIn = new ObjectInputStream(fileIn);

        HashMap<String, HashSet<String>> data = (HashMap<String, HashSet<String>>) objIn.readObject();

        objIn.close();
        fileIn.close();

        return data;

    }

    /**
     * Returns the data from the word file to the word HashMap
     * 
     * This method reads the data from the word file to the HashMap.
     * 
     * @param fileName word file
     * @return data
     * @throws Exception exception
     */
    
     public static HashMap<String, HashSet<String[]>> lerArquivoWord(String fileName) throws Exception {

        File file = new File(fileName);
        if (file.length() == 0) {
            System.out.println("File is empty!");
            return new HashMap<String, HashSet<String[]>>();
        }

        FileInputStream fileIn = new FileInputStream(fileName);
        ObjectInputStream objIn = new ObjectInputStream(fileIn);

        HashMap<String, HashSet<String[]>> data = (HashMap<String, HashSet<String[]>>) objIn.readObject();

        objIn.close();
        fileIn.close();

        return data;

    }

/**
     * Returns the data from the top10word file to the top10word HashMap
     * 
     * This method reads the data from the top10word file to the HashMap.
     * 
     * @param fileName word file
     * @return data
     * @throws Exception exception
     */
    public static HashMap<String, Integer> lerArquivoTop10(String fileName) throws Exception {

        File file = new File(fileName);
        if (file.length() == 0) {
            System.out.println("File is empty!");
            return new HashMap<String, Integer>();
        }

        FileInputStream fileIn = new FileInputStream(fileName);
        ObjectInputStream objIn = new ObjectInputStream(fileIn);

        HashMap<String, Integer> data = (HashMap<String, Integer>) objIn.readObject();

        objIn.close();
        fileIn.close();

        return data;

    }

    /**
     * Writes the data to the urls file
     * 
     * This method writes the data to the urls file.
     * 
     * @param fileName urls file
     * @param data data
     * @throws Exception exception
     */
    
     public static synchronized void escreverArquivoUrls(String fileName, HashMap<String, HashSet<String>> data) throws Exception {
        try{
            FileInputStream fileIn = new FileInputStream(fileName);
            ObjectInputStream objIn = new ObjectInputStream(fileIn);

            HashMap<String, HashSet<String>> dataAux = (HashMap<String, HashSet<String>>) objIn.readObject();

            fileIn.close();
            objIn.close();

            dataAux.putAll(data);

            FileOutputStream fileOut = new FileOutputStream(fileName);
            ObjectOutputStream objOut = new ObjectOutputStream(fileOut);

            objOut.writeObject(dataAux);

            objOut.close();
            fileOut.close();

        }
        catch (FileNotFoundException e) {
            FileOutputStream fileOut = new FileOutputStream(fileName);
            ObjectOutputStream objOut = new ObjectOutputStream(fileOut);
            objOut.writeObject(data);
            objOut.close();
            fileOut.close();
        }

    }

    /**
     * Writes the data to the word file
     * 
     * This method writes the data to the word file.
     * 
     * @param fileName word file
     * @param data hash map
     * @throws Exception  exception
     */

    public static synchronized void escreverArquivoWord(String fileName, HashMap<String, HashSet<String[]>> data) throws Exception {

        try{
            FileInputStream fileIn = new FileInputStream(fileName);
            ObjectInputStream objIn = new ObjectInputStream(fileIn);

            HashMap<String, HashSet<String[]>> dataAux = (HashMap<String, HashSet<String[]>>) objIn.readObject();

            fileIn.close();
            objIn.close();

            dataAux.putAll(data);

            FileOutputStream fileOut = new FileOutputStream(fileName);
            ObjectOutputStream objOut = new ObjectOutputStream(fileOut);

            objOut.writeObject(dataAux);

            objOut.close();
            fileOut.close();

        }
        catch (FileNotFoundException e) {
            FileOutputStream fileOut = new FileOutputStream(fileName);
            ObjectOutputStream objOut = new ObjectOutputStream(fileOut);
            objOut.writeObject(data);
            objOut.close();
            fileOut.close();
        
        }

    }

    /**
     * Writes the data to the top10word file
     * 
     * This method writes the data to the top10word file.
     * 
     * @param fileName
     * @param data
     * @throws Exception
     */
    public static synchronized void escreverArquivoTop10(String fileName, HashMap<String, Integer> data) throws Exception {

        try{
            FileInputStream fileIn = new FileInputStream(fileName);
            ObjectInputStream objIn = new ObjectInputStream(fileIn);

            HashMap<String, Integer> dataAux = (HashMap<String, Integer>) objIn.readObject();

            fileIn.close();
            objIn.close();

            dataAux.putAll(data);

            FileOutputStream fileOut = new FileOutputStream(fileName);
            ObjectOutputStream objOut = new ObjectOutputStream(fileOut);

            objOut.writeObject(dataAux);

            objOut.close();
            fileOut.close();

        }
        catch (FileNotFoundException e) {
            FileOutputStream fileOut = new FileOutputStream(fileName);
            ObjectOutputStream objOut = new ObjectOutputStream(fileOut);
            objOut.writeObject(data);
            objOut.close();
            fileOut.close();
        }

    }

    /**
     * Returns the search results
     * 
     * This method searches for the words in the HashMaps and returns the results.
     * 
     * @param word words given by the user
     * @return searchResult
     * @throws Exception exception
     */

     public ArrayList<String[]> search(String[] word) throws Exception {

        HashMap<String, HashSet<String[]>> wordMap = lerArquivoWord(arquivoWord);
        HashMap<String, HashSet<String>> urlMap = lerArquivoUrls(arquivoUrl);
        HashMap<String, HashSet<String[]>> result = new HashMap<String, HashSet<String[]>>();
        ArrayList<String[]> searchResult = new ArrayList<String[]>();

        wordMap = sort(wordMap, urlMap);

        for (String w : word) {
            HashSet<String[]> valueSet = new HashSet<String[]>();
            for (String wordKey : wordMap.keySet()) {
                if (wordKey.contains(w)) {
                    valueSet.addAll(wordMap.get(wordKey));
                }
            }
            result.put(w, valueSet);
        }

        //put in searchResult the result 
        for (HashSet<String[]> valueSet : result.values()) {
            searchResult.addAll(valueSet);
        }

        updatetop10(word);        

        return searchResult;
    }

    public void updatetop10(String[] words) throws Exception {
        HashMap<String, Integer> top10 = new HashMap<>();
        try {
            top10 = lerArquivoTop10(arquivo10);
        } catch (Exception e) {
            e.printStackTrace();
        }

        for (String word : words) {
            if (top10.get(word) == null) {
                top10.put(word, 1);
            } else {
                top10.put(word, top10.get(word) + 1);
            }
        }

        escreverArquivoTop10(arquivo10, top10);
    }
        

    /**
     * Returns the sorted HashMaps
     * 
     * This method sorts the HashMaps.
     * 
     * @param wordMap words for sorting
     * @param urlMap urls for sorting
     * @return sortedMap
     */

    public HashMap<String, HashSet<String[]>> sort (HashMap<String, HashSet<String[]>> wordMap, HashMap<String, HashSet<String>> urlMap) {

        HashMap<String, Integer> wordConnections = new HashMap<>();
        
        // Calculate the number of URL connections for each word
        for (String word : wordMap.keySet()) {
            int connections = 0;
            HashSet<String[]> valueSet = wordMap.get(word);
            for (String[] value : valueSet) {
                String url = value[0];
                if (urlMap.containsKey(url)) {
                    connections += urlMap.get(url).size();
                }
            }
            wordConnections.put(word, connections);
        }

        // Sort the words by the number of URL connections
        List<Map.Entry<String, Integer>> sortedWords = new ArrayList<>(wordConnections.entrySet());
        sortedWords.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));

        // Reconstruct the result HashMap in sorted order
        HashMap<String, HashSet<String[]>> sortedResult = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : sortedWords) {
            String word = entry.getKey();
            sortedResult.put(word, wordMap.get(word));
        }

        return sortedResult;
    }

    /**
     * Returns the urls linked to the url
     * 
     * This method returns the urls linked to the url.
     * 
     * @param url url given by the user
     * @return urls
     * @throws Exception exception
     */

     public ArrayList<String> urlsLigados(String url) throws Exception {

        System.out.println("User URL: " + url);

        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }

        HashMap<String, HashSet<String>> urlsList = lerArquivoUrls(arquivoUrl);
        // páginas que têm uma ligação para o url dado (os links de cada página vêm separados por espaços)
        ArrayList<String> urls = new ArrayList<String>();

        for (Map.Entry<String, HashSet<String>> page : urlsList.entrySet()) {
            for (String links : page.getValue()) {
                if (Arrays.asList(links.split("\\s+")).contains(url)) {
                    urls.add(page.getKey());
                    break;
                }
            }
        }

        return urls;    

    }
    /**
     * Returns the top 10 words
     * 
     * This method returns the top 10 words.
     * 
     * @return top10List 
     * @throws Exception exception
     */

    public synchronized String[] listTop10() throws Exception {
        HashMap<String, Integer> top10 = new HashMap<>();
        String[] top10List = new String[10];
    
        try {
            top10 = lerArquivoTop10(arquivo10);
        } catch (Exception e) {
            e.printStackTrace();
        }

        //if top10 is empty, return " "
        if (top10.isEmpty()) {
            top10List[0] = "No search words yet!";
            for (int i = 1; i < 10; i++) {
                top10List[i] = "----";
            }
            return top10List;
        }
        
        // Sort the words by the number of occurrences, if there is a tie, sort alphabetically
        List<Map.Entry<String, Integer>> sortedWords = new ArrayList<>(top10.entrySet());
        sortedWords.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));

        // //print the top 10 words
        // System.out.println("Top 10 words:");
        // for (int i = 0; i < sortedWords.size(); i++) {
        //     System.out.println(sortedWords.get(i).getKey() + " - " + sortedWords.get(i).getValue());
        // }
        
        

        // Reconstruct the result HashMap in sorted order
        //if there are less than 10 words, the remaining positions will be " "
        for (int i = 0; i < sortedWords.size(); i++) {
            if (i < 10) {
                top10List[i] = sortedWords.get(i).getKey();
            } else {
                break;
            }
        }

        // System.out.println("-----------------------");
        //print the top 10 words
        for (int i = 0; i < 10; i++) {
            if (top10List[i] == null) {
                top10List[i] = "----";
            }
            // System.out.println(top10List[i]);
        }

        return top10List;
    }
    

    /**
     * Returns the packet received from the Multicast
     * 
     * This method returns the packet received from the Multicast.
     * 
     * @param socket MulticastSocket
     * @return input from the packet
     */

    public static String readMulticast( MulticastSocket socket) {
        try {
            byte[] buffer = new byte[65507]; // máximo de um datagrama UDP
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);
            String input = new String(packet.getData(), 0, packet.getLength());
            return input;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}

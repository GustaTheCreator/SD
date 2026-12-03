package com.example.meta1;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;

import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;

import org.jsoup.HttpStatusException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

/*
 * Downloader class
 * 
 * This class is responsible for downloading the content of a given URL
 * and sending it to the Gateway
 * 
 */

public class Downloader {

    private Set<String> stopWords;
    private int nThreads = 2; 
    private CopyOnWriteArrayList<String> urlList; 

    public Downloader() {
        // criamos os objetos
        // inicializamos lista URLs

        this.urlList = new CopyOnWriteArrayList<>();
        this.stopWords = Collections.synchronizedSet(new HashSet<>()); 

        stopWords.add("a");
        stopWords.add("as");
        stopWords.add("o");
        stopWords.add("os");
        stopWords.add("um");
        stopWords.add("uns");
        stopWords.add("uma");
        stopWords.add("umas");
        stopWords.add("e");
        stopWords.add("mas");
        stopWords.add("ou");
        stopWords.add("porque");
        stopWords.add("se");
        stopWords.add("que");
        stopWords.add("como");
        stopWords.add("com");
        stopWords.add("de");
        stopWords.add("em");
        stopWords.add("para");
        stopWords.add("por");
        stopWords.add("sobre");
        stopWords.add("este");
        stopWords.add("essa");
        stopWords.add("aquele");
        stopWords.add("aquela");
        stopWords.add("isto");
        stopWords.add("isso");
        stopWords.add("aquilo");
        stopWords.add("seu");
        stopWords.add("sua");
        stopWords.add("seus");
        stopWords.add("suas");
        stopWords.add("|");
        stopWords.add("delas");
        stopWords.add("deles");
        stopWords.add("dele");
        stopWords.add("dela");
        stopWords.add("deste");
        stopWords.add("desta");
        stopWords.add("destes");
        stopWords.add("destas");
        stopWords.add("na");
        stopWords.add("nas");
        stopWords.add("no");
        stopWords.add("nos");
        stopWords.add("pelo");
        stopWords.add("pela");
        stopWords.add("pelos");
        stopWords.add("pelas");
        stopWords.add("em");
    }

    /*
     * Method to add a URL to the list of URLs to be downloaded
     * 
     * @param url URL to be added
     */
    public void addUrl(String url) {
        this.urlList.addIfAbsent(url);
    }
    
    /*
     * Main method
     * 
     * @param args Command line arguments
     */
    public static void main(String args[]) throws IOException, InterruptedException {

        Downloader d = new Downloader();
        System.out.println("____________________________");

        try (ServerSocket listenSocket = new ServerSocket(6500)) {

            System.out.println("\nListening on port " + 6500 + "\n");

            ExecutorService executorDownloaders = Executors.newFixedThreadPool(d.nThreads);

            for (int i = 0; i < d.nThreads; i++) {
                executorDownloaders.execute(new DownloaderThread(d, i));
                Thread.sleep(50);
            }

            while (true) {
                Socket clientSocket = listenSocket.accept();
                d.handleClientConnection(clientSocket);
            }

        } catch (IOException e) {
            System.out.println("Listen:" + e.getMessage());
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

    }

    /*
     * Method to handle a client connection
     * 
     * @param clientSocket Socket to the client
     */
    private void handleClientConnection(Socket clientSocket) {
        try {
            BufferedReader inFromClient = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            String message = inFromClient.readLine();
            System.out.println("Received message: " + message);
            
            if(message == null) {
                return;
            }

            if(!message.startsWith("http") || !(message.startsWith("https"))) {
                System.out.println("Not very secure of you to not use HTTPS, but I'll let it slide");
            }

            addUrl(message);


            System.out.println("Added URL: " + message);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /*
     * Method to remove stop words from a given string
     * 
     * @param s String to remove stop words from
     * @return String without stop words
     */
    public String removeStopWords(String s) {
        String str = s.replace(";|", "");
        String[] words = str.split("\\s+");
        StringBuilder fixed_text = new StringBuilder();

        for (String word_to_test : words) {
            if (!stopWords.contains(word_to_test)) {
                fixed_text.append(word_to_test).append(" ");
            }
        }
        return fixed_text.toString().trim();
    }

    /*
     * DownloaderThread class
     * 
     * This class is responsible for downloading the content of a given URL
     * and sending it to the Barrel
     * 
     */

    private static class DownloaderThread implements Runnable {
        public static InetAddress group1;
        public static InetAddress group2;
        public static MulticastSocket socket1;
        public static MulticastSocket socket2;
        private long SLEEP_TIME = 2000;
        private static Downloader d; // Reference to the Downloader instance
        private final int id; // Unique ID for this thread

        /*
         * Constructor
         * 
         * @param downloader Reference to the Downloader instance
         * @param threadId Unique ID for this thread
         */
        public DownloaderThread(Downloader downloader, int threadId) {
            d = downloader;
            id = threadId;
        }

        /*
         * Run method
         */
        @Override
        public void run() {

            System.out.println("Thread " + id + " started!");
            InetAddress group1 = null;
            MulticastSocket socket1 = null;

            try {
                try {
                    group1 = InetAddress.getByName("224.0.0.1");
                    socket1 = new MulticastSocket(5001); //A-M
                    socket1.joinGroup(group1);
                } catch (UnknownHostException e) {
                    e.printStackTrace();
                } catch (IOException e) {
                    e.printStackTrace();
                }


                while (true) {
                    if (d.urlList.size() > id) {
                        crawl(id, group1, socket1); // Download the content of the URL
                    } else {
                        Thread.sleep(SLEEP_TIME);
                    }
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }

        /*
         * Method to download the content of a URL
         * 
         * @param id Thread ID
         * @param group1 Multicast group 1
         * @param group2 Multicast group 2
         * @param socket1 Multicast socket 1
         * @param socket2 Multicast socket 2
         */
        public void crawl(int id , InetAddress group1, MulticastSocket socket1) {

            try {

                String currentURL = d.urlList.get(id);

                if (!(currentURL.startsWith("http://") || currentURL.startsWith("https://"))) {
                    currentURL = "https://" + currentURL;
                }

                System.out.println("Downloading " + currentURL);

                String words = "";

                
                String l = "";
                String quote = "";

                Document doc = Jsoup.connect(currentURL).get();
                int countTokens = 0;
                StringTokenizer tokens = new StringTokenizer(doc.text());
                int cont = 0;

                if(Jsoup.connect(currentURL).execute().statusCode() != 200) {
                    d.urlList.remove(id);
                    System.out.println("URL " + currentURL + " not found");
                    return;
                }


                while (tokens.hasMoreElements() && countTokens < 100) {
                    String token = tokens.nextToken().toLowerCase();
                    String[] charsToRemove = { ".", ":", ",",";","(",")", "{","·" }; // Add more characters to remove
                    for (String c : charsToRemove) {
                        token = token.replace(c, "");
                    }

                    if (!d.stopWords.contains(token) && !words.contains(token)) {
                        words += token + " ";
                        countTokens++;
                    } 
                } 

                Elements links = doc.select("a[href]");
                for (Element link : links) {
                    String absHref = link.attr("abs:href");
                    if (absHref.length() >= 4 && absHref.startsWith("http")) {
                        l += absHref + " ";
                        d.urlList.add(absHref);
                    }
                }

                String send = "URL | " + currentURL + " ; TITLE | " + doc.title() + " ; QUOTE | "
                        + quote + " ; WORDS | " +  words + " ; LINKS | " + l + "\0";


                System.out.println(doc.title() + " [" + currentURL +"] successfully downloaded");
                
                //print
                
                byte[] buffer1 = send.getBytes();

                DatagramPacket packet1 = new DatagramPacket(buffer1, buffer1.length, group1, 5001);

                socket1.send(packet1);

                if(d.urlList.size() > 0)
                    d.urlList.remove(id);

                Thread.sleep(1000);

                //sleep

            }
            catch (HttpStatusException e) {
                d.urlList.remove(id);
            } catch (SocketTimeoutException e) {
                d.urlList.remove(id);
            } catch (UnknownHostException e) {
                d.urlList.remove(id);
            } catch (IOException e) {
                d.urlList.remove(id);
            } catch (IllegalArgumentException e) {
                d.urlList.remove(id);
            } catch (NullPointerException e) {
                d.urlList.remove(id);                
            } catch (InterruptedException e) {
                d.urlList.remove(id);
            } catch (IndexOutOfBoundsException e) {
                return;
            }
            catch (Exception e) {
                d.urlList.remove(id);
            }
        }
    }
}

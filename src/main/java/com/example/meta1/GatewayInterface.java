package com.example.meta1;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;

public interface GatewayInterface extends Remote {

    public ArrayList<String[]> sendAnswer(String[] answer) throws RemoteException;
    public void addUrl(String s) throws RemoteException;
    public String[] sendTop10() throws RemoteException;
    public ArrayList<String> sendUrlConnections(String url) throws RemoteException;
    public int avgResponse() throws RemoteException;
    public void subscribeBarrel(BarrelInterface c ) throws RemoteException;
    public void subscribeClient(RMIClient c) throws RemoteException;
    public boolean verifyBarrels(boolean flag) throws RemoteException;
    public String statusBarrels() throws RemoteException;
    public void unsubscribeBarrel(BarrelInterface c) throws RemoteException;
    
}
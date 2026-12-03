package com.example.meta1;
import java.rmi.*;
import java.util.*;

public interface BarrelInterface extends Remote{

    public ArrayList<String> urlsLigados(String url) throws Exception;
    public String getName() throws RemoteException;
    public ArrayList<String[]> search(String[] word) throws Exception;
    public String[] listTop10() throws Exception;


}

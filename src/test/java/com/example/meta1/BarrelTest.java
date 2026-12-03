package com.example.meta1;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BarrelTest {

    @Test
    void urlsLigadosReturnsPagesThatLinkToTheUrl(@TempDir File dir) throws Exception {
        HashMap<String, HashSet<String>> links = new HashMap<>();
        links.put("https://a.pt", new HashSet<>(Set.of("https://b.pt https://c.pt")));
        links.put("https://b.pt", new HashSet<>(Set.of("https://c.pt/page")));
        Barrel.arquivoUrl = new File(dir, "urlList.obj").getPath();
        Barrel.escreverArquivoUrls(Barrel.arquivoUrl, links);

        Barrel barrel = new Barrel();
        try {
            assertEquals(List.of("https://a.pt"), barrel.urlsLigados("c.pt"));
            assertEquals(List.of(), barrel.urlsLigados("a.pt"));
        } finally {
            UnicastRemoteObject.unexportObject(barrel, true);
        }
    }
}

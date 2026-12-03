# Googol

Coursework project for Distributed Systems: a small distributed web search engine in Java, with a console client and a Spring Boot web interface.

## Architecture

| Component | Class | Role |
|---|---|---|
| Gateway | `com.example.meta1.Gateway` | Entry point for clients. Creates the RMI registry on port 2100 and forwards requests to the barrels |
| Barrel | `com.example.meta1.Barrel <name>` | Stores the index (`*.obj` files in the working directory) and answers searches |
| Downloader | `com.example.meta1.Downloader` | Receives URLs on TCP port 6500, crawls them with jsoup, follows their links and sends each page to the barrels by UDP multicast (`224.0.0.1:5001`) |
| Console client | `com.example.meta1.RMIClient` | Menu to add URLs, search, list linking pages and see the system state |
| Web interface | `com.example.servingwebcontent.ServingWebContentApplication` | The same features on port 8080, with live status over WebSocket (STOMP) |

## Build

Requires JDK 17.

```powershell
.\mvnw.cmd package        # ./mvnw package on Linux/macOS
```

## Run

All components run on one machine. Start each in its own terminal, from the repository root, in this order:

```powershell
java -cp target/webapp-demo-0.0.1-SNAPSHOT.jar "-Dloader.main=com.example.meta1.Gateway" org.springframework.boot.loader.PropertiesLauncher
java -cp target/webapp-demo-0.0.1-SNAPSHOT.jar "-Dloader.main=com.example.meta1.Barrel" org.springframework.boot.loader.PropertiesLauncher 1
java -cp target/webapp-demo-0.0.1-SNAPSHOT.jar "-Dloader.main=com.example.meta1.Downloader" org.springframework.boot.loader.PropertiesLauncher
.\mvnw.cmd spring-boot:run
```

Then open http://localhost:8080, or start the console client:

```powershell
java -cp target/webapp-demo-0.0.1-SNAPSHOT.jar "-Dloader.main=com.example.meta1.RMIClient" org.springframework.boot.loader.PropertiesLauncher
```

The Gateway must be running before the barrels and the web interface, because they connect to it only once, at startup.

The crawler follows every link it finds, so it keeps going until you stop it.

## Logins

Demo values, hardcoded:

| Interface | Username | Password | Needed for |
|---|---|---|---|
| Console client | `user` | `password` | Listing the pages that link to a URL |
| Web | `username` | `password` | The login page only. The other web pages are not protected |

## Tests

```powershell
.\mvnw.cmd test
```

## Known limitations

- Search results are not ranked.
- With several barrels, the top 10 searches and the list of linking pages come from only one of them.
- Barrels started in the same directory share the same index files.
- A barrel that is killed without shutting down stays registered in the Gateway.
- Only the first 100 distinct words of each page are indexed.
- UDP delivery is not acknowledged. A page too large for one datagram is not indexed.

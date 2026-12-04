package hr.algebra.kompassgo.adapter;

import hr.algebra.kompassgo._interface.GeoLocator;
import hr.algebra.kompassgo.exception.TravelServiceException;
import hr.algebra.kompassgo.model.value.Coordinates;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

// Adapter: OpenStreetMap Nominatim answers in its own XML format,
// this class translates it into our GeoLocator interface (SCRUM-83, Adapter pattern)
public class NominatimGeoLocatorAdapter implements GeoLocator {

    private static final Logger log = LoggerFactory.getLogger(NominatimGeoLocatorAdapter.class);

    private static final String SEARCH_URL = "https://nominatim.openstreetmap.org/search?format=xml&limit=1&q=";
    // Nominatim usage policy: every request must say which application sends it
    private static final String USER_AGENT = "KompassGo/1.0 (student project)";
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient client;

    public NominatimGeoLocatorAdapter() {
        this(HttpClient.newBuilder().connectTimeout(TIMEOUT).build());
    }

    public NominatimGeoLocatorAdapter(HttpClient client) {
        this.client = client;
    }

    @Override
    public Coordinates locate(String address) {
        String xml = fetch(address);
        return parse(xml, address);
    }

    // Asks Nominatim for the address and returns its raw XML answer
    private String fetch(String address) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(SEARCH_URL + URLEncoder.encode(address, StandardCharsets.UTF_8)))
                .header("User-Agent", USER_AGENT)
                .timeout(TIMEOUT)
                .GET()
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new TravelServiceException("Servis za putovanja ne odgovara (HTTP " + response.statusCode() + ").");
            }
            return response.body();
        } catch (IOException e) {
            log.error("Nominatim request failed for '{}'", address, e);
            throw new TravelServiceException("Servis za putovanja ne odgovara. Provjeri internetsku vezu.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TravelServiceException("Dohvaćanje lokacije je prekinuto.", e);
        }
    }

    // Translates Nominatim XML (<place lat="..." lon="..."/>) into our Coordinates
    static Coordinates parse(String xml, String address) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // security: the XML comes from the internet, so external entities are not allowed
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);

            NodeList places = factory.newDocumentBuilder()
                    .parse(new InputSource(new StringReader(xml)))
                    .getElementsByTagName("place");

            if (places.getLength() == 0) {
                throw new TravelServiceException("Adresa nije pronađena: " + address);
            }
            Element place = (Element) places.item(0);
            return new Coordinates(
                    Double.parseDouble(place.getAttribute("lat")),
                    Double.parseDouble(place.getAttribute("lon")));
        } catch (TravelServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("Could not read Nominatim answer for '{}'", address, e);
            throw new TravelServiceException("Odgovor servisa za putovanja nije ispravan.", e);
        }
    }
}
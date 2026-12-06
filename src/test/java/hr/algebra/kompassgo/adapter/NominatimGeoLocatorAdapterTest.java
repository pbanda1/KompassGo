package hr.algebra.kompassgo.adapter;

import hr.algebra.kompassgo.exception.TravelServiceException;
import hr.algebra.kompassgo.model.value.Coordinates;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests the translation of Nominatim XML without the internet
class NominatimGeoLocatorAdapterTest {

    // Shortened real answer from Nominatim for "Ilica 242, Zagreb"
    private static final String FOUND = """
            <?xml version="1.0" encoding="UTF-8" ?>
            <searchresults querystring="Ilica 242, Zagreb">
              <place place_id="80079154" lat="45.8136739" lon="15.9448814"
                     display_name="242, Ilica, Zagreb, Hrvatska" class="amenity" type="university"/>
            </searchresults>
            """;

    private static final String NOT_FOUND = """
            <?xml version="1.0" encoding="UTF-8" ?>
            <searchresults querystring="qwxzqwxz"/>
            """;

    @Test
    void parse_placeFound_returnsCoordinates() {
        Coordinates coordinates = NominatimGeoLocatorAdapter.parse(FOUND, "Ilica 242, Zagreb");

        assertEquals(45.8136739, coordinates.latitude(), 0.0000001);
        assertEquals(15.9448814, coordinates.longitude(), 0.0000001);
    }

    @Test
    void parse_noPlace_throwsAddressNotFound() {
        TravelServiceException ex = assertThrows(TravelServiceException.class,
                () -> NominatimGeoLocatorAdapter.parse(NOT_FOUND, "qwxzqwxz"));

        assertEquals("Adresa nije pronađena: qwxzqwxz", ex.getMessage());
    }

    @Test
    void parse_brokenXml_throws() {
        assertThrows(TravelServiceException.class,
                () -> NominatimGeoLocatorAdapter.parse("<searchresults><place", "Ilica 242"));
    }

    // Real request to Nominatim: needs the internet, so it does not run on CI.
    // To try it: remove @Disabled, run, then put it back.
    @Test
    @Disabled("Needs the internet")
    void locate_realNominatim_findsZagreb() {
        Coordinates coordinates = new NominatimGeoLocatorAdapter().locate("Ilica 242, Zagreb");

        System.out.println("Ilica 242, Zagreb = " + coordinates);
        assertEquals(45.81, coordinates.latitude(), 0.05);
        assertEquals(15.94, coordinates.longitude(), 0.05);
    }
}
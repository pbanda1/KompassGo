package hr.algebra.kompassgo.proxy;

import hr.algebra.kompassgo.exception.TravelServiceException;
import hr.algebra.kompassgo.model.value.Coordinates;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CachingGeoLocatorProxyTest {

    private FakeGeoLocator realLocator;
    private CachingGeoLocatorProxy proxy;

    @BeforeEach
    void setUp() {
        realLocator = new FakeGeoLocator();
        proxy = new CachingGeoLocatorProxy(realLocator);
    }

    @Test
    void locate_firstTime_asksRealLocator() {
        Coordinates coordinates = proxy.locate("Ilica 242, Zagreb");

        assertEquals(new Coordinates(45.8, 15.9), coordinates);
        assertEquals(1, realLocator.getCalls());
    }

    @Test
    void locate_sameAddressTwice_asksRealLocatorOnce() {
        proxy.locate("Ilica 242, Zagreb");
        proxy.locate("Ilica 242, Zagreb");

        assertEquals(1, realLocator.getCalls());
    }

    @Test
    void locate_sameAddressDifferentCaseAndSpaces_isCached() {
        proxy.locate("Ilica 242, Zagreb");
        proxy.locate("  ILICA 242, zagreb ");

        assertEquals(1, realLocator.getCalls());
    }

    @Test
    void locate_differentAddresses_asksForEach() {
        proxy.locate("Ilica 242, Zagreb");
        proxy.locate("Vukovarska 35, Zagreb");

        assertEquals(2, realLocator.getCalls());
    }

    @Test
    void locate_cachedAddress_worksWhenServiceIsOffline() {
        proxy.locate("Ilica 242, Zagreb");
        realLocator.setOffline(true);

        assertDoesNotThrow(() -> proxy.locate("Ilica 242, Zagreb"));
    }

    @Test
    void locate_failedLookup_isNotCached() {
        realLocator.setOffline(true);
        assertThrows(TravelServiceException.class, () -> proxy.locate("Ilica 242, Zagreb"));

        realLocator.setOffline(false);
        proxy.locate("Ilica 242, Zagreb");

        assertEquals(2, realLocator.getCalls());
    }
}
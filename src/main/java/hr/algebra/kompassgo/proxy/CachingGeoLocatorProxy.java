package hr.algebra.kompassgo.proxy;

import hr.algebra.kompassgo._interface.GeoLocator;
import hr.algebra.kompassgo.model.value.Coordinates;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Proxy: same interface as the real GeoLocator, but remembers addresses it has already found,
// so the external service is asked only once per address (SCRUM-84, Proxy pattern)
public class CachingGeoLocatorProxy implements GeoLocator {

    private static final Logger log = LoggerFactory.getLogger(CachingGeoLocatorProxy.class);

    private final GeoLocator realLocator;
    private final Map<String, Coordinates> cache = new ConcurrentHashMap<>();

    public CachingGeoLocatorProxy(GeoLocator realLocator) {
        this.realLocator = realLocator;
    }

    @Override
    public Coordinates locate(String address) {
        String key = normalize(address);

        Coordinates cached = cache.get(key);
        if (cached != null) {
            log.info("Coordinates from cache: {}", address);
            return cached;
        }

        // not in the cache yet: ask the real service (if it fails, nothing is stored)
        Coordinates coordinates = realLocator.locate(address);
        cache.put(key, coordinates);
        return coordinates;
    }

    // "  Ilica 242, ZAGREB " and "ilica 242, zagreb" are the same address
    private String normalize(String address) {
        return address.trim().toLowerCase(Locale.ROOT);
    }
}
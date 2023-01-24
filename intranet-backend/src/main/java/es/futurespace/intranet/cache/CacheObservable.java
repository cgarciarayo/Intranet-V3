package es.futurespace.intranet.cache;

import org.springframework.beans.factory.annotation.Lookup;

public class CacheObservable extends ObservableAbstract {

    public static CacheObservable instance = null;

    private static synchronized void initInstance() {
        if (instance == null)
            instance = new CacheObservable();
    }

    @Lookup
    public static CacheObservable getInstance() {
        if (instance == null) {
            initInstance();
        }
        return instance;
    }

    private CacheObservable() {
    }
}

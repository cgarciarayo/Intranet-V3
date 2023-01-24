package es.futurespace.intranet.cache;

import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Almacena los objetos susceptibles de ser observados. Incorpora metodos para
 * agregar y eliminar observadores y un metodo de Notificacion. La asociacion
 * Observable-Observadores se implementa mediante un vector de observadores
 */
public abstract class ObservableAbstract {
    private final ArrayList<ObserverInterface> observerList;
    private LinkedHashMap<String, ObserverInterface> observerMap;

    public ObservableAbstract() {
        this.observerList = new ArrayList<>();
        this.observerMap = new LinkedHashMap<>();
    }

    public synchronized void addObserver(ObserverInterface o) {
        if (!this.observerList.contains(o)) {
            this.observerList.add(o);
            sortObserverList();
            this.observerMap.put(o.getObserverName(), o);
            sortObserverMap();
        }
    }

    public synchronized void deleteObserver(ObserverInterface o) {
        this.observerList.remove(o);
        sortObserverList();
        this.observerMap.remove(o.getObserverName());
    }

    public synchronized void notifyAllObservers() throws Exception {
        sortObserverList();
        Logger logger = FsLogManager.getLogger(getClass());
        logger.info("Reconfiguracion iniciada...");
        this.observerMap.forEach((s, o) -> {
            try {
                logger.info(String.format("Reconfigurando (%d: %s)...", o.getObserverOrder(), o.getObserverName()));
                o.reconfigure();
            } catch (Exception exception) {
                logger.error(String.format("Error reconfigurando %s", o.getObserverName()), exception);
            }
        });
        logger.info("Reconfiguracion completada");
    }

    public synchronized void notifyObserver(ObserverInterface o) throws Exception {
        Logger logger = FsLogManager.getLogger(getClass());
        try {
            logger.info(String.format("Reconfigurando (%d: %s)...", o.getObserverOrder(), o.getObserverName()));
            this.observerMap.get(o.getObserverName()).reconfigure();
        } catch (Exception e) {
            logger.error(String.format("Error reconfigurando %s", o.getObserverName()), o);
        }
        logger.info("Reconfiguracion completada");
    }

    private synchronized void sortObserverList() {
        this.observerList.sort(Comparator.comparingInt(ObserverInterface::getObserverOrder));
    }

    private synchronized void sortObserverMap() {
        this.observerMap = this.observerMap.entrySet()
                .stream()
                .sorted(Comparator.comparingInt(e -> e.getValue().getObserverOrder()))
                .collect(Collectors.toMap(Map.Entry::getKey,
                        Map.Entry::getValue,
                        (left, right) -> left,
                        LinkedHashMap::new));
    }

    public synchronized ArrayList<ObserverInterface> getAllObservers() {
        ArrayList<ObserverInterface> list = new ArrayList<>();
        list.addAll(this.observerList);
        return list;
    }
}

package es.futurespace.intranet.cache;

public interface ObserverInterface {
    void reconfigure() throws Exception;
    String getObserverName();
    /**
     *
     * @return order (1..10); 1 = prioridad máxima, 10 = prioridad mínima
     */
    int getObserverOrder();
}

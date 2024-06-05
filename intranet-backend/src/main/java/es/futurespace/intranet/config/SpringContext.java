package es.futurespace.intranet.config;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * La clase SpringContext proporciona una manera conveniente de acceder a los beans de Spring desde cualquier parte de la aplicación,
 * incluso desde clases que no son gestionadas por Spring.
 * Esto se logra almacenando el ApplicationContext de Spring en una variable estática y proporcionando un método estático getBean
 * para obtener instancias de beans gestionados.
 * https://confluence.jaytaala.com/display/TKB/Super+simple+approach+to+accessing+Spring+beans+from+non-Spring+managed+classes+and+POJOs
 */
@Component
public class SpringContext implements ApplicationContextAware {

    private static ApplicationContext context;

    /**
     * Devuelve la instancia del bean administrado Spring del tipo de clase dado, si existe.
     * Devuelve null de lo contrario.
     * @param beanClass
     * @return
     */

    public static <T extends Object> T getBean(Class<T> beanClass) {
        return context.getBean(beanClass);
    }

    @Override
    public void setApplicationContext(ApplicationContext context) throws BeansException {
        // store ApplicationContext reference to access required beans later on
        setContext(context);
    }

    /**
     * Configuración de contexto de método privado (mejor práctica para configurar un campo estático en un bean)
     */
    private static synchronized void setContext(ApplicationContext context) {
        SpringContext.context = context;
    }
}
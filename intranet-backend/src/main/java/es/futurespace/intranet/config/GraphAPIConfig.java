package es.futurespace.intranet.config;

import es.futurespace.intranet.utils.constants.LogConstants;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.azure.identity.ClientSecretCredential;
import com.azure.identity.ClientSecretCredentialBuilder;
import com.microsoft.graph.authentication.TokenCredentialAuthProvider;
import com.microsoft.graph.requests.GraphServiceClient;

import okhttp3.Request;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;

@Configuration
public class GraphAPIConfig {

    private static final Logger log = LogManager.getLogger();

    // Value --> Obtiene las propiedades de los application.properties de los diferentes entornos(DEV, PRE, Producción)
    @Value("${spring.security.oauth2.client.registration.azure.client-id}")
    private String clientId;

    @Value("${spring.security.oauth2.client.registration.azure.client-secret}")
    private String clientSecret;

    @Value("${spring.security.oauth2.client.provider.azure.tenant-id}")
    private String tenantId;

    /**
     * Este método es un bean de Spring que crea un objeto de tipo ClientSecretCredential. Este objeto es responsable
     * de gestionar la autenticación con Azure Active Directory (AAD) usando las credenciales (clientId, clientSecret,
     * tenantId) para obtener un token de acceso.
     * Este bean será inyectado en otras clases que necesiten autenticarse contra la API de Microsoft
     * @return Objeto de tipo ClientSecretCredential con los parámetros proporcionados
     */
    @Bean
    public ClientSecretCredential clientSecretCredential() {
        try {
            log.info(LogConstants.LOG_CREDENTIALS, GraphAPIConfig.class.getSimpleName(), ClientSecretCredential.class.getSimpleName());
            log.info(LogConstants.LOG_INFO_CREDENTIALS, GraphAPIConfig.class.getSimpleName());

            // Utiliza el builder para crear las credenciales necesarias
            ClientSecretCredential credential = new ClientSecretCredentialBuilder()
                    .clientId(clientId)
                    .clientSecret(clientSecret)
                    .tenantId(tenantId)
                    .build();

            log.info(LogConstants.LOG_CREDENTIALS_CREATE, GraphAPIConfig.class.getSimpleName());

            return credential;

        } catch (Exception e) {
            log.error(LogConstants.NOT_FOUND_CREDENTIALS, GraphAPIConfig.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            throw new RuntimeException(LogConstants.LOG_CREDENTIALS_ERROR, e);
        }
    }


    /**
     * Este método es un bean de Spring que crea un cliente de Microsoft Graph. Este cliente es usado para hacer
     * peticiones a la API de Microsoft Graph (por ejemplo, para acceder a los correos, calendarios, usuarios, etc.).
     * @param credential Credenciales que proporcionarán un token.
     * @return Devuelve un cliente de Microsoft Graph.
     */
    @Bean
    public GraphServiceClient<Request> graphClient(ClientSecretCredential credential) {
        try {
            log.info(LogConstants.LOG_INFO_MIRCROSOFT_GRAPH, GraphAPIConfig.class.getSimpleName(), GraphServiceClient.class.getSimpleName());

            //Responsable de autenticar las peticiones a Microsoft Graph usando el token obtenido de las credenciales
            TokenCredentialAuthProvider authProvider = new TokenCredentialAuthProvider(
                    Collections.singletonList("https://graph.microsoft.com/.default"), credential);
            // El parámetro ("https://graph.microsoft.com/.default") indica que se está solicitando acceso a todos los
            // recursos de Microsoft Graph por defecto.

            log.info(LogConstants.LOG_GRAPH_CLIENT, GraphAPIConfig.class.getSimpleName(), GraphServiceClient.class.getSimpleName());

            // GraphServiceClient --> clase que proporciona acceso a las funcionalidades de Microsoft Graph
            GraphServiceClient<Request> graphClient = GraphServiceClient
                    .builder()
                    .authenticationProvider(authProvider)
                    .buildClient();

            log.info(LogConstants.LOG_CREATE_GRAPH_CLIENT, GraphAPIConfig.class.getSimpleName(), GraphServiceClient.class.getSimpleName());

            return graphClient;

        } catch (Exception e) {
            throw new RuntimeException(LogConstants.LOG_CREATE_GRAPH_CLIENT_ERROR, e);
        }

    }
}


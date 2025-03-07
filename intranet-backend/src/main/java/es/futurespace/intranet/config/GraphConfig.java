package es.futurespace.intranet.config;

import com.azure.identity.ClientSecretCredential;
import com.azure.identity.ClientSecretCredentialBuilder;
import com.microsoft.graph.authentication.TokenCredentialAuthProvider;
import com.microsoft.graph.requests.GraphServiceClient;

import okhttp3.Request;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;

@Configuration
public class GraphConfig {
    @Value("${security.oauth2.client.registration.azure.client-id}")
    private String clientId;

    @Value("${security.oauth2.client.registration.azure.client-secret}")
    private String clientSecret;

    @Value("${security.oauth2.client.registration.azure.tenant-id}")
    private String tenantId;


    /**
     * Este método es un bean de Spring que crea un objeto de tipo ClientSecretCredential. Este objeto es responsable
     * de gestionar la autenticación con Azure Active Directory (AAD) usando las credenciales (clientId, clientSecret,
     * tenantId) para obtener un token de acceso.
     * Este bean será inyectado en otras clases que necesiten autenticarse contra la API de Microsoft
     * @param env Obtiene las propiedades del entorno
     * @return Objeto de tipo ClientSecretCredential con los parámetros proporcionados
     */
    @Bean
    public ClientSecretCredential clientSecretCredential(Environment env) {
        try {
            // Utiliza el builder para crear las credenciales necesarias
            return new ClientSecretCredentialBuilder()
                    .clientId(clientId)
                    .clientSecret(clientSecret)
                    .tenantId(tenantId)
                    .build();
            // env.getRequiredProperty() --> Obtiene las propiedades del entorno definidas en application.properties

        } catch (Exception e) {
            throw new RuntimeException("Error al crear el cliente de Microsoft Graph. Verifique que las propiedades " +
                            "'clientId', 'clientSecret' y 'tenantId' estén correctamente configuradas.", e);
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
            //Responsable de autenticar las peticiones a Microsoft Graph usando el token obtenido de las credenciales
            TokenCredentialAuthProvider authProvider = new TokenCredentialAuthProvider(
                    Collections.singletonList("https://graph.microsoft.com/.default"), credential);
            // El parámetro ("https://graph.microsoft.com/.default") indica que se está solicitando acceso a todos los
            // recursos de Microsoft Graph por defecto.

            // GraphServiceClient --> clase que proporciona acceso a las funcionalidades de Microsoft Graph
            return GraphServiceClient
                    .builder()
                    .authenticationProvider(authProvider) // La autentificación
                    .buildClient();

        } catch (Exception e) {
            throw new RuntimeException("Error al crear el cliente de Microsoft Graph. " +
                            "Verifique las credenciales, los permisos asignados, la conectividad con el servicio o " +
                                "si el scope 'https://graph.microsoft.com/.default' es correcto.", e);
        }
    }
}


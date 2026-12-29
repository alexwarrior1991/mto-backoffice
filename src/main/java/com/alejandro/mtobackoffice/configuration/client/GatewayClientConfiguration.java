package com.alejandro.mtobackoffice.configuration.client;

import com.alejandro.mtobackoffice.client.configuration.BusinessEntityClient;
import com.alejandro.mtobackoffice.client.configuration.DisconnectorClient;
import com.alejandro.mtobackoffice.client.configuration.ExecutionPackageClient;
import com.alejandro.mtobackoffice.client.configuration.JobsClient;
import com.alejandro.mtobackoffice.client.configuration.LovClient;
import com.alejandro.mtobackoffice.client.configuration.ProfileClient;
import com.alejandro.mtobackoffice.client.configuration.SectionInsulatorClient;
import com.alejandro.mtobackoffice.client.configuration.StationClient;
import com.alejandro.mtobackoffice.client.configuration.TrackAccessPointClient;
import com.alejandro.mtobackoffice.client.configuration.TrackClient;
import com.alejandro.mtobackoffice.client.error.ApiErrorDecoder;
import com.alejandro.mtobackoffice.client.maintenance.AssetClient;
import com.alejandro.mtobackoffice.client.maintenance.DefectClient;
import com.alejandro.mtobackoffice.client.maintenance.InspectionClient;
import com.alejandro.mtobackoffice.client.maintenance.MaintenanceCatalogClient;
import com.alejandro.mtobackoffice.client.maintenance.OperationClient;
import com.alejandro.mtobackoffice.client.maintenance.OrderClient;
import com.alejandro.mtobackoffice.client.maintenance.OverviewClient;
import com.alejandro.mtobackoffice.client.maintenance.ReportClient;
import com.alejandro.mtobackoffice.client.maintenance.ShiftClient;
import com.alejandro.mtobackoffice.client.notification.NotificationClient;
import com.alejandro.mtobackoffice.client.resources.AccessPointClient;
import com.alejandro.mtobackoffice.client.production.DailyReportClient;
import com.alejandro.mtobackoffice.client.production.ProductionCatalogClient;
import com.alejandro.mtobackoffice.client.production.ProgressClient;
import com.alejandro.mtobackoffice.client.production.ProgressMarkingClient;
import com.alejandro.mtobackoffice.client.production.WireRunClient;
import com.alejandro.mtobackoffice.client.resources.InstrumentClient;
import com.alejandro.mtobackoffice.client.resources.OrganizationClient;
import com.alejandro.mtobackoffice.client.resources.ParkingSiteClient;
import com.alejandro.mtobackoffice.client.resources.PersonClient;
import com.alejandro.mtobackoffice.client.resources.QualificationTypeClient;
import com.alejandro.mtobackoffice.client.resources.ResourcesReportClient;
import com.alejandro.mtobackoffice.client.resources.VehicleClient;
import com.alejandro.mtobackoffice.client.resources.VehicleTypeClient;
import com.alejandro.mtobackoffice.client.stock.AssemblyClient;
import com.alejandro.mtobackoffice.client.stock.MaterialClient;
import com.alejandro.mtobackoffice.client.stock.MovementClient;
import com.alejandro.mtobackoffice.client.stock.ProjectClient;
import com.alejandro.mtobackoffice.client.stock.ReservationClient;
import com.alejandro.mtobackoffice.client.stock.SupplierClient;
import com.alejandro.mtobackoffice.client.stock.WarehouseClient;
import com.alejandro.mtobackoffice.client.users.UsersClient;
import com.alejandro.mtobackoffice.configuration.security.KeycloakClientRegistrations;
import com.alejandro.mtobackoffice.configuration.security.KeycloakHttpClients;
import com.alejandro.mtobackoffice.configuration.security.KeycloakHttpProperties;
import com.alejandro.mtobackoffice.configuration.security.LiveAuthorities;
import com.alejandro.mtobackoffice.configuration.security.RefreshedTokenHandler;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import tools.jackson.databind.ObjectMapper;

/**
 * El cliente HTTP hacia el gateway y las interfaces declarativas que se montan sobre el.
 *
 * <p>Un solo {@link RestClient} con tres interceptores —el Bearer de la persona, el
 * {@code X-Correlation-Id} y el que tipa un fallo de transporte— y un traductor de errores. No hay
 * circuit breaker aqui: el gateway ya tiene el suyo por servicio y su 503 llega traducido como
 * {@code ServiceUnavailableApiException}; si es el gateway el que no contesta,
 * {@code UnreachableApiException} cuando la peticion no llego a salir (conexion rechazada, plazo de
 * conexion) y {@code UnansweredApiException} cuando salio y vencio el plazo de lectura. Los timeouts los
 * fija {@code spring.http.clients.*}.</p>
 */
@Configuration
@EnableConfigurationProperties({GatewayProperties.class, CorrelationProperties.class})
public class GatewayClientConfiguration {

    /**
     * Manager que no necesita peticion HTTP en curso: lee el cliente autorizado que guardo el login
     * (Boot lo guarda por principal, en {@code AuthenticatedPrincipalOAuth2AuthorizedClientRepository}
     * sobre este mismo servicio) y solo sabe refrescar, que es lo unico que hace falta despues de
     * entrar. Cada token renovado pasa por {@link RefreshedTokenHandler}: se guarda, y los permisos
     * de la persona pasan a ser los suyos.
     */
    @Bean
    public OAuth2AuthorizedClientManager userAuthorizedClientManager(ClientRegistrationRepository clientRegistrations,
                                                                     OAuth2AuthorizedClientService authorizedClients,
                                                                     LiveAuthorities liveAuthorities,
                                                                     KeycloakHttpProperties keycloakHttp) {
        AuthorizedClientServiceOAuth2AuthorizedClientManager manager =
                new AuthorizedClientServiceOAuth2AuthorizedClientManager(clientRegistrations, authorizedClients);
        // Con plazo (app.keycloak.http.token-*): el cliente de token por defecto no tiene ninguno.
        manager.setAuthorizedClientProvider(KeycloakHttpClients.refreshTokenProvider(keycloakHttp));
        manager.setAuthorizationSuccessHandler(new RefreshedTokenHandler(authorizedClients, liveAuthorities));
        return manager;
    }

    @Bean
    public UserTokenProvider userTokenProvider(OAuth2AuthorizedClientManager userAuthorizedClientManager) {
        return new UserTokenProvider(userAuthorizedClientManager, KeycloakClientRegistrations.REGISTRATION_ID);
    }

    @Bean
    public ApiErrorDecoder apiErrorDecoder(ObjectMapper objectMapper, CorrelationProperties correlation) {
        return new ApiErrorDecoder(objectMapper, correlation.headerName());
    }

    @Bean
    public RestClient gatewayRestClient(RestClient.Builder builder, GatewayProperties gateway,
                                        CorrelationProperties correlation, UserTokenProvider tokens,
                                        ApiErrorDecoder errors) {
        return gatewayRestClient(builder, gateway.baseUrl(), correlation.headerName(), tokens, errors);
    }

    /** Fabrica compartida con los tests, para que prueben los interceptores y el traductor reales. */
    public static RestClient gatewayRestClient(RestClient.Builder builder, String baseUrl, String correlationHeader,
                                               UserTokenProvider tokens, ApiErrorDecoder errors) {
        return builder.clone()
                .baseUrl(baseUrl)
                .requestInterceptor(new BearerTokenInterceptor(tokens))
                .requestInterceptor(new CorrelationIdInterceptor(correlationHeader))
                // El ultimo: ve la peticion con su id de correlacion ya puesto.
                .requestInterceptor(new TransportFailureInterceptor(correlationHeader))
                .defaultStatusHandler(HttpStatusCode::isError, errors)
                .build();
    }

    @Bean
    public MaterialClient materialClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(MaterialClient.class);
    }

    @Bean
    public WarehouseClient warehouseClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(WarehouseClient.class);
    }

    @Bean
    public SupplierClient supplierClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(SupplierClient.class);
    }

    @Bean
    public ProjectClient projectClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(ProjectClient.class);
    }

    @Bean
    public AssemblyClient assemblyClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(AssemblyClient.class);
    }

    @Bean
    public MovementClient movementClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(MovementClient.class);
    }

    @Bean
    public ReservationClient reservationClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(ReservationClient.class);
    }

    @Bean
    public LovClient lovClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(LovClient.class);
    }

    @Bean
    public ExecutionPackageClient executionPackageClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(ExecutionPackageClient.class);
    }

    @Bean
    public StationClient stationClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(StationClient.class);
    }

    @Bean
    public TrackClient trackClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(TrackClient.class);
    }

    @Bean
    public ProfileClient profileClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(ProfileClient.class);
    }

    @Bean
    public DisconnectorClient disconnectorClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(DisconnectorClient.class);
    }

    @Bean
    public SectionInsulatorClient sectionInsulatorClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(SectionInsulatorClient.class);
    }

    @Bean
    public TrackAccessPointClient trackAccessPointClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(TrackAccessPointClient.class);
    }

    @Bean
    public BusinessEntityClient businessEntityClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(BusinessEntityClient.class);
    }

    @Bean
    public JobsClient jobsClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(JobsClient.class);
    }

    @Bean
    public UsersClient usersClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(UsersClient.class);
    }

    @Bean
    public OrderClient orderClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(OrderClient.class);
    }

    @Bean
    public AssetClient assetClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(AssetClient.class);
    }

    @Bean
    public PersonClient personClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(PersonClient.class);
    }

    @Bean
    public OrganizationClient organizationClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(OrganizationClient.class);
    }

    @Bean
    public VehicleTypeClient vehicleTypeClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(VehicleTypeClient.class);
    }

    @Bean
    public ParkingSiteClient parkingSiteClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(ParkingSiteClient.class);
    }

    @Bean
    public VehicleClient vehicleClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(VehicleClient.class);
    }

    @Bean
    public QualificationTypeClient qualificationTypeClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(QualificationTypeClient.class);
    }

    @Bean
    public InstrumentClient instrumentClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(InstrumentClient.class);
    }

    @Bean
    public AccessPointClient accessPointClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(AccessPointClient.class);
    }

    @Bean
    public ResourcesReportClient resourcesReportClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(ResourcesReportClient.class);
    }

    @Bean
    public ProgressClient progressClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(ProgressClient.class);
    }

    @Bean
    public ProgressMarkingClient progressMarkingClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(ProgressMarkingClient.class);
    }

    @Bean
    public DailyReportClient dailyReportClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(DailyReportClient.class);
    }

    @Bean
    public WireRunClient wireRunClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(WireRunClient.class);
    }

    @Bean
    public ProductionCatalogClient productionCatalogClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(ProductionCatalogClient.class);
    }

    @Bean
    public MaintenanceCatalogClient maintenanceCatalogClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(MaintenanceCatalogClient.class);
    }

    @Bean
    public ShiftClient shiftClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(ShiftClient.class);
    }

    @Bean
    public OperationClient operationClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(OperationClient.class);
    }

    @Bean
    public InspectionClient inspectionClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(InspectionClient.class);
    }

    @Bean
    public DefectClient defectClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(DefectClient.class);
    }

    @Bean
    public ReportClient reportClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(ReportClient.class);
    }

    @Bean
    public OverviewClient overviewClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(OverviewClient.class);
    }

    @Bean
    public NotificationClient notificationClient(RestClient gatewayRestClient) {
        return proxyFactory(gatewayRestClient).createClient(NotificationClient.class);
    }

    public static HttpServiceProxyFactory proxyFactory(RestClient restClient) {
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient)).build();
    }
}

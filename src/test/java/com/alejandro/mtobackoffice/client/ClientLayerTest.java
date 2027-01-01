package com.alejandro.mtobackoffice.client;

import com.alejandro.mtobackoffice.client.dto.maintenance.TeamVehicleRefDto;
import com.alejandro.mtobackoffice.client.dto.production.ActivitySituation;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto;
import com.alejandro.mtobackoffice.client.dto.production.ProductionTeamDto;
import com.alejandro.mtobackoffice.client.dto.production.DailyReportDto;
import com.alejandro.mtobackoffice.client.dto.production.FleetVehicleDto;
import com.alejandro.mtobackoffice.client.dto.production.ReportVehicleDto;
import com.alejandro.mtobackoffice.client.dto.production.WorkStage;
import com.alejandro.mtobackoffice.client.dto.resources.UserDiscrepancyDto;
import com.alejandro.mtobackoffice.client.dto.resources.TeamVehicleDto;
import com.alejandro.mtobackoffice.client.dto.notification.AdminNotificationDto;
import com.alejandro.mtobackoffice.client.dto.notification.AudienceKind;
import com.alejandro.mtobackoffice.client.dto.notification.BroadcastChannel;
import com.alejandro.mtobackoffice.client.dto.notification.BroadcastRequest;
import com.alejandro.mtobackoffice.client.dto.notification.DeadLetterPeekDto;
import com.alejandro.mtobackoffice.client.dto.notification.DeadLetterQueuesDto;
import com.alejandro.mtobackoffice.client.dto.notification.DeadLetterReprocessDto;
import com.alejandro.mtobackoffice.client.dto.notification.DeliveryDto;
import com.alejandro.mtobackoffice.client.dto.notification.DeliveryFilter;
import com.alejandro.mtobackoffice.client.dto.notification.DeliveryScope;
import com.alejandro.mtobackoffice.client.dto.notification.DeliveryStatus;
import com.alejandro.mtobackoffice.client.dto.notification.InboxMessageStatus;
import com.alejandro.mtobackoffice.client.dto.notification.ReprocessOutcome;
import com.alejandro.mtobackoffice.client.dto.notification.ReprocessStop;
import com.alejandro.mtobackoffice.client.dto.notification.RuleDto;
import com.alejandro.mtobackoffice.client.dto.notification.RulesDto;
import com.alejandro.mtobackoffice.client.dto.notification.SourceCursorKind;
import com.alejandro.mtobackoffice.client.dto.notification.SourceStatusDto;
import com.alejandro.mtobackoffice.client.dto.notification.TestEmailRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.GenerationSelection;
import com.alejandro.mtobackoffice.client.dto.maintenance.GenerationOutcome;
import com.alejandro.mtobackoffice.client.dto.maintenance.DisconnectorDrive;
import com.alejandro.mtobackoffice.client.configuration.BusinessEntityClient;
import com.alejandro.mtobackoffice.client.configuration.DisconnectorClient;
import com.alejandro.mtobackoffice.client.configuration.JobsClient;
import com.alejandro.mtobackoffice.client.configuration.LovClient;
import com.alejandro.mtobackoffice.client.configuration.MasterFilters;
import com.alejandro.mtobackoffice.client.configuration.ProfileClient;
import com.alejandro.mtobackoffice.client.configuration.StationClient;
import com.alejandro.mtobackoffice.client.configuration.TrackAccessPointClient;
import com.alejandro.mtobackoffice.client.configuration.TrackClient;
import com.alejandro.mtobackoffice.client.configuration.LovResource;
import com.alejandro.mtobackoffice.client.dto.LovDto;
import com.alejandro.mtobackoffice.client.dto.PageResponse;
import com.alejandro.mtobackoffice.client.dto.jobs.ExportFormatDto;
import com.alejandro.mtobackoffice.client.dto.jobs.JobDto;
import com.alejandro.mtobackoffice.client.dto.jobs.JobFamily;
import com.alejandro.mtobackoffice.client.dto.jobs.JobStatus;
import com.alejandro.mtobackoffice.client.dto.jobs.JobType;
import com.alejandro.mtobackoffice.client.dto.jobs.UploadedFile;
import com.alejandro.mtobackoffice.client.dto.maintenance.OperationDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.OperationErrorDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.OperationStatus;
import com.alejandro.mtobackoffice.client.dto.maintenance.ShiftVehicleDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.VehicleParkingRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.CheckState;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto;
import com.alejandro.mtobackoffice.client.dto.DashboardQuery;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DefectAge;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DefectSituation;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MapQuery;
import com.alejandro.mtobackoffice.client.dto.master.BusinessEntityDto;
import com.alejandro.mtobackoffice.client.dto.master.KpFormat;
import com.alejandro.mtobackoffice.client.dto.master.LovRef;
import com.alejandro.mtobackoffice.client.dto.master.ProfileDto;
import com.alejandro.mtobackoffice.client.dto.master.ProfileSheetDto;
import com.alejandro.mtobackoffice.client.dto.master.StationDto;
import com.alejandro.mtobackoffice.client.dto.master.TrackAccessPointDto;
import com.alejandro.mtobackoffice.client.dto.master.TrackAccessPointKind;
import com.alejandro.mtobackoffice.client.dto.master.TrackAccessPointSide;
import com.alejandro.mtobackoffice.client.dto.master.TrackDto;
import com.vaadin.flow.data.provider.QuerySortOrder;
import com.vaadin.flow.data.provider.SortDirection;
import com.alejandro.mtobackoffice.client.dto.resources.AccessPointDto;
import com.alejandro.mtobackoffice.client.dto.resources.AccessPointKind;
import com.alejandro.mtobackoffice.client.dto.resources.DrivingLicence;
import com.alejandro.mtobackoffice.client.dto.resources.FleetPositionDto;
import com.alejandro.mtobackoffice.client.dto.resources.InstrumentDto;
import com.alejandro.mtobackoffice.client.dto.resources.InstrumentFilter;
import com.alejandro.mtobackoffice.client.dto.resources.InstrumentKind;
import com.alejandro.mtobackoffice.client.dto.resources.InstrumentRequest;
import com.alejandro.mtobackoffice.client.dto.resources.InstrumentSummaryDto;
import com.alejandro.mtobackoffice.client.dto.resources.InstrumentUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.resources.OrganizationTreeNodeDto;
import com.alejandro.mtobackoffice.client.dto.resources.OrganizationUnitDto;
import com.alejandro.mtobackoffice.client.dto.resources.OrganizationUnitKind;
import com.alejandro.mtobackoffice.client.dto.resources.OrganizationUnitRequest;
import com.alejandro.mtobackoffice.client.dto.resources.OrganizationUnitUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.resources.ParkingSiteDto;
import com.alejandro.mtobackoffice.client.dto.resources.ParkingSiteFilter;
import com.alejandro.mtobackoffice.client.dto.resources.ParkingSiteKind;
import com.alejandro.mtobackoffice.client.dto.resources.ParkingSiteRequest;
import com.alejandro.mtobackoffice.client.dto.resources.ParkingSiteUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.resources.PersonCategory;
import com.alejandro.mtobackoffice.client.dto.resources.PersonDto;
import com.alejandro.mtobackoffice.client.dto.resources.PersonEmployer;
import com.alejandro.mtobackoffice.client.dto.resources.PersonFilter;
import com.alejandro.mtobackoffice.client.dto.resources.PersonQualificationDto;
import com.alejandro.mtobackoffice.client.dto.resources.PersonQualificationRequest;
import com.alejandro.mtobackoffice.client.dto.resources.PersonQualificationUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.resources.PersonRequest;
import com.alejandro.mtobackoffice.client.dto.resources.PersonSummaryDto;
import com.alejandro.mtobackoffice.client.dto.resources.PersonUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.resources.QualificationKind;
import com.alejandro.mtobackoffice.client.dto.resources.QualificationTypeDto;
import com.alejandro.mtobackoffice.client.dto.resources.QualificationTypeFilter;
import com.alejandro.mtobackoffice.client.dto.resources.QualificationTypeRequest;
import com.alejandro.mtobackoffice.client.dto.resources.QualificationTypeSummaryDto;
import com.alejandro.mtobackoffice.client.dto.resources.QualificationTypeUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.resources.RailGearType;
import com.alejandro.mtobackoffice.client.dto.resources.TeamMemberDto;
import com.alejandro.mtobackoffice.client.dto.resources.TeamMemberLeaveRequest;
import com.alejandro.mtobackoffice.client.dto.resources.TeamMemberRequest;
import com.alejandro.mtobackoffice.client.dto.resources.TeamMembersRequest;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleAttachment;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleCapability;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleCategory;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleDocumentDto;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleDocumentKind;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleDocumentRequest;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleDocumentUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleDto;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleFilter;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleLocationDto;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleLocationKind;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleLocationRequest;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleLocationSource;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleMobility;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleOperationalStatus;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleOwner;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleRequest;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleSummaryDto;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleTypeDto;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleTypeFilter;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleTypeRequest;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleTypeUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.resources.WorkDiscipline;
import com.alejandro.mtobackoffice.client.error.ApiDependent;
import com.alejandro.mtobackoffice.client.error.ApiErrorDecoder;
import com.alejandro.mtobackoffice.client.error.ApiProblem;
import com.alejandro.mtobackoffice.client.error.ApiFieldError;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.client.error.ForbiddenApiException;
import com.alejandro.mtobackoffice.client.error.NotFoundApiException;
import com.alejandro.mtobackoffice.client.error.ServiceUnavailableApiException;
import com.alejandro.mtobackoffice.client.error.SessionExpiredApiException;
import com.alejandro.mtobackoffice.client.error.TooManyRequestsApiException;
import com.alejandro.mtobackoffice.client.error.UnansweredApiException;
import com.alejandro.mtobackoffice.client.error.UnreachableApiException;
import com.alejandro.mtobackoffice.client.error.ValidationApiException;
import com.alejandro.mtobackoffice.client.maintenance.OperationClient;
import com.alejandro.mtobackoffice.client.resources.AccessPointClient;
import com.alejandro.mtobackoffice.client.resources.InstrumentClient;
import com.alejandro.mtobackoffice.client.resources.OrganizationClient;
import com.alejandro.mtobackoffice.client.resources.ParkingSiteClient;
import com.alejandro.mtobackoffice.client.resources.PersonClient;
import com.alejandro.mtobackoffice.client.resources.QualificationTypeClient;
import com.alejandro.mtobackoffice.client.resources.VehicleClient;
import com.alejandro.mtobackoffice.client.resources.VehicleTypeClient;
import com.alejandro.mtobackoffice.configuration.client.GatewayClientConfiguration;
import com.alejandro.mtobackoffice.configuration.client.UserTokenProvider;
import com.alejandro.mtobackoffice.configuration.security.CurrentPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.response.DefaultResponseCreator;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.io.EOFException;
import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.NoRouteToHostException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;
import java.nio.channels.UnresolvedAddressException;
import java.util.function.IntFunction;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.stream.Stream;

import com.alejandro.mtobackoffice.client.dto.master.CantileverDto;
import com.alejandro.mtobackoffice.client.dto.master.DisconnectorDriveType;
import com.alejandro.mtobackoffice.client.dto.master.DisconnectorDto;
import java.util.ArrayList;
import com.alejandro.mtobackoffice.client.dto.stock.AdjustmentDirection;
import com.alejandro.mtobackoffice.client.dto.stock.AdjustmentRequest;
import com.alejandro.mtobackoffice.client.dto.stock.AssemblyAvailabilityDto;
import com.alejandro.mtobackoffice.client.dto.stock.AssemblyComponentRequest;
import com.alejandro.mtobackoffice.client.dto.stock.AssemblyDto;
import com.alejandro.mtobackoffice.client.dto.stock.AssemblyRequest;
import com.alejandro.mtobackoffice.client.dto.stock.CatalogueRequest;
import com.alejandro.mtobackoffice.client.dto.stock.CatalogueUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.stock.EntryRequest;
import com.alejandro.mtobackoffice.client.dto.stock.MaterialDto;
import com.alejandro.mtobackoffice.client.dto.stock.MaterialRequest;
import com.alejandro.mtobackoffice.client.dto.stock.MaterialStockDto;
import com.alejandro.mtobackoffice.client.dto.stock.MovementDto;
import com.alejandro.mtobackoffice.client.dto.stock.OriginDto;
import com.alejandro.mtobackoffice.client.dto.stock.OriginType;
import com.alejandro.mtobackoffice.client.dto.stock.MovementType;
import com.alejandro.mtobackoffice.client.dto.stock.OutputRequest;
import com.alejandro.mtobackoffice.client.dto.stock.ProjectDto;
import com.alejandro.mtobackoffice.client.dto.stock.ReservationDto;
import com.alejandro.mtobackoffice.client.dto.stock.ReservationRequest;
import com.alejandro.mtobackoffice.client.dto.stock.ReservationStatus;
import com.alejandro.mtobackoffice.client.dto.RevisionDto;
import com.alejandro.mtobackoffice.client.dto.RevisionOperation;
import com.alejandro.mtobackoffice.client.dto.stock.SupplierDto;
import com.alejandro.mtobackoffice.client.dto.stock.TransferRequest;
import com.alejandro.mtobackoffice.client.dto.stock.WarehouseDto;
import com.alejandro.mtobackoffice.client.stock.AssemblyClient;
import com.alejandro.mtobackoffice.client.stock.MaterialClient;
import com.alejandro.mtobackoffice.client.stock.MovementClient;
import com.alejandro.mtobackoffice.client.stock.ProjectClient;
import com.alejandro.mtobackoffice.client.stock.ReservationClient;
import com.alejandro.mtobackoffice.client.stock.SupplierClient;
import com.alejandro.mtobackoffice.client.stock.WarehouseClient;
import com.alejandro.mtobackoffice.client.users.UsersClient;
import com.alejandro.mtobackoffice.client.dto.users.ClientDto;
import com.alejandro.mtobackoffice.client.dto.users.ClientRoleDto;
import com.alejandro.mtobackoffice.client.dto.users.CreateUserRequest;
import com.alejandro.mtobackoffice.client.dto.users.ExecuteActionsEmailRequest;
import com.alejandro.mtobackoffice.client.dto.users.RealmProfileDto;
import com.alejandro.mtobackoffice.client.dto.users.RealmProfileSummaryDto;
import com.alejandro.mtobackoffice.client.dto.users.RequiredAction;
import com.alejandro.mtobackoffice.client.dto.users.ResetPasswordRequest;
import com.alejandro.mtobackoffice.client.dto.users.RoleNamesRequest;
import com.alejandro.mtobackoffice.client.dto.users.UpdateUserRequest;
import com.alejandro.mtobackoffice.client.dto.users.UserCredentialDto;
import com.alejandro.mtobackoffice.client.dto.users.UserDto;
import com.alejandro.mtobackoffice.client.dto.users.UserEnabledRequest;
import com.alejandro.mtobackoffice.client.dto.users.UserRolesDto;
import com.alejandro.mtobackoffice.client.dto.users.UserSessionDto;
import com.alejandro.mtobackoffice.client.dto.users.UsersPage;
import com.alejandro.mtobackoffice.client.error.ConflictApiException;
import com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType;
import com.alejandro.mtobackoffice.client.dto.maintenance.MaintenanceOrderStatus;
import com.alejandro.mtobackoffice.client.dto.maintenance.MaintenanceOrderType;
import com.alejandro.mtobackoffice.client.dto.maintenance.MaintenancePriority;
import com.alejandro.mtobackoffice.client.dto.maintenance.OrderDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.OrderFilter;
import com.alejandro.mtobackoffice.client.maintenance.AssetClient;
import com.alejandro.mtobackoffice.client.maintenance.MaintenanceCatalogClient;
import com.alejandro.mtobackoffice.client.maintenance.OrderClient;
import com.alejandro.mtobackoffice.client.maintenance.ShiftClient;
import com.alejandro.mtobackoffice.client.maintenance.DefectClient;
import com.alejandro.mtobackoffice.client.notification.NotificationClient;
import com.alejandro.mtobackoffice.client.dto.notification.AccessEventDto;
import com.alejandro.mtobackoffice.client.dto.notification.AccessFilter;
import com.alejandro.mtobackoffice.client.dto.notification.AccessOutcome;
import com.alejandro.mtobackoffice.client.dto.notification.ActivityCategory;
import com.alejandro.mtobackoffice.client.dto.notification.ActivityEventDto;
import com.alejandro.mtobackoffice.client.dto.notification.ActivityFilter;
import com.alejandro.mtobackoffice.client.dto.notification.ActivitySeverity;
import com.alejandro.mtobackoffice.client.dto.notification.ActorKind;
import com.alejandro.mtobackoffice.client.dto.notification.InboxFilter;
import com.alejandro.mtobackoffice.client.dto.notification.InboxItemDto;
import com.alejandro.mtobackoffice.client.dto.notification.ReadAllDto;
import com.alejandro.mtobackoffice.client.dto.notification.UnreadCountDto;
import com.alejandro.mtobackoffice.client.maintenance.InspectionClient;
import com.alejandro.mtobackoffice.client.dto.maintenance.CreateCorrectiveOrderRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.CreateDefectFromInspectionRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectFilter;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectStatus;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.InspectionDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.InspectionFilter;
import com.alejandro.mtobackoffice.client.dto.maintenance.InspectionKind;
import com.alejandro.mtobackoffice.client.dto.maintenance.InspectionRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.InspectionResult;
import com.alejandro.mtobackoffice.client.dto.maintenance.InspectionUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.ResolveDefectRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.MaterialUsageDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.MaterialUsageRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.MaterialUsageUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.MergePatch;
import com.alejandro.mtobackoffice.client.dto.maintenance.StockRequestType;
import com.alejandro.mtobackoffice.client.dto.maintenance.StockSyncStatus;
import com.alejandro.mtobackoffice.client.dto.maintenance.CheckItemUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.CloseShiftRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.CompleteTaskRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectSeverity;
import com.alejandro.mtobackoffice.client.dto.maintenance.InlineDefectRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.PossessionType;
import com.alejandro.mtobackoffice.client.dto.maintenance.ShiftDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.ShiftFilter;
import com.alejandro.mtobackoffice.client.dto.maintenance.ShiftRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.ShiftStatus;
import com.alejandro.mtobackoffice.client.dto.maintenance.ShiftUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.StartShiftRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.StartTaskRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.TaskMaterialRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.AssetDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.AssignOrderRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.CheckItemResult;
import com.alejandro.mtobackoffice.client.dto.maintenance.CommentRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.CompleteOrderRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.GenerateTasksRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.GenerateTasksResultDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.MaintenanceTaskStatus;
import com.alejandro.mtobackoffice.client.dto.maintenance.OrderRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.OrderUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.PlanOrderRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.ReasonRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.StatusHistoryDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.TaskDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.TaskRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.TaskUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.AssetFilter;
import com.alejandro.mtobackoffice.client.dto.maintenance.AssetRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.AssetUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.FunctionalGroup;
import com.alejandro.mtobackoffice.client.dto.maintenance.InspectionTemplateDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.InspectionTemplateItemRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.InspectionTemplateRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.InspectionTemplateUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.SectionInsulatorInstallation;
import com.alejandro.mtobackoffice.client.dto.maintenance.TaskTypeDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.TaskUnit;
import com.alejandro.mtobackoffice.client.dto.maintenance.TeamDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.TrackKind;
import com.alejandro.mtobackoffice.client.dto.maintenance.MonthlyReportDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.ProgressReportDto;
import com.alejandro.mtobackoffice.client.dto.ReportFormat;
import com.alejandro.mtobackoffice.client.dto.maintenance.ShiftReportDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.TaskEquipment;
import com.alejandro.mtobackoffice.client.dto.maintenance.TaskTypeUpdateRequest;
import com.alejandro.mtobackoffice.client.maintenance.OverviewClient;
import com.alejandro.mtobackoffice.client.maintenance.ReportClient;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesRegex;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto;
import com.alejandro.mtobackoffice.client.dto.master.TracksMapDto;
import com.alejandro.mtobackoffice.client.dto.resources.AbsenceKind;
import com.alejandro.mtobackoffice.client.dto.resources.PersonAbsenceDto;
import com.alejandro.mtobackoffice.client.dto.resources.PersonAbsenceRequest;
import com.alejandro.mtobackoffice.client.dto.resources.PersonAbsenceUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.resources.PositionDiscrepancyDto;
import com.alejandro.mtobackoffice.client.dto.resources.PositionDiscrepancyReportDto;
import com.alejandro.mtobackoffice.client.dto.resources.RepairKind;
import com.alejandro.mtobackoffice.client.dto.resources.RepairStatus;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleRepairDto;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleRepairRequest;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleRepairUpdateRequest;
import com.alejandro.mtobackoffice.client.resources.ResourcesReportClient;
import com.alejandro.mtobackoffice.ui.maintenance.TaskGeneration;

/**
 * Las interfaces {@code @HttpExchange} y el RestClient reales contra un servidor simulado: sin
 * contexto de Spring, con la misma fabrica que produccion, para que se prueben el Bearer, la
 * correlacion y el traductor de errores de verdad.
 */
class ClientLayerTest {

    private static final String GATEWAY = "http://gateway";
    private static final String PRINCIPAL = "config.responsable";
    private static final String UUID_PATTERN = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";

    private MockRestServiceServer server;
    private RestClient restClient;
    private LovClient lovClient;
    private StationClient stationClient;
    private TrackClient trackClient;
    private ProfileClient profileClient;
    private BusinessEntityClient businessEntityClient;
    private JobsClient jobsClient;
    private UsersClient usersClient;
    private MaterialClient materialClient;
    private WarehouseClient warehouseClient;
    private SupplierClient supplierClient;
    private ProjectClient projectClient;
    private AssemblyClient assemblyClient;
    private MovementClient movementClient;
    private ReservationClient reservationClient;
    private OrderClient orderClient;
    private AssetClient assetClient;
    private MaintenanceCatalogClient maintenanceCatalogClient;
    private ShiftClient shiftClient;
    private InspectionClient inspectionClient;
    private DefectClient defectClient;
    private ReportClient reportClient;
    private OverviewClient overviewClient;
    private NotificationClient notificationClient;
    private PersonClient personClient;
    private OrganizationClient organizationClient;
    private VehicleTypeClient vehicleTypeClient;
    private ParkingSiteClient parkingSiteClient;
    private VehicleClient vehicleClient;
    private OperationClient operationClient;
    private QualificationTypeClient qualificationTypeClient;
    private InstrumentClient instrumentClient;
    private ResourcesReportClient resourcesReportClient;
    private com.alejandro.mtobackoffice.client.production.ProgressClient progressClient;
    private com.alejandro.mtobackoffice.client.production.ProgressMarkingClient progressMarkingClient;
    private com.alejandro.mtobackoffice.client.production.DailyReportClient dailyReportClient;
    private com.alejandro.mtobackoffice.client.production.WireRunClient wireRunClient;
    private com.alejandro.mtobackoffice.client.production.ProductionCatalogClient productionCatalogClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        UserTokenProvider tokens = new UserTokenProvider(null, "keycloak") {
            @Override
            public String accessToken(String principalName) {
                return "token-for-" + principalName;
            }
        };
        ApiErrorDecoder decoder = new ApiErrorDecoder(new JsonMapper(), "X-Correlation-Id");
        restClient = GatewayClientConfiguration.gatewayRestClient(builder, GATEWAY, "X-Correlation-Id", tokens, decoder);
        lovClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(LovClient.class);
        stationClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(StationClient.class);
        trackClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(TrackClient.class);
        profileClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(ProfileClient.class);
        businessEntityClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(BusinessEntityClient.class);
        jobsClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(JobsClient.class);
        usersClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(UsersClient.class);
        materialClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(MaterialClient.class);
        warehouseClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(WarehouseClient.class);
        supplierClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(SupplierClient.class);
        projectClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(ProjectClient.class);
        assemblyClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(AssemblyClient.class);
        movementClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(MovementClient.class);
        reservationClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(ReservationClient.class);
        orderClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(OrderClient.class);
        assetClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(AssetClient.class);
        maintenanceCatalogClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(MaintenanceCatalogClient.class);
        shiftClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(ShiftClient.class);
        inspectionClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(InspectionClient.class);
        defectClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(DefectClient.class);
        reportClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(ReportClient.class);
        overviewClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(OverviewClient.class);
        notificationClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(NotificationClient.class);
        personClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(PersonClient.class);
        organizationClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(OrganizationClient.class);
        vehicleTypeClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(VehicleTypeClient.class);
        parkingSiteClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(ParkingSiteClient.class);
        vehicleClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(VehicleClient.class);
        operationClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(OperationClient.class);
        qualificationTypeClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(QualificationTypeClient.class);
        instrumentClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(InstrumentClient.class);
        resourcesReportClient = GatewayClientConfiguration.proxyFactory(restClient).createClient(ResourcesReportClient.class);
        progressClient = GatewayClientConfiguration.proxyFactory(restClient)
                .createClient(com.alejandro.mtobackoffice.client.production.ProgressClient.class);
        progressMarkingClient = GatewayClientConfiguration.proxyFactory(restClient)
                .createClient(com.alejandro.mtobackoffice.client.production.ProgressMarkingClient.class);
        dailyReportClient = GatewayClientConfiguration.proxyFactory(restClient)
                .createClient(com.alejandro.mtobackoffice.client.production.DailyReportClient.class);
        wireRunClient = GatewayClientConfiguration.proxyFactory(restClient)
                .createClient(com.alejandro.mtobackoffice.client.production.WireRunClient.class);
        productionCatalogClient = GatewayClientConfiguration.proxyFactory(restClient)
                .createClient(com.alejandro.mtobackoffice.client.production.ProductionCatalogClient.class);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private static <T> T asUser(Supplier<T> call) {
        return CurrentPrincipal.callAs(PRINCIPAL, call);
    }

    @Test
    void lovListIsReadThroughTheGatewayPrefixAndKeepsWhatItDoesNotModel() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profile-statuses"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [{"id":1,"code":"DRAFT","description":"Borrador","type":"ProfileStatus","enabled":true,
                          "createDate":"2026-08-01T10:15:30","versionDate":"2026-08-02T11:00:00","versionUser":"config.responsable",
                          "versionNumber":0,"unknownTomorrow":{"x":1}}]
                        """, MediaType.APPLICATION_JSON));

        List<LovDto> statuses = asUser(() -> lovClient.findAll(LovResource.PROFILE_STATUSES));

        assertEquals(1, statuses.size());
        LovDto status = statuses.getFirst();
        assertEquals(new LovDto(1L, "DRAFT", "Borrador", true, 0, LocalDateTime.parse("2026-08-02T11:00:00"), "config.responsable",
                status.extras()), status);
        // Lo que no tiene campo se guarda para devolverlo en un PUT, que sustituye la entrada entera.
        assertEquals(Set.of("type", "createDate", "unknownTomorrow"), status.extras().keySet());
        server.verify();
    }

    @Test
    void anUpdateSendsBackWhatTheEntryDoesNotModelAndTheParentTypeById() {
        server.expect(requestTo(GATEWAY + "/api/configuration/foundations"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [{"id":5,"code":"C-1","description":"Cimentacion 1","enabled":true,"versionNumber":2,
                          "drawingNumber":"D-12","foundationType":{"id":3,"code":"FT-A","description":"Tipo A"}}]
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/foundations/5"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.description").value("Cimentacion uno"))
                .andExpect(jsonPath("$.versionNumber").value(2))
                .andExpect(jsonPath("$.drawingNumber").value("D-12"))
                .andExpect(jsonPath("$.foundationType.id").value(7))
                .andExpect(jsonPath("$.foundationType.code").doesNotExist())
                .andExpect(jsonPath("$.extras").doesNotExist())
                .andRespond(withSuccess("""
                        {"id":5,"code":"C-1","description":"Cimentacion uno","enabled":true,"versionNumber":3,
                          "drawingNumber":"D-12","foundationType":{"id":7,"code":"FT-B","description":"Tipo B"}}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/foundations/bulk"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$[0].enabled").value(false))
                .andExpect(jsonPath("$[0].drawingNumber").value("D-12"))
                .andExpect(jsonPath("$[0].foundationType.id").value(7))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        LovDto read = asUser(() -> lovClient.findAll(LovResource.FOUNDATIONS)).getFirst();
        assertEquals("FT-A", read.parent("foundationType").orElseThrow().code());
        LovDto saved = asUser(() -> lovClient.update("foundations", 5L,
                read.withValues("C-1", "Cimentacion uno", true).withParent("foundationType", 7L)));
        assertEquals("FT-B", saved.parent("foundationType").orElseThrow().code());
        asUser(() -> lovClient.bulkUpdate("foundations", List.of(saved.withEnabled(false))));
        server.verify();
    }

    @Test
    void createPostsOnlyTheFilledFieldsAndReadsThe201Body() {
        server.expect(requestTo(GATEWAY + "/api/configuration/pole-types"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.code").value("PT9"))
                .andExpect(jsonPath("$.description").value("Poste tipo 9"))
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.versionDate").doesNotExist())
                .andExpect(jsonPath("$.versionNumber").doesNotExist())
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {"id":42,"code":"PT9","description":"Poste tipo 9","enabled":true,"versionNumber":0}
                                """));

        LovDto created = asUser(() -> lovClient.create("pole-types", LovDto.forCreate("PT9", "Poste tipo 9", true)));

        assertEquals(42L, created.id());
        assertTrue(created.isEnabled());
    }

    @Test
    void updatePutsToTheIdPathWithTheVersionReadAndDeleteIsA204() {
        // El versionNumber leido viaja tal cual: es el bloqueo optimista del servicio.
        server.expect(requestTo(GATEWAY + "/api/configuration/pole-types/42"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.enabled").value(false))
                .andExpect(jsonPath("$.versionNumber").value(3))
                .andRespond(withSuccess("""
                        {"id":42,"code":"PT9","description":"Poste tipo 9 (baja)","enabled":false,"versionNumber":4}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/pole-types/42"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        LovDto existing = new LovDto(42L, "PT9", "Poste tipo 9", true, 3, null, null);
        LovDto updated = asUser(() -> lovClient.update("pole-types", 42L, existing.withValues("PT9", "Poste tipo 9 (baja)", false)));
        assertFalse(updated.isEnabled());
        assertEquals(4, updated.versionNumber(), "la respuesta trae la version que se acaba de escribir");

        asUser(() -> {
            lovClient.delete("pole-types", 42L);
            return null;
        });
        server.verify();
    }

    @Test
    void bulkCreateAndBulkUpdateUseTheBulkPath() {
        server.expect(requestTo(GATEWAY + "/api/configuration/pole-types/bulk"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].code").value("PT2"))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
                        .body("[{\"id\":1,\"code\":\"PT1\",\"enabled\":true,\"versionNumber\":1},"
                                + "{\"id\":2,\"code\":\"PT2\",\"enabled\":true,\"versionNumber\":1}]"));
        server.expect(requestTo(GATEWAY + "/api/configuration/pole-types/bulk"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].enabled").value(false))
                .andExpect(jsonPath("$[0].versionNumber").value(1))
                .andRespond(withSuccess("[{\"id\":1,\"code\":\"PT1\",\"enabled\":false,\"versionNumber\":2}]", MediaType.APPLICATION_JSON));

        List<LovDto> created = asUser(() -> lovClient.bulkCreate("pole-types",
                List.of(LovDto.forCreate("PT1", "Uno", true), LovDto.forCreate("PT2", "Dos", true))));
        assertEquals(2, created.size());

        List<LovDto> updated = asUser(() -> lovClient.bulkUpdate("pole-types", List.of(created.getFirst().withEnabled(false))));
        assertFalse(updated.getFirst().isEnabled());
        server.verify();
    }

    /**
     * Los dos 409 de mto-configuration son la misma excepcion y solo el codigo los distingue:
     * CON-001 es una version vieja (recargar lo arregla) y BUS-002, un valor unico repetido o una
     * entrada en uso (recargar no lo arregla). Cuerpos tal como los escribe su RestExceptionHandler.
     */
    @Test
    void aStaleVersionAndARepeatedValueAreBothConflictsToldApartByTheirCode() {
        server.expect(requestTo(GATEWAY + "/api/configuration/pole-types/42"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.versionNumber").value(3))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .body("""
                                {"type":"https://api.mto-configuration/errors/con-001","title":"Conflicto de concurrencia",
                                 "status":409,"detail":"Conflicto de concurrencia detectado. Inténtelo de nuevo.",
                                 "instance":"/api/v1/configuration/pole-types/42","code":"CON-001","traceId":"t-409",
                                 "retryable":true}
                                """));
        server.expect(requestTo(GATEWAY + "/api/configuration/pole-types"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .body("""
                                {"type":"https://api.mto-configuration/errors/bus-002","title":"Regla de negocio incumplida",
                                 "status":409,"detail":"La operación entra en conflicto con un registro existente: valor único repetido o referencia en uso",
                                 "instance":"/api/v1/configuration/pole-types","code":"BUS-002","traceId":"t-dup",
                                 "retryable":false}
                                """));

        LovDto read = new LovDto(42L, "PT9", "Poste tipo 9", true, 3, null, null);
        ConflictApiException stale = assertThrows(ConflictApiException.class,
                () -> asUser(() -> lovClient.update("pole-types", 42L, read.withValues("PT9", "Otra", true))));
        ConflictApiException repeated = assertThrows(ConflictApiException.class,
                () -> asUser(() -> lovClient.create("pole-types", LovDto.forCreate("PT9", "Repetido", true))));

        assertEquals("CON-001", stale.getProblem().code());
        assertEquals(Boolean.TRUE, stale.getProblem().retryable());
        assertEquals("t-409", stale.getReference());
        assertEquals("BUS-002", repeated.getProblem().code());
        assertEquals(Boolean.FALSE, repeated.getProblem().retryable());
        server.verify();
    }

    @Test
    void findByIdAndFindByCodeHaveTheirOwnPaths() {
        server.expect(requestTo(GATEWAY + "/api/configuration/pole-types/7"))
                .andRespond(withSuccess("{\"id\":7,\"code\":\"PT7\",\"enabled\":true}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/pole-types/code/PT7"))
                .andRespond(withSuccess("{\"id\":7,\"code\":\"PT7\",\"enabled\":true}", MediaType.APPLICATION_JSON));

        assertEquals("PT7", asUser(() -> lovClient.findById("pole-types", 7L)).code());
        assertEquals(7L, asUser(() -> lovClient.findByCode("pole-types", "PT7")).id());
        server.verify();
    }

    @Test
    void bearerAndCorrelationHeadersTravelWithEveryCall() {
        server.expect(requestTo(GATEWAY + "/api/configuration/pole-types"))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token-for-" + PRINCIPAL))
                .andExpect(header("X-Correlation-Id", matchesRegex(UUID_PATTERN)))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        assertTrue(asUser(() -> lovClient.findAll(LovResource.POLE_TYPES)).isEmpty());
        server.verify();
    }

    @Test
    void withoutAPrincipalNothingLeavesTheApplication() {
        SessionExpiredApiException exception = assertThrows(SessionExpiredApiException.class,
                () -> lovClient.findAll(LovResource.POLE_TYPES));

        assertTrue(exception.getMessage().contains("CurrentPrincipal.runAs"));
        server.verify();
    }

    @Test
    void pageResponseReadsTheDtoShapeAndToleratesFirstAndLast() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/paged?page=0&size=20"))
                .andRespond(withSuccess("""
                        {"content":[{"id":7,"code":"P-7"}],
                         "page":{"size":20,"number":0,"totalElements":11715,"totalPages":586,"first":true,"last":false}}
                        """, MediaType.APPLICATION_JSON));

        PageResponse<LovDto> page = asUser(() -> restClient.get()
                .uri("/api/configuration/profiles/paged?page=0&size=20")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                }));

        assertEquals(1, page.content().size());
        assertEquals(20, page.page().size());
        assertEquals(0, page.page().number());
        assertEquals(11715L, page.page().totalElements());
        assertEquals(586, page.page().totalPages());
    }

    @Test
    void problemJsonFromConfigurationBecomesATypedException() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/7"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND)
                        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .header("X-Correlation-Id", "corr-1")
                        .body("""
                                {"type":"https://api.mto-configuration/errors/not-001","title":"Recurso no encontrado",
                                 "status":404,"detail":"Perfil 7 no existe","instance":"/api/v1/configuration/profiles/7",
                                 "code":"NOT-001","traceId":"abc123","timestamp":"2026-09-20T10:15:30.123456Z","retryable":false}
                                """));

        NotFoundApiException exception = assertThrows(NotFoundApiException.class,
                () -> asUser(() -> restClient.get().uri("/api/configuration/profiles/7").retrieve().body(String.class)));

        assertEquals("NOT-001", exception.getProblem().code());
        assertEquals("Perfil 7 no existe", exception.getProblem().detail());
        assertEquals(Instant.parse("2026-09-20T10:15:30.123456Z"), exception.getProblem().timestamp());
        assertEquals(Boolean.FALSE, exception.getProblem().retryable());
        assertEquals("abc123", exception.getReference(), "el traceId del servicio manda sobre la correlacion");
        assertEquals("corr-1", exception.getCorrelationId());
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertTrue(exception.getMessage().contains("GET /api/configuration/profiles/7"));
    }

    @Test
    void validationErrorsAreMappedFieldByField() {
        server.expect(requestTo(GATEWAY + "/api/configuration/tracks"))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .body("""
                                {"type":"https://api.mto-configuration/errors/val-000","title":"Peticion invalida","status":400,
                                 "detail":"Validation failed","code":"VAL-000","traceId":"t-1","retryable":false,
                                 "errors":[{"field":"name","code":"VAL-001","message":"El nombre es obligatorio"},
                                           {"field":"tracks[0].name","code":"VAL-002","message":"Formato invalido"}]}
                                """));

        ValidationApiException exception = assertThrows(ValidationApiException.class,
                () -> asUser(() -> restClient.post().uri("/api/configuration/tracks")
                        .contentType(MediaType.APPLICATION_JSON).body("{}").retrieve().body(String.class)));

        assertEquals(2, exception.getProblem().errors().size());
        assertEquals("name", exception.getProblem().errors().getFirst().field());
        assertEquals("VAL-001", exception.getProblem().errors().getFirst().code());
        assertEquals("Formato invalido", exception.getProblem().errors().get(1).message());
    }

    /**
     * mto-configuration dice el campo como ruta desde la raiz del cuerpo (un hijo, el elemento de una
     * lista, la posicion en un lote) y rechaza con BUS-001 una referencia a catalogo que no existe: la
     * ruta llega a la pantalla tal cual, sin recortar.
     */
    @Test
    void theFieldOfANestedErrorArrivesWithItsWholePath() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/7")).andExpect(method(HttpMethod.PUT))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .body("""
                                {"type":"https://api.mto-configuration/errors/val-000","title":"Error de validacion","status":400,
                                 "detail":"La peticion tiene 5 errores de validacion","code":"VAL-000","traceId":"t-9","retryable":false,
                                 "errors":[{"field":"poleType","code":"BUS-001","message":"Regla de negocio violada: poleType"},
                                           {"field":"sectionings[1]","code":"BUS-001","message":"Regla de negocio violada: sectionings[1]"},
                                           {"field":"cantilevers[1].cantileverType","code":"BUS-001","message":"m1"},
                                           {"field":"cantilevers[0].steadyArm.steadyArmType","code":"BUS-001","message":"m2"},
                                           {"field":"[1].poleType","code":"BUS-001","message":"m3"}]}
                                """));
        ProfileDto profile = new ProfileDto();
        profile.setId(7L);

        ValidationApiException exception = assertThrows(ValidationApiException.class, () -> asUser(() -> profileClient.update(7L, profile)));

        assertEquals("VAL-000", exception.getProblem().code());
        assertEquals(List.of("poleType", "sectionings[1]", "cantilevers[1].cantileverType", "cantilevers[0].steadyArm.steadyArmType", "[1].poleType"),
                exception.getProblem().errors().stream().map(ApiFieldError::field).toList());
        assertTrue(exception.getProblem().errors().stream().allMatch(error -> "BUS-001".equals(error.code())));
        server.verify();
    }

    @Test
    void gatewayProblemWithoutCodeIsTolerated() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profile-statuses"))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED)
                        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .body("""
                                {"type":"about:blank","title":"Unauthorized","status":401,"detail":"Unauthorized",
                                 "instance":"/api/configuration/profile-statuses","correlationId":"corr-9"}
                                """));

        SessionExpiredApiException exception = assertThrows(SessionExpiredApiException.class,
                () -> asUser(() -> lovClient.findAll(LovResource.PROFILE_STATUSES)));

        assertNull(exception.getProblem().code());
        assertEquals("corr-9", exception.getReference());
    }

    @Test
    void gatewayFallback503CarriesRetryAfterAndTheService() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profile-statuses"))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE)
                        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .header(HttpHeaders.RETRY_AFTER, "30")
                        .header("X-Correlation-Id", "corr-5")
                        .body("""
                                {"type":"about:blank","title":"Service Unavailable","status":503,
                                 "detail":"El servicio mto-configuration no est\\u00e1 disponible en este momento.",
                                 "instance":"/api/configuration/profile-statuses","service":"mto-configuration","correlationId":"corr-5"}
                                """));

        ServiceUnavailableApiException exception = assertThrows(ServiceUnavailableApiException.class,
                () -> asUser(() -> lovClient.findAll(LovResource.PROFILE_STATUSES)));

        assertEquals(Duration.ofSeconds(30), exception.getRetryAfter().orElseThrow());
        assertEquals("mto-configuration", exception.getProblem().service());
        assertEquals("corr-5", exception.getCorrelationId());
    }

    /**
     * El 504 del gateway: la peticion salio y el servicio no contesto en sus 15 s. Llega con el cuerpo del
     * 503 de fallback (el servicio y la correlacion) pero sin {@code Retry-After}: no invita a repetirla.
     */
    @Test
    void gateway504CarriesTheServiceAndItsReferenceAndNoRetryAfter() {
        server.expect(requestTo(GATEWAY + "/api/stock/movements/outputs"))
                .andRespond(withStatus(HttpStatus.GATEWAY_TIMEOUT)
                        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .header("X-Correlation-Id", "corr-504")
                        .body("""
                                {"type":"about:blank","title":"Gateway Timeout","status":504,
                                 "detail":"El servicio mto-stock no ha contestado a tiempo. No se sabe si la operaci\u00f3n se hizo: compru\u00e9balo antes de repetirla.",
                                 "instance":"/api/stock/movements/outputs","service":"mto-stock","correlationId":"corr-504"}
                                """));

        ServiceUnavailableApiException exception = assertThrows(ServiceUnavailableApiException.class,
                () -> asUser(() -> restClient.post().uri("/api/stock/movements/outputs").retrieve().toBodilessEntity()));

        assertEquals(504, exception.getStatus().value());
        assertTrue(exception.getRetryAfter().isEmpty());
        assertEquals("mto-stock", exception.getProblem().service());
        assertEquals("corr-504", exception.getReference());
    }

    /**
     * El gateway no contesta: no hay respuesta que decodificar, y aun asi sale tipado, con el id de
     * correlacion que se mando como referencia, y no como el ResourceAccessException del RestClient, que
     * ninguna vista captura. Son dos casos: la peticion que salio y se quedo sin respuesta (el plazo de
     * lectura: no se sabe si se hizo) y la que no llego a salir (no se pudo conectar: vale reintentar).
     */
    @Test
    void aTransportFailureIsTypedAndCarriesTheCorrelationIdThatWasSent() {
        AtomicReference<String> sent = new AtomicReference<>();
        server.expect(requestTo(GATEWAY + "/api/configuration/profile-statuses"))
                .andRespond(request -> {
                    sent.set(request.getHeaders().getFirst("X-Correlation-Id"));
                    throw new HttpTimeoutException("Request cancelled");
                });

        UnansweredApiException exception = assertThrows(UnansweredApiException.class,
                () -> asUser(() -> lovClient.findAll(LovResource.PROFILE_STATUSES)));

        assertNotNull(sent.get());
        assertEquals(sent.get(), exception.getCorrelationId());
        assertEquals(sent.get(), exception.getReference(), "la referencia que ensena el aviso");
        assertEquals("GET /api/configuration/profile-statuses", exception.getOperation());
        assertEquals(504, exception.getStatus().value(), "lo que responde una descarga servida por esta aplicacion");
        assertInstanceOf(HttpTimeoutException.class, exception.getCause());
        assertTrue(exception.getMessage().contains("Request cancelled"), exception.getMessage());

        // Una conexion rechazada, y en una escritura: no llego a salir.
        server.reset();
        server.expect(requestTo(GATEWAY + "/api/notifications/inbox/read-all"))
                .andRespond(withException(new ConnectException("Connection refused")));
        UnreachableApiException refused = assertThrows(UnreachableApiException.class,
                () -> asUser(() -> notificationClient.markAllRead()));
        assertEquals("POST /api/notifications/inbox/read-all", refused.getOperation());
        assertEquals(503, refused.getStatus().value());
        assertNotNull(refused.getReference());
    }

    /**
     * Que excepcion es cada caso, una a una: solo lo que dice sin duda que no se llego a conectar es «no
     * salio»; el plazo de lectura, un corte sin respuesta y lo que no se sabe clasificar caen del lado de
     * «no se sabe si se hizo».
     */
    @Test
    void onlyAFailureToConnectMeansTheRequestNeverLeftAndAnythingElseIsAnUnknownOutcome() {
        List<IOException> neverSent = List.of(
                new ConnectException(),
                new HttpConnectTimeoutException("HTTP connect timed out"),
                new UnknownHostException("gateway"),
                new NoRouteToHostException("No route to host"),
                new IOException("wrapped", new ConnectException("Connection refused")),
                (IOException) new ConnectException().initCause(new UnresolvedAddressException()));
        for (IOException failure : neverSent) {
            server.reset();
            server.expect(requestTo(GATEWAY + "/api/notifications/inbox/read-all")).andRespond(withException(failure));
            assertThrows(UnreachableApiException.class, () -> asUser(() -> notificationClient.markAllRead()),
                    failure.toString());
        }

        List<IOException> sentWithoutAnswer = List.of(
                new HttpTimeoutException("Request cancelled"),
                new SocketTimeoutException("Read timed out"),
                new IOException("HTTP/1.1 header parser received no bytes", new EOFException("EOF reached while reading")),
                new SocketException("Connection reset"),
                new IOException("Request was cancelled"));
        for (IOException failure : sentWithoutAnswer) {
            server.reset();
            server.expect(requestTo(GATEWAY + "/api/notifications/inbox/read-all")).andRespond(withException(failure));
            UnansweredApiException unanswered = assertThrows(UnansweredApiException.class,
                    () -> asUser(() -> notificationClient.markAllRead()), failure.toString());
            assertNotNull(unanswered.getReference());
        }
    }

    /**
     * Lo mismo con el cliente HTTP de verdad, el que Boot elige para este classpath (el de la JDK), contra
     * sockets locales: lo que lanza para un plazo de lectura no es lo que lanza para una conexion que no se
     * abre, y de ahi sale la distincion. Si un dia Boot elige otra fabrica, esto lo dice.
     */
    @Test
    void theRealHttpClientTellsAReadTimeoutFromAConnectionThatNeverOpened() throws Exception {
        ClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.detect().build(HttpClientSettings.defaults()
                .withConnectTimeout(Duration.ofSeconds(2)).withReadTimeout(Duration.ofMillis(700)));
        assertInstanceOf(JdkClientHttpRequestFactory.class, factory);
        UserTokenProvider tokens = new UserTokenProvider(null, "keycloak") {
            @Override
            public String accessToken(String principalName) {
                return "token";
            }
        };
        ApiErrorDecoder decoder = new ApiErrorDecoder(new JsonMapper(), "X-Correlation-Id");
        IntFunction<NotificationClient> clientAt = port -> GatewayClientConfiguration.proxyFactory(
                GatewayClientConfiguration.gatewayRestClient(RestClient.builder().requestFactory(factory),
                        "http://127.0.0.1:" + port, "X-Correlation-Id", tokens, decoder))
                .createClient(NotificationClient.class);

        // Acepta la conexion y no contesta: el plazo de lectura. La peticion salio.
        try (ServerSocket mute = new ServerSocket(0, 50, InetAddress.getLoopbackAddress())) {
            NotificationClient client = clientAt.apply(mute.getLocalPort());
            UnansweredApiException timedOut = assertTimeoutPreemptively(Duration.ofSeconds(10),
                    () -> assertThrows(UnansweredApiException.class, () -> asUser(() -> client.markAllRead())));
            assertInstanceOf(HttpTimeoutException.class, timedOut.getCause());
            assertFalse(timedOut.getCause() instanceof HttpConnectTimeoutException);
            assertNotNull(timedOut.getReference());
        }

        // Lee la peticion y cierra sin contestar: tambien salio.
        try (ServerSocket closing = new ServerSocket(0, 50, InetAddress.getLoopbackAddress())) {
            Thread.ofVirtual().start(() -> {
                try (Socket socket = closing.accept()) {
                    socket.getInputStream().read(new byte[4096]);
                } catch (IOException ignored) {
                    // el test cierra el socket
                }
            });
            NotificationClient client = clientAt.apply(closing.getLocalPort());
            assertThrows(UnansweredApiException.class, () -> asUser(() -> client.markAllRead()));
        }

        // Nadie escucha: la conexion se rechaza y la peticion no sale.
        int free;
        try (ServerSocket closed = new ServerSocket(0, 50, InetAddress.getLoopbackAddress())) {
            free = closed.getLocalPort();
        }
        NotificationClient nobody = clientAt.apply(free);
        UnreachableApiException refused = assertThrows(UnreachableApiException.class,
                () -> asUser(() -> nobody.markAllRead()));
        assertInstanceOf(ConnectException.class, refused.getCause());
        assertNotNull(refused.getReference());
    }

    /**
     * Un cuerpo que no es JSON tambien es una excepcion tipada. Si es texto, va acotado al detalle; si es
     * HTML (la pagina de error de un proxy), no se le ensena a nadie: ni en el detalle ni en el mensaje,
     * lo diga el Content-Type o el propio cuerpo. Como en mto-frontend.
     */
    @Test
    void aNonJsonErrorBodyStillBecomesAnExceptionAndAnHtmlOneIsNeverShown() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profile-statuses"))
                .andRespond(withStatus(HttpStatus.BAD_GATEWAY)
                        .contentType(MediaType.TEXT_PLAIN)
                        .body("upstream connect error"));
        BackofficeApiException text = assertThrows(ServiceUnavailableApiException.class,
                () -> asUser(() -> lovClient.findAll(LovResource.PROFILE_STATUSES)));
        assertEquals("upstream connect error", text.getProblem().detail());
        assertFalse(text.getProblem().hasFieldErrors());

        server.reset();
        server.expect(requestTo(GATEWAY + "/api/configuration/profile-statuses"))
                .andRespond(withStatus(HttpStatus.BAD_GATEWAY)
                        .contentType(MediaType.TEXT_HTML)
                        .header("X-Correlation-Id", "corr-html")
                        .body("<html><body><h1>502 Bad Gateway</h1>nginx</body></html>"));
        BackofficeApiException html = assertThrows(ServiceUnavailableApiException.class,
                () -> asUser(() -> lovClient.findAll(LovResource.PROFILE_STATUSES)));
        assertNull(html.getProblem().detail(), "la pagina de error de un proxy no se ensena");
        assertFalse(html.getMessage().contains("<"), html.getMessage());
        assertEquals("corr-html", html.getReference());

        // Sin Content-Type, o con uno que miente, lo dice el propio cuerpo.
        for (MediaType type : new MediaType[] {null, MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON}) {
            server.reset();
            DefaultResponseCreator response = withStatus(HttpStatus.INTERNAL_SERVER_ERROR).body("\n  <!DOCTYPE html><html><title>Error</title></html>");
            server.expect(requestTo(GATEWAY + "/api/configuration/profile-statuses")).andRespond(type == null ? response : response.contentType(type));
            BackofficeApiException sniffed = assertThrows(BackofficeApiException.class,
                    () -> asUser(() -> lovClient.findAll(LovResource.PROFILE_STATUSES)));
            assertNull(sniffed.getProblem().detail(), String.valueOf(type));
            assertFalse(sniffed.getMessage().contains("<"), sniffed.getMessage());
        }
    }

    // --- Maestros de infraestructura ------------------------------------------------------------

    /** La subinterfaz vacia pone la ruta y el tipo; Spring resuelve el generico y la pagina llega tipada. */
    @Test
    void masterListsPostTheFilterWithSpringDataPagingAndComeBackTyped() {
        server.expect(requestTo(matchesRegex("http://gateway/api/configuration/stations/filter\\?page=1&size=20&sort=name(,|%2C)asc&sort=id(,|%2C)desc")))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.searchText").value("ato"))
                .andExpect(jsonPath("$.executionPackageId").value(100))
                .andExpect(jsonPath("$.enabled").doesNotExist())
                .andExpect(jsonPath("$.name").doesNotExist())
                .andRespond(withSuccess("""
                        {"content":[{"id":4,"name":"ATOCHA","fullName":"Madrid Puerta de Atocha","executionPackageId":100,
                                     "tracks":null,"disconnectors":null,
                                     "sectionInsulators":null,"versionNumber":3,"versionUser":"config.responsable",
                                     "versionDate":"2026-08-02T11:00:00","brandNewField":"x"}],
                         "page":{"size":20,"number":1,"totalElements":21,"totalPages":2}}
                        """, MediaType.APPLICATION_JSON));

        PageResponse<StationDto> page = asUser(() -> stationClient.filter(1, 20,
                MasterFilters.sort(List.of(new QuerySortOrder("name", SortDirection.ASCENDING), new QuerySortOrder("id", SortDirection.DESCENDING))),
                MasterFilters.of("searchText", " ato ", "enabled", null, "name", "  ", "executionPackageId", 100L)));

        StationDto station = page.content().getFirst();
        assertEquals("ATOCHA", station.getName());
        assertEquals("Madrid Puerta de Atocha", station.getFullName(), "el nombre completo (V34), aparte del codigo");
        assertEquals(100L, station.getExecutionPackageId());
        assertEquals(3, station.getVersionNumber());
        assertNull(station.getTracks(), "la fila de una lista llega sin hijos");
        assertEquals("x", station.extras().get("brandNewField"), "lo que la UI no conoce se guarda aparte");
        assertEquals(21L, page.page().totalElements());
        server.verify();
    }

    /**
     * Sin orden no viaja {@code sort}, y el servicio aplica el suyo. Es lo que pide el recuento de cada
     * lista, y la primera pagina mientras nadie ordena por una columna. Con {@code sort} obligatorio, la
     * interfaz HTTP rechazaba la lista vacia antes de llamar ({@code Missing request parameter value
     * 'sort'}), y las seis listas de Infraestructura decian «Error interno» al abrirse.
     */
    @Test
    void aMasterListWithoutSortOrderGoesOutWithoutTheSortParameter() {
        server.expect(requestTo(GATEWAY + "/api/configuration/tracks/filter?page=0&size=1"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {"content":[{"id":98,"name":"TRACK 3 TLV SAVIDOR","executionPackageId":8,"stationIds":[7],
                                     "profiles":null,"versionNumber":1}],
                         "page":{"size":1,"number":0,"totalElements":176,"totalPages":176}}
                        """, MediaType.APPLICATION_JSON));

        PageResponse<TrackDto> page = asUser(() -> trackClient.filter(0, 1, MasterFilters.sort(List.of()), MasterFilters.of()));

        assertEquals(176L, page.page().totalElements());
        server.verify();
    }

    /** README_API §4: lee, modifica sobre lo leido y devuelvelo entero; los hijos que no se tocan van a null. */
    @Test
    void updatingAMasterSendsBackWhatWasReadWithItsUnknownFieldsAndItsChildrenLeftAlone() {
        server.expect(requestTo(GATEWAY + "/api/configuration/tracks/3"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":3,"name":"VIA 1","enabled":true,"executionPackageId":100,"stationIds":[12,13],
                         "profiles":[{"id":1,"profileId":"P-001","kp":"10.500","cantilevers":[]}],
                         "versionNumber":7,"createUser":"importador","fieldOfTomorrow":{"deep":[1,2]}}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/tracks/3"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("VIA PRINCIPAL"))
                .andExpect(jsonPath("$.versionNumber").value(7))
                .andExpect(jsonPath("$.stationIds[0]").value(12))
                .andExpect(jsonPath("$.stationIds[1]").value(13))
                .andExpect(jsonPath("$.profiles").value(nullValue()))
                .andExpect(jsonPath("$.fieldOfTomorrow.deep[1]").value(2))
                .andExpect(jsonPath("$.createUser").value("importador"))
                .andRespond(withSuccess("""
                        {"id":3,"name":"VIA PRINCIPAL","enabled":true,"executionPackageId":100,"stationIds":[12,13],"profiles":null,"versionNumber":8}
                        """, MediaType.APPLICATION_JSON));

        TrackDto track = asUser(() -> trackClient.findById(3L));
        assertEquals(1, track.getProfiles().size(), "el detalle trae los hijos");
        track.setName("VIA PRINCIPAL");
        track.forgetChildren();
        TrackDto saved = asUser(() -> trackClient.save(track));

        assertEquals(8, saved.getVersionNumber());
        server.verify();
    }

    /**
     * README_API §1 del servicio: una via se borra entera con {@code cascade=true}, y el borrado normal no
     * cambia. De un maestro del que cuelga algo vivo no se borra nada: 409 BUS-002, con que cuelga y cuanto
     * en el detalle y en {@code dependents}, que se lee tolerando lo que estrene el servicio.
     */
    @Test
    void aTrackIsDeletedWholeWithCascadeAndADeleteWithDependentsSaysWhatHangs() {
        String refused = """
                {"type":"https://api.mto-configuration/errors/bus-002","title":"Regla de negocio incumplida","status":409,
                 "detail":"No se puede borrar la vía: tiene 412 perfiles y 3 seccionadores. Bórralos antes, o borra la vía entera con todo lo suyo: DELETE /tracks/{id}?cascade=true.",
                 "instance":"/api/v1/configuration/tracks/4","code":"BUS-002","traceId":"t-hang","retryable":false,
                 "dependents":[{"type":"profiles","count":412},{"type":"disconnectors","count":3},{"type":"deManana","count":1,"extra":true}]}
                """;
        server.expect(requestTo(GATEWAY + "/api/configuration/tracks/3?cascade=true"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(GATEWAY + "/api/configuration/tracks/4"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(refused));
        server.expect(requestTo(GATEWAY + "/api/configuration/tracks/4?cascade=true"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(refused));

        asUser(() -> {
            trackClient.deleteWhole(3L);
            return null;
        });
        ConflictApiException plain = assertThrows(ConflictApiException.class, () -> asUser(() -> {
            trackClient.delete(4L);
            return null;
        }));
        ConflictApiException whole = assertThrows(ConflictApiException.class, () -> asUser(() -> {
            trackClient.deleteWhole(4L);
            return null;
        }));

        assertEquals("BUS-002", plain.getProblem().code());
        assertEquals("t-hang", plain.getReference());
        assertTrue(plain.getProblem().detail().startsWith("No se puede borrar la vía: tiene 412 perfiles y 3 seccionadores."));
        assertTrue(plain.getProblem().hasDependents());
        assertEquals(List.of(new ApiDependent("profiles", 412L), new ApiDependent("disconnectors", 3L), new ApiDependent("deManana", 1L)),
                plain.getProblem().dependents());
        assertTrue(whole.getProblem().hasDependents());
        assertFalse(ApiProblem.empty().hasDependents(), "todos los demas errores llegan sin dependents");
        server.verify();
    }

    /** README_API §6 del servicio: el esquema de una via es una llamada, con sus records anidados y lo desconocido fuera. */
    @Test
    void theSchematicOfATrackIsOneCallWithItsNestedRecords() {
        server.expect(requestTo(GATEWAY + "/api/configuration/tracks/3/schematic"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token-for-" + PRINCIPAL))
                .andExpect(header("X-Correlation-Id", matchesRegex(UUID_PATTERN)))
                .andRespond(withSuccess("""
                        {"trackId":3,"trackName":"VIA 1","enabled":true,"executionPackageName":"EP4","stations":["ATOCHA","CHAMARTIN"],
                         "profiles":[
                           {"id":7,"code":"P-007","kp":"12.345","orderInTrack":1,"span":"55.000","poleType":"HEB","profileStatus":"OK",
                            "railPoleDistance":"-2.500","sectionings":["S1"],
                            "cantilevers":[{"id":21,"type":"PT1","stagger":"-200","cwHeight":"5300","catenaryHeight":"1400",
                                            "steadyArmType":"SA1","steadyArmLength":1200}],
                            "disconnector":{"id":40,"name":"SEC-40","onLoad":true,"function":"FEED","station":"ATOCHA",
                                            "track":"VIA 3","connectedTrack":"VIA 2"},
                            "disconnectors":[{"id":40,"name":"SEC-40","onLoad":true,"function":"FEED","station":"ATOCHA",
                                              "track":"VIA 3","connectedTrack":"VIA 2"},
                                             {"id":41,"name":"SEC-41","onLoad":false,"function":"SurgeA"}],
                            "fieldOfTomorrow":{"deep":[1]}},
                           {"id":8,"code":"P-008","kp":"70.000","orderInTrack":2,"sectionings":[],"cantilevers":[]},
                           {"id":9,"code":"P-009","kp":"80.000","orderInTrack":3,"sectionings":[],"cantilevers":[],
                            "disconnector":{"id":42,"name":"SEC-42"}}],
                         "sectionInsulators":[
                           {"id":50,"name":"AIS-50","kp":"15.000","installationType":"TRACK_CONNECTION","enabled":true,
                            "station":"ATOCHA","track":"VIA 1","connectedTrack":"VIA 2",
                            "switches":[{"id":60,"code":"W31","kp":"15.500","turnoutDenominator":9,"track":"VIA 1"}]}],
                         "stationZones":[
                           {"name":"ATOCHA","fullName":"Madrid Puerta de Atocha","fromKp":"12.345","toKp":"15.000","colourOfTomorrow":"red"},
                           {"name":"CHAMARTIN"}]}
                        """, MediaType.APPLICATION_JSON));
        // Un servicio anterior, o una entrada cacheada antes, no dice donde esta cada estacion.
        server.expect(requestTo(GATEWAY + "/api/configuration/tracks/4/schematic"))
                .andRespond(withSuccess("""
                        {"trackId":4,"trackName":"VIA 2","stations":["ATOCHA"],"profiles":[],"sectionInsulators":[]}
                        """, MediaType.APPLICATION_JSON));

        TrackSchematicDto schematic = asUser(() -> trackClient.schematic(3L));
        TrackSchematicDto older = asUser(() -> trackClient.schematic(4L));

        assertEquals("VIA 1", schematic.trackName());
        assertEquals("EP4", schematic.executionPackageName());
        assertEquals(List.of("ATOCHA", "CHAMARTIN"), schematic.stations());
        assertEquals(3, schematic.profiles().size());
        TrackSchematicDto.ProfileNode first = schematic.profiles().getFirst();
        assertEquals("P-007", first.code());
        assertEquals("12.345", first.kp());
        assertEquals("-2.500", first.railPoleDistance());
        assertEquals(List.of("S1"), first.sectionings());
        assertEquals("PT1", first.cantilevers().getFirst().type());
        assertEquals(1200L, first.cantilevers().getFirst().steadyArmLength());
        assertEquals("SEC-40", first.disconnector().name());
        assertEquals("ATOCHA", first.disconnector().station());
        assertEquals("VIA 2", first.disconnector().connectedTrack(), "la otra via de uno que pone dos en paralelo (V27)");
        assertEquals("VIA 3", first.disconnector().track(), "la via que maniobra cuando no es la del poste");
        assertEquals(List.of("SEC-40", "SEC-41"), first.disconnectors().stream().map(TrackSchematicDto.DisconnectorMark::name).toList(),
                "un poste admite varios (V29), en el orden del servicio");
        assertEquals("SurgeA", first.disconnectors().get(1).function());
        TrackSchematicDto.ProfileNode second = schematic.profiles().get(1);
        assertNull(second.disconnector(), "lo que el servicio no manda es null");
        assertTrue(second.disconnectors().isEmpty(), "sin seccionadores, la lista vacia");
        assertTrue(second.cantilevers().isEmpty());
        TrackSchematicDto.ProfileNode third = schematic.profiles().get(2);
        assertEquals(List.of(42L), third.disconnectors().stream().map(TrackSchematicDto.DisconnectorMark::id).toList(),
                "un servicio anterior al V29 solo manda disconnector: es la lista de uno");
        TrackSchematicDto.InsulatorMark insulator = schematic.sectionInsulators().getFirst();
        assertEquals("AIS-50", insulator.name());
        assertEquals("VIA 2", insulator.connectedTrack());
        assertEquals("W31", insulator.switches().getFirst().code());
        assertEquals(9, insulator.switches().getFirst().turnoutDenominator());
        assertEquals(List.of(new TrackSchematicDto.StationZone("ATOCHA", "Madrid Puerta de Atocha", "12.345", "15.000"),
                        new TrackSchematicDto.StationZone("CHAMARTIN", null, null, null)), schematic.stationZones(),
                "donde esta cada estacion en la via, como la situa el servicio; la que no se situa, sin KP");
        assertEquals(List.of(), older.stationZones(), "sin la clave, ninguna situada");
        assertEquals(List.of("ATOCHA"), older.stations());
        server.verify();
    }

    /**
     * README_API §4 bis del servicio: la ficha de un perfil es una llamada, con el perfil entero, su puesto en el orden
     * fisico de su via y sus dos vecinos; el primero no tiene anterior. Un perfil que ya no existe es el 404 tipado.
     */
    @Test
    void theSheetOfAProfileIsOneCallWithItsPlaceInTheTrackAndItsNeighbours() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/7/sheet"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token-for-" + PRINCIPAL))
                .andRespond(withSuccess("""
                        {"profile":{"id":7,"profileId":"17-1.20","kp":"17525.000","trackId":3,"orderInTrack":2,
                                    "poleGaugeLocation":2500,"railPoleDistance":550,"heightCantileverSupport":6000,
                                    "cantilevers":[{"id":21,"stagger":-30,"cwHeight":5.300,"catenaryHeight":1.400,
                                                    "steadyArm":{"id":31,"length":1150}}],"versionNumber":4},
                         "position":1,"count":312,"previous":null,
                         "next":{"id":8,"profileId":"17-1.21","kp":"17580.500","fieldOfTomorrow":true}}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/9/sheet"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_PROBLEM_JSON).body("""
                        {"title":"Recurso no encontrado","status":404,"detail":"Profile not found with id 9","code":"NOT-001"}
                        """));

        ProfileSheetDto sheet = asUser(() -> profileClient.sheet(7L));

        assertEquals("17-1.20", sheet.profile().getProfileId());
        assertEquals(new BigDecimal("-30"), sheet.profile().getCantilevers().getFirst().getStagger());
        assertEquals(1150L, sheet.profile().getCantilevers().getFirst().getSteadyArm().getLength());
        assertEquals(1, sheet.position());
        assertEquals(312, sheet.count());
        assertNull(sheet.previous(), "el primero de su via no tiene anterior");
        assertEquals(new ProfileSheetDto.Neighbour(8L, "17-1.21", "17580.500"), sheet.next());
        assertEquals("17-1.21 (kp 17+580.5)", sheet.next().label());
        assertEquals("#8", new ProfileSheetDto.Neighbour(8L, null, null).label());
        NotFoundApiException missing = assertThrows(NotFoundApiException.class, () -> asUser(() -> profileClient.sheet(9L)));
        assertEquals("NOT-001", missing.getProblem().code());
        server.verify();
    }

    /**
     * El mapa como KML es un fichero del servicio: GET /tracks/map/kml con la seleccion del mapa (el paquete y cada
     * via como {@code trackId} repetido; sin nada, toda la obra), con el token, y llega con su tipo y su nombre.
     */
    @Test
    void theCartographicMapIsDownloadedAsAKmlFileWithTheSelectionOfTheMap() {
        MediaType kml = MediaType.parseMediaType("application/vnd.google-earth.kml+xml");
        byte[] file = "<kml/>".getBytes(StandardCharsets.UTF_8);
        server.expect(requestTo(GATEWAY + "/api/configuration/tracks/map/kml?executionPackageId=4&trackId=7&trackId=8"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token-for-" + PRINCIPAL))
                .andRespond(withSuccess(file, kml)
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"catenaria-ep4.kml\""));
        server.expect(requestTo(GATEWAY + "/api/configuration/tracks/map/kml"))
                .andRespond(withSuccess(file, kml));

        ResponseEntity<byte[]> selected = asUser(() -> trackClient.mapKml(4L, List.of(7L, 8L)));
        ResponseEntity<byte[]> whole = asUser(() -> trackClient.mapKml(null, null));

        assertArrayEquals(file, selected.getBody());
        assertEquals(kml, selected.getHeaders().getContentType());
        assertEquals("catenaria-ep4.kml", selected.getHeaders().getContentDisposition().getFilename());
        assertArrayEquals(file, whole.getBody());
        server.verify();
    }

    /**
     * El mapa cartografico es una llamada: GET /tracks/map con el paquete y cada via como {@code trackId} repetido
     * (sin seleccion no viaja nada), y se lee con lo que traiga: los recuentos, cada via con sus postes en el orden
     * del servicio (un poste sin coordenadas llega sin ellas), los accesos a via, y lo desconocido fuera. Un
     * servicio que no manda las listas se lee como vacio.
     */
    @Test
    void theCartographicMapIsOneCallWithItsTracksRepeatedAndIsReadTolerantly() {
        server.expect(requestTo(GATEWAY + "/api/configuration/tracks/map?executionPackageId=4&trackId=7&trackId=8"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token-for-" + PRINCIPAL))
                .andExpect(header("X-Correlation-Id", matchesRegex(UUID_PATTERN)))
                .andRespond(withSuccess("""
                        {"profiles":3,"located":2,"layerOfTomorrow":{"deep":[1]},
                         "tracks":[
                           {"id":7,"name":"VIA 1","enabled":true,"executionPackageId":4,"executionPackageName":"EP4","profiles":3,"located":2,
                            "poles":[
                              {"id":71,"code":"P-01","kp":"17525.000","latitude":31.669342,"longitude":34.574119,"poleType":"HEB",
                               "enabled":true,"index":0,"joinsPrevious":false,"colourOfTomorrow":"red"},
                              {"id":72,"code":"P-02","kp":17580.5,"latitude":31.669800,"longitude":34.574600,"enabled":false,
                               "index":1,"joinsPrevious":true},
                              {"id":73,"code":"P-03","kp":"17640","latitude":null,"index":2}]},
                           {"id":8,"name":"VIA 2","profiles":0,"located":0}],
                         "accessPoints":[
                           {"id":90,"name":"Paso LC-31","kind":"LEVEL_CROSSING","trackId":7,"trackName":"VIA 1","kp":"17550.000",
                            "latitude":31.6695,"longitude":34.5744,"enabled":true},
                           {"id":91,"name":"Otro","kind":"KIND_OF_TOMORROW","latitude":31.67,"longitude":34.58}]}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/tracks/map"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        TracksMapDto map = asUser(() -> trackClient.map(4L, List.of(7L, 8L)));
        TracksMapDto whole = asUser(() -> trackClient.map(null, null));

        assertEquals(3, map.profiles());
        assertEquals(2, map.located());
        assertEquals(List.of("VIA 1", "VIA 2"), map.tracks().stream().map(TracksMapDto.Track::name).toList());
        TracksMapDto.Track first = map.tracks().getFirst();
        assertEquals("EP4", first.executionPackageName());
        assertEquals(new TracksMapDto.Pole(71L, "P-01", "17525.000", new BigDecimal("31.669342"), new BigDecimal("34.574119"), "HEB",
                true, 0, false), first.poles().getFirst());
        assertEquals("17580.5", first.poles().get(1).kp(), "un KP que llega como numero se lee igual");
        assertTrue(first.poles().get(1).joinsPrevious());
        assertEquals(List.of(true, true, false), first.poles().stream().map(TracksMapDto.Pole::hasCoordinates).toList());
        assertTrue(map.tracks().getLast().poles().isEmpty(), "una via sin la lista de postes es una via sin postes");
        assertEquals(List.of("LEVEL_CROSSING", "KIND_OF_TOMORROW"), map.accessPoints().stream().map(TracksMapDto.AccessPoint::kind).toList());
        assertEquals("VIA 1", map.accessPoints().getFirst().trackName());
        assertNull(whole.profiles());
        assertTrue(whole.tracks().isEmpty() && whole.accessPoints().isEmpty());
        server.verify();
    }

    /**
     * Las coordenadas de un perfil son dos campos mas del maestro: se leen como numeros y vuelven en el PUT como se
     * leyeron o como se cambiaron, y vaciadas viajan a {@code null} (el maestro se devuelve entero).
     */
    @Test
    void theCoordinatesOfAProfileTravelBothWays() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/7"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":7,"profileId":"P-007","kp":"12.345","trackId":3,"latitude":31.669342,"longitude":34.574119,"versionNumber":2}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/7"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.latitude").value(31.669342))
                .andExpect(jsonPath("$.longitude").value(34.58))
                .andExpect(jsonPath("$.versionNumber").value(2))
                .andRespond(withSuccess("{\"id\":7,\"latitude\":31.669342,\"longitude\":34.58,\"versionNumber\":3}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/7"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(content().string(containsString("\"latitude\":null")))
                .andExpect(content().string(containsString("\"longitude\":null")))
                .andRespond(withSuccess("{\"id\":7,\"versionNumber\":4}", MediaType.APPLICATION_JSON));

        ProfileDto profile = asUser(() -> profileClient.findById(7L));
        assertEquals(new BigDecimal("31.669342"), profile.getLatitude());
        assertEquals(new BigDecimal("34.574119"), profile.getLongitude());
        assertFalse(profile.extras().containsKey("latitude"), "es un campo, no un extra que viaje dos veces");

        profile.setLongitude(new BigDecimal("34.58"));
        ProfileDto saved = asUser(() -> profileClient.update(7L, profile));
        assertEquals(new BigDecimal("34.58"), saved.getLongitude());
        saved.setLatitude(null);
        saved.setLongitude(null);
        assertNull(asUser(() -> profileClient.update(7L, saved)).getLatitude());
        server.verify();
    }

    /** El KP como en el layout (y en mto-frontend): km+m, con su signo y sin ceros de mas; lo que no es un numero, tal cual. */
    @Test
    void aKpIsSaidAsInTheLayout() {
        assertEquals(List.of("17+525", "153+948.6", "-0+077.96", "0+012.345", "0+013", "0+000", "1+001", "1+000", "", "KP?"),
                Stream.of("17525.000", "153948.600", "-77.960", "12.345", "13.000", "0", "1000.9996", "999.9996", null, "KP?")
                        .map(KpFormat::format).toList());
        assertEquals("17-1.20 (kp 17+525)", KpFormat.profileLabel("17-1.20", "17525.000"));
        assertEquals("17-1.20", KpFormat.profileLabel("17-1.20", " "));
        // Lo que lo trae como numero (un punto de acceso a la via), igual.
        assertEquals("110+176", KpFormat.format(new BigDecimal("110176.000")));
        assertEquals("-0+077.96", KpFormat.format(new BigDecimal("-77.960")));
        assertEquals("", KpFormat.format((BigDecimal) null));
    }

    @Test
    void lovReferencesTravelAsIdAndCodeAndACreateHasNoId() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.profileId").value("P-9"))
                .andExpect(jsonPath("$.kp").value("10.500"))
                .andExpect(jsonPath("$.trackId").value(3))
                .andExpect(jsonPath("$.poleType.id").value(5))
                .andExpect(jsonPath("$.poleType.code").value("PT1"))
                .andExpect(jsonPath("$.poleType.description").doesNotExist())
                .andExpect(jsonPath("$.sectionings[1].code").value("P50"))
                .andExpect(jsonPath("$.span").value(47.97))
                .andExpect(jsonPath("$.id").value(nullValue()))
                .andExpect(jsonPath("$.cantilevers").value(nullValue()))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body("""
                        {"id":99,"profileId":"P-9","kp":"10.500","trackId":3,
                         "poleType":{"id":5,"code":"PT1","description":"Poste 1","type":"PoleType","enabled":true},
                         "sectionings":[{"id":1,"code":"A/S"},{"id":2,"code":"P50"}],"cantilevers":[],"versionNumber":0}
                        """));

        ProfileDto profile = new ProfileDto();
        profile.setProfileId("P-9");
        profile.setKp("10.500");
        profile.setTrackId(3L);
        profile.setPoleType(new LovRef(5L, "PT1", null));
        profile.setSectionings(List.of(new LovRef(1L, "A/S", "Aguja"), new LovRef(2L, "P50", null)));
        profile.setSpan(new BigDecimal("47.970"));

        ProfileDto created = asUser(() -> profileClient.save(profile));

        assertEquals(99L, created.getId());
        assertEquals(new LovRef(5L, "PT1", null), created.getPoleType(), "la igualdad de una referencia es por id");
        assertEquals("Poste 1", created.getPoleType().description());
        assertEquals(2, created.getSectionings().size());
        server.verify();
    }

    @Test
    void businessEntitiesAreListedForTheExecutionPackagePicker() {
        server.expect(requestTo(GATEWAY + "/api/configuration/business-entities"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [{"id":1,"identificationNumber":"A12345678","name":"Constructora Norte","code":"CN","comercialEntityType":{"code":"X"}}]
                        """, MediaType.APPLICATION_JSON));

        List<BusinessEntityDto> companies = asUser(() -> businessEntityClient.findAll());

        assertEquals("Constructora Norte (A12345678)", companies.getFirst().label());
    }

    // --- Trabajos en segundo plano ---------------------------------------------------------------

    private static final UUID JOB_ID = UUID.fromString("6f1c0000-0000-4000-8000-000000000001");

    @Test
    void importPostsTheFileAsAMultipartPartWithDryRunInTheQuery() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/jobs/import?dryRun=true"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.MULTIPART_FORM_DATA))
                .andExpect(content().string(containsString("name=\"file\"; filename=\"profile-master.xlsx\"")))
                .andExpect(content().string(containsString("PK-xlsx-bytes")))
                .andRespond(withStatus(HttpStatus.ACCEPTED).contentType(MediaType.APPLICATION_JSON).body("""
                        {"id":"6f1c0000-0000-4000-8000-000000000001","type":"PROFILE_IMPORT","status":"PENDING",
                         "createdAt":"2026-08-27T09:12:03Z","processedItems":0,"successfulItems":0,"failedItems":0}
                        """));

        UploadedFile file = new UploadedFile("profile-master.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "PK-xlsx-bytes".getBytes(StandardCharsets.UTF_8));
        JobDto job = asUser(() -> jobsClient.importProfiles(file.asResource(), true));

        assertEquals(JOB_ID, job.id());
        assertEquals(JobType.PROFILE_IMPORT, job.type());
        assertEquals(JobStatus.PENDING, job.status());
        assertEquals(Optional.of(JobFamily.PROFILE_JOBS), job.family());
        assertTrue(job.itemErrors().isEmpty(), "lo omitido llega vacio, no nulo");
        assertFalse(job.isDownloadable());
        server.verify();
    }

    /** README_ASYNC_JOBS §4: sin cupo el servicio responde 429, y el trabajo rechazado viaja en el cuerpo. */
    @Test
    void a429CarriesTheRejectedJobAndTheRetryAfter() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/jobs/export?trackId=3&mapperType=basic"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.RETRY_AFTER, "30")
                        .header("X-Correlation-Id", "corr-7")
                        .body("""
                                {"id":"6f1c0000-0000-4000-8000-000000000001","type":"PROFILE_EXPORT","status":"REJECTED",
                                 "createdAt":"2026-08-27T09:12:03Z","trackId":3,"mapperType":"basic",
                                 "processedItems":0,"successfulItems":0,"failedItems":0}
                                """));

        TooManyRequestsApiException rejected = assertThrows(TooManyRequestsApiException.class,
                () -> asUser(() -> jobsClient.exportProfiles(3L, "basic")));

        assertEquals(Duration.ofSeconds(30), rejected.getRetryAfter().orElseThrow());
        assertEquals("corr-7", rejected.getCorrelationId());
        JobDto job = new JsonMapper().readValue(rejected.getBody(), JobDto.class);
        assertEquals(JobStatus.REJECTED, job.status());
        assertEquals(3L, job.trackId());
        server.verify();
    }

    @Test
    void statusIsAskedUnderTheFamilyPrefixAndAFileComesBackWithItsHeaders() {
        server.expect(requestTo(GATEWAY + "/api/configuration/master-data/republish/" + JOB_ID))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":"6f1c0000-0000-4000-8000-000000000001","type":"MASTER_DATA_REPUBLISH","status":"RUNNING",
                         "createdAt":"2026-08-27T09:12:03Z","startedAt":"2026-08-27T09:12:04Z","totalItems":11715,
                         "processedItems":500,"successfulItems":500,"failedItems":0}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/lovs/jobs/" + JOB_ID + "/file"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"dryRun\":true}", MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"lov-import-report.json\""));

        JobDto running = asUser(() -> jobsClient.status(JobFamily.REPUBLISH, JOB_ID));
        assertEquals(11715, running.totalItems());
        assertFalse(running.isTerminal());
        assertFalse(running.isDownloadable(), "un republicado no produce fichero");

        ResponseEntity<byte[]> file = asUser(() -> jobsClient.file(JobFamily.LOV_JOBS, JOB_ID));
        assertEquals("{\"dryRun\":true}", new String(file.getBody(), StandardCharsets.UTF_8));
        assertEquals("lov-import-report.json", file.getHeaders().getContentDisposition().getFilename());
        assertThrows(IllegalArgumentException.class, () -> jobsClient.file(JobFamily.REPUBLISH, JOB_ID));
        server.verify();
    }

    /**
     * Lo que contiene cada formato de exportacion se lee del servicio, con sus columnas en orden (lo que
     * falta, vacio; lo desconocido, ignorado), y la plantilla de cada importacion llega como fichero bajo
     * su familia; el republicado no tiene.
     */
    @Test
    void theExportFormatsAndTheImportTemplatesAreReadFromTheService() {
        String xlsx = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/jobs/export/formats"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [{"name":"basic","title":"Básico","summary":"El perfil, su KP y su vía.","defaultFormat":true,
                          "columns":[{"name":"profileId","description":"El identificador del perfil.","example":"17-1.20"},{"name":"kp"},{}],
                          "fileType":"CSV (.csv)","separator":";","encoding":"UTF-8, sin BOM","headerRow":true,"missingValue":"N/A",
                          "rowOrder":"Por KP.","sample":"profileId;kp;track\\n17-1.20;17858.000;VIA 1","notes":["Sin comillas."],"estreno":1},
                         {"name":"technical"}]
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/jobs/import/template"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(new byte[]{0x50, 0x4b}, MediaType.parseMediaType(xlsx))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"plantilla-maestro-perfiles.xlsx\""));
        server.expect(requestTo(GATEWAY + "/api/configuration/lovs/jobs/import/template"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(new byte[]{0x50, 0x4b, 0x03}, MediaType.parseMediaType(xlsx)));

        List<ExportFormatDto> formats = asUser(jobsClient::exportFormats);
        assertEquals(List.of("basic", "technical"), formats.stream().map(ExportFormatDto::name).toList());
        ExportFormatDto basic = formats.getFirst();
        assertEquals("Básico", basic.titleOrName());
        assertTrue(basic.byDefault());
        assertEquals(List.of(new ExportFormatDto.Column("profileId", "El identificador del perfil.", "17-1.20"),
                new ExportFormatDto.Column("kp", null, null)), basic.columnsOrEmpty());
        assertEquals(List.of("CSV (.csv)", "Separador «;»", "UTF-8, sin BOM", "Con cabecera", "Vacio: N/A"), basic.facts());
        assertEquals("profileId;kp;track\n17-1.20;17858.000;VIA 1", basic.sample());
        ExportFormatDto technical = formats.get(1);
        assertEquals("technical", technical.titleOrName(), "sin titulo, su nombre");
        assertFalse(technical.byDefault());
        assertTrue(technical.columnsOrEmpty().isEmpty());
        assertTrue(technical.notesOrEmpty().isEmpty());
        assertEquals(List.of("Con cabecera"), technical.facts(), "sin la clave, con cabecera: es lo que escribe");

        ResponseEntity<byte[]> profiles = asUser(() -> jobsClient.importTemplate(JobFamily.PROFILE_JOBS));
        assertEquals("plantilla-maestro-perfiles.xlsx", profiles.getHeaders().getContentDisposition().getFilename());
        assertEquals(xlsx, profiles.getHeaders().getContentType().toString());
        ResponseEntity<byte[]> lovs = asUser(() -> jobsClient.importTemplate(JobFamily.LOV_JOBS));
        assertEquals(3, lovs.getBody().length);
        assertThrows(IllegalArgumentException.class, () -> jobsClient.importTemplate(JobFamily.REPUBLISH));
        server.verify();
    }

    /** Los puntos de acceso a la via se republican como los perfiles: acotados por via, sin estacion. */
    @Test
    void republishingTheAccessPointsCanBeNarrowedToATrack() {
        server.expect(requestTo(GATEWAY + "/api/configuration/master-data/republish?entity=track-access-point&trackId=3"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.ACCEPTED).contentType(MediaType.APPLICATION_JSON).body("""
                        {"id":"6f1c0000-0000-4000-8000-000000000001","type":"MASTER_DATA_REPUBLISH","status":"PENDING",
                         "createdAt":"2026-10-17T09:12:03Z","trackId":3,"totalItems":4,"processedItems":0,"successfulItems":0,"failedItems":0}
                        """));

        JobDto job = asUser(() -> jobsClient.republish("track-access-point", 3L, null));

        assertEquals(JobType.MASTER_DATA_REPUBLISH, job.type());
        assertEquals(Optional.of(JobFamily.REPUBLISH), job.family());
        assertEquals(3L, job.trackId());
        server.verify();
    }

    @Test
    void whatIsDownloadableDependsOnTheTypeAndTheStatus() {
        JobDto export = new JobDto(JOB_ID, JobType.PROFILE_EXPORT, JobStatus.COMPLETED, null, null, null, 3L, "basic", 10, 10, 10, 0, null, null, null);
        JobDto importWithErrors = new JobDto(JOB_ID, JobType.PROFILE_IMPORT, JobStatus.COMPLETED_WITH_ERRORS, null, null, null, null, null, 10, 10, 8, 2, null, null, null);
        JobDto exportWithErrors = new JobDto(JOB_ID, JobType.PROFILE_EXPORT, JobStatus.COMPLETED_WITH_ERRORS, null, null, null, 3L, null, 10, 10, 8, 2, null, null, null);

        assertTrue(export.isDownloadable());
        assertEquals("perfiles-via-3.csv", export.suggestedFileName());
        assertTrue(importWithErrors.isDownloadable(), "el fichero de una importacion es el informe de sus errores");
        assertFalse(exportWithErrors.isDownloadable(), "un CSV a medias no es un CSV");
    }

    @Test
    void theJobHistoryIsReadPagedWithOptionalTypeAndStatus() {
        server.expect(requestTo(GATEWAY + "/api/configuration/jobs?page=0&size=20&type=PROFILE_EXPORT&status=COMPLETED"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"content":[{"id":"6f1c0000-0000-4000-8000-000000000001","type":"PROFILE_EXPORT","status":"COMPLETED",
                          "createdAt":"2026-08-27T09:12:03Z","finishedAt":"2026-08-27T09:12:09Z","trackId":3,"mapperType":"basic",
                          "totalItems":10,"processedItems":10,"successfulItems":10,"failedItems":0}],
                         "page":{"size":20,"number":0,"totalElements":41,"totalPages":3}}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/jobs?page=2&size=20"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"content":[],"page":{"size":20,"number":2,"totalElements":41,"totalPages":3}}
                        """, MediaType.APPLICATION_JSON));

        PageResponse<JobDto> page = asUser(() -> jobsClient.list(0, 20, JobType.PROFILE_EXPORT, JobStatus.COMPLETED));
        assertEquals(41, page.page().totalElements());
        JobDto job = page.content().getFirst();
        assertEquals(JOB_ID, job.id());
        assertTrue(job.isDownloadable(), "la fila basta para saber si hay fichero");
        assertTrue(job.itemErrors().isEmpty(), "la fila no trae los errores por elemento");

        PageResponse<JobDto> last = asUser(() -> jobsClient.list(2, 20, null, null));
        assertTrue(last.content().isEmpty());
        server.verify();
    }

    /**
     * La lista ensena los trabajos de todas las familias, asi que un tipo o un estado que
     * mto-configuration estrene llega antes que esta aplicacion: se lee como {@code UNKNOWN} y no
     * rompe la pagina. Un tipo desconocido no tiene familia, asi que ni se consulta por separado ni
     * se descarga; un estado desconocido se da por terminado y deja de consultarse.
     */
    @Test
    void aJobOfATypeOrStatusThisVersionDoesNotKnowIsReadAsUnknown() {
        server.expect(requestTo(GATEWAY + "/api/configuration/jobs?page=0&size=20"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"content":[{"id":"6f1c0000-0000-4000-8000-000000000001","type":"TRACK_EXPORT","status":"COMPLETED",
                                     "processedItems":10,"successfulItems":10,"failedItems":0},
                                    {"id":"6f1c0000-0000-4000-8000-000000000002","type":"PROFILE_EXPORT","status":"PAUSED",
                                     "trackId":3,"processedItems":4,"successfulItems":4,"failedItems":0}],
                         "page":{"size":20,"number":0,"totalElements":2,"totalPages":1}}
                        """, MediaType.APPLICATION_JSON));

        List<JobDto> jobs = asUser(() -> jobsClient.list(0, 20, null, null)).content();

        JobDto newType = jobs.get(0);
        assertEquals(JobType.UNKNOWN, newType.type());
        assertEquals("Desconocido", newType.type().label());
        assertTrue(newType.family().isEmpty());
        assertFalse(newType.isDownloadable(), "sin familia no hay a quien pedir el fichero");
        JobDto newStatus = jobs.get(1);
        assertEquals(JobStatus.UNKNOWN, newStatus.status());
        assertTrue(newStatus.isTerminal(), "un estado desconocido deja de consultarse");
        assertFalse(newStatus.isDownloadable());
        assertEquals(Optional.of(JobFamily.PROFILE_JOBS), newStatus.family());
        assertFalse(JobType.selectable().contains(JobType.UNKNOWN));
        assertEquals(6, JobType.selectable().size());
        assertFalse(JobStatus.selectable().contains(JobStatus.UNKNOWN));
        assertEquals(6, JobStatus.selectable().size());
        server.verify();
    }

    /** README_API.md §4: en una referencia a catalogo, null es «no la toques» y {} la vacia. */
    @Test
    void aClearedLovReferenceTravelsAsAnEmptyObjectAndAnUntouchedOneAsNull() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/7"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.poleType").isMap())
                .andExpect(jsonPath("$.poleType").isEmpty())
                .andExpect(jsonPath("$.supportType.id").value(5))
                .andExpect(jsonPath("$.foundation").value(nullValue()))
                .andRespond(withSuccess("{\"id\":7,\"versionNumber\":3}", MediaType.APPLICATION_JSON));

        ProfileDto profile = new ProfileDto();
        profile.setId(7L);
        profile.setPoleType(new LovRef(null, null, null));
        profile.setSupportType(new LovRef(5L, "ST1", "Soporte 1"));

        asUser(() -> profileClient.update(7L, profile));
        server.verify();
    }

    /**
     * mto-configuration V25: el estado normal y el accionamiento van y vuelven, y un seccionador sin
     * poste (los de los porticos de subestacion, los de puesta a tierra) lleva el perfil a null.
     */
    @Test
    void aDisconnectorTravelsWithItsNormalStateItsDriveAndWithoutAPole() {
        DisconnectorClient disconnectors = GatewayClientConfiguration.proxyFactory(restClient).createClient(DisconnectorClient.class);
        server.expect(requestTo(GATEWAY + "/api/configuration/disconnectors/5"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":5,"name":"HSA-FP1.1","onLoad":false,"normallyOpen":true,"driveType":"MOTOR",
                         "stationId":12,"profileId":null,"kp":"98375.5","trackId":3,
                         "disconnectorFunction":{"id":9,"code":"Disc"},"versionNumber":2}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/disconnectors/5"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.normallyOpen").value(false))
                .andExpect(jsonPath("$.driveType").value("MANUAL"))
                .andExpect(jsonPath("$.profileId").value(nullValue()))
                .andExpect(jsonPath("$.kp").value("98375.5"))
                .andExpect(jsonPath("$.trackId").value(3))
                .andExpect(jsonPath("$.versionNumber").value(2))
                .andRespond(withSuccess("{\"id\":5,\"versionNumber\":3}", MediaType.APPLICATION_JSON));

        DisconnectorDto read = asUser(() -> disconnectors.findById(5L));
        assertEquals(Boolean.TRUE, read.getNormallyOpen());
        assertEquals(DisconnectorDriveType.MOTOR, read.getDriveType());
        assertNull(read.getProfileId());
        assertEquals("", read.profileLabel(), "sin poste no hay perfil que ensenar");
        assertEquals("98375.5", read.getKp(), "sin poste, su propio KP (V26)");
        assertEquals(3L, read.getTrackId());

        read.setNormallyOpen(false);
        read.setDriveType(DisconnectorDriveType.MANUAL);
        asUser(() -> disconnectors.update(5L, read));
        server.verify();
    }

    /**
     * Un seccionador en plena via, en una zona neutra o en una subestacion no es de ninguna estacion:
     * llega con {@code stationId} a null y vuelve asi, y quitarsela a uno que la tenia es mandarla a
     * {@code null}, porque el {@code PUT} sustituye la fila entera.
     */
    @Test
    void aDisconnectorTravelsWithoutAStation() {
        DisconnectorClient disconnectors = GatewayClientConfiguration.proxyFactory(restClient).createClient(DisconnectorClient.class);
        server.expect(requestTo(GATEWAY + "/api/configuration/disconnectors/5"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":5,"name":"KAF-NS1","onLoad":false,"stationId":null,"profileId":null,"kp":"98375.5",
                         "trackId":3,"disconnectorFunction":{"id":9,"code":"Disc"},"versionNumber":2}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/disconnectors/5"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.stationId").value(nullValue()))
                .andExpect(jsonPath("$.trackId").value(3))
                .andRespond(withSuccess("{\"id\":5,\"versionNumber\":3}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/disconnectors/6"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":6,"name":"SEC-6","onLoad":true,"stationId":12,"profileId":7,"profileCode":"P-007",
                         "disconnectorFunction":{"id":9,"code":"Disc"},"versionNumber":4}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/disconnectors/6"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.stationId").value(nullValue()))
                .andExpect(jsonPath("$.profileId").value(7))
                .andRespond(withSuccess("{\"id\":6,\"versionNumber\":5}", MediaType.APPLICATION_JSON));

        DisconnectorDto withoutStation = asUser(() -> disconnectors.findById(5L));
        assertNull(withoutStation.getStationId());
        assertEquals(3L, withoutStation.getTrackId(), "su via propia es lo que lo situa");
        asUser(() -> disconnectors.update(5L, withoutStation));

        DisconnectorDto onAPole = asUser(() -> disconnectors.findById(6L));
        onAPole.setStationId(null);
        asUser(() -> disconnectors.update(6L, onAPole));
        server.verify();
    }

    /**
     * mto-configuration V27: uno que pone dos vias en paralelo lleva la otra, tambien con poste. Va y
     * vuelve por id, y quitarla es mandarla a {@code null}: el {@code PUT} sustituye la fila entera.
     */
    @Test
    void aParallelingDisconnectorTravelsWithItsConnectedTrack() {
        DisconnectorClient disconnectors = GatewayClientConfiguration.proxyFactory(restClient).createClient(DisconnectorClient.class);
        server.expect(requestTo(GATEWAY + "/api/configuration/disconnectors/5"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":5,"name":"SEC-B01","onLoad":false,"stationId":12,"profileId":7,"profileCode":"P-007",
                         "profileKp":"12.345","kp":null,"trackId":null,"connectedTrackId":4,
                         "disconnectorFunction":{"id":9,"code":"Disc/PP"},"versionNumber":2}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/disconnectors/5"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.profileId").value(7))
                .andExpect(jsonPath("$.connectedTrackId").value(4))
                .andRespond(withSuccess("{\"id\":5,\"connectedTrackId\":4,\"versionNumber\":3}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/disconnectors/5"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.connectedTrackId").value(nullValue()))
                .andExpect(jsonPath("$.versionNumber").value(3))
                .andRespond(withSuccess("{\"id\":5,\"versionNumber\":4}", MediaType.APPLICATION_JSON));

        DisconnectorDto read = asUser(() -> disconnectors.findById(5L));
        assertEquals(7L, read.getProfileId());
        assertEquals(4L, read.getConnectedTrackId(), "con poste tambien: es del seccionador, no del perfil");

        DisconnectorDto saved = asUser(() -> disconnectors.update(5L, read));
        assertEquals(4L, saved.getConnectedTrackId());
        read.setConnectedTrackId(null);
        read.setVersionNumber(saved.getVersionNumber());
        asUser(() -> disconnectors.update(5L, read));
        server.verify();
    }

    /**
     * mto-configuration V28 (README_API.md §4 quinquies): los puntos de acceso a la via se filtran por la
     * via, la clase y el estado en el cuerpo del {@code /filter}; sus decimales son numeros JSON (el KP en
     * metros, las toneladas y las coordenadas), y vuelven enteros, con su version y lo que la UI no conoce.
     * Quitarle la estacion es mandarla a {@code null}; la clase y el lado vuelven como se leyeron, tambien
     * uno que esta version no conoce; un nombre repetido en la via es el 409 BUS-002, y borrar es logico (204).
     */
    @Test
    void trackAccessPointsAreFilteredAndTravelWholeWithTheirDecimalsAsNumbers() {
        TrackAccessPointClient accessPoints = GatewayClientConfiguration.proxyFactory(restClient).createClient(TrackAccessPointClient.class);
        server.expect(requestTo(matchesRegex("http://gateway/api/configuration/track-access-points/filter\\?page=0&size=50&sort=kp(,|%2C)asc")))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"searchText\":\"km\",\"trackId\":3,\"kind\":\"PREPARED_ACCESS\",\"enabled\":true}",
                        org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withSuccess("""
                        {"content":[{"id":77,"name":"Acceso km 110+176","trackId":3,"stationId":12,"kp":110176.000,"kind":"PREPARED_ACCESS",
                                     "side":"LEFT","roadRailAccess":true,"maxAxleLoadT":12.500,"maxGrossWeightT":40.000,
                                     "latitude":31.669342,"longitude":34.574119,"enabled":true,"versionNumber":4,
                                     "versionDate":"2026-10-17T07:00:00","brandNewField":"x"}],
                         "page":{"size":50,"number":0,"totalElements":1,"totalPages":1}}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/track-access-points/77"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.name").value("Acceso km 110+180"))
                .andExpect(jsonPath("$.trackId").value(3))
                .andExpect(jsonPath("$.stationId").value(nullValue()))
                .andExpect(jsonPath("$.kind").value("PREPARED_ACCESS"))
                .andExpect(jsonPath("$.side").value("BOTH"))
                .andExpect(jsonPath("$.roadRailAccess").value(true))
                .andExpect(jsonPath("$.versionNumber").value(4))
                .andExpect(jsonPath("$.brandNewField").value("x"))
                .andExpect(content().string(containsString("\"kp\":110176.000")))
                .andExpect(content().string(containsString("\"maxAxleLoadT\":12.500")))
                .andExpect(content().string(containsString("\"latitude\":31.669342")))
                .andExpect(content().string(containsString("\"longitude\":34.574119")))
                .andRespond(withSuccess("{\"id\":77,\"name\":\"Acceso km 110+180\",\"trackId\":3,\"kind\":\"PREPARED_ACCESS\",\"side\":\"BOTH\","
                        + "\"roadRailAccess\":true,\"enabled\":true,\"versionNumber\":5}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/track-access-points/78"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":78,"name":"Rampa del puerto","trackId":3,"stationId":null,"kp":null,"kind":"FERRY_RAMP","side":"UPSTREAM",
                         "roadRailAccess":false,"enabled":true,"versionNumber":1}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/track-access-points/78"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.kind").value("FERRY_RAMP"))
                .andExpect(jsonPath("$.side").value("UPSTREAM"))
                .andExpect(jsonPath("$.roadRailAccess").value(false))
                .andRespond(withSuccess("{\"id\":78,\"versionNumber\":2}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/track-access-points"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.id").value(nullValue()))
                .andExpect(jsonPath("$.roadRailAccess").value(true))
                .andExpect(jsonPath("$.enabled").value(true))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .body("""
                                {"type":"https://api.mto-configuration/errors/bus-002","title":"Regla de negocio incumplida","status":409,
                                 "detail":"La operación entra en conflicto con un registro existente: valor único repetido o referencia en uso",
                                 "instance":"/api/v1/configuration/track-access-points","code":"BUS-002","traceId":"t-tap"}
                                """));
        server.expect(requestTo(GATEWAY + "/api/configuration/track-access-points/77"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        PageResponse<TrackAccessPointDto> page = asUser(() -> accessPoints.filter(0, 50, List.of("kp,asc"),
                MasterFilters.of("searchText", " km ", "trackId", 3L, "kind", TrackAccessPointKind.PREPARED_ACCESS.name(), "enabled", true,
                        "stationName", " ")));
        TrackAccessPointDto read = page.content().getFirst();
        assertEquals("Acceso km 110+176", read.getName());
        assertEquals(new java.math.BigDecimal("110176.000"), read.getKp());
        assertEquals("PREPARED_ACCESS", read.getKind());
        assertEquals("Acceso preparado", TrackAccessPointKind.labelOf(read.getKind()));
        assertEquals("LEFT", read.getSide());
        assertEquals("Izquierda", TrackAccessPointSide.labelOf(read.getSide()));
        assertEquals(new java.math.BigDecimal("12.500"), read.getMaxAxleLoadT());
        assertEquals(new java.math.BigDecimal("31.669342"), read.getLatitude());
        assertEquals("x", read.extras().get("brandNewField"));

        read.setName("Acceso km 110+180");
        read.setStationId(null);
        read.setSide(TrackAccessPointSide.BOTH.name());
        TrackAccessPointDto saved = asUser(() -> accessPoints.save(read));
        assertEquals(5, saved.getVersionNumber());

        TrackAccessPointDto unknown = asUser(() -> accessPoints.findById(78L));
        assertEquals("FERRY_RAMP", TrackAccessPointKind.labelOf(unknown.getKind()), "un valor nuevo se ensena crudo");
        assertEquals("UPSTREAM", TrackAccessPointSide.labelOf(unknown.getSide()));
        asUser(() -> accessPoints.save(unknown));

        TrackAccessPointDto repeated = new TrackAccessPointDto();
        repeated.setName("Acceso km 110+180");
        repeated.setTrackId(3L);
        repeated.setKind(TrackAccessPointKind.LEVEL_CROSSING.name());
        repeated.setSide(TrackAccessPointSide.RIGHT.name());
        ConflictApiException conflict = assertThrows(ConflictApiException.class, () -> asUser(() -> accessPoints.save(repeated)));
        assertEquals("BUS-002", conflict.getProblem().code(), "un nombre repetido en la via");
        asUser(() -> {
            accessPoints.delete(77L);
            return null;
        });
        server.verify();
    }

    /**
     * README_API.md §4: la coleccion de hijos que se manda es el estado final. Los seccionadores del
     * poste (varios desde el V29) no son hijos: el servicio los ignora al escribir y vuelven como se leyeron.
     */
    @Test
    void aProfileTravelsWithItsTypedCantileversTheirSteadyArmAndItsDisconnectors() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/7"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":7,"profileId":"P-007","kp":"12.345","trackId":3,"versionNumber":2,
                         "disconnector":{"id":5,"name":"SEC-1","onLoad":true,"stationId":12,"profileId":7,
                                         "profileCode":"P-007","profileKp":"12.345","disconnectorFunction":{"id":9,"code":"Disc"}},
                         "disconnectors":[{"id":5,"name":"SEC-1","onLoad":true,"stationId":12,"profileId":7,
                                           "profileCode":"P-007","profileKp":"12.345","disconnectorFunction":{"id":9,"code":"Disc"}},
                                          {"id":6,"name":"SEC-2","profileId":7,"disconnectorFunction":{"id":10,"code":"SurgeA"}}],
                         "cantilevers":[{"id":21,"cwHeight":5300,"stagger":200,"cantileverType":{"id":4,"code":"CT1"},"profileId":7,
                                         "steadyArm":{"id":31,"length":1200,"steadyArmType":{"id":6,"code":"SA1"},"cantileverId":21,"armFieldOfTomorrow":true}}]}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/7"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.cantilevers.length()").value(2))
                .andExpect(jsonPath("$.cantilevers[0].id").value(21))
                .andExpect(jsonPath("$.cantilevers[0].cantileverType.code").value("CT1"))
                .andExpect(jsonPath("$.cantilevers[0].steadyArm.length").value(1200))
                .andExpect(jsonPath("$.cantilevers[0].steadyArm.armFieldOfTomorrow").value(true))
                .andExpect(jsonPath("$.cantilevers[1].id").value(nullValue()))
                .andExpect(jsonPath("$.cantilevers[1].cantileverType.code").value("CT2"))
                .andExpect(jsonPath("$.cantilevers[1].steadyArm").value(nullValue()))
                .andExpect(jsonPath("$.disconnector.id").value(5))
                .andExpect(jsonPath("$.disconnector.name").value("SEC-1"))
                .andExpect(jsonPath("$.disconnectors.length()").value(2))
                .andExpect(jsonPath("$.disconnectors[1].id").value(6))
                .andExpect(jsonPath("$.disconnectors[1].disconnectorFunction.code").value("SurgeA"))
                .andExpect(jsonPath("$.disconnectorsOnThePole").doesNotExist())
                .andRespond(withSuccess("{\"id\":7,\"versionNumber\":3}", MediaType.APPLICATION_JSON));

        ProfileDto profile = asUser(() -> profileClient.findById(7L));
        assertEquals("SEC-1", profile.getDisconnector().getName());
        assertEquals("P-007 (kp 0+012.345)", profile.getDisconnector().profileLabel(), "el KP como en el layout, en km+m");
        assertEquals(List.of("SEC-1", "SEC-2"), profile.getDisconnectors().stream().map(DisconnectorDto::getName).toList());
        assertFalse(profile.extras().containsKey("disconnectors"), "es un campo, no un extra que viaje dos veces");
        assertEquals(1200L, profile.getCantilevers().getFirst().getSteadyArm().getLength());

        CantileverDto added = new CantileverDto();
        added.setCantileverType(new LovRef(8L, "CT2", null));
        List<CantileverDto> cantilevers = new ArrayList<>(profile.getCantilevers());
        cantilevers.add(added);
        profile.setCantilevers(cantilevers);
        ProfileDto saved = asUser(() -> profileClient.update(7L, profile));

        assertEquals(3, saved.getVersionNumber());
        server.verify();
    }

    // --- Usuarios: mto-users a traves del gateway --------------------------------------------------

    private static final String USERS = GATEWAY + "/api/users";

    private static final String ANA = """
            {"id":"u-1","username":"ana.nueva","firstName":"Ana","lastName":"Nueva","email":"ana@mto.local",
             "emailVerified":true,"enabled":true,"createdAt":"2026-09-21T10:00:00Z",
             "attributes":{"dept":["taller"]},"requiredActions":["UPDATE_PASSWORD"],"unknownTomorrow":1}
            """;

    private static CreateUserRequest newUser(String username) {
        return new CreateUserRequest(username, null, null, null, null, null, null, null, null);
    }

    @Test
    void userSearchSendsTheKeycloakStyleOffsetAndReadsThePageWithItsTotal() {
        server.expect(requestTo(USERS + "?search=ana&enabled=true&first=50&max=50"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"content\":[" + ANA + "],\"first\":50,\"max\":50,\"total\":123}", MediaType.APPLICATION_JSON));

        UsersPage<UserDto> page = asUser(() -> usersClient.search("ana", null, null, true, null, null, 50, 50));

        assertEquals(123, page.total());
        assertEquals(50, page.first());
        UserDto ana = page.content().getFirst();
        assertEquals("u-1", ana.id());
        assertEquals("Ana Nueva", ana.fullName());
        assertEquals(List.of("taller"), ana.attributes().get("dept"));
        assertEquals(List.of("UPDATE_PASSWORD"), ana.requiredActions());
        assertTrue(ana.isEnabled());
        server.verify();
    }

    /** mto-users marca las cuentas de servicio; sin la clave (un servicio anterior) nadie lo es, tampoco por el nombre. */
    @Test
    void aUserSaysWhetherItIsAServiceAccountAndWithoutTheKeyItIsNot() {
        String account = "{\"id\":\"svc-1\",\"username\":\"service-account-mto-users-svc\",\"enabled\":true,\"serviceAccount\":true}";
        String person = "{\"id\":\"u-2\",\"username\":\"bruno\",\"enabled\":true,\"serviceAccount\":false}";
        String older = "{\"id\":\"svc-9\",\"username\":\"service-account-mto-field-svc\",\"enabled\":true}";
        server.expect(requestTo(USERS + "?first=0&max=50")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"content\":[" + account + "," + person + "," + older + "," + ANA + "],\"first\":0,\"max\":50,\"total\":4}",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(USERS + "/svc-1")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(account, MediaType.APPLICATION_JSON));

        List<UserDto> users = asUser(() -> usersClient.search(null, null, null, null, null, null, 0, 50)).content();
        UserDto read = asUser(() -> usersClient.get("svc-1"));

        assertTrue(users.get(0).isServiceAccount());
        assertFalse(users.get(1).isServiceAccount());
        assertNull(users.get(2).serviceAccount());
        assertFalse(users.get(2).isServiceAccount(), "sin la clave no se adivina por el nombre");
        assertFalse(users.get(3).isServiceAccount());
        assertTrue(read.isServiceAccount());
        assertTrue(UserDto.isReservedUsername("service-account-nuevo"));
        assertTrue(UserDto.isReservedUsername(" Service-Account-Nuevo"), "sin distinguir mayusculas");
        assertFalse(UserDto.isReservedUsername("servicio"));
        assertFalse(UserDto.isReservedUsername(null));
        server.verify();
    }

    /** Los dos 403 de mto-users por el objetivo llegan tipados con su codigo, distinto de AUTH-403. */
    @Test
    void theTargetRefusalsOfUsersAreTypedForbiddenWithTheirOwnCodes() {
        server.expect(requestTo(USERS + "/svc-1/enabled")).andExpect(method(HttpMethod.PATCH))
                .andRespond(withStatus(HttpStatus.FORBIDDEN).contentType(MediaType.APPLICATION_PROBLEM_JSON).body("""
                        {"type":"urn:problem:mto-users:USR-SVC-403","title":"Forbidden","status":403,
                         "detail":"User service-account-mto-users-svc is the service account of a client: it is read-only through this API",
                         "errorCode":"USR-SVC-403","correlationId":"corr-svc"}"""));
        server.expect(requestTo(USERS + "/u-1")).andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.FORBIDDEN).contentType(MediaType.APPLICATION_PROBLEM_JSON).body("""
                        {"title":"Forbidden","status":403,"detail":"You cannot delete yourself: it has to be done by another administrator",
                         "errorCode":"USR-SELF-403","correlationId":"corr-self"}"""));
        server.expect(requestTo(USERS)).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.FORBIDDEN).contentType(MediaType.APPLICATION_PROBLEM_JSON).body("""
                        {"title":"Forbidden","status":403,
                         "detail":"Usernames starting with service-account- are reserved for the service accounts of the realm's clients",
                         "errorCode":"USR-SVC-403"}"""));

        ForbiddenApiException account = assertThrows(ForbiddenApiException.class,
                () -> asUser(() -> usersClient.setEnabled("svc-1", new UserEnabledRequest(false))));
        ForbiddenApiException self = assertThrows(ForbiddenApiException.class, () -> asUser(() -> {
            usersClient.delete("u-1");
            return null;
        }));
        ForbiddenApiException reserved = assertThrows(ForbiddenApiException.class,
                () -> asUser(() -> usersClient.create(newUser("service-account-nuevo"))));

        assertEquals("USR-SVC-403", account.getProblem().code());
        assertTrue(account.getProblem().detail().contains("read-only"));
        assertEquals("USR-SELF-403", self.getProblem().code());
        assertEquals("USR-SVC-403", reserved.getProblem().code());
        server.verify();
    }

    @Test
    void attributeFiltersRepeatTheParameterAndNeverTravelWithSearch() {
        server.expect(requestTo(matchesRegex(".*/api/users\\?attribute=dept(:|%3A)taller&attribute=turno(:|%3A)noche&first=0&max=20")))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"content\":[],\"first\":0,\"max\":20,\"total\":0}", MediaType.APPLICATION_JSON));

        UsersPage<UserDto> page = asUser(() -> usersClient.search(null, null, null, null, null, List.of("dept:taller", "turno:noche"), 0, 20));

        assertTrue(page.content().isEmpty());
        server.verify();
    }

    @Test
    void creatingAUserPostsOnlyWhatIsFilledAndReadsThe201() {
        server.expect(requestTo(USERS))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.username").value("ana.nueva"))
                .andExpect(jsonPath("$.temporaryPassword").value("Cambiame.123"))
                .andExpect(jsonPath("$.requiredActions[0]").value("UPDATE_PASSWORD"))
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.firstName").doesNotExist())
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.LOCATION, GATEWAY + "/api/users/u-1").body(ANA));

        CreateUserRequest request = new CreateUserRequest("ana.nueva", null, null, "ana@mto.local", null, true, null,
                List.of(RequiredAction.UPDATE_PASSWORD), "Cambiame.123");
        UserDto created = asUser(() -> usersClient.create(request));

        assertEquals("u-1", created.id());
        assertFalse(request.toString().contains("Cambiame.123"), "una contrasena nunca llega a un log");
        server.verify();
    }

    @Test
    void updatingAUserSendsOnlyTheEditableFieldsAndEnabledHasItsOwnPatch() {
        server.expect(requestTo(USERS + "/u-1"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.firstName").value("Ana"))
                .andExpect(jsonPath("$.email").value(""))
                .andExpect(jsonPath("$.username").doesNotExist())
                .andExpect(jsonPath("$.lastName").doesNotExist())
                .andRespond(withSuccess(ANA, MediaType.APPLICATION_JSON));
        server.expect(requestTo(USERS + "/u-1/enabled"))
                .andExpect(method(HttpMethod.PATCH))
                .andExpect(content().json("{\"enabled\":false}"))
                .andRespond(withSuccess(ANA.replace("\"enabled\":true", "\"enabled\":false"), MediaType.APPLICATION_JSON));

        UserDto updated = asUser(() -> usersClient.update("u-1", new UpdateUserRequest("Ana", null, "", null, null)));
        UserDto disabled = asUser(() -> usersClient.setEnabled("u-1", new UserEnabledRequest(false)));

        assertEquals("Ana", updated.firstName());
        assertFalse(disabled.isEnabled());
        server.verify();
    }

    /** README de mto-users: anadir es un PUT aditivo; quitar, un DELETE con los nombres en el cuerpo. */
    @Test
    void removingClientRolesIsADeleteWithAJsonBody() {
        String roles = "{\"realmRoles\":[\"mto-users-viewer\"],\"clientRoles\":[{\"clientId\":\"mto-users-api\",\"roles\":[\"users-write\"]}]}";
        server.expect(requestTo(USERS + "/u-1/roles/clients/mto-users-api"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(content().json("{\"roles\":[\"users-write\"]}"))
                .andRespond(withSuccess(roles, MediaType.APPLICATION_JSON));
        server.expect(requestTo(USERS + "/u-1/roles/clients/mto-users-api"))
                .andExpect(method(HttpMethod.DELETE))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"roles\":[\"users-read\"]}"))
                .andRespond(withSuccess(roles, MediaType.APPLICATION_JSON));

        UserRolesDto added = asUser(() -> usersClient.addClientRoles("u-1", "mto-users-api", new RoleNamesRequest(List.of("users-write"))));
        UserRolesDto removed = asUser(() -> usersClient.removeClientRoles("u-1", "mto-users-api", new RoleNamesRequest(List.of("users-read"))));

        assertEquals(List.of("users-write"), added.clientRoles().getFirst().roles());
        assertEquals(List.of("mto-users-viewer"), removed.realmRoles());
        server.verify();
    }

    @Test
    void profilesAreAssignedWithABodilessPutAndTheUsersProfilesComeBack() {
        String profiles = "[{\"name\":\"mto-users-viewer\",\"description\":\"Lectura\"}]";
        server.expect(requestTo(USERS + "/u-1/profiles/mto-users-viewer")).andExpect(method(HttpMethod.PUT))
                .andExpect(content().string(""))
                .andRespond(withSuccess(profiles, MediaType.APPLICATION_JSON));
        server.expect(requestTo(USERS + "/u-1/profiles/mto-users-viewer")).andExpect(method(HttpMethod.DELETE))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(USERS + "/u-1/profiles")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(profiles, MediaType.APPLICATION_JSON));

        List<RealmProfileSummaryDto> assigned = asUser(() -> usersClient.assignProfile("u-1", "mto-users-viewer"));
        List<RealmProfileSummaryDto> removed = asUser(() -> usersClient.removeProfile("u-1", "mto-users-viewer"));
        List<RealmProfileSummaryDto> current = asUser(() -> usersClient.userProfiles("u-1"));

        assertEquals("mto-users-viewer", assigned.getFirst().name());
        assertTrue(removed.isEmpty());
        assertEquals(1, current.size());
        server.verify();
    }

    @Test
    void sessionsCredentialsAndTheirRevocationsUseTheirPaths() {
        server.expect(requestTo(USERS + "/u-1/sessions")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [{"id":"s-1","username":"ana.nueva","ipAddress":"10.0.0.7","startedAt":"2026-09-21T09:00:00Z",
                          "lastAccessAt":"2026-09-21T09:30:00Z","clients":["mto-backoffice","mto-frontend"]}]
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(USERS + "/u-1/sessions")).andExpect(method(HttpMethod.DELETE)).andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(USERS + "/u-1/offline-sessions/o-9")).andExpect(method(HttpMethod.DELETE)).andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(USERS + "/u-1/credentials")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"id\":\"c-1\",\"type\":\"otp\",\"userLabel\":\"movil\",\"createdAt\":\"2026-09-21T09:00:00Z\"}]",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(USERS + "/u-1/credentials/c-1")).andExpect(method(HttpMethod.DELETE)).andRespond(withStatus(HttpStatus.NO_CONTENT));

        List<UserSessionDto> sessions = asUser(() -> usersClient.sessions("u-1"));
        asUser(() -> {
            usersClient.revokeAllSessions("u-1");
            usersClient.revokeOfflineSession("u-1", "o-9");
            return null;
        });
        List<UserCredentialDto> credentials = asUser(() -> usersClient.credentials("u-1"));
        asUser(() -> {
            usersClient.deleteCredential("u-1", "c-1");
            return null;
        });

        assertEquals(Instant.parse("2026-09-21T09:30:00Z"), sessions.getFirst().lastAccessAt());
        assertEquals(List.of("mto-backoffice", "mto-frontend"), sessions.getFirst().clients());
        assertEquals("Segundo factor (OTP)", credentials.getFirst().typeLabel());
        assertFalse(credentials.getFirst().isPassword());
        server.verify();
    }

    @Test
    void resetPasswordAndActionsEmailPostTheirBodies() {
        server.expect(requestTo(USERS + "/u-1/reset-password")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"password\":\"Secreta.123\",\"temporary\":true}"))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(USERS + "/u-1/execute-actions-email")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"actions\":[\"UPDATE_PASSWORD\",\"VERIFY_EMAIL\"],\"lifespanSeconds\":3600}"))
                .andExpect(jsonPath("$.clientId").doesNotExist())
                .andRespond(withStatus(HttpStatus.ACCEPTED));

        ResetPasswordRequest reset = new ResetPasswordRequest("Secreta.123", true);
        asUser(() -> {
            usersClient.resetPassword("u-1", reset);
            usersClient.executeActionsEmail("u-1", new ExecuteActionsEmailRequest(
                    List.of(RequiredAction.UPDATE_PASSWORD, RequiredAction.VERIFY_EMAIL), 3600, null, null));
            return null;
        });

        assertFalse(reset.toString().contains("Secreta.123"));
        server.verify();
    }

    @Test
    void theActionsEmailWithACredentialActionNeedsTwoPermissionsAndIts403IsTyped() {
        assertEquals(List.of(RequiredAction.UPDATE_PASSWORD, RequiredAction.CONFIGURE_TOTP),
                Arrays.stream(RequiredAction.values()).filter(RequiredAction::touchesCredentials).toList());
        assertEquals(List.of(RequiredAction.VERIFY_EMAIL, RequiredAction.UPDATE_PROFILE, RequiredAction.TERMS_AND_CONDITIONS),
                RequiredAction.forActionsEmail(false));
        assertEquals(List.of(RequiredAction.values()), RequiredAction.forActionsEmail(true));

        server.expect(requestTo(USERS + "/u-1/execute-actions-email")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"actions\":[\"UPDATE_PASSWORD\"]}"))
                .andRespond(withStatus(HttpStatus.FORBIDDEN).contentType(MediaType.APPLICATION_PROBLEM_JSON).body("""
                        {"status":403,"title":"Forbidden","detail":"Access denied","errorCode":"AUTH-403","correlationId":"corr-403"}"""));

        ForbiddenApiException refused = assertThrows(ForbiddenApiException.class, () -> asUser(() -> {
            usersClient.executeActionsEmail("u-1", new ExecuteActionsEmailRequest(List.of(RequiredAction.UPDATE_PASSWORD), null, null, null));
            return null;
        }));

        assertEquals("AUTH-403", refused.getProblem().code());
        server.verify();
    }

    @Test
    void roleAndProfileMembersArePlainListsWithoutATotal() {
        server.expect(requestTo(USERS + "/roles/clients/mto-users-api/users-read/users?first=0&max=50")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[" + ANA + "]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(USERS + "/profiles/mto-users-admin/users?first=50&max=50")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        List<UserDto> holders = asUser(() -> usersClient.clientRoleMembers("mto-users-api", "users-read", 0, 50));
        List<UserDto> secondPage = asUser(() -> usersClient.profileMembers("mto-users-admin", 50, 50));

        assertEquals("ana.nueva", holders.getFirst().username());
        assertTrue(secondPage.isEmpty());
        server.verify();
    }

    @Test
    void theRolesAndProfilesCataloguesAreReadTyped() {
        server.expect(requestTo(USERS + "/roles/clients")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"clientId\":\"mto-users-api\",\"name\":\"\",\"description\":\"Usuarios\"},"
                        + "{\"clientId\":\"mto-configuration-api\",\"name\":\"Configuracion\",\"description\":null}]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(USERS + "/roles/clients/mto-users-api")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"name\":\"users-read\",\"description\":\"Consulta\",\"composite\":false}]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(USERS + "/profiles")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"name\":\"mto-users-admin\",\"description\":\"Todo\"}]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(USERS + "/profiles/mto-users-admin")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"name\":\"mto-users-admin\",\"description\":\"Todo\","
                        + "\"clientRoles\":[{\"clientId\":\"mto-users-api\",\"roles\":[\"users-read\",\"users-delete\"]}],\"realmRoles\":[]}", MediaType.APPLICATION_JSON));

        List<ClientDto> clients = asUser(() -> usersClient.clients());
        List<ClientRoleDto> roles = asUser(() -> usersClient.clientRoles("mto-users-api"));
        List<RealmProfileSummaryDto> profiles = asUser(() -> usersClient.profiles());
        RealmProfileDto admin = asUser(() -> usersClient.profile("mto-users-admin"));

        assertEquals("mto-users-api", clients.getFirst().label(), "sin nombre, el clientId");
        assertEquals("Configuracion", clients.get(1).label());
        assertEquals("users-read", roles.getFirst().name());
        assertEquals("mto-users-admin", profiles.getFirst().name());
        assertEquals(List.of("users-read", "users-delete"), admin.clientRoles().getFirst().roles());
        server.verify();
    }

    /** El problem+json de mto-users usa errorCode y validationErrors[{field, message}]: caen en code y errors. */
    @Test
    void theUsersProblemJsonIsReadThroughItsAliases() {
        server.expect(requestTo(USERS)).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .header("X-Correlation-Id", "corr-u1")
                        .body("""
                                {"type":"urn:problem:mto-users:REQ-VALIDATION","title":"Bad Request","status":400,
                                 "detail":"Validation failed","instance":"/api/v1/users","errorCode":"REQ-VALIDATION",
                                 "timestamp":"2026-09-21T10:00:00Z","correlationId":"corr-u1",
                                 "validationErrors":[{"field":"username","message":"may only contain letters, digits, '.', '_', '@' and '-'"}]}
                                """));

        ValidationApiException exception = assertThrows(ValidationApiException.class,
                () -> asUser(() -> usersClient.create(newUser("ana nueva"))));

        assertEquals("REQ-VALIDATION", exception.getProblem().code());
        assertTrue(exception.getProblem().hasFieldErrors());
        assertEquals("username", exception.getProblem().errors().getFirst().field());
        assertNull(exception.getProblem().errors().getFirst().code(), "mto-users no manda codigo por campo");
        assertEquals(Instant.parse("2026-09-21T10:00:00Z"), exception.getProblem().timestamp());
        assertEquals("corr-u1", exception.getReference());
        server.verify();
    }

    @Test
    void theUsersServiceUnavailableCarriesItsRetryAfterAndAConflictIsAConflict() {
        server.expect(requestTo(USERS + "/profiles")).andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE).contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .header(HttpHeaders.RETRY_AFTER, "10")
                        .body("{\"status\":503,\"title\":\"Service Unavailable\",\"detail\":\"Keycloak no responde\","
                                + "\"errorCode\":\"KC-503\",\"correlationId\":\"corr-u2\"}"));
        server.expect(requestTo(USERS)).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .body("{\"status\":409,\"title\":\"Conflict\",\"detail\":\"User exists with same username\",\"errorCode\":\"USR-409\"}"));

        ServiceUnavailableApiException unavailable = assertThrows(ServiceUnavailableApiException.class,
                () -> asUser(() -> usersClient.profiles()));
        ConflictApiException conflict = assertThrows(ConflictApiException.class,
                () -> asUser(() -> usersClient.create(newUser("ana.nueva"))));

        assertEquals(Duration.ofSeconds(10), unavailable.getRetryAfter().orElseThrow());
        assertEquals("KC-503", unavailable.getProblem().code());
        assertEquals("corr-u2", unavailable.getReference());
        assertEquals("USR-409", conflict.getProblem().code());
        server.verify();
    }

    // --- Almacen: mto-stock a traves del gateway ----------------------------------------------------

    private static final String STOCK = GATEWAY + "/api/stock";
    private static final String MAT_ID = "1a2b3c4d-0000-4000-8000-000000000001";
    private static final String WH_ID = "1a2b3c4d-0000-4000-8000-000000000002";
    private static final String WH2_ID = "1a2b3c4d-0000-4000-8000-000000000003";
    private static final String PRJ_ID = "1a2b3c4d-0000-4000-8000-000000000004";
    private static final String RES_ID = "1a2b3c4d-0000-4000-8000-000000000005";
    private static final String AUDIT = "\"audit\":{\"createdAt\":\"2026-09-01T08:00:00Z\",\"updatedAt\":\"2026-09-02T08:00:00Z\","
            + "\"createdBy\":\"almacen.responsable\",\"updatedBy\":\"almacen.operario\"}";
    private static final String MATERIAL_SUMMARY = "{\"id\":\"" + MAT_ID + "\",\"code\":\"MAT-001\",\"name\":\"Hilo de contacto\",\"unitOfMeasure\":\"m\",\"active\":true}";
    private static final String WAREHOUSE_SUMMARY = "{\"id\":\"" + WH_ID + "\",\"code\":\"WH-001\",\"name\":\"Central\",\"active\":true}";
    private static final String MOVEMENT = "{\"id\":\"1a2b3c4d-0000-4000-8000-00000000000a\",\"material\":" + MATERIAL_SUMMARY
            + ",\"warehouse\":" + WAREHOUSE_SUMMARY + ",\"type\":\"OUTPUT\",\"quantity\":3,\"signedQuantity\":-3,"
            + "\"occurredAt\":\"2026-09-10T10:00:00Z\",\"supplier\":null,\"project\":{\"id\":\"" + PRJ_ID + "\",\"code\":\"EP-42\",\"name\":\"Tramo\",\"active\":true},"
            + "\"reservation\":null,\"relatedMovement\":null,\"externalReference\":\"OT-7\",\"notes\":null," + AUDIT + "}";

    private static String stockPage(String content, int number, int size, long total) {
        int pages = (int) Math.max(1, (total + size - 1) / size);
        return "{\"content\":[" + content + "],\"page\":{\"number\":" + number + ",\"size\":" + size + ",\"totalElements\":" + total
                + ",\"totalPages\":" + pages + ",\"first\":" + (number == 0) + ",\"last\":" + (number >= pages - 1) + "}}";
    }

    @Test
    void stockCataloguesSendSearchActiveAndPageableAndReadTheNestedPage() {
        server.expect(requestTo(STOCK + "/warehouses?search=cen&active=true&page=1&size=20&sort=code%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token-for-" + PRINCIPAL))
                .andRespond(withSuccess(stockPage("{\"id\":\"" + WH_ID + "\",\"code\":\"WH-001\",\"name\":\"Central\",\"active\":true," + AUDIT + "}", 1, 20, 21),
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(STOCK + "/suppliers?page=0&size=50&sort=name%2Cdesc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("", 0, 50, 0), MediaType.APPLICATION_JSON));

        PageResponse<WarehouseDto> warehouses = asUser(() -> warehouseClient.search("cen", true, 1, 20, List.of("code,asc")));
        PageResponse<SupplierDto> suppliers = asUser(() -> supplierClient.search(null, null, 0, 50, List.of("name,desc")));

        assertEquals(21, warehouses.page().totalElements());
        assertEquals(2, warehouses.page().totalPages());
        WarehouseDto central = warehouses.content().getFirst();
        assertEquals("WH-001", central.code());
        assertEquals("WH-001 - Central", central.summary().label());
        assertEquals("almacen.operario", central.audit().updatedBy());
        assertTrue(suppliers.content().isEmpty());
        server.verify();
    }

    @Test
    void stockCatalogueEntriesAreCreatedUpdatedAndReadWithTheirFlags() {
        server.expect(requestTo(STOCK + "/suppliers")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"code\":\"SUP-001\",\"name\":\"Rail Supplier\"}", true))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"id\":\"1a2b3c4d-0000-4000-8000-00000000000b\",\"code\":\"SUP-001\",\"name\":\"Rail Supplier\",\"active\":true," + AUDIT + "}"));
        server.expect(requestTo(STOCK + "/projects/" + PRJ_ID)).andExpect(method(HttpMethod.PUT))
                .andExpect(content().json("{\"code\":\"PRJ-001\",\"name\":\"Renovacion\",\"active\":false}", true))
                .andRespond(withSuccess("{\"id\":\"" + PRJ_ID + "\",\"code\":\"PRJ-001\",\"name\":\"Renovacion\",\"active\":false,"
                        + "\"sourceService\":null,\"synchronizedFromMasterData\":false," + AUDIT + "}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(STOCK + "/projects/" + RES_ID)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"id\":\"" + RES_ID + "\",\"code\":\"EP-42\",\"name\":\"Tramo\",\"active\":true,"
                        + "\"sourceService\":\"mto-configuration\",\"synchronizedFromMasterData\":true,\"newTomorrow\":1," + AUDIT + "}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(STOCK + "/materials")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"code\":\"MAT-001\",\"name\":\"Hilo de contacto\",\"unitOfMeasure\":\"m\",\"minimumStockLevel\":100}", true))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"id\":\"" + MAT_ID + "\",\"code\":\"MAT-001\",\"name\":\"Hilo de contacto\",\"unitOfMeasure\":\"m\",\"minimumStockLevel\":100,\"active\":true," + AUDIT + "}"));

        SupplierDto supplier = asUser(() -> supplierClient.create(new CatalogueRequest("SUP-001", "Rail Supplier")));
        ProjectDto retired = asUser(() -> projectClient.update(UUID.fromString(PRJ_ID), new CatalogueUpdateRequest("PRJ-001", "Renovacion", false)));
        ProjectDto synchronized_ = asUser(() -> projectClient.findById(UUID.fromString(RES_ID)));
        MaterialDto material = asUser(() -> materialClient.create(new MaterialRequest("MAT-001", "Hilo de contacto", "m", new BigDecimal("100"))));

        assertTrue(supplier.isEnabled());
        assertFalse(retired.isEnabled());
        assertFalse(retired.isSynchronized());
        assertTrue(synchronized_.isSynchronized());
        assertEquals("mto-configuration", synchronized_.sourceService());
        assertEquals(0, new BigDecimal("100").compareTo(material.minimumStockLevel()));
        server.verify();
    }

    @Test
    void theMaterialClientFiltersByStockAndReadsTheStockAndTheLedgerOfOneMaterial() {
        server.expect(requestTo(STOCK + "/materials?search=hilo&active=true&warehouseId=" + WH_ID + "&belowMinimum=true&page=0&size=20&sort=code%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("", 0, 20, 0), MediaType.APPLICATION_JSON));
        server.expect(requestTo(STOCK + "/materials/low-stock?page=0&size=20&sort=code%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("", 0, 20, 0), MediaType.APPLICATION_JSON));
        server.expect(requestTo(STOCK + "/materials/" + MAT_ID + "/stock?warehouseId=" + WH_ID))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"material\":" + MATERIAL_SUMMARY + ",\"warehouse\":" + WAREHOUSE_SUMMARY
                        + ",\"onHandQuantity\":12.5,\"activeReservedQuantity\":2,\"availableQuantity\":10.5,\"minimumStockLevel\":100,"
                        + "\"lowStock\":true,\"calculatedAt\":\"2026-09-21T10:00:00Z\"}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(matchesRegex(".*/api/stock/materials/" + MAT_ID + "/movements\\?dateFrom=2026-09-01T00(:|%3A)00(:|%3A)00Z&page=0&size=20&sort=occurredAt(,|%2C)desc")))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(MOVEMENT, 0, 20, 1), MediaType.APPLICATION_JSON));

        asUser(() -> materialClient.filter("hilo", true, UUID.fromString(WH_ID), true, 0, 20, List.of("code,asc")));
        asUser(() -> materialClient.lowStock(null, 0, 20, List.of("code,asc")));
        MaterialStockDto stock = asUser(() -> materialClient.stock(UUID.fromString(MAT_ID), UUID.fromString(WH_ID)));
        PageResponse<MovementDto> ledger = asUser(() -> materialClient.movements(UUID.fromString(MAT_ID), null,
                Instant.parse("2026-09-01T00:00:00Z"), null, null, 0, 20, List.of("occurredAt,desc")));

        assertEquals("MAT-001 - Hilo de contacto", stock.material().label());
        assertEquals("WH-001", stock.warehouse().code());
        assertEquals(0, new BigDecimal("10.5").compareTo(stock.availableQuantity()));
        assertTrue(stock.isLowStock());
        MovementDto output = ledger.content().getFirst();
        assertEquals(MovementType.OUTPUT, output.type());
        assertEquals(-1, output.type().sign());
        assertEquals(0, new BigDecimal("-3").compareTo(output.signedQuantity()));
        assertEquals("EP-42", output.project().code());
        assertNull(output.supplier());
        server.verify();
    }

    @Test
    void movementsArePostedToTheirOwnPathsAndATransferReturnsTwoRows() {
        String entry = MOVEMENT.replace("\"type\":\"OUTPUT\",\"quantity\":3,\"signedQuantity\":-3", "\"type\":\"ENTRY\",\"quantity\":10,\"signedQuantity\":10");
        String outgoing = MOVEMENT.replace("\"type\":\"OUTPUT\"", "\"type\":\"OUTGOING_TRANSFER\"");
        String incoming = MOVEMENT.replace("\"type\":\"OUTPUT\",\"quantity\":3,\"signedQuantity\":-3", "\"type\":\"INCOMING_TRANSFER\",\"quantity\":3,\"signedQuantity\":3")
                .replace("\"relatedMovement\":null", "\"relatedMovement\":{\"id\":\"1a2b3c4d-0000-4000-8000-00000000000a\",\"type\":\"OUTGOING_TRANSFER\",\"quantity\":3,\"occurredAt\":\"2026-09-10T10:00:00Z\",\"externalReference\":\"OT-7\"}");
        server.expect(requestTo(STOCK + "/movements/entries")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"materialId\":\"" + MAT_ID + "\",\"warehouseId\":\"" + WH_ID + "\",\"quantity\":10}", true))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(entry));
        server.expect(requestTo(STOCK + "/movements/outputs")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"materialId\":\"" + MAT_ID + "\",\"warehouseId\":\"" + WH_ID + "\",\"reservationId\":\"" + RES_ID
                        + "\",\"quantity\":3,\"externalReference\":\"OT-7\"}", true))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(MOVEMENT));
        server.expect(requestTo(STOCK + "/movements/adjustments")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"materialId\":\"" + MAT_ID + "\",\"warehouseId\":\"" + WH_ID + "\",\"direction\":\"NEGATIVE\",\"quantity\":1,\"notes\":\"Rotura\"}", true))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(MOVEMENT));
        server.expect(requestTo(STOCK + "/movements/transfers")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"materialId\":\"" + MAT_ID + "\",\"sourceWarehouseId\":\"" + WH_ID + "\",\"targetWarehouseId\":\"" + WH2_ID + "\",\"quantity\":3}", true))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body("[" + outgoing + "," + incoming + "]"));

        MovementDto entered = asUser(() -> movementClient.entry(new EntryRequest(UUID.fromString(MAT_ID), UUID.fromString(WH_ID), null, BigDecimal.TEN, null, null, null)));
        MovementDto consumed = asUser(() -> movementClient.output(new OutputRequest(UUID.fromString(MAT_ID), UUID.fromString(WH_ID), null, UUID.fromString(RES_ID),
                new BigDecimal("3"), null, "OT-7", null)));
        MovementDto adjusted = asUser(() -> movementClient.adjustment(new AdjustmentRequest(UUID.fromString(MAT_ID), UUID.fromString(WH_ID), AdjustmentDirection.NEGATIVE,
                BigDecimal.ONE, null, null, "Rotura")));
        List<MovementDto> transferred = asUser(() -> movementClient.transfer(new TransferRequest(UUID.fromString(MAT_ID), UUID.fromString(WH_ID), UUID.fromString(WH2_ID),
                new BigDecimal("3"), null, null, null)));

        assertEquals(MovementType.ENTRY, entered.type());
        assertEquals(0, BigDecimal.TEN.compareTo(entered.signedQuantity()));
        assertEquals(MovementType.OUTPUT, consumed.type());
        assertEquals(MovementType.OUTPUT, adjusted.type());
        assertEquals(2, transferred.size());
        assertEquals(MovementType.OUTGOING_TRANSFER, transferred.get(0).type());
        assertEquals(MovementType.INCOMING_TRANSFER, transferred.get(1).type());
        assertEquals(MovementType.OUTGOING_TRANSFER, transferred.get(1).relatedMovement().type());
        server.verify();
    }

    @Test
    void reservationsAreCancelledWithADeleteThatReturnsTheBodyAndChangeStateWithBodilessPosts() {
        String reservation = "{\"id\":\"" + RES_ID + "\",\"material\":" + MATERIAL_SUMMARY + ",\"warehouse\":" + WAREHOUSE_SUMMARY
                + ",\"project\":{\"id\":\"" + PRJ_ID + "\",\"code\":\"EP-42\",\"name\":\"Tramo\",\"active\":true},\"quantity\":2,"
                + "\"status\":\"%s\",\"reservedAt\":\"2026-09-10T10:00:00Z\",\"releasedAt\":%s,\"active\":%s," + AUDIT + "}";
        server.expect(requestTo(STOCK + "/reservations")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"materialId\":\"" + MAT_ID + "\",\"warehouseId\":\"" + WH_ID + "\",\"projectId\":\"" + PRJ_ID + "\",\"quantity\":2}", true))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(reservation.formatted("ACTIVE", "null", "true")));
        server.expect(requestTo(STOCK + "/reservations/" + RES_ID)).andExpect(method(HttpMethod.DELETE))
                .andRespond(withSuccess(reservation.formatted("CANCELLED", "\"2026-09-11T10:00:00Z\"", "false"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(STOCK + "/reservations/" + RES_ID + "/release")).andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(reservation.formatted("RELEASED", "\"2026-09-11T10:00:00Z\"", "false"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(STOCK + "/reservations/" + RES_ID + "/consume")).andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(reservation.formatted("CONSUMED", "\"2026-09-11T10:00:00Z\"", "false"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(STOCK + "/reservations?warehouseId=" + WH_ID + "&status=ACTIVE&page=0&size=20&sort=reservedAt%2Cdesc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(reservation.formatted("ACTIVE", "null", "true"), 0, 20, 1), MediaType.APPLICATION_JSON));

        ReservationDto created = asUser(() -> reservationClient.create(new ReservationRequest(UUID.fromString(MAT_ID), UUID.fromString(WH_ID), UUID.fromString(PRJ_ID),
                new BigDecimal("2"), null)));
        ReservationDto cancelled = asUser(() -> reservationClient.cancel(UUID.fromString(RES_ID)));
        ReservationDto released = asUser(() -> reservationClient.release(UUID.fromString(RES_ID)));
        ReservationDto consumed = asUser(() -> reservationClient.consume(UUID.fromString(RES_ID)));
        PageResponse<ReservationDto> active = asUser(() -> reservationClient.search(UUID.fromString(WH_ID), ReservationStatus.ACTIVE, null, null, null, 0, 20, List.of("reservedAt,desc")));

        assertTrue(created.isActive());
        assertEquals(ReservationStatus.CANCELLED, cancelled.status());
        assertEquals(Instant.parse("2026-09-11T10:00:00Z"), cancelled.releasedAt());
        assertEquals(ReservationStatus.RELEASED, released.status());
        assertEquals(ReservationStatus.CONSUMED, consumed.status());
        assertEquals(1, active.page().totalElements());
        assertEquals("Hilo de contacto", active.content().getFirst().material().name());
        server.verify();
    }

    @Test
    void assembliesCarryTheirBomAndTheAvailabilityMarksTheLimitingComponent() {
        String assembly = "{\"id\":\"1a2b3c4d-0000-4000-8000-00000000000c\",\"code\":\"ASM-001\",\"name\":\"Mensula\",\"active\":true,"
                + "\"components\":[{\"id\":\"1a2b3c4d-0000-4000-8000-00000000000d\",\"material\":" + MATERIAL_SUMMARY + ",\"quantity\":2," + AUDIT + "}]," + AUDIT + "}";
        server.expect(requestTo(STOCK + "/assemblies")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"code\":\"ASM-001\",\"name\":\"Mensula\",\"components\":[{\"materialId\":\"" + MAT_ID + "\",\"quantity\":2}]}", true))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(assembly));
        server.expect(requestTo(STOCK + "/assemblies/1a2b3c4d-0000-4000-8000-00000000000c/availability?warehouseId=" + WH_ID))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"assembly\":{\"id\":\"1a2b3c4d-0000-4000-8000-00000000000c\",\"code\":\"ASM-001\",\"name\":\"Mensula\",\"active\":true},"
                        + "\"warehouse\":" + WAREHOUSE_SUMMARY + ",\"availableQuantity\":5,\"components\":[{\"material\":" + MATERIAL_SUMMARY
                        + ",\"requiredQuantityPerAssembly\":2,\"onHandQuantity\":12,\"activeReservedQuantity\":2,\"availableQuantity\":10,"
                        + "\"producibleAssemblyQuantity\":5,\"limitingComponent\":true}],\"calculatedAt\":\"2026-09-21T10:00:00Z\"}", MediaType.APPLICATION_JSON));

        AssemblyDto created = asUser(() -> assemblyClient.create(new AssemblyRequest("ASM-001", "Mensula",
                List.of(new AssemblyComponentRequest(UUID.fromString(MAT_ID), new BigDecimal("2"))))));
        AssemblyAvailabilityDto availability = asUser(() -> assemblyClient.availability(created.id(), UUID.fromString(WH_ID)));

        assertEquals(1, created.components().size());
        assertEquals("MAT-001", created.components().getFirst().material().code());
        assertEquals(0, new BigDecimal("5").compareTo(availability.availableQuantity()));
        assertTrue(availability.components().getFirst().isLimiting());
        assertEquals("Central", availability.warehouse().name());
        server.verify();
    }

    /** El generico del historial se resuelve contra la subinterfaz: la foto sale tipada, no como un mapa. */
    @Test
    void stockRevisionsComeTypedForEachResource() {
        server.expect(requestTo(STOCK + "/materials/" + MAT_ID + "/revisions?page=0&size=10")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("{\"revision\":{\"revision\":3,\"revisionAt\":\"2026-09-02T08:00:00Z\",\"operation\":\"UPDATED\","
                        + "\"author\":\"almacen.operario\",\"source\":\"HTTP\",\"correlationId\":\"c-1\"},"
                        + "\"entity\":{\"id\":\"" + MAT_ID + "\",\"code\":\"MAT-001\",\"name\":\"Hilo de contacto\",\"unitOfMeasure\":\"m\",\"minimumStockLevel\":100,\"active\":true,"
                        + "\"audit\":{\"createdAt\":null,\"updatedAt\":null,\"createdBy\":null,\"updatedBy\":null}}}", 0, 10, 3), MediaType.APPLICATION_JSON));
        server.expect(requestTo(STOCK + "/reservations/" + RES_ID + "/revisions?page=0&size=10")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("{\"revision\":{\"revision\":1,\"revisionAt\":\"2026-09-01T08:00:00Z\",\"operation\":\"CREATED\","
                        + "\"author\":\"system\",\"source\":\"BASELINE\",\"correlationId\":null},"
                        + "\"entity\":{\"id\":\"" + RES_ID + "\",\"material\":" + MATERIAL_SUMMARY + ",\"warehouse\":" + WAREHOUSE_SUMMARY
                        + ",\"project\":null,\"quantity\":2,\"status\":\"ACTIVE\",\"reservedAt\":\"2026-09-01T08:00:00Z\",\"releasedAt\":null,\"active\":true,\"audit\":null}}", 0, 10, 1),
                        MediaType.APPLICATION_JSON));

        PageResponse<RevisionDto<MaterialDto>> material = asUser(() -> materialClient.revisions(UUID.fromString(MAT_ID), 0, 10));
        PageResponse<RevisionDto<ReservationDto>> reservation = asUser(() -> reservationClient.revisions(UUID.fromString(RES_ID), 0, 10));

        RevisionDto<MaterialDto> revision = material.content().getFirst();
        assertEquals(3, revision.revision().revision());
        assertEquals(RevisionOperation.UPDATED, revision.revision().operation());
        assertEquals("almacen.operario", revision.revision().author());
        assertEquals("MAT-001", revision.entity().code());
        assertNull(revision.entity().audit().createdBy(), "las columnas de auditoria no se auditan");
        assertEquals("BASELINE", reservation.content().getFirst().revision().source());
        assertEquals(ReservationStatus.ACTIVE, reservation.content().getFirst().entity().status());
        server.verify();
    }

    /**
     * Un valor que mto-stock estrene no rompe la pagina: el tipo de un apunte (tambien el del apunte
     * enlazado), el estado de una reserva y la operacion de una revision se leen como
     * {@code UNKNOWN}, que no se ofrece en ningun filtro. Una reserva desconocida no es activa, asi
     * que su fila no ofrece acciones.
     */
    @Test
    void aStockValueThisVersionDoesNotKnowIsReadAsUnknown() {
        String returned = MOVEMENT.replace("\"type\":\"OUTPUT\"", "\"type\":\"RETURN_TO_SUPPLIER\"")
                .replace("\"relatedMovement\":null", "\"relatedMovement\":{\"id\":\"1a2b3c4d-0000-4000-8000-00000000000b\",\"type\":\"RETURN_TO_SUPPLIER\","
                        + "\"quantity\":3,\"occurredAt\":\"2026-09-10T10:00:00Z\",\"externalReference\":null}");
        server.expect(requestTo(STOCK + "/movements?page=0&size=20&sort=occurredAt%2Cdesc")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(MOVEMENT + "," + returned, 0, 20, 2), MediaType.APPLICATION_JSON));
        server.expect(requestTo(STOCK + "/reservations?page=0&size=20&sort=reservedAt%2Cdesc")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("{\"id\":\"" + RES_ID + "\",\"material\":" + MATERIAL_SUMMARY + ",\"warehouse\":" + WAREHOUSE_SUMMARY
                        + ",\"project\":null,\"quantity\":2,\"status\":\"EXPIRED\",\"reservedAt\":\"2026-09-10T10:00:00Z\",\"releasedAt\":null,"
                        + "\"active\":false," + AUDIT + "}", 0, 20, 1), MediaType.APPLICATION_JSON));
        server.expect(requestTo(STOCK + "/reservations/" + RES_ID + "/revisions?page=0&size=10")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("{\"revision\":{\"revision\":4,\"revisionAt\":\"2026-09-03T08:00:00Z\",\"operation\":\"RESTORED\","
                        + "\"author\":\"almacen.responsable\",\"source\":\"HTTP\",\"correlationId\":\"c-2\"},\"entity\":null}", 0, 10, 1),
                        MediaType.APPLICATION_JSON));

        List<MovementDto> ledger = asUser(() -> movementClient.search(null, null, null, null, null, null, null, null, 0, 20, List.of("occurredAt,desc"))).content();
        ReservationDto reservation = asUser(() -> reservationClient.search(null, null, null, null, null, 0, 20, List.of("reservedAt,desc"))).content().getFirst();
        RevisionDto<ReservationDto> revision = asUser(() -> reservationClient.revisions(UUID.fromString(RES_ID), 0, 10)).content().getFirst();

        assertEquals(MovementType.OUTPUT, ledger.get(0).type());
        MovementDto unknown = ledger.get(1);
        assertEquals(MovementType.UNKNOWN, unknown.type());
        assertEquals("Desconocido", unknown.type().label());
        assertEquals(0, unknown.type().sign(), "el signo de un tipo desconocido no se sabe; la cantidad con signo la da el servicio");
        assertEquals(0, new BigDecimal("-3").compareTo(unknown.signedQuantity()));
        assertEquals(MovementType.UNKNOWN, unknown.relatedMovement().type());
        assertEquals(ReservationStatus.UNKNOWN, reservation.status());
        assertFalse(reservation.isActive());
        assertEquals(RevisionOperation.UNKNOWN, revision.revision().operation());
        assertFalse(MovementType.selectable().contains(MovementType.UNKNOWN));
        assertEquals(6, MovementType.selectable().size());
        assertFalse(ReservationStatus.selectable().contains(ReservationStatus.UNKNOWN));
        assertEquals(4, ReservationStatus.selectable().size());
        assertEquals(List.of(RevisionOperation.CREATED, RevisionOperation.UPDATED, RevisionOperation.DELETED), RevisionOperation.selectable());
        server.verify();
    }

    /**
     * El origen de una reserva y de un movimiento: {@code {type, id, code}}, la orden de mantenimiento o el
     * parte de produccion del que vienen. Un tipo que mto-stock estrene se lee como {@code UNKNOWN} con su
     * codigo (y con el id que traiga, sea o no un UUID), {@code null} es no tener, y sin la clave (un
     * mto-stock anterior) tampoco hay. Las dos listas se filtran por su codigo, {@code originCode}.
     */
    @Test
    void theOriginOfAReservationAndOfAMovementIsReadTolerantlyAndBothListsAreFilteredByItsCode() {
        String order = "1a2b3c4d-0000-4000-8000-0000000000a1";
        String report = "1a2b3c4d-0000-4000-8000-0000000000a2";
        String reservation = "{\"id\":\"" + RES_ID + "\",\"material\":" + MATERIAL_SUMMARY + ",\"warehouse\":" + WAREHOUSE_SUMMARY
                + ",\"project\":{\"id\":\"" + PRJ_ID + "\",\"code\":\"EP-8\",\"name\":\"EP6\",\"active\":true},\"quantity\":2,"
                + "\"status\":\"ACTIVE\",\"reservedAt\":\"2026-09-10T10:00:00Z\",\"releasedAt\":null,\"active\":true," + AUDIT + "%s}";
        String fromOrder = ",\"origin\":{\"type\":\"MAINTENANCE_ORDER\",\"id\":\"" + order + "\",\"code\":\"MO-000012\"}";
        String fromReport = ",\"origin\":{\"type\":\"PRODUCTION_REPORT\",\"id\":\"" + report + "\",\"code\":\"PR-000003\"}";
        String fromSomethingNew = ",\"origin\":{\"type\":\"FIELD_POSSESSION\",\"id\":\"PO-7\",\"code\":\"PO-000007\",\"extra\":true}";
        server.expect(requestTo(STOCK + "/reservations?originCode=MO-000012&page=0&size=20&sort=reservedAt%2Cdesc")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(reservation.formatted(fromOrder) + "," + reservation.formatted(fromReport) + ","
                        + reservation.formatted(fromSomethingNew) + "," + reservation.formatted(",\"origin\":null") + "," + reservation.formatted(""), 0, 20, 5),
                        MediaType.APPLICATION_JSON));
        String movement = MOVEMENT.substring(0, MOVEMENT.lastIndexOf('}'));
        server.expect(requestTo(STOCK + "/movements?originCode=PR-000003&page=0&size=20&sort=occurredAt%2Cdesc")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(movement + fromReport + "}," + movement + fromOrder + "}," + movement + fromSomethingNew + "},"
                        + movement + ",\"origin\":null}," + MOVEMENT, 0, 20, 5), MediaType.APPLICATION_JSON));
        server.expect(requestTo(STOCK + "/reservations/" + RES_ID + "/revisions?page=0&size=10")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("{\"revision\":{\"revision\":4,\"revisionAt\":\"2026-09-03T08:00:00Z\",\"operation\":\"CREATED\","
                        + "\"author\":\"service-account-mto-maintenance-svc\",\"source\":\"HTTP\",\"correlationId\":\"c-2\"},\"entity\":"
                        + reservation.formatted(fromOrder) + "}", 0, 10, 1), MediaType.APPLICATION_JSON));

        List<ReservationDto> reservations = asUser(() -> reservationClient.search(null, null, null, null, "MO-000012", 0, 20, List.of("reservedAt,desc"))).content();
        List<MovementDto> ledger = asUser(() -> movementClient.search(null, null, null, null, null, null, null, "PR-000003", 0, 20, List.of("occurredAt,desc"))).content();
        RevisionDto<ReservationDto> revision = asUser(() -> reservationClient.revisions(UUID.fromString(RES_ID), 0, 10)).content().getFirst();

        assertEquals(new OriginDto(OriginType.MAINTENANCE_ORDER, order, "MO-000012"), reservations.get(0).origin());
        assertEquals(UUID.fromString(order), reservations.get(0).origin().uuid());
        assertEquals(new OriginDto(OriginType.PRODUCTION_REPORT, report, "PR-000003"), reservations.get(1).origin());
        assertEquals(new OriginDto(OriginType.UNKNOWN, "PO-7", "PO-000007"), reservations.get(2).origin(), "un tipo nuevo no rompe la pagina");
        assertNull(reservations.get(2).origin().uuid(), "y su id puede no ser un UUID");
        assertEquals("Desconocido", reservations.get(2).origin().type().label());
        assertNull(reservations.get(3).origin());
        assertNull(reservations.get(4).origin(), "un mto-stock anterior no manda la clave");
        assertEquals("EP-8 - EP6", reservations.get(0).project().label(), "el proyecto llega con su codigo y su nombre");
        assertEquals(new OriginDto(OriginType.PRODUCTION_REPORT, report, "PR-000003"), ledger.get(0).origin());
        assertEquals(new OriginDto(OriginType.MAINTENANCE_ORDER, order, "MO-000012"), ledger.get(1).origin());
        assertEquals(OriginType.UNKNOWN, ledger.get(2).origin().type());
        assertNull(ledger.get(3).origin());
        assertNull(ledger.get(4).origin());
        assertEquals("MO-000012", revision.entity().origin().code(), "el historial de una reserva lo trae tambien");
        server.verify();
    }

    /** mto-stock no manda problem+json: error y message caen en title y detail, y lo demas por los alias de siempre. */
    @Test
    void theStockErrorJsonIsReadThroughItsAliases() {
        server.expect(requestTo(STOCK + "/materials")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON)
                        .header("X-Correlation-Id", "corr-s1")
                        .body("{\"timestamp\":\"2026-09-21T10:00:00Z\",\"status\":400,\"error\":\"BAD_REQUEST\",\"message\":\"Request validation failed.\","
                                + "\"path\":\"/api/v1/inventory/materials\",\"method\":\"POST\",\"errorCode\":\"REQ-VALIDATION\",\"correlationId\":\"corr-s1\","
                                + "\"validationErrors\":[{\"field\":\"code\",\"message\":\"must not be blank\"}]}"));
        server.expect(requestTo(STOCK + "/movements/outputs")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":409,\"error\":\"CONFLICT\",\"message\":\"Insufficient stock for material " + MAT_ID + " in warehouse " + WH_ID
                                + ": requested 5, available 2\",\"errorCode\":\"STK-001\",\"correlationId\":null,\"validationErrors\":[]}"));
        server.expect(requestTo(STOCK + "/reservations/" + RES_ID + "/release")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.UNPROCESSABLE_CONTENT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":422,\"error\":\"UNPROCESSABLE_CONTENT\",\"message\":\"Only active reservations can be changed\",\"errorCode\":\"RES-001\",\"validationErrors\":[]}"));

        ValidationApiException validation = assertThrows(ValidationApiException.class,
                () -> asUser(() -> materialClient.create(new MaterialRequest("", "Hilo", "m", BigDecimal.ONE))));
        ConflictApiException insufficient = assertThrows(ConflictApiException.class,
                () -> asUser(() -> movementClient.output(new OutputRequest(UUID.fromString(MAT_ID), UUID.fromString(WH_ID), null, null, new BigDecimal("5"), null, null, null))));
        ValidationApiException rule = assertThrows(ValidationApiException.class,
                () -> asUser(() -> reservationClient.release(UUID.fromString(RES_ID))));

        assertEquals("REQ-VALIDATION", validation.getProblem().code());
        assertEquals("BAD_REQUEST", validation.getProblem().title());
        assertEquals("Request validation failed.", validation.getProblem().detail());
        assertEquals("code", validation.getProblem().errors().getFirst().field());
        assertEquals("corr-s1", validation.getReference());
        assertEquals("STK-001", insufficient.getProblem().code());
        assertTrue(insufficient.getProblem().detail().contains("requested 5, available 2"));
        assertEquals(422, rule.getStatus().value());
        assertEquals("RES-001", rule.getProblem().code());
        assertFalse(rule.getProblem().hasFieldErrors());
        assertEquals("Only active reservations can be changed", rule.getProblem().detail());
        server.verify();
    }

    // --- Mantenimiento --------------------------------------------------------------------------

    private static final String MAINTENANCE = GATEWAY + "/api/maintenance";
    private static final String ORDER_ID = "2b3c4d5e-0000-4000-8000-000000000001";
    private static final String ASSET_ID = "2b3c4d5e-0000-4000-8000-000000000002";
    private static final String TEAM_ID = "2b3c4d5e-0000-4000-8000-000000000003";

    /** Una orden como la devuelve mto-maintenance; {@code status} y {@code priority} van tal cual, para probar los desconocidos. */
    private static String orderJson(String id, String code, String status, String priority) {
        return "{\"id\":\"" + id + "\",\"code\":\"" + code + "\",\"title\":\"Revision tramo 12\",\"description\":null,"
                + "\"type\":\"PREVENTIVE\",\"status\":\"" + status + "\",\"priority\":\"" + priority + "\","
                + "\"asset\":{\"id\":\"" + ASSET_ID + "\",\"code\":\"TS-0001\",\"name\":\"Tramo 12\",\"type\":\"TRACK_SECTION\","
                + "\"trackId\":12,\"startKp\":12.100,\"endKp\":13.450,\"sectioning\":null,\"enabled\":true},"
                + "\"executionPackageId\":3,\"trackId\":12,\"stationId\":null,\"startKp\":12.100,\"endKp\":13.450,"
                + "\"plannedDate\":\"2026-09-14\",\"actualStartDate\":\"2026-09-14T22:30:00Z\",\"actualEndDate\":null,"
                + "\"team\":{\"id\":\"" + TEAM_ID + "\",\"code\":\"EQ-01\",\"name\":\"Brigada norte\",\"baseName\":\"Base Norte\"},"
                + "\"assignedUser\":\"mantenimiento.tecnico\",\"closingNotes\":null,\"cancellationReason\":null,"
                + "\"originInspectionId\":null,\"originDefectId\":null,\"stockProjectId\":null,"
                + "\"taskCount\":10,\"completedTaskCount\":3,\"estimatedMinutes\":450.00,\"estimatedShifts\":2,"
                + "\"futureField\":{\"x\":1},\"audit\":{\"createdAt\":\"2026-09-01T08:00:00Z\",\"updatedAt\":\"2026-09-14T22:30:00Z\","
                + "\"createdBy\":\"mantenimiento.responsable\",\"updatedBy\":\"mantenimiento.tecnico\"}}";
    }

    /**
     * Una modificacion de mantenimiento es un merge-patch: lo cambiado con su valor, lo vaciado a
     * {@code null} y la version leida, y nada mas. Un campo a vaciar que el record no tiene se rechaza
     * antes de llamar: un nombre mal escrito no vaciaria nada y no debe salir. El 409 {@code CON-001}
     * de una version vieja llega con su codigo.
     */
    @Test
    void aMergePatchCarriesWhatChangedWhatWasClearedAndTheVersionRead() {
        OrderUpdateRequest nothing = new OrderUpdateRequest(null, null, null, null, null, null, null, null, null, null, null, null, null);
        MergePatch<OrderUpdateRequest> patch = new MergePatch<>(new OrderUpdateRequest(null, null, MaintenancePriority.HIGH, null, null, null,
                null, null, null, null, null, null, null), Set.of("teamId", "description"), 3L);
        java.util.Map<String, Object> expected = new java.util.LinkedHashMap<>();
        expected.put("priority", MaintenancePriority.HIGH);
        expected.put("description", null);
        expected.put("teamId", null);
        expected.put("version", 3L);
        assertEquals(expected, patch.body());
        assertEquals(List.of("priority", "description", "teamId", "version"), List.copyOf(patch.body().keySet()),
                "lo cambiado, lo vaciado por orden alfabetico y la version");
        assertFalse(patch.changesNothing());
        assertTrue(MergePatch.of(nothing, 3L).changesNothing(), "solo la version no es un cambio");
        assertFalse(new MergePatch<>(nothing, Set.of("description"), 3L).changesNothing(), "vaciar si lo es");
        assertThrows(IllegalArgumentException.class, () -> new MergePatch<>(nothing, Set.of("titel"), 3L));

        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID)).andExpect(method(HttpMethod.PATCH))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":409,\"error\":\"CONFLICT\",\"message\":\"Maintenance order MO-000001 was changed by someone else\","
                                + "\"errorCode\":\"CON-001\",\"validationErrors\":[]}"));
        ConflictApiException stale = assertThrows(ConflictApiException.class,
                () -> asUser(() -> orderClient.update(UUID.fromString(ORDER_ID), patch)));
        assertEquals("CON-001", stale.getProblem().code());
        server.verify();
    }

    /**
     * Los filtros viajan como el servicio los lee: el enumerado por su nombre, la fecha en ISO (sin
     * {@code @DateTimeFormat} saldria con el formato corto de la maquina), el texto en blanco no
     * viaja y el orden se repite. Un valor que esta version no conoce se lee como {@code UNKNOWN} y
     * no rompe la pagina.
     */
    @Test
    void ordersArePagedWithTheirFiltersAndAnUnknownValueIsReadAsUnknown() {
        server.expect(requestTo(MAINTENANCE + "/orders?status=IN_PROGRESS&type=PREVENTIVE&assetType=TRACK_SECTION&trackId=12"
                        + "&plannedFrom=2026-09-01&plannedTo=2026-09-30&teamId=" + TEAM_ID + "&code=MO-0000&page=1&size=50"
                        + "&sort=plannedDate%2Casc&sort=code%2Cdesc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token-for-" + PRINCIPAL))
                .andRespond(withSuccess(stockPage(orderJson(ORDER_ID, "MO-000001", "IN_PROGRESS", "HIGH") + ","
                        + orderJson("2b3c4d5e-0000-4000-8000-000000000009", "MO-000002", "ON_HOLD", "SOMEDAY"), 1, 50, 52), MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(orderJson(ORDER_ID, "MO-000001", "IN_PROGRESS", "HIGH"), MediaType.APPLICATION_JSON));

        OrderFilter filter = new OrderFilter(MaintenanceOrderStatus.IN_PROGRESS, MaintenanceOrderType.PREVENTIVE, null, null,
                CatenaryAssetType.TRACK_SECTION, 12L, null, null, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30), "  ",
                UUID.fromString(TEAM_ID), " MO-0000 ");
        PageResponse<OrderDto> page = asUser(() -> orderClient.search(filter, 1, 50, List.of("plannedDate,asc", "code,desc")));
        OrderDto one = asUser(() -> orderClient.findById(UUID.fromString(ORDER_ID)));

        assertEquals(52, page.page().totalElements());
        OrderDto order = page.content().getFirst();
        assertEquals("MO-000001", order.code());
        assertEquals(MaintenanceOrderType.PREVENTIVE, order.type());
        assertEquals(MaintenancePriority.HIGH, order.priority());
        assertEquals("TS-0001 - Tramo 12", order.asset().label());
        assertEquals(CatenaryAssetType.TRACK_SECTION, order.asset().type());
        assertEquals("EQ-01 - Brigada norte", order.team().label());
        assertEquals(LocalDate.of(2026, 9, 14), order.plannedDate());
        assertEquals(3, order.completedTaskCount());
        assertEquals(new BigDecimal("450.00"), order.estimatedMinutes());
        assertEquals("mantenimiento.responsable", order.audit().createdBy());
        OrderDto unknown = page.content().get(1);
        assertEquals(MaintenanceOrderStatus.UNKNOWN, unknown.status());
        assertEquals(MaintenancePriority.UNKNOWN, unknown.priority());
        assertEquals("Desconocido", unknown.status().label());
        assertFalse(MaintenanceOrderStatus.selectable().contains(MaintenanceOrderStatus.UNKNOWN));
        assertEquals(6, MaintenanceOrderStatus.selectable().size());
        assertEquals(order, one);
        server.verify();
    }

    /** mto-maintenance manda el mismo JSON de error que mto-stock, con path y method de mas: se lee por los mismos alias. */
    @Test
    void theMaintenanceErrorJsonIsReadThroughItsAliases() {
        server.expect(requestTo(MAINTENANCE + "/orders?page=0&size=50&sort=nope%2Casc&sort=id%2Casc")).andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON)
                        .header("X-Correlation-Id", "corr-m1")
                        .body("{\"timestamp\":\"2026-09-26T10:00:00Z\",\"status\":400,\"error\":\"BAD_REQUEST\",\"message\":\"Invalid request parameter.\","
                                + "\"path\":\"/api/v1/maintenance/orders\",\"method\":\"GET\",\"errorCode\":\"REQ-400\",\"correlationId\":\"corr-m1\","
                                + "\"validationErrors\":[{\"field\":\"sort\",\"message\":\"unknown property 'nope'\"}]}"));
        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID)).andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":404,\"error\":\"NOT_FOUND\",\"message\":\"MaintenanceOrder with id " + ORDER_ID + " was not found\","
                                + "\"path\":\"/api/v1/maintenance/orders/" + ORDER_ID + "\",\"method\":\"GET\",\"errorCode\":\"ORD-404\","
                                + "\"correlationId\":null,\"validationErrors\":[]}"));

        ValidationApiException sort = assertThrows(ValidationApiException.class,
                () -> asUser(() -> orderClient.search(OrderFilter.NONE, 0, 50, List.of("nope,asc"))));
        NotFoundApiException missing = assertThrows(NotFoundApiException.class,
                () -> asUser(() -> orderClient.findById(UUID.fromString(ORDER_ID))));

        assertEquals("REQ-400", sort.getProblem().code());
        assertEquals("sort", sort.getProblem().errors().getFirst().field());
        assertEquals("unknown property 'nope'", sort.getProblem().errors().getFirst().message());
        assertEquals("corr-m1", sort.getReference());
        assertEquals("ORD-404", missing.getProblem().code());
        assertTrue(missing.getProblem().detail().contains("was not found"));
        server.verify();
    }

    private static final String INSULATOR_JSON = "{\"id\":\"" + ASSET_ID + "\",\"code\":\"SI-0007\",\"name\":\"AS-7\",\"type\":\"SECTION_INSULATOR\","
            + "\"description\":null,\"executionPackageId\":3,\"trackId\":12,\"stationId\":4,\"startKp\":12.400,\"endKp\":12.400,"
            + "\"profileSourceId\":null,\"sectioning\":null,\"trackKind\":null,\"connectedTrackId\":13,\"installationType\":\"TRACK_CONNECTION\","
            + "\"switches\":[{\"id\":\"2b3c4d5e-0000-4000-8000-00000000000a\",\"code\":\"W31\",\"kp\":12.410,\"turnoutDenominator\":9,"
            + "\"turnoutRate\":\"1:9\",\"trackId\":13,\"enabled\":false}],"
            + "\"sourceService\":\"mto-configuration\",\"sourceEntityId\":\"77\",\"sourceSequenceNumber\":41,\"enabled\":true,"
            + "\"enabledAtSource\":true,\"disabledLocally\":false,"
            + "\"preventiveIntervalDays\":180,\"lastPreventiveCompletedAt\":null,\"nextPreventiveDueAt\":\"2026-10-01T00:00:00Z\",\"audit\":null}";

    /**
     * Activos: la busqueda con sus filtros (el instante en ISO), el alta de un tramo sin lo vacio,
     * la modificacion parcial con solo lo que cambio, la reactivacion, la baja con un DELETE sin
     * cuerpo y las ordenes de un activo. Un tipo que esta version no conoce se lee como UNKNOWN.
     */
    @Test
    void assetsAreSearchedCreatedPartiallyUpdatedAndDisabled() {
        server.expect(requestTo(MAINTENANCE + "/assets?type=SECTION_INSULATOR&trackId=12&enabled=true&name=AS&preventiveDueBefore=2026-10-01T22%3A00%3A00Z"
                        + "&page=0&size=50&sort=trackId%2Casc&sort=startKp%2Casc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(INSULATOR_JSON + "," + INSULATOR_JSON.replace("SECTION_INSULATOR", "CANTILEVER")
                        .replace(ASSET_ID, "2b3c4d5e-0000-4000-8000-00000000000b")
                        .replace("\"enabled\":true,\"enabledAtSource\":true,\"disabledLocally\":false",
                                "\"enabled\":false,\"enabledAtSource\":false,\"disabledLocally\":true"), 0, 50, 2), MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/assets")).andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.code").value("TS-0002"))
                .andExpect(jsonPath("$.trackId").value(12))
                .andExpect(jsonPath("$.startKp").value(13.45))
                .andExpect(jsonPath("$.trackKind").value("DIVERTED"))
                .andExpect(jsonPath("$.description").doesNotExist())
                .andExpect(jsonPath("$.stationId").doesNotExist())
                .andRespond(withSuccess(INSULATOR_JSON.replace("SI-0007", "TS-0002"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/assets/" + ASSET_ID)).andExpect(method(HttpMethod.PATCH)).andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"preventiveIntervalDays\":90,\"description\":null,\"stationId\":null,\"version\":4}",
                        org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withSuccess(INSULATOR_JSON, MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/assets/" + ASSET_ID)).andExpect(method(HttpMethod.PATCH)).andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"enabled\":true,\"version\":4}", org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withSuccess(INSULATOR_JSON, MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/assets/" + ASSET_ID)).andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(MAINTENANCE + "/assets/" + ASSET_ID + "/orders?page=0&size=20&sort=createdAt%2Cdesc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(orderJson(ORDER_ID, "MO-000001", "COMPLETED", "LOW"), 0, 20, 1), MediaType.APPLICATION_JSON));

        PageResponse<AssetDto> page = asUser(() -> assetClient.search(new AssetFilter(CatenaryAssetType.SECTION_INSULATOR, 12L, null, null, true,
                " AS ", Instant.parse("2026-10-01T22:00:00Z")), 0, 50, List.of("trackId,asc", "startKp,asc")));
        AssetDto created = asUser(() -> assetClient.create(new AssetRequest("TS-0002", "Tramo 13", null, 3L, 12L, null,
                new BigDecimal("13.45"), new BigDecimal("14.2"), TrackKind.DIVERTED, null)));
        asUser(() -> assetClient.update(UUID.fromString(ASSET_ID), new MergePatch<>(
                new AssetUpdateRequest(null, null, null, 90, null, null, null, null, null, null), Set.of("description", "stationId"), 4L)));
        asUser(() -> assetClient.update(UUID.fromString(ASSET_ID), MergePatch.of(AssetUpdateRequest.enabled(true), 4L)));
        asUser(() -> {
            assetClient.disable(UUID.fromString(ASSET_ID));
            return null;
        });
        PageResponse<OrderDto> orders = asUser(() -> assetClient.orders(UUID.fromString(ASSET_ID), 0, 20, List.of("createdAt,desc")));

        AssetDto insulator = page.content().getFirst();
        assertTrue(insulator.isSynchronized());
        assertEquals(SectionInsulatorInstallation.TRACK_CONNECTION, insulator.installationType());
        assertEquals("W31 1:9", insulator.switches().getFirst().label());
        assertFalse(insulator.switches().getFirst().enabled(), "una aguja dada de baja sigue apareciendo, marcada");
        assertEquals(Instant.parse("2026-10-01T00:00:00Z"), insulator.nextPreventiveDueAt());
        assertEquals(CatenaryAssetType.UNKNOWN, page.content().get(1).type());
        assertFalse(insulator.isDisabledAtSource() || insulator.isDisabledLocally());
        AssetDto disabled = page.content().get(1);
        assertFalse(disabled.isEnabled());
        assertTrue(disabled.isDisabledAtSource(), "mto-configuration lo tiene desactivado");
        assertTrue(disabled.isDisabledLocally(), "y mantenimiento tambien");
        assertEquals("TS-0002", created.code());
        assertEquals(MaintenanceOrderStatus.COMPLETED, orders.content().getFirst().status());
        assertTrue(AssetUpdateRequest.enabled(false).equals(new AssetUpdateRequest(null, null, false, null, null, null, null, null, null, null)));
        server.verify();
    }

    /**
     * Los catalogos: equipos (solo se leen: se crean y se cambian en mto-resources), tipos de tarea
     * filtrados por grupo y plantillas con sus puntos.
     */
    @Test
    void maintenanceCataloguesAreRead() {
        String team = "{\"id\":\"" + TEAM_ID + "\",\"code\":\"EQ-01\",\"name\":\"Brigada norte\",\"baseName\":\"Base Norte\","
                + "\"vehicle\":\"DR-2\",\"active\":true,\"executionPackageIds\":[3,5],\"audit\":null}";
        // Uno sincronizado desde mto-resources: su unidad alli, su dotacion y su vehiculo; sin base.
        String synced = "{\"id\":\"2b3c4d5e-0000-4000-8000-000000000040\",\"code\":\"A\",\"name\":\"Equipo A\",\"baseName\":null,"
                + "\"vehicle\":\"DR-01\",\"active\":true,\"executionPackageIds\":[4],\"synchronizedFromResources\":true,"
                + "\"sourceEntityId\":\"5e6f7081-0000-4000-8000-000000000001\",\"leader\":{\"id\":\"3c4d5e6f-0000-4000-8000-000000000001\","
                + "\"code\":\"PER-000003\",\"fullName\":\"Yossi Cohen\",\"username\":\"equipo.jefe\",\"category\":\"TEAM_LEADER\"},"
                + "\"supervisor\":null,\"members\":[{\"id\":\"3c4d5e6f-0000-4000-8000-000000000011\",\"code\":\"PER-000011\","
                + "\"fullName\":\"Lineman 1\",\"username\":null,\"category\":\"FOREMAN_TRAINEE\"}],"
                + "\"defaultVehicleId\":\"9d0e1f20-0000-4000-8000-000000000001\",\"audit\":null}";
        server.expect(requestTo(MAINTENANCE + "/teams")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[" + team + "," + synced + "]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/task-types?functionalGroup=OVERHEAD_CONDUCTORS")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"id\":\"2b3c4d5e-0000-4000-8000-000000000020\",\"code\":\"RG-04\",\"description\":\"Revision del hilo de contacto\","
                        + "\"functionalGroup\":\"OVERHEAD_CONDUCTORS\",\"standardMinutesPerUnit\":12.50,\"unit\":\"SPAN\",\"fixedMinutes\":null,"
                        + "\"requiresFullPossession\":true,\"diagnostic\":false,\"active\":true,\"orderIndex\":4}]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/inspection-templates")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"id\":\"2b3c4d5e-0000-4000-8000-000000000030\",\"assetType\":\"PROFILE\",\"version\":2,"
                        + "\"name\":\"Perfil\",\"active\":true,\"items\":[{\"id\":\"2b3c4d5e-0000-4000-8000-000000000031\",\"code\":\"P-01\","
                        + "\"label\":\"Altura del hilo\",\"unit\":\"mm\",\"minValue\":5300,\"maxValue\":5700,\"requiresMeasure\":true,\"orderIndex\":1}]}]",
                        MediaType.APPLICATION_JSON));

        List<TeamDto> teams = asUser(() -> maintenanceCatalogClient.teams());
        List<TaskTypeDto> types = asUser(() -> maintenanceCatalogClient.taskTypes(FunctionalGroup.OVERHEAD_CONDUCTORS, null, null));
        List<InspectionTemplateDto> templates = asUser(() -> maintenanceCatalogClient.inspectionTemplates());

        assertEquals(Set.of(3L, 5L), teams.getFirst().executionPackageIds());
        assertEquals("EQ-01 - Brigada norte", teams.getFirst().label());
        assertFalse(teams.getFirst().fromResources(), "uno de antes, sin las claves nuevas, es local");
        TeamDto fromResources = teams.get(1);
        assertTrue(fromResources.fromResources());
        assertEquals(UUID.fromString("5e6f7081-0000-4000-8000-000000000001"), fromResources.sourceEntityId());
        assertEquals("PER-000003 · Yossi Cohen", fromResources.leader().label());
        assertEquals(PersonCategory.UNKNOWN, fromResources.members().getFirst().category(), "una categoria nueva no rompe la lista");
        assertEquals(UUID.fromString("9d0e1f20-0000-4000-8000-000000000001"), fromResources.defaultVehicleId());
        assertEquals(TaskUnit.SPAN, types.getFirst().unit());
        assertTrue(types.getFirst().requiresFullPossession());
        assertEquals(new BigDecimal("12.50"), types.getFirst().standardMinutesPerUnit());
        assertEquals(CatenaryAssetType.PROFILE, templates.getFirst().assetType());
        assertEquals(new BigDecimal("5300"), templates.getFirst().items().getFirst().minValue());
        server.verify();
    }

    private static final String STRICT_EMPTY = "{}";

    /**
     * El ciclo de una orden en sus rutas: alta sin lo vacio, modificacion con solo lo cambiado, y
     * cada transicion con su cuerpo (la fecha en ISO, lo vacio fuera, iniciar con un {} ). Un
     * TRN-001 llega como conflicto con su codigo.
     */
    @Test
    void ordersAreCreatedUpdatedAndMovedThroughTheirStates() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        server.expect(requestTo(MAINTENANCE + "/orders")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"title\":\"Revision tramo 12\",\"type\":\"PREVENTIVE\",\"priority\":\"MEDIUM\",\"assetId\":\""
                        + ASSET_ID + "\"}", strict))
                .andRespond(withSuccess(orderJson(ORDER_ID, "MO-000001", "DRAFT", "MEDIUM"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID)).andExpect(method(HttpMethod.PATCH)).andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"priority\":\"HIGH\",\"plannedDate\":\"2026-10-05\",\"teamId\":null,\"version\":3}", strict))
                .andRespond(withSuccess(orderJson(ORDER_ID, "MO-000001", "DRAFT", "HIGH"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID + "/plan")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"plannedDate\":\"2026-10-05\",\"comment\":\"noche del lunes\"}", strict))
                .andRespond(withSuccess(orderJson(ORDER_ID, "MO-000001", "PLANNED", "HIGH"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID + "/assign")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"teamId\":\"" + TEAM_ID + "\"}", strict))
                .andRespond(withSuccess(orderJson(ORDER_ID, "MO-000001", "ASSIGNED", "HIGH"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID + "/start")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json(STRICT_EMPTY, strict))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":409,\"error\":\"CONFLICT\",\"message\":\"Order MO-000001 cannot be started from ASSIGNED\","
                                + "\"errorCode\":\"TRN-001\",\"validationErrors\":[]}"));
        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID + "/complete")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"closingNotes\":\"Sin incidencias\",\"force\":true}", strict))
                .andRespond(withSuccess(orderJson(ORDER_ID, "MO-000001", "COMPLETED", "HIGH"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID + "/cancel")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"reason\":\"Duplicada\"}", strict))
                .andRespond(withSuccess(orderJson(ORDER_ID, "MO-000001", "CANCELLED", "HIGH"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID + "/history")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"id\":\"2b3c4d5e-0000-4000-8000-000000000040\",\"previousStatus\":null,\"newStatus\":\"DRAFT\","
                        + "\"changedAt\":\"2026-09-20T08:00:00Z\",\"changedBy\":\"mantenimiento.tecnico\",\"comment\":\"Order created\"},"
                        + "{\"id\":\"2b3c4d5e-0000-4000-8000-000000000041\",\"previousStatus\":\"DRAFT\",\"newStatus\":\"PLANNED\","
                        + "\"changedAt\":\"2026-09-21T08:00:00Z\",\"changedBy\":\"mantenimiento.tecnico\",\"comment\":null}]", MediaType.APPLICATION_JSON));

        UUID id = UUID.fromString(ORDER_ID);
        OrderDto created = asUser(() -> orderClient.create(new OrderRequest("Revision tramo 12", null, MaintenanceOrderType.PREVENTIVE,
                MaintenancePriority.MEDIUM, UUID.fromString(ASSET_ID), null, null, null, null)));
        asUser(() -> orderClient.update(id, new MergePatch<>(new OrderUpdateRequest(null, null, MaintenancePriority.HIGH, LocalDate.of(2026, 10, 5),
                null, null, null, null, null, null, null, null, null), Set.of("teamId"), 3L)));
        OrderDto planned = asUser(() -> orderClient.plan(id, new PlanOrderRequest(LocalDate.of(2026, 10, 5), "noche del lunes")));
        asUser(() -> orderClient.assign(id, new AssignOrderRequest(UUID.fromString(TEAM_ID), null, null)));
        ConflictApiException refused = assertThrows(ConflictApiException.class, () -> asUser(() -> orderClient.start(id, new CommentRequest(null))));
        OrderDto completed = asUser(() -> orderClient.complete(id, new CompleteOrderRequest("Sin incidencias", true, null)));
        OrderDto cancelled = asUser(() -> orderClient.cancel(id, new ReasonRequest("Duplicada")));
        List<StatusHistoryDto> history = asUser(() -> orderClient.history(id));

        assertEquals(MaintenanceOrderStatus.DRAFT, created.status());
        assertEquals(MaintenanceOrderStatus.PLANNED, planned.status());
        assertEquals("TRN-001", refused.getProblem().code());
        assertEquals(MaintenanceOrderStatus.COMPLETED, completed.status());
        assertEquals(MaintenanceOrderStatus.CANCELLED, cancelled.status());
        assertNull(history.getFirst().previousStatus(), "el alta no tiene estado anterior");
        assertEquals("PLANNED", history.get(1).newStatus());
        assertTrue(new OrderUpdateRequest(null, null, null, null, null, null, null, null, null, null, null, null, null).changesNothing());
        server.verify();
    }

    private static final String TASK_ID = "2b3c4d5e-0000-4000-8000-000000000050";

    private static String taskJson(String status) {
        return "{\"id\":\"" + TASK_ID + "\",\"orderId\":\"" + ORDER_ID + "\",\"sequence\":3,\"description\":\"Perfil 12-2.27\","
                + "\"status\":\"" + status + "\",\"assignedUser\":null,\"asset\":{\"id\":\"" + ASSET_ID + "\",\"code\":\"PRF-0001\","
                + "\"name\":\"12-2.27\",\"type\":\"PROFILE\",\"trackId\":12,\"startKp\":12.270,\"endKp\":12.270,\"sectioning\":\"S-3\","
                + "\"enabled\":true},\"shiftId\":null,\"startedAt\":null,\"completedAt\":null,\"defectsFound\":null,\"notes\":null,"
                + "\"photoRefs\":[],\"taskTypeCodes\":[\"RG-01\",\"RG-04\"],\"checkItems\":[{\"id\":\"2b3c4d5e-0000-4000-8000-000000000051\","
                + "\"code\":\"P-01\",\"label\":\"Altura del hilo\",\"unit\":\"mm\",\"minValue\":5300,\"maxValue\":5700,\"requiresMeasure\":true,"
                + "\"measuredValue\":null,\"adjusted\":null,\"valueAfterAdjustment\":null,\"itemResult\":null,\"notes\":null,\"orderIndex\":1,"
                + "\"outOfRange\":false}],\"audit\":null}";
    }

    @Test
    void tasksAreListedCreatedGeneratedUpdatedAndCancelled() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String tasks = MAINTENANCE + "/orders/" + ORDER_ID + "/tasks";
        server.expect(requestTo(tasks)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[" + taskJson("PENDING") + "," + taskJson("ON_HOLD") + "]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(tasks)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"description\":\"Revisar la mensula\",\"assetId\":\"" + ASSET_ID
                        + "\",\"taskTypeCodes\":[\"RG-04\"],\"withChecklist\":true}", strict))
                .andRespond(withSuccess(taskJson("PENDING"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(tasks + "/generate")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json(STRICT_EMPTY, strict))
                .andRespond(withSuccess("{\"createdTasks\":14,\"skippedProfiles\":2,\"totalTasks\":16,\"estimatedMinutes\":720.0,\"estimatedShifts\":3}",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(tasks + "/" + TASK_ID)).andExpect(method(HttpMethod.PATCH)).andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"taskTypeCodes\":[\"RG-01\"],\"notes\":\"Falta la llave\",\"assignedUser\":null,\"version\":2}", strict))
                .andRespond(withSuccess(taskJson("PENDING"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(tasks + "/" + TASK_ID + "/cancel")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"reason\":\"Perfil desmontado\"}", strict))
                .andRespond(withSuccess(taskJson("CANCELLED"), MediaType.APPLICATION_JSON));

        UUID orderId = UUID.fromString(ORDER_ID);
        UUID taskId = UUID.fromString(TASK_ID);
        List<TaskDto> listed = asUser(() -> orderClient.tasks(orderId));
        asUser(() -> orderClient.createTask(orderId, new TaskRequest("Revisar la mensula", UUID.fromString(ASSET_ID), null, List.of("RG-04"), true)));
        GenerateTasksResultDto generated = asUser(() -> orderClient.generateTasks(orderId, GenerateTasksRequest.ofSection(null, null, null, null)));
        asUser(() -> orderClient.updateTask(orderId, taskId, new MergePatch<>(new TaskUpdateRequest(null, null, List.of("RG-01"), "Falta la llave",
                null, null), Set.of("assignedUser"), 2L)));
        TaskDto cancelled = asUser(() -> orderClient.cancelTask(orderId, taskId, new ReasonRequest("Perfil desmontado")));

        TaskDto task = listed.getFirst();
        assertEquals(List.of("RG-01", "RG-04"), task.taskTypeCodes());
        assertEquals("12-2.27", task.asset().name());
        assertEquals(new BigDecimal("5300"), task.checkItems().getFirst().minValue());
        assertNull(task.checkItems().getFirst().itemResult());
        assertTrue(task.isOpen());
        assertEquals(MaintenanceTaskStatus.UNKNOWN, listed.get(1).status());
        assertFalse(listed.get(1).isOpen(), "un estado desconocido no abre ninguna accion");
        assertEquals(14, generated.createdTasks());
        assertEquals(3, generated.estimatedShifts());
        assertEquals(MaintenanceTaskStatus.CANCELLED, cancelled.status());
        assertEquals(CheckItemResult.UNKNOWN, CheckItemResult.of("MAYBE"));
        server.verify();
    }

    /**
     * Generar en varias vias del EP: una seleccion por sitio, con sus tipos y lo vacio fuera, y
     * {@code dryRun}; la previsualizacion trae cada activo, con lo creado por tipo de activo, y lo que
     * el cliente no conoce (un resultado nuevo, un tipo de activo nuevo como clave) se lee igual.
     */
    @Test
    void generatingSendsASelectionPerPlaceAndThePreviewBringsEachAsset() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID + "/tasks/generate")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"selections\":[{\"assetType\":\"PROFILE\",\"sectionId\":\"" + ASSET_ID + "\"},"
                        + "{\"assetType\":\"SECTION_INSULATOR\",\"trackId\":13,\"fromKp\":100,\"toKp\":200.5},"
                        + "{\"assetType\":\"DISCONNECTOR\",\"stationId\":4,\"taskTypeCodes\":[\"RP-06\"]},"
                        + "{\"assetType\":\"DISCONNECTOR\",\"assetIds\":[\"" + ASSET_ID + "\"]}],\"dryRun\":true}", strict))
                .andRespond(withSuccess("{\"createdTasks\":1,\"skippedProfiles\":0,\"totalTasks\":1,\"estimatedMinutes\":45,\"estimatedShifts\":1,"
                        + "\"skippedAssets\":0,\"createdByAssetType\":{\"DISCONNECTOR\":1,\"PROFILE\":0},\"skippedInOtherOrders\":1,"
                        + "\"otherOrderCodes\":[\"MO-000042\"],\"skippedOtherPackage\":2,\"skippedWithoutTaskTypes\":0,\"dryRun\":true,\"assets\":["
                        + "{\"assetId\":\"" + ASSET_ID + "\",\"code\":\"DSC-1\",\"name\":\"HSA-NS5\",\"type\":\"DISCONNECTOR\",\"trackId\":13,"
                        + "\"connectedTrackId\":null,\"kp\":12.9,\"taskTypeCodes\":[\"RP-06\"],\"withChecklist\":false,\"outcome\":\"CREATE\","
                        + "\"otherOrderCode\":null},{\"assetId\":\"" + ASSET_ID + "\",\"code\":\"PRF-1\",\"type\":\"PROFILE\","
                        + "\"outcome\":\"SOMETHING_NEW\",\"futureField\":1}]}", MediaType.APPLICATION_JSON));

        UUID asset = UUID.fromString(ASSET_ID);
        com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType disconnector =
                com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType.DISCONNECTOR;
        GenerateTasksResultDto preview = asUser(() -> orderClient.generateTasks(UUID.fromString(ORDER_ID), new GenerateTasksRequest(null, null, null, List.of(
                new GenerationSelection(com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType.PROFILE, asset, null, null, null, null, null, null),
                new GenerationSelection(com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType.SECTION_INSULATOR, null, 13L,
                        new BigDecimal("100"), new BigDecimal("200.5"), null, null, null),
                new GenerationSelection(disconnector, null, null, null, null, 4L, null, List.of("RP-06")),
                new GenerationSelection(disconnector, null, null, null, null, null, List.of(asset), null)), true)));

        assertEquals(Integer.valueOf(1), preview.createdByAssetType().get(disconnector));
        assertEquals(1, preview.inOtherOrders());
        assertEquals(List.of("MO-000042"), preview.otherOrderCodes());
        assertEquals(2, preview.otherPackage());
        assertEquals(Boolean.TRUE, preview.dryRun());
        assertEquals(List.of("RP-06"), preview.assets().getFirst().taskTypeCodes());
        assertEquals("DSC-1 - HSA-NS5", preview.assets().getFirst().label());
        assertEquals(GenerationOutcome.UNKNOWN, preview.assets().get(1).outcome(), "un resultado nuevo se lee como desconocido");
        assertEquals(List.of(), preview.assets().get(1).taskTypeCodes());
        assertEquals(DisconnectorDrive.MOTOR, DisconnectorDrive.of("MOTOR"));
        assertEquals(DisconnectorDrive.UNKNOWN, DisconnectorDrive.of("HYDRAULIC"));
        server.verify();
    }

    /**
     * Un aislador que une dos vias: su resumen trae la conectada, sus turnos se piden con las dos
     * ({@code trackId} repetido), generar con los aisladores manda los dos tipos, y el parte trae las
     * inspecciones del turno. Lo que un servicio anterior no manda se lee igual.
     */
    @Test
    void insulatorsJoiningTwoTracksAreWorkedFromEitherAndTheShiftReportBringsItsInspections() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID + "/tasks/generate")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"taskTypeCodes\":[\"RG-03\"],\"assetTypes\":[\"PROFILE\",\"SECTION_INSULATOR\"]}", strict))
                .andRespond(withSuccess("{\"createdTasks\":3,\"skippedProfiles\":14,\"totalTasks\":19,\"estimatedMinutes\":810.0,"
                        + "\"estimatedShifts\":3,\"skippedAssets\":16}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID + "/tasks/generate")).andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"createdTasks\":0,\"skippedProfiles\":14,\"totalTasks\":14,\"estimatedMinutes\":720.0,"
                        + "\"estimatedShifts\":3}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/shifts?trackId=13&trackId=12&status=IN_PROGRESS&page=0&size=50&sort=shiftDate%2Cdesc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"content\":[" + shiftJson("IN_PROGRESS") + "],\"page\":{\"size\":50,\"number\":0,"
                        + "\"totalElements\":1,\"totalPages\":1}}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/shifts/" + SHIFT_ID + "/report")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"shift\":" + shiftJson("CLOSED") + ",\"tasksCompleted\":0,\"tasksPending\":0,\"profilesReviewed\":0,"
                        + "\"defectsFound\":0,\"defectsResolved\":0,\"rows\":[],\"inspectionsRecorded\":1,\"inspections\":[{\"inspectionId\":\""
                        + INSPECTION_ID + "\",\"code\":\"INS-000040\",\"inspectionDate\":\"2026-10-06\",\"assetCode\":\"SIN-0041\","
                        + "\"assetName\":\"SI-W41\",\"assetType\":\"SECTION_INSULATOR\",\"trackId\":13,\"kp\":12.921,\"inspectionKind\":\"VISUAL\","
                        + "\"result\":\"UNSAFE\",\"inspector\":\"dana\",\"detectedDefects\":\"Patin quemado\",\"generatedDefectCode\":\"DEF-000007\","
                        + "\"generatedOrderCode\":\"MO-000031\",\"futureField\":1}]}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/inspections")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"assetId\":\"" + ASSET_ID + "\",\"inspectionDate\":\"2026-10-06\",\"inspectionKind\":\"VISUAL\","
                        + "\"result\":\"OK\",\"shiftId\":\"" + SHIFT_ID + "\"}", strict))
                .andRespond(withSuccess("{\"id\":\"" + INSPECTION_ID + "\",\"code\":\"INS-000041\",\"shiftId\":\"" + SHIFT_ID + "\"}",
                        MediaType.APPLICATION_JSON));

        UUID orderId = UUID.fromString(ORDER_ID);
        GenerateTasksResultDto generated = asUser(() -> orderClient.generateTasks(orderId, GenerateTasksRequest.ofSection(List.of("RG-03"), null,
                GenerateTasksRequest.WITH_INSULATORS, null)));
        GenerateTasksResultDto fromAnOlderService = asUser(() -> orderClient.generateTasks(orderId, GenerateTasksRequest.ofSection(null, null, null, null)));
        com.alejandro.mtobackoffice.client.dto.maintenance.AssetSummaryDto insulator = new com.alejandro.mtobackoffice.client.dto.maintenance.AssetSummaryDto(
                UUID.fromString(ASSET_ID), "SIN-0041", "SI-W41", com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType.SECTION_INSULATOR,
                13L, null, null, null, true, 12L, null, null, null);
        PageResponse<ShiftDto> shifts = asUser(() -> shiftClient.search(ShiftFilter.inProgressOn(insulator.tracks(99L)), 0, 50,
                List.of("shiftDate,desc")));
        com.alejandro.mtobackoffice.client.dto.maintenance.ShiftReportDto report = asUser(() -> reportClient.shiftReport(UUID.fromString(SHIFT_ID)));
        asUser(() -> inspectionClient.create(new InspectionRequest(UUID.fromString(ASSET_ID), LocalDate.of(2026, 10, 6), null, InspectionKind.VISUAL,
                InspectionResult.OK, null, null, null, null, null, UUID.fromString(SHIFT_ID))));

        assertEquals(16, generated.skipped());
        assertEquals(14, fromAnOlderService.skipped(), "sin skippedAssets cuenta los perfiles, como antes");
        assertEquals(0, fromAnOlderService.inOtherOrders(), "ni lo saltado nuevo");
        assertEquals(List.of(), fromAnOlderService.assets());
        assertEquals(1, shifts.content().size());
        assertEquals(List.of(12L), com.alejandro.mtobackoffice.client.dto.maintenance.AssetSummaryDto.tracksOf(null, 12L));
        assertEquals(1, report.inspectionsRecorded());
        assertEquals("SIN-0041 - SI-W41", report.inspections().getFirst().assetLabel());
        assertEquals(InspectionResult.UNSAFE, report.inspections().getFirst().result());
        assertEquals("MO-000031", report.inspections().getFirst().generatedOrderCode());
        server.verify();
    }

    private static final String SHIFT_ID = "2b3c4d5e-0000-4000-8000-000000000060";
    private static final String DISCONNECTOR_ID = "2b3c4d5e-0000-4000-8000-000000000061";

    private static String shiftJson(String status) {
        return "{\"id\":\"" + SHIFT_ID + "\",\"code\":\"SH-000001\",\"shiftDate\":\"2026-10-05\",\"team\":{\"id\":\"" + TEAM_ID
                + "\",\"code\":\"EQ-01\",\"name\":\"Brigada norte\",\"baseName\":\"Base Norte\"},\"baseName\":\"Base Norte\",\"vehicle\":\"DR-2\","
                + "\"possessionType\":\"FULL\",\"plannedStart\":\"2026-10-05T21:30:00Z\",\"plannedEnd\":\"2026-10-06T04:30:00Z\","
                + "\"actualStart\":null,\"actualEnd\":null,\"voltageCutoffAt\":null,\"netWorkMinutes\":null,"
                + "\"blockingDisconnectors\":[{\"id\":\"" + DISCONNECTOR_ID + "\",\"code\":\"DIS-0005\",\"name\":\"HSA-NS5\","
                + "\"type\":\"DISCONNECTOR\",\"trackId\":12,\"startKp\":12.000,\"endKp\":12.000,\"sectioning\":null,\"enabled\":true}],"
                + "\"earthingPoints\":\"P12-3, P12-9\",\"parkingPlace\":\"Apartadero km 11\",\"executionPackageId\":3,\"trackIds\":[12,13],"
                + "\"startKp\":12.000,\"endKp\":14.000,\"personnel\":\"4 operarios\",\"measurementEquipment\":null,\"status\":\"" + status + "\","
                + "\"observations\":null,\"audit\":null}";
    }

    /**
     * Turnos: la busqueda con sus fechas en ISO, el alta sin lo vacio, la modificacion con los
     * conjuntos enteros (un conjunto vacio de seccionadores es «ninguno»), las transiciones con sus
     * cuerpos, sus tareas y perfiles, y asignar una tarea con un POST sin cuerpo.
     */
    @Test
    void shiftsAreSearchedCreatedMovedAndGiveTheirTasksAndProfiles() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String shifts = MAINTENANCE + "/shifts";
        server.expect(requestTo(shifts + "?dateFrom=2026-10-01&dateTo=2026-10-31&trackId=12&status=IN_PROGRESS&possessionType=FULL"
                        + "&page=0&size=50&sort=shiftDate%2Cdesc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(shiftJson("IN_PROGRESS"), 0, 50, 1), MediaType.APPLICATION_JSON));
        server.expect(requestTo(shifts)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"shiftDate\":\"2026-10-05\",\"possessionType\":\"PARTIAL\",\"trackIds\":[12],"
                        + "\"plannedStart\":\"2026-10-05T21:30:00Z\"}", strict))
                .andRespond(withSuccess(shiftJson("PLANNED"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(shifts + "/" + SHIFT_ID)).andExpect(method(HttpMethod.PATCH)).andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"trackIds\":[12,13],\"blockingDisconnectorIds\":null,\"version\":5}", strict))
                .andRespond(withSuccess(shiftJson("PLANNED"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(shifts + "/" + SHIFT_ID + "/start")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json(STRICT_EMPTY, strict))
                .andRespond(withSuccess(shiftJson("IN_PROGRESS"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(shifts + "/" + SHIFT_ID + "/close")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"netWorkMinutes\":240,\"observations\":\"Sin incidencias\"}", strict))
                .andRespond(withSuccess(shiftJson("CLOSED"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(shifts + "/" + SHIFT_ID + "/cancel")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"reason\":\"Lluvia\"}", strict))
                .andRespond(withSuccess(shiftJson("CANCELLED"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(shifts + "/" + SHIFT_ID + "/tasks?status=PENDING")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[" + taskJson("PENDING") + "]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(shifts + "/" + SHIFT_ID + "/profiles")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"id\":\"" + ASSET_ID + "\",\"code\":\"PRF-0001\",\"name\":\"12-2.27\",\"type\":\"PROFILE\","
                        + "\"trackId\":12,\"startKp\":12.270,\"endKp\":12.270,\"sectioning\":\"S-3\",\"enabled\":true}]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(shifts + "/" + SHIFT_ID + "/tasks/" + TASK_ID)).andExpect(method(HttpMethod.POST))
                .andExpect(content().string(""))
                .andRespond(withSuccess(taskJson("PENDING"), MediaType.APPLICATION_JSON));
        // Sacarla del turno es un POST sin cuerpo, como asignarla (un DELETE pediria maintenance-delete).
        server.expect(requestTo(shifts + "/" + SHIFT_ID + "/tasks/" + TASK_ID + "/unassign")).andExpect(method(HttpMethod.POST))
                .andExpect(content().string(""))
                .andRespond(withSuccess(taskJson("PENDING"), MediaType.APPLICATION_JSON));

        UUID id = UUID.fromString(SHIFT_ID);
        PageResponse<ShiftDto> page = asUser(() -> shiftClient.search(new ShiftFilter(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31), null,
                List.of(12L), null, ShiftStatus.IN_PROGRESS, PossessionType.FULL), 0, 50, List.of("shiftDate,desc")));
        asUser(() -> shiftClient.create(new ShiftRequest(LocalDate.of(2026, 10, 5), null, null, null, PossessionType.PARTIAL,
                Instant.parse("2026-10-05T21:30:00Z"), null, null, null, null, null, Set.of(12L), null, null, null, null, null)));
        asUser(() -> shiftClient.update(id, new MergePatch<>(new ShiftUpdateRequest(null, null, null, null, null, null, null, null, null, null, null,
                new java.util.TreeSet<>(Set.of(12L, 13L)), null, null, null, null, null), Set.of("blockingDisconnectorIds"), 5L)));
        ShiftDto started = asUser(() -> shiftClient.start(id, new StartShiftRequest(null, null)));
        ShiftDto closed = asUser(() -> shiftClient.close(id, new CloseShiftRequest(null, null, 240, "Sin incidencias")));
        ShiftDto cancelled = asUser(() -> shiftClient.cancel(id, new ReasonRequest("Lluvia")));
        List<TaskDto> tasks = asUser(() -> shiftClient.tasks(id, MaintenanceTaskStatus.PENDING));
        List<com.alejandro.mtobackoffice.client.dto.maintenance.AssetSummaryDto> profiles = asUser(() -> shiftClient.profiles(id, null));
        TaskDto assigned = asUser(() -> shiftClient.assignTask(id, UUID.fromString(TASK_ID)));
        TaskDto unassigned = asUser(() -> shiftClient.unassignTask(id, UUID.fromString(TASK_ID)));

        ShiftDto shift = page.content().getFirst();
        assertEquals(List.of(12L, 13L), shift.trackIds());
        assertEquals("HSA-NS5", shift.blockingDisconnectors().getFirst().name());
        assertEquals(PossessionType.FULL, shift.possessionType());
        assertEquals("EQ-01 - Brigada norte", shift.team().label());
        assertEquals(ShiftStatus.IN_PROGRESS, started.status());
        assertEquals(ShiftStatus.CLOSED, closed.status());
        assertEquals(ShiftStatus.CANCELLED, cancelled.status());
        assertEquals(1, tasks.size());
        assertEquals("12-2.27", profiles.getFirst().name());
        assertEquals(UUID.fromString(TASK_ID), assigned.id());
        assertEquals(MaintenanceTaskStatus.PENDING, unassigned.status());
        server.verify();
    }

    /**
     * La dotacion y los vehiculos de un turno, de mto-resources: se leen con su forma (la movilidad
     * desconocida como UNKNOWN, el aparcamiento null hasta cerrarlo), el alta y el merge-patch mandan sus
     * ids (los linemen quitados a null) y el cierre dice donde quedo cada vehiculo, sin lo que no se dijo.
     */
    @Test
    void aShiftCarriesItsCrewAndVehiclesAndClosingSaysWhereEachIsLeft() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String shifts = MAINTENANCE + "/shifts";
        String leader = "3c4d5e6f-0000-4000-8000-0000000000a1";
        String lineman = "3c4d5e6f-0000-4000-8000-0000000000a2";
        String vehicle = "9d0e1f20-0000-4000-8000-0000000000a1";
        String site = "8c9d0e1f-0000-4000-8000-0000000000a1";
        String withCrew = shiftJson("CLOSED").replace("\"audit\":null}", "\"audit\":null,\"version\":4,"
                + "\"teamLeader\":{\"id\":\"" + leader + "\",\"code\":\"PER-000003\",\"fullName\":\"Yossi Cohen\",\"username\":\"equipo.jefe\","
                + "\"category\":\"TEAM_LEADER\"},\"supervisor\":null,\"linemen\":[{\"id\":\"" + lineman + "\",\"code\":\"PER-000011\","
                + "\"fullName\":\"Lineman Uno\",\"username\":null,\"category\":\"WORKER\"}],\"vehicles\":[{\"vehicleId\":\"" + vehicle + "\","
                + "\"code\":\"DR-01\",\"name\":\"Dresina 1\",\"mobility\":\"RAIL_ONLY\",\"category\":\"CATENARY_TOWER_CAR\",\"available\":true,"
                + "\"parking\":{\"siteId\":\"" + site + "\",\"trackId\":12,\"kp\":4.250,\"description\":null}},{\"vehicleId\":\"" + VEHICLE_ID
                + "\",\"code\":\"HV-01\",\"name\":null,\"mobility\":\"HOVER\",\"category\":\"HOVERCRAFT\",\"available\":false,\"parking\":null}]}");
        server.expect(requestTo(shifts)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"shiftDate\":\"2026-10-05\",\"possessionType\":\"PARTIAL\",\"trackIds\":[12],"
                        + "\"vehicleIds\":[\"" + vehicle + "\"],\"teamLeaderPersonId\":\"" + leader + "\",\"linemanPersonIds\":[\"" + lineman + "\"]}", strict))
                .andRespond(withSuccess(withCrew, MediaType.APPLICATION_JSON));
        server.expect(requestTo(shifts + "/" + SHIFT_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().json("{\"vehicleIds\":[\"" + vehicle + "\"],\"linemanPersonIds\":null,\"version\":4}", strict))
                .andRespond(withSuccess(withCrew, MediaType.APPLICATION_JSON));
        server.expect(requestTo(shifts + "/" + SHIFT_ID + "/close")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"parkings\":[{\"vehicleId\":\"" + vehicle + "\",\"parkingSiteId\":\"" + site + "\",\"trackId\":12,"
                        + "\"kp\":4.250},{\"vehicleId\":\"" + VEHICLE_ID + "\",\"description\":\"Puerta 3\"}]}", strict))
                .andRespond(withSuccess(withCrew, MediaType.APPLICATION_JSON));

        UUID id = UUID.fromString(SHIFT_ID);
        ShiftDto created = asUser(() -> shiftClient.create(new ShiftRequest(LocalDate.of(2026, 10, 5), null, null, null, PossessionType.PARTIAL,
                null, null, null, null, null, null, Set.of(12L), null, null, null, null, null, Set.of(UUID.fromString(vehicle)), UUID.fromString(leader),
                null, Set.of(UUID.fromString(lineman)), null)));
        asUser(() -> shiftClient.update(id, new MergePatch<>(new ShiftUpdateRequest(null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, Set.of(UUID.fromString(vehicle)), null, null, null, null), Set.of("linemanPersonIds"), 4L)));
        asUser(() -> shiftClient.close(id, new CloseShiftRequest(null, null, null, null, List.of(
                new VehicleParkingRequest(UUID.fromString(vehicle), UUID.fromString(site), 12L, new BigDecimal("4.250"), null),
                new VehicleParkingRequest(UUID.fromString(VEHICLE_ID), null, null, null, "Puerta 3")))));

        assertEquals("PER-000003 · Yossi Cohen", created.teamLeader().label());
        assertNull(created.supervisor());
        assertEquals(List.of("PER-000011"), created.linemen().stream().map(PersonSummaryDto::code).toList());
        ShiftVehicleDto dresina = created.vehicles().getFirst();
        assertEquals(new ShiftVehicleDto.Parking(UUID.fromString(site), 12L, new BigDecimal("4.250"), null), dresina.parking());
        assertEquals(new VehicleSummaryDto(UUID.fromString(vehicle), "DR-01", "Dresina 1", VehicleMobility.RAIL_ONLY, VehicleCategory.CATENARY_TOWER_CAR),
                dresina.summary());
        ShiftVehicleDto unknown = created.vehicles().get(1);
        assertEquals(VehicleMobility.UNKNOWN, unknown.mobility(), "una movilidad nueva no rompe el turno");
        assertEquals(VehicleCategory.UNKNOWN, unknown.category());
        assertNull(unknown.parking());
        assertEquals("HV-01", unknown.label());
        server.verify();
    }

    /**
     * Generar de verdad va con Prefer: respond-async. Si no termina en su espera, el 202 trae la operacion
     * (su Location es la ruta interna del servicio y no se sigue), que se pregunta por su id y al terminar
     * trae el mismo cuerpo que la llamada sincrona; si termina, el 200 de siempre. Un estado nuevo se lee
     * como UNKNOWN y se da por terminado.
     */
    @Test
    void aLongGenerationAnswersItsOperationWhichIsAskedByItsId() {
        String generate = MAINTENANCE + "/orders/" + ORDER_ID + "/tasks/generate";
        String operation = "2b3c4d5e-0000-4000-8000-0000000000c1";
        String result = "{\"createdTasks\":412,\"skippedProfiles\":0,\"totalTasks\":412,\"estimatedMinutes\":6000.0,\"estimatedShifts\":12,"
                + "\"skippedAssets\":0,\"dryRun\":false}";
        server.expect(requestTo(generate)).andExpect(method(HttpMethod.POST)).andExpect(header("Prefer", TaskGeneration.PREFER))
                .andRespond(withStatus(HttpStatus.ACCEPTED).contentType(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.LOCATION, "/api/v1/maintenance/operations/" + operation).header("Preference-Applied", "respond-async")
                        .body("{\"id\":\"" + operation + "\",\"kind\":\"GENERATE_TASKS\",\"scope\":\"EP-3\",\"status\":\"QUEUED\","
                                + "\"requestedBy\":\"mantenimiento.tecnico\",\"createdAt\":\"2026-10-16T21:00:00Z\"}"));
        server.expect(requestTo(MAINTENANCE + "/operations/" + operation)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"id\":\"" + operation + "\",\"kind\":\"GENERATE_TASKS\",\"status\":\"SUCCEEDED\",\"resultStatus\":200,"
                        + "\"result\":" + result + "}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(generate)).andExpect(method(HttpMethod.POST)).andExpect(header("Prefer", TaskGeneration.PREFER))
                .andRespond(withSuccess(result.replace("412", "14"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/operations/" + operation)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"id\":\"" + operation + "\",\"status\":\"PAUSED\",\"error\":{\"status\":500,\"errorCode\":\"OPS-410\","
                        + "\"message\":\"Abandoned\"}}", MediaType.APPLICATION_JSON));

        TaskGeneration generation = new TaskGeneration(orderClient, operationClient, new JsonMapper(), null);
        UUID orderId = UUID.fromString(ORDER_ID);
        TaskGeneration.Started slow = asUser(() -> generation.start(orderId, GenerateTasksRequest.ofSection(null, null, null, null)));
        OperationDto<GenerateTasksResultDto> queued = assertInstanceOf(TaskGeneration.Following.class, slow).operation();
        assertEquals(UUID.fromString(operation), queued.id());
        assertEquals(OperationStatus.QUEUED, queued.status());
        assertFalse(queued.status().isFinished());
        OperationDto<GenerateTasksResultDto> done = asUser(() -> generation.status(UUID.fromString(operation)));
        assertEquals(OperationStatus.SUCCEEDED, done.status());
        assertEquals(412, done.result().createdTasks());
        TaskGeneration.Started quick = asUser(() -> generation.start(orderId, GenerateTasksRequest.ofSection(null, null, null, null)));
        assertEquals(14, assertInstanceOf(TaskGeneration.Done.class, quick).result().createdTasks());
        OperationDto<GenerateTasksResultDto> unknown = asUser(() -> generation.status(UUID.fromString(operation)));
        assertEquals(OperationStatus.UNKNOWN, unknown.status());
        assertTrue(unknown.status().isFinished(), "un estado desconocido no se pregunta sin fin");
        assertEquals("OPS-410", TaskGeneration.failureOf(unknown).getProblem().code());
        assertEquals(500, TaskGeneration.failureOf(unknown).getStatus().value());
        // Un codigo que no es estandar no tiene nombre en HttpStatus: sigue siendo su error, no una excepcion al decirlo.
        OperationDto<GenerateTasksResultDto> odd = new OperationDto<>(UUID.fromString(operation), "GENERATE_TASKS", "EP-3", OperationStatus.FAILED,
                null, null, null, null, null, null, new OperationErrorDto(499, "XXX-499", "Client closed the request"));
        BackofficeApiException oddFailure = TaskGeneration.failureOf(odd);
        assertEquals(499, oddFailure.getStatus().value());
        assertEquals("HTTP 499", oddFailure.getProblem().title());
        assertEquals("XXX-499", oddFailure.getProblem().code());
        assertEquals(500, TaskGeneration.failureOf(new OperationDto<>(UUID.fromString(operation), "GENERATE_TASKS", "EP-3", OperationStatus.FAILED,
                null, null, null, null, null, null, new OperationErrorDto(42, null, "nonsense"))).getStatus().value(), "lo que no es un codigo HTTP es un 500");
        server.verify();
    }

    /** Trabajar una tarea: iniciarla en un turno, contestar su checklist y completarla con defectos y materiales. */
    @Test
    void aTaskIsStartedCheckedAndCompletedWithItsDefectsAndMaterials() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String task = MAINTENANCE + "/orders/" + ORDER_ID + "/tasks/" + TASK_ID;
        server.expect(requestTo(task + "/start")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"shiftId\":\"" + SHIFT_ID + "\"}", strict))
                .andRespond(withSuccess(taskJson("IN_PROGRESS"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(task + "/check-items/2b3c4d5e-0000-4000-8000-000000000051")).andExpect(method(HttpMethod.PATCH)).andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"measuredValue\":5250,\"itemResult\":\"OK\",\"notes\":null,\"version\":1}", strict))
                .andRespond(withStatus(HttpStatus.UNPROCESSABLE_CONTENT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":422,\"error\":\"UNPROCESSABLE_CONTENT\",\"message\":\"Item P-01 is out of range (5250 mm) and cannot be OK unless adjusted into range\","
                                + "\"errorCode\":\"INS-001\",\"validationErrors\":[]}"));
        server.expect(requestTo(task + "/complete")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"shiftId\":\"" + SHIFT_ID + "\",\"workComplete\":false,\"repairPlannedDate\":\"2026-10-12\","
                        + "\"inlineDefects\":[{\"severity\":\"HIGH\",\"description\":\"Pendola rota\"}],"
                        + "\"materials\":[{\"materialId\":\"" + MAT_ID + "\",\"warehouseId\":\"" + WH_ID + "\",\"quantity\":2,\"unit\":\"ud\"}]}", strict))
                .andRespond(withSuccess(taskJson("COMPLETED"), MediaType.APPLICATION_JSON));

        UUID orderId = UUID.fromString(ORDER_ID);
        UUID taskId = UUID.fromString(TASK_ID);
        TaskDto started = asUser(() -> orderClient.startTask(orderId, taskId, new StartTaskRequest(UUID.fromString(SHIFT_ID), null)));
        ValidationApiException outOfRange = assertThrows(ValidationApiException.class, () -> asUser(() -> orderClient.updateCheckItem(orderId,
                taskId, UUID.fromString("2b3c4d5e-0000-4000-8000-000000000051"), new MergePatch<>(new CheckItemUpdateRequest(new BigDecimal("5250"),
                        null, null, com.alejandro.mtobackoffice.client.dto.maintenance.CheckItemResult.OK, null), Set.of("notes"), 1L))));
        TaskDto completed = asUser(() -> orderClient.completeTask(orderId, taskId, new CompleteTaskRequest(UUID.fromString(SHIFT_ID), null, null,
                null, false, LocalDate.of(2026, 10, 12), List.of(new InlineDefectRequest(DefectSeverity.HIGH, "Pendola rota", null, null, null)),
                List.of(new TaskMaterialRequest(UUID.fromString(MAT_ID), null, UUID.fromString(WH_ID), new BigDecimal("2"), "ud")), null)));

        assertEquals(MaintenanceTaskStatus.IN_PROGRESS, started.status());
        assertEquals("INS-001", outOfRange.getProblem().code());
        assertEquals(MaintenanceTaskStatus.COMPLETED, completed.status());
        server.verify();
    }

    private static final String INSPECTION_ID = "2b3c4d5e-0000-4000-8000-000000000070";
    private static final String DEFECT_ID = "2b3c4d5e-0000-4000-8000-000000000071";

    private static String inspectionJson(String result, String generatedDefect) {
        return "{\"id\":\"" + INSPECTION_ID + "\",\"code\":\"INS-000001\",\"asset\":{\"id\":\"" + ASSET_ID + "\",\"code\":\"PRF-0001\","
                + "\"name\":\"12-2.27\",\"type\":\"PROFILE\",\"trackId\":12,\"startKp\":12.270,\"endKp\":12.270,\"sectioning\":null,\"enabled\":true},"
                + "\"executionPackageId\":3,\"trackId\":12,\"stationId\":null,\"kp\":12.270,\"inspectionDate\":\"2026-09-20\",\"inspector\":\"ana\","
                + "\"inspectionKind\":\"TECHNICAL\",\"templateId\":null,\"result\":\"" + result + "\",\"description\":null,\"detectedDefects\":\"Pendola rota\","
                + "\"recommendedActions\":null,\"generatedDefectId\":" + (generatedDefect == null ? "null" : "\"" + generatedDefect + "\"")
                + ",\"generatedOrderId\":null,\"originOrderId\":\"" + ORDER_ID + "\",\"shiftId\":null,\"items\":[],\"audit\":null}";
    }

    private static String defectJson(String status) {
        return "{\"id\":\"" + DEFECT_ID + "\",\"code\":\"DEF-000001\",\"asset\":{\"id\":\"" + ASSET_ID + "\",\"code\":\"PRF-0001\","
                + "\"name\":\"12-2.27\",\"type\":\"PROFILE\",\"trackId\":12,\"startKp\":12.270,\"endKp\":12.270,\"sectioning\":null,\"enabled\":true},"
                + "\"inspectionId\":\"" + INSPECTION_ID + "\",\"orderId\":null,\"severity\":\"HIGH\",\"status\":\"" + status + "\","
                + "\"description\":\"Pendola rota\",\"technicalNotes\":null,\"detectedAt\":\"2026-09-20T00:00:00Z\",\"resolvedAt\":null,"
                + "\"resolutionNotes\":null,\"discardReason\":null,\"executionPackageId\":3,\"trackId\":12,\"stationId\":null,\"startKp\":12.270,"
                + "\"endKp\":12.270,\"correctionType\":null,\"partsReplaced\":null,\"resolvedInShiftId\":null,\"repairPlannedDate\":null,"
                + "\"foundInTaskId\":null,\"photoRefs\":[],\"audit\":null}";
    }

    /** Inspecciones: busqueda con fechas ISO y orden de origen, alta, modificacion, un punto y lo que generan (idempotente). */
    @Test
    void inspectionsAreSearchedCreatedAndGenerateTheirDefectAndOrder() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String inspections = MAINTENANCE + "/inspections";
        server.expect(requestTo(inspections + "?result=MAJOR_DEFECT&inspectionFrom=2026-09-01&inspectionTo=2026-09-30&originOrderId=" + ORDER_ID
                        + "&page=0&size=50&sort=inspectionDate%2Cdesc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(inspectionJson("MAJOR_DEFECT", null), 0, 50, 1), MediaType.APPLICATION_JSON));
        server.expect(requestTo(inspections)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"assetId\":\"" + ASSET_ID + "\",\"inspectionDate\":\"2026-09-20\",\"inspectionKind\":\"TECHNICAL\","
                        + "\"result\":\"MAJOR_DEFECT\",\"originOrderId\":\"" + ORDER_ID + "\"}", strict))
                .andRespond(withSuccess(inspectionJson("MAJOR_DEFECT", null), MediaType.APPLICATION_JSON));
        server.expect(requestTo(inspections + "/" + INSPECTION_ID)).andExpect(method(HttpMethod.PATCH)).andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"result\":\"MINOR_DEFECT\",\"kp\":null,\"version\":6}", strict))
                .andRespond(withSuccess(inspectionJson("MINOR_DEFECT", null), MediaType.APPLICATION_JSON));
        server.expect(requestTo(inspections + "/" + INSPECTION_ID + "/items/2b3c4d5e-0000-4000-8000-000000000072")).andExpect(method(HttpMethod.PATCH)).andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"itemResult\":\"DEFECT\",\"notes\":\"Rota\",\"version\":0}", strict))
                .andRespond(withSuccess(inspectionJson("MINOR_DEFECT", null), MediaType.APPLICATION_JSON));
        server.expect(requestTo(inspections + "/" + INSPECTION_ID + "/create-defect")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"force\":true}", strict))
                .andRespond(withSuccess(defectJson("OPEN"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(inspections + "/" + INSPECTION_ID + "/create-corrective-order")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"priority\":\"HIGH\"}", strict))
                .andRespond(withSuccess(orderJson(ORDER_ID, "MO-000002", "DRAFT", "HIGH"), MediaType.APPLICATION_JSON));

        UUID id = UUID.fromString(INSPECTION_ID);
        PageResponse<InspectionDto> page = asUser(() -> inspectionClient.search(new InspectionFilter(InspectionResult.MAJOR_DEFECT, null, null, null,
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30), " ", UUID.fromString(ORDER_ID)), 0, 50, List.of("inspectionDate,desc")));
        asUser(() -> inspectionClient.create(new InspectionRequest(UUID.fromString(ASSET_ID), LocalDate.of(2026, 9, 20), null, InspectionKind.TECHNICAL,
                InspectionResult.MAJOR_DEFECT, null, null, null, null, UUID.fromString(ORDER_ID), null)));
        asUser(() -> inspectionClient.update(id, new MergePatch<>(new InspectionUpdateRequest(null, null, null, InspectionResult.MINOR_DEFECT,
                null, null, null, null), Set.of("kp"), 6L)));
        asUser(() -> inspectionClient.updateItem(id, UUID.fromString("2b3c4d5e-0000-4000-8000-000000000072"),
                MergePatch.of(new com.alejandro.mtobackoffice.client.dto.maintenance.CheckItemUpdateRequest(null, null, null,
                        com.alejandro.mtobackoffice.client.dto.maintenance.CheckItemResult.DEFECT, "Rota"), 0L)));
        DefectDto defect = asUser(() -> inspectionClient.createDefect(id, new CreateDefectFromInspectionRequest(null, null, null, true)));
        OrderDto order = asUser(() -> inspectionClient.createCorrectiveOrder(id, new CreateCorrectiveOrderRequest(null, null, MaintenancePriority.HIGH,
                null, null)));

        InspectionDto inspection = page.content().getFirst();
        assertEquals(InspectionKind.TECHNICAL, inspection.inspectionKind());
        assertEquals(UUID.fromString(ORDER_ID), inspection.originOrderId());
        assertTrue(inspection.result().foundSomething());
        assertFalse(InspectionResult.OK.foundSomething());
        assertEquals("DEF-000001", defect.code());
        assertEquals("MO-000002", order.code());
        server.verify();
    }

    /** Defectos: busqueda por instantes, alta, modificacion y sus transiciones con sus cuerpos; vincular es un POST sin cuerpo. */
    @Test
    void defectsAreSearchedCreatedAndMovedThroughTheirStates() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String defects = MAINTENANCE + "/defects";
        server.expect(requestTo(defects + "?severity=HIGH&status=OPEN&trackId=12&detectedFrom=2026-09-01T00%3A00%3A00Z&page=0&size=50"
                        + "&sort=detectedAt%2Cdesc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(defectJson("OPEN"), 0, 50, 1), MediaType.APPLICATION_JSON));
        server.expect(requestTo(defects)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"assetId\":\"" + ASSET_ID + "\",\"severity\":\"HIGH\",\"description\":\"Pendola rota\",\"orderId\":\""
                        + ORDER_ID + "\"}", strict))
                .andRespond(withSuccess(defectJson("IN_PROGRESS"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(defects + "/" + DEFECT_ID)).andExpect(method(HttpMethod.PATCH)).andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"repairPlannedDate\":\"2026-10-12\",\"technicalNotes\":null,\"version\":7}", strict))
                .andRespond(withSuccess(defectJson("OPEN"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(defects + "/" + DEFECT_ID + "/link-order/" + ORDER_ID)).andExpect(method(HttpMethod.POST))
                .andExpect(content().string(""))
                .andRespond(withSuccess(defectJson("IN_PROGRESS"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(defects + "/" + DEFECT_ID + "/resolve")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"resolutionNotes\":\"Pendola cambiada\",\"resolvedInShiftId\":\"" + SHIFT_ID + "\"}", strict))
                .andRespond(withSuccess(defectJson("RESOLVED"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(defects + "/" + DEFECT_ID + "/close")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"reason\":\"Verificado\"}", strict))
                .andRespond(withSuccess(defectJson("CLOSED"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(defects + "/" + DEFECT_ID + "/discard")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"reason\":\"Duplicado\"}", strict))
                .andRespond(withSuccess(defectJson("DISCARDED"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(defects + "/" + DEFECT_ID + "/history")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"id\":\"2b3c4d5e-0000-4000-8000-000000000073\",\"previousStatus\":null,\"newStatus\":\"OPEN\","
                        + "\"changedAt\":\"2026-09-20T08:00:00Z\",\"changedBy\":\"ana\",\"comment\":\"Created from inspection INS-000001\"}]",
                        MediaType.APPLICATION_JSON));

        UUID id = UUID.fromString(DEFECT_ID);
        PageResponse<DefectDto> page = asUser(() -> defectClient.search(new DefectFilter(com.alejandro.mtobackoffice.client.dto.maintenance.DefectSeverity.HIGH,
                DefectStatus.OPEN, null, null, 12L, null, Instant.parse("2026-09-01T00:00:00Z"), null), 0, 50, List.of("detectedAt,desc")));
        asUser(() -> defectClient.create(new DefectRequest(UUID.fromString(ASSET_ID), com.alejandro.mtobackoffice.client.dto.maintenance.DefectSeverity.HIGH,
                "Pendola rota", null, null, null, UUID.fromString(ORDER_ID), null, null, null, null, null, null)));
        asUser(() -> defectClient.update(id, new MergePatch<>(new DefectUpdateRequest(null, null, null, null, null, LocalDate.of(2026, 10, 12), null),
                Set.of("technicalNotes"), 7L)));
        DefectDto linked = asUser(() -> defectClient.linkOrder(id, UUID.fromString(ORDER_ID)));
        DefectDto resolved = asUser(() -> defectClient.resolve(id, new ResolveDefectRequest("Pendola cambiada", UUID.fromString(SHIFT_ID), null, null)));
        DefectDto closed = asUser(() -> defectClient.close(id, new ReasonRequest("Verificado")));
        DefectDto discarded = asUser(() -> defectClient.discard(id, new ReasonRequest("Duplicado")));
        List<StatusHistoryDto> history = asUser(() -> defectClient.history(id));

        assertEquals(UUID.fromString(INSPECTION_ID), page.content().getFirst().inspectionId());
        assertEquals(DefectStatus.IN_PROGRESS, linked.status());
        assertEquals(DefectStatus.RESOLVED, resolved.status());
        assertEquals(DefectStatus.CLOSED, closed.status());
        assertEquals(DefectStatus.DISCARDED, discarded.status());
        assertEquals("OPEN", history.getFirst().newStatus());
        assertTrue(DefectStatus.OPEN.isPending() && !DefectStatus.CLOSED.isEditable());
        server.verify();
    }

    private static final String LINE_ID = "2b3c4d5e-0000-4000-8000-000000000080";

    private static String lineJson(String status, String error) {
        return "{\"id\":\"" + LINE_ID + "\",\"orderId\":\"" + ORDER_ID + "\",\"taskId\":null,\"materialId\":\"" + MAT_ID + "\","
                + "\"materialCode\":\"MAT-001\",\"materialDescriptionSnapshot\":\"Hilo de contacto\",\"warehouseId\":\"" + WH_ID + "\","
                + "\"plannedQuantity\":4.000000,\"consumedQuantity\":null,\"unit\":\"m\",\"allowOverConsumption\":false,"
                + "\"stockReservationId\":" + ("RESERVED".equals(status) ? "\"" + RES_ID + "\"" : "null") + ",\"stockSyncStatus\":\"" + status + "\","
                + "\"stockSyncError\":" + (error == null ? "null" : "\"" + error + "\"") + ",\"audit\":null}";
    }

    /** La misma linea, con la peticion al almacen que se quedo sin respuesta. */
    private static String lineJson(String status, String error, String inDoubt) {
        String line = lineJson(status, error);
        return line.substring(0, line.length() - 1) + ",\"stockRequestInDoubt\":" + (inDoubt == null ? "null" : "\"" + inDoubt + "\"") + "}";
    }

    /**
     * Una linea dice que peticion mando al almacen y se quedo sin respuesta: con una reserva se puede
     * quitar (el servicio la confirma para liberarla); con una salida, o con una peticion que este
     * cliente no conoce, no. Sin peticion en duda, todo sigue como antes.
     */
    @Test
    void aLineSaysWhichRequestToStockIsInDoubtAndAnUnknownOneOpensNothing() {
        String materials = MAINTENANCE + "/orders/" + ORDER_ID + "/materials";
        server.expect(requestTo(materials)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[" + lineJson("FAILED", "reserve: Read timed out", "RESERVATION") + ","
                        + lineJson("FAILED", "consume: Read timed out", "OUTPUT") + "," + lineJson("FAILED", "reserve: stock down", "CANCELLATION") + ","
                        + lineJson("RESERVED", null) + "]", MediaType.APPLICATION_JSON));

        List<MaterialUsageDto> lines = asUser(() -> orderClient.materials(UUID.fromString(ORDER_ID)));

        assertEquals(Arrays.asList(StockRequestType.RESERVATION, StockRequestType.OUTPUT, StockRequestType.UNKNOWN, null),
                lines.stream().map(MaterialUsageDto::stockRequestInDoubt).toList());
        assertEquals(List.of(true, true, true, false), lines.stream().map(MaterialUsageDto::isInDoubt).toList());
        assertEquals(List.of(true, false, false, true), lines.stream().map(MaterialUsageDto::isRemovable).toList());
        assertEquals(List.of(StockRequestType.RESERVATION, StockRequestType.OUTPUT), StockRequestType.selectable());
        server.verify();
    }

    /**
     * Lineas de material: la lista, el alta sin lo vacio, la modificacion con solo lo cambiado,
     * sincronizar y quitar sin cuerpo (204), y el 503 STK-503 de un almacen caido al quitarla.
     */
    @Test
    void materialLinesAreRegisteredUpdatedSyncedAndRemoved() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String materials = MAINTENANCE + "/orders/" + ORDER_ID + "/materials";
        server.expect(requestTo(materials)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[" + lineJson("FAILED", "Stock service unavailable") + "]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(materials)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"materialId\":\"" + MAT_ID + "\",\"warehouseId\":\"" + WH_ID + "\",\"plannedQuantity\":4,"
                        + "\"unit\":\"m\"}", strict))
                .andRespond(withSuccess(lineJson("NOT_REQUESTED", null), MediaType.APPLICATION_JSON));
        server.expect(requestTo(materials + "/" + LINE_ID)).andExpect(method(HttpMethod.PATCH)).andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"consumedQuantity\":3,\"version\":2}", strict))
                .andRespond(withSuccess(lineJson("RESERVED", null), MediaType.APPLICATION_JSON));
        server.expect(requestTo(materials + "/" + LINE_ID + "/sync")).andExpect(method(HttpMethod.POST))
                .andExpect(content().string(""))
                .andRespond(withSuccess(lineJson("RESERVED", null), MediaType.APPLICATION_JSON));
        server.expect(requestTo(materials + "/" + LINE_ID)).andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(materials + "/" + LINE_ID)).andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":503,\"error\":\"SERVICE_UNAVAILABLE\",\"message\":\"Stock service unavailable\",\"errorCode\":\"STK-503\","
                                + "\"validationErrors\":[]}"));

        UUID orderId = UUID.fromString(ORDER_ID);
        UUID lineId = UUID.fromString(LINE_ID);
        List<MaterialUsageDto> lines = asUser(() -> orderClient.materials(orderId));
        asUser(() -> orderClient.registerMaterial(orderId, new MaterialUsageRequest(UUID.fromString(MAT_ID), null, UUID.fromString(WH_ID),
                new BigDecimal("4"), "m", null, null)));
        MaterialUsageDto updated = asUser(() -> orderClient.updateMaterial(orderId, lineId,
                MergePatch.of(new MaterialUsageUpdateRequest(null, new BigDecimal("3"), null), 2L)));
        MaterialUsageDto synced = asUser(() -> orderClient.syncMaterial(orderId, lineId));
        asUser(() -> {
            orderClient.removeMaterial(orderId, lineId);
            return null;
        });
        ServiceUnavailableApiException down = assertThrows(ServiceUnavailableApiException.class, () -> asUser(() -> {
            orderClient.removeMaterial(orderId, lineId);
            return null;
        }));

        MaterialUsageDto line = lines.getFirst();
        assertEquals(StockSyncStatus.FAILED, line.stockSyncStatus());
        assertEquals("Stock service unavailable", line.stockSyncError());
        assertEquals("MAT-001 - Hilo de contacto", line.materialLabel());
        assertFalse(line.isReserved());
        assertTrue(updated.isReserved());
        assertEquals(StockSyncStatus.RESERVED, synced.stockSyncStatus());
        assertEquals("STK-503", down.getProblem().code());
        assertEquals(503, down.getStatus().value());
        server.verify();
    }

    /**
     * Una linea que el almacen rechazo llega {@code REJECTED} con el motivo de stock, y sincronizarla
     * otra vez responde con su codigo: 422 {@code STK-422} si dice que no por otro motivo, 409
     * {@code STK-001} si faltan existencias. Fallida y rechazada son las dos lo que stock no hizo.
     */
    @Test
    void aRejectedLineCarriesStocksReasonAndSyncingItAgainAnswersWithItsCode() {
        String materials = MAINTENANCE + "/orders/" + ORDER_ID + "/materials";
        String reason = "mto-stock rejected 'reserve' with 422 WH-001: Warehouse WH-001 is inactive";
        server.expect(requestTo(materials)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[" + lineJson("REJECTED", reason) + "]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(materials + "/" + LINE_ID + "/sync")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.UNPROCESSABLE_ENTITY).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":422,\"error\":\"UNPROCESSABLE_ENTITY\",\"message\":\"" + reason + "\",\"errorCode\":\"STK-422\","
                                + "\"validationErrors\":[]}"));
        server.expect(requestTo(materials + "/" + LINE_ID + "/sync")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":409,\"error\":\"CONFLICT\",\"message\":\"mto-stock rejected 'reserve' with 409 STK-001: Insufficient stock\","
                                + "\"errorCode\":\"STK-001\",\"validationErrors\":[]}"));

        UUID orderId = UUID.fromString(ORDER_ID);
        UUID lineId = UUID.fromString(LINE_ID);
        MaterialUsageDto line = asUser(() -> orderClient.materials(orderId)).getFirst();
        ValidationApiException rejected = assertThrows(ValidationApiException.class, () -> asUser(() -> orderClient.syncMaterial(orderId, lineId)));
        ConflictApiException noStock = assertThrows(ConflictApiException.class, () -> asUser(() -> orderClient.syncMaterial(orderId, lineId)));

        assertEquals(StockSyncStatus.REJECTED, line.stockSyncStatus());
        assertEquals(reason, line.stockSyncError());
        assertTrue(StockSyncStatus.REJECTED.isSyncFailed());
        assertTrue(StockSyncStatus.FAILED.isSyncFailed());
        assertFalse(StockSyncStatus.RESERVED.isSyncFailed());
        assertEquals("STK-422", rejected.getProblem().code());
        assertFalse(rejected.getProblem().hasFieldErrors());
        assertEquals(reason, rejected.getProblem().detail());
        assertEquals("STK-001", noStock.getProblem().code());
        server.verify();
    }

    /**
     * El panel de la obra: su ambito y sus dias viajan en ISO y, sin decirlos, nada; en JSON o como fichero. Lo que el servicio no
     * sabe llega nulo, y una situacion, una fase o un estado nuevos se leen como desconocidos.
     */
    @Test
    void theProductionDashboardIsAskedWithItsScopeAndReadsWhatTheServiceMayAdd() {
        String progress = "{\"ratio\":0.3913,\"plannedRatio\":0.4726,\"gap\":-0.0813,\"status\":\"BEHIND\"}";
        String nothing = "{\"ratio\":null,\"plannedRatio\":null,\"gap\":null,\"status\":null}";
        server.expect(requestTo(PRODUCTION + "/progress/dashboard?executionPackageId=8&trackId=9&from=2026-10-01&to=2026-12-31")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"generatedAt\":\"2026-12-30T10:15:00Z\",\"from\":\"2026-10-01\",\"to\":\"2026-12-31\",\"asOf\":\"2026-12-30\","
                        + "\"executionPackageId\":8,\"executionPackageName\":\"EP6\",\"trackId\":9,\"trackName\":null,\"progress\":" + progress
                        + ",\"pace\":{\"ratioPerMonth\":0.0622,\"days\":90,\"expectedEnd\":null},\"plannedEnd\":\"2027-07-15\",\"curve\":[{\"date\":\"2026-12-31\","
                        + "\"ratio\":null,\"plannedRatio\":0.48}],\"byStage\":[{\"stage\":\"COMMISSIONING\",\"progress\":" + nothing + "}],\"byPackage\":[],"
                        + "\"byTrack\":[{\"executionPackageId\":8,\"executionPackageName\":\"EP6\",\"trackId\":9,\"trackName\":null,\"progress\":" + progress
                        + "}],\"activities\":[{\"code\":\"POLE_ERECTION\",\"name\":\"Izado de poste\",\"stage\":\"POLE\",\"unit\":\"UNIT\",\"total\":690,\"done\":386,"
                        + "\"undated\":42,\"progress\":" + progress + ",\"situation\":\"PAUSED\",\"plannedStart\":\"2026-06-01\",\"plannedEnd\":\"2027-02-28\","
                        + "\"months\":[{\"month\":\"2026-12\",\"done\":35.5,\"planned\":null}]}],\"situations\":[{\"situation\":\"PAUSED\",\"activities\":1}],"
                        + "\"reports\":{\"total\":3,\"draft\":1,\"submitted\":1,\"approved\":1,\"personHours\":48.50},\"teams\":[{\"teamId\":\"" + TASK_ID
                        + "\",\"code\":\"EC-01\",\"name\":null,\"reports\":2,\"personHours\":48.50}]}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(PRODUCTION + "/progress/dashboard")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"progress\":" + nothing + "}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(PRODUCTION + "/progress/dashboard?executionPackageId=8&format=xlsx")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("PK", MediaType.APPLICATION_OCTET_STREAM));

        ProductionDashboardDto track = asUser(() -> progressClient.dashboard(new DashboardQuery(8L, 9L, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 12, 31))));
        ProductionDashboardDto older = asUser(() -> progressClient.dashboard(new DashboardQuery(null, null, null, null)));
        ResponseEntity<byte[]> xlsx = asUser(() -> progressClient.dashboardFile(new DashboardQuery(8L, null, null, null), ReportFormat.XLSX));

        assertEquals(new BigDecimal("-0.0813"), track.progress().gap());
        assertNull(track.pace().expectedEnd());
        assertNull(track.curve().getFirst().ratio());
        assertEquals(WorkStage.UNKNOWN, track.byStage().getFirst().stage());
        assertFalse(track.byStage().getFirst().progress().isPlanned());
        assertEquals(ActivitySituation.UNKNOWN, track.activities().getFirst().situation());
        assertEquals(ActivitySituation.UNKNOWN, track.situations().getFirst().situation());
        assertEquals(YearMonth.of(2026, 12), track.activities().getFirst().months().getFirst().month());
        assertTrue(track.activities().getFirst().isDated());
        assertEquals("EC-01", track.teams().getFirst().label());
        assertEquals("TRACK 9", track.named("EP6", "TRACK 9", place -> place.named("EP6", "TRACK 9")).byTrack().getFirst().trackName());
        assertEquals(List.of(), older.curve());
        assertEquals("PK", new String(xlsx.getBody(), StandardCharsets.UTF_8));
        server.verify();
    }

    /**
     * El panel y el mapa de mantenimiento: lo elegido viaja con los nombres del servicio (los dias en ISO, cada valor de una
     * lista repetido y lo vacio, nada), en JSON o como fichero, y lo que una version nueva estrene se lee como desconocido.
     */
    @Test
    void theMaintenanceDashboardAndItsMapAreAskedWithTheirFiltersAndReadWhatTheServiceMayAdd() {
        String days = "from=2026-01-01&to=2026-12-29";
        String track = "\"executionPackageId\":3,\"executionPackageName\":\"EP3\",\"trackId\":12,\"trackName\":\"VIA 1\"";
        String progress = "\"progress\":{\"total\":10,\"checked\":4,\"inProgress\":1,\"pending\":5,\"ratio\":0.4000,\"coveredKm\":0.200,\"totalKm\":0.500}";
        server.expect(requestTo(MAINTENANCE + "/reports/dashboard?executionPackageId=3&trackId=12&" + days)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"generatedAt\":\"2026-12-29T10:00:00Z\",\"from\":\"2026-01-01\",\"to\":\"2026-12-29\"," + track + "," + progress
                        + ",\"byPackage\":[],\"byTrack\":[{" + track + "," + progress + ",\"openDefects\":3}],\"byType\":[{\"assetType\":\"PANTOGRAPH\"," + progress
                        + "}],\"defects\":{\"openAtStart\":1,\"detected\":4,\"resolved\":2,\"open\":3,\"beingRepaired\":1,\"resolvedRatio\":0.4000,"
                        + "\"averageResolutionDays\":12.50,\"averageCriticalResolutionDays\":null,\"oldestCritical\":{\"id\":\"" + DEFECT_ID
                        + "\",\"code\":\"DEF-000001\",\"days\":41}},\"bySeverity\":[{\"severity\":\"CRITICAL\",\"detected\":1,\"resolved\":0,\"open\":2,"
                        + "\"beingRepaired\":1},{\"severity\":\"EXTREME\",\"detected\":0,\"resolved\":0,\"open\":1,\"beingRepaired\":0}],"
                        + "\"byMonth\":[{\"month\":\"2026-12\",\"detected\":4,\"resolved\":2,\"open\":3}],\"byAge\":[{\"age\":\"OVER_A_YEAR\",\"open\":3}],"
                        + "\"openTracks\":[{" + track + ",\"open\":3,\"low\":0,\"medium\":0,\"high\":1,\"critical\":2}]}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/reports/dashboard?" + days + "&format=pdf")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("%PDF-1.7", MediaType.APPLICATION_PDF));
        String filters = "&stationId=4&assetType=PROFILE&assetType=DISCONNECTOR&state=PENDING&severity=CRITICAL&severity=HIGH&defects=OPEN&fromKp=17100.5";
        String figures = "{\"assets\":2,\"checked\":1,\"inProgress\":0,\"pending\":1,\"openDefects\":1,\"resolvedDefects\":0}";
        server.expect(requestTo(MAINTENANCE + "/reports/map?executionPackageId=3&trackId=12&trackId=14&" + days + filters)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"generatedAt\":\"2026-12-29T10:00:00Z\",\"from\":\"2026-01-01\",\"to\":\"2026-12-29\",\"matching\":" + figures
                        + ",\"total\":" + figures + ",\"tracks\":[{" + track + ",\"figures\":" + figures + ",\"ratio\":0.5000,\"stations\":[{\"stationId\":4,"
                        + "\"name\":\"NET\",\"fullName\":\"Netanya\",\"from\":0,\"to\":1.5}],\"poles\":[{\"id\":\"" + ASSET_ID + "\",\"sourceEntityId\":\"1200\","
                        + "\"name\":\"17-1.01\",\"kp\":17000.000,\"cantilevers\":2,\"sectioning\":\"OVERLAP\",\"state\":\"EXPIRED\",\"lastCheckedOn\":null,"
                        + "\"dueOn\":\"2027-01-10\",\"matches\":false}],\"equipment\":[{\"id\":\"" + TASK_ID + "\",\"sourceEntityId\":\"71\",\"type\":\"DISCONNECTOR\","
                        + "\"name\":\"HSA-NS1\",\"kp\":null,\"position\":null,\"poleId\":null,\"connects\":false,\"installationType\":null,\"state\":\"CHECKED\","
                        + "\"lastCheckedOn\":\"2026-03-04\",\"dueOn\":null,\"matches\":true}],\"defects\":[{\"id\":\"" + DEFECT_ID + "\",\"code\":\"DEF-000001\","
                        + "\"severity\":\"HIGH\",\"status\":\"OPEN\",\"open\":true,\"description\":\"Pendola rota\",\"detectedAt\":\"2026-11-18T09:00:00Z\","
                        + "\"resolvedAt\":null,\"days\":41,\"repairPlannedDate\":null,\"assetId\":\"" + ASSET_ID + "\",\"assetName\":\"17-1.01\","
                        + "\"assetType\":\"PROFILE\",\"kp\":17000.000,\"position\":0,\"orderId\":null,\"orderCode\":null,\"matches\":true}]}]}",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/reports/map?" + days + "&format=xlsx")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("PK", MediaType.APPLICATION_OCTET_STREAM));

        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 12, 29);
        DashboardDto dashboard = asUser(() -> overviewClient.dashboard(new DashboardQuery(3L, 12L, from, to)));
        ResponseEntity<byte[]> pdf = asUser(() -> overviewClient.dashboardFile(new DashboardQuery(null, null, from, to), ReportFormat.PDF));
        MaintenanceMapDto map = asUser(() -> overviewClient.map(new MapQuery(3L, List.of(12L, 14L), from, to, 4L,
                List.of(CatenaryAssetType.PROFILE, CatenaryAssetType.DISCONNECTOR), List.of(CheckState.PENDING),
                List.of(DefectSeverity.CRITICAL, DefectSeverity.HIGH), DefectSituation.OPEN, new BigDecimal("17100.5"), null)));
        ResponseEntity<byte[]> xlsx = asUser(() -> overviewClient.mapFile(new MapQuery(null, List.of(), from, to, null, List.of(), List.of(), List.of(), null,
                null, null), ReportFormat.XLSX));

        assertEquals(new BigDecimal("0.4000"), dashboard.progress().ratio());
        assertEquals(CatenaryAssetType.UNKNOWN, dashboard.byType().getFirst().assetType());
        assertEquals(2, dashboard.openCriticals());
        assertEquals(DefectSeverity.UNKNOWN, dashboard.bySeverity().get(1).severity());
        assertEquals(DefectAge.UNKNOWN, dashboard.byAge().getFirst().age());
        assertEquals(YearMonth.of(2026, 12), dashboard.byMonth().getFirst().month());
        assertEquals(1, dashboard.openTracks().getFirst().open(DefectSeverity.HIGH));
        assertEquals("%PDF-1.7", new String(pdf.getBody(), StandardCharsets.UTF_8));
        MaintenanceMapDto.Track read = map.tracks().getFirst();
        assertEquals(CheckState.UNKNOWN, read.poles().getFirst().state());
        assertEquals("1200", read.poles().getFirst().sourceEntityId());
        assertEquals(CatenaryAssetType.PROFILE, read.poles().getFirst().type());
        assertNull(read.equipment().getFirst().position());
        assertEquals(41, read.defects().getFirst().days());
        assertEquals("PK", new String(xlsx.getBody(), StandardCharsets.UTF_8));
        server.verify();
    }

    /**
     * Informes: el JSON y el fichero de cada uno por la misma ruta, que se distinguen por
     * {@code format}. Los instantes del avance van en ISO, el mes como {@code 2026-09} y el fichero
     * vuelve con su nombre y su tipo. El avance es una fraccion (0.4500) y se lee tal cual; un tipo
     * de activo que esta version no conoce no rompe el informe.
     */
    @Test
    void reportsComeAsJsonOrAsAFileWithItsNameThroughTheSameRoute() {
        String progress = MAINTENANCE + "/reports/progress?executionPackageId=3&trackId=12&assetType=PROFILE"
                + "&from=2026-09-01T00%3A00%3A00Z&to=2026-09-30T23%3A59%3A59.999Z";
        server.expect(requestTo(progress)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"from\":\"2026-09-01T00:00:00Z\",\"to\":\"2026-09-30T23:59:59.999Z\",\"totalAssets\":40,"
                        + "\"checkedAssets\":18,\"completionRatio\":0.4500,\"coveredKm\":5.400,\"totalKm\":12.000,\"rows\":["
                        + "{\"executionPackageId\":3,\"trackId\":12,\"assetType\":\"PROFILE\",\"totalAssets\":40,\"checkedAssets\":18,"
                        + "\"completionRatio\":0.4500,\"coveredKm\":5.400,\"totalKm\":12.000},"
                        + "{\"executionPackageId\":3,\"trackId\":12,\"assetType\":\"CROSSOVER\",\"totalAssets\":0,\"checkedAssets\":0,"
                        + "\"completionRatio\":0.0000,\"coveredKm\":0,\"totalKm\":0}]}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(progress + "&format=xlsx")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("PK", MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"progress-report-2026-09-30.xlsx\""));
        server.expect(requestTo(MAINTENANCE + "/reports/monthly?month=2026-09")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"month\":\"2026-09\",\"executionPackageId\":null,\"shiftsPlanned\":8,\"shiftsClosed\":6,"
                        + "\"shiftsCancelled\":1,\"netWorkMinutes\":1440,\"averageNetMinutesPerShift\":240.00,\"ordersCompleted\":3,"
                        + "\"tasksCompleted\":45,\"profilesChecked\":44,\"coveredKm\":2.900,\"defectsDetected\":5,\"defectsResolved\":3,"
                        + "\"correctiveOrdersCreated\":2,\"materials\":[{\"materialId\":\"" + MAT_ID + "\",\"materialCode\":\"MAT-001\","
                        + "\"unit\":\"m\",\"consumedQuantity\":12.500000}]}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/reports/monthly?month=2026-09&executionPackageId=3&format=pdf")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("%PDF-1.7", MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"monthly-report-2026-09.pdf\""));
        server.expect(requestTo(MAINTENANCE + "/shifts/" + SHIFT_ID + "/report")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"shift\":" + shiftJson("CLOSED") + ",\"tasksCompleted\":2,\"tasksPending\":1,"
                        + "\"profilesReviewed\":2,\"defectsFound\":1,\"defectsResolved\":0,\"rows\":[{\"number\":1,\"taskId\":\"" + TASK_ID + "\","
                        + "\"orderCode\":\"MO-000001\",\"executionPackageId\":3,\"trackId\":12,\"profileCode\":\"PRF-0001\","
                        + "\"profileName\":\"12-2.27\",\"kp\":12.270,\"sectioning\":\"S-3\",\"switches\":[],\"taskTypeCodes\":[\"RG-01\",\"RG-04\"],"
                        + "\"worksPerformed\":\"Revision general\",\"defectsFound\":\"DEF-000001\",\"materials\":[\"MAT-001 2 m\"],"
                        + "\"startedAt\":\"2026-10-05T22:10:00Z\",\"completedAt\":\"2026-10-05T23:00:00Z\",\"status\":\"COMPLETED\","
                        + "\"workComplete\":true,\"repairPlannedDate\":null,\"photoRefs\":null}]}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/shifts/" + SHIFT_ID + "/report?format=xlsx")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("PK", MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"shift-report-SH-000001-2026-10-05.xlsx\""));

        Instant from = Instant.parse("2026-09-01T00:00:00Z");
        Instant to = Instant.parse("2026-09-30T23:59:59.999Z");
        ProgressReportDto report = asUser(() -> reportClient.progress(3L, 12L, CatenaryAssetType.PROFILE, from, to));
        ResponseEntity<byte[]> progressFile = asUser(() -> reportClient.progressFile(3L, 12L, CatenaryAssetType.PROFILE, from, to,
                ReportFormat.XLSX.parameter()));
        MonthlyReportDto monthly = asUser(() -> reportClient.monthly(YearMonth.of(2026, 9), null));
        ResponseEntity<byte[]> monthlyFile = asUser(() -> reportClient.monthlyFile(YearMonth.of(2026, 9), 3L, ReportFormat.PDF.parameter()));
        ShiftReportDto shiftReport = asUser(() -> reportClient.shiftReport(UUID.fromString(SHIFT_ID)));
        ResponseEntity<byte[]> shiftFile = asUser(() -> reportClient.shiftReportFile(UUID.fromString(SHIFT_ID), ReportFormat.XLSX.parameter()));

        assertEquals(18, report.checkedAssets());
        assertEquals(new BigDecimal("0.4500"), report.completionRatio());
        assertEquals(from, report.from());
        assertEquals(CatenaryAssetType.PROFILE, report.rows().getFirst().assetType());
        assertEquals(CatenaryAssetType.UNKNOWN, report.rows().get(1).assetType());
        assertEquals("progress-report-2026-09-30.xlsx", progressFile.getHeaders().getContentDisposition().getFilename());
        assertEquals("PK", new String(progressFile.getBody(), StandardCharsets.UTF_8));
        assertEquals(YearMonth.of(2026, 9), monthly.month());
        assertEquals(new BigDecimal("240.00"), monthly.averageNetMinutesPerShift());
        assertEquals("MAT-001", monthly.materials().getFirst().materialCode());
        assertEquals(MediaType.APPLICATION_PDF, monthlyFile.getHeaders().getContentType());
        assertEquals("monthly-report-2026-09.pdf", monthlyFile.getHeaders().getContentDisposition().getFilename());
        assertEquals("SH-000001", shiftReport.shift().code());
        assertEquals(List.of("RG-01", "RG-04"), shiftReport.rows().getFirst().taskTypeCodes());
        assertEquals(List.of(), shiftReport.rows().getFirst().photoRefs(), "una lista a null se lee vacia");
        assertEquals(MaintenanceTaskStatus.COMPLETED, shiftReport.rows().getFirst().status());
        assertEquals("shift-report-SH-000001-2026-10-05.xlsx", shiftFile.getHeaders().getContentDisposition().getFilename());
        server.verify();
    }

    private static String maintenanceRevision(long number, String operation, String source, String entity) {
        return "{\"revision\":{\"revision\":" + number + ",\"revisionAt\":\"2026-10-06T05:00:00Z\",\"operation\":\"" + operation + "\","
                + "\"author\":\"mantenimiento.tecnico\",\"source\":\"" + source + "\",\"correlationId\":\"c-" + number + "\"},\"entity\":" + entity + "}";
    }

    /**
     * El historial de cada recurso de mantenimiento, con la foto tipada (el generico se resuelve en
     * cada interfaz) y la mas reciente primero tal como llega. Un activo que solo ha llegado por datos
     * maestros no tiene ninguna revision, y el servicio responde 404.
     */
    @Test
    void maintenanceRevisionsComeTypedForEachResourceAndNoneIsANotFound() {
        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID + "/revisions?page=0&size=20")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(maintenanceRevision(7, "UPDATED", "HTTP", orderJson(ORDER_ID, "MO-000001", "IN_PROGRESS", "HIGH"))
                        + "," + maintenanceRevision(2, "CREATED", "HTTP", orderJson(ORDER_ID, "MO-000001", "DRAFT", "MEDIUM")), 0, 20, 2),
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/shifts/" + SHIFT_ID + "/revisions?page=0&size=20")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(maintenanceRevision(9, "UPDATED", "HTTP", shiftJson("CLOSED")), 0, 20, 1), MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/inspections/" + INSPECTION_ID + "/revisions?page=0&size=20")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(maintenanceRevision(4, "UPDATED", "HTTP", inspectionJson("MINOR_DEFECT", DEFECT_ID)), 0, 20, 1),
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/defects/" + DEFECT_ID + "/revisions?page=0&size=20")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(maintenanceRevision(5, "UPDATED", "SYSTEM", defectJson("RESOLVED")), 0, 20, 1),
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/assets/" + ASSET_ID + "/revisions?page=0&size=20")).andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":404,\"error\":\"NOT_FOUND\",\"message\":\"CatenaryAsset not found: " + ASSET_ID + "\","
                                + "\"errorCode\":\"APP-404\",\"validationErrors\":[]}"));

        PageResponse<RevisionDto<OrderDto>> orders = asUser(() -> orderClient.revisions(UUID.fromString(ORDER_ID), 0, 20));
        PageResponse<RevisionDto<ShiftDto>> shifts = asUser(() -> shiftClient.revisions(UUID.fromString(SHIFT_ID), 0, 20));
        PageResponse<RevisionDto<InspectionDto>> inspections = asUser(() -> inspectionClient.revisions(UUID.fromString(INSPECTION_ID), 0, 20));
        PageResponse<RevisionDto<DefectDto>> defects = asUser(() -> defectClient.revisions(UUID.fromString(DEFECT_ID), 0, 20));
        NotFoundApiException none = assertThrows(NotFoundApiException.class,
                () -> asUser(() -> assetClient.revisions(UUID.fromString(ASSET_ID), 0, 20)));

        assertEquals(2, orders.page().totalElements());
        RevisionDto<OrderDto> newest = orders.content().getFirst();
        assertEquals(7, newest.revision().revision());
        assertEquals(RevisionOperation.UPDATED, newest.revision().operation());
        assertEquals("c-7", newest.revision().correlationId());
        assertEquals(MaintenanceOrderStatus.IN_PROGRESS, newest.entity().status());
        assertEquals(MaintenanceOrderStatus.DRAFT, orders.content().get(1).entity().status());
        assertEquals(RevisionOperation.CREATED, orders.content().get(1).revision().operation());
        assertEquals(ShiftStatus.CLOSED, shifts.content().getFirst().entity().status());
        assertEquals(InspectionResult.MINOR_DEFECT, inspections.content().getFirst().entity().result());
        assertEquals("SYSTEM", defects.content().getFirst().revision().source());
        assertEquals(DefectStatus.RESOLVED, defects.content().getFirst().entity().status());
        assertEquals("APP-404", none.getProblem().code());
        server.verify();
    }

    // --- Notificaciones (mto-notification) ------------------------------------------------------

    private static final String NOTIFICATIONS = GATEWAY + "/api/notifications";
    private static final String NOTIFICATION_ID = "5e6f7a8b-0000-4000-8000-000000000501";
    private static final String NOTIFICATION_ID_2 = "5e6f7a8b-0000-4000-8000-000000000502";
    private static final String EVENT_ID = "5e6f7a8b-0000-4000-8000-000000000511";

    /** Una notificacion como la devuelve mto-notification; {@code severity} va tal cual, para probar las desconocidas. */
    private static String inboxItemJson(String id, boolean read, String severity) {
        return "{\"id\":\"" + id + "\",\"ruleKey\":\"maintenance-order-urgent\",\"category\":\"MAINTENANCE\",\"severity\":\"" + severity
                + "\",\"title\":\"Orden urgente MO-000012\",\"body\":\"Creada por mantenimiento.tecnico\","
                + "\"link\":\"/mantenimiento/ordenes/" + ORDER_ID + "\",\"subjectType\":\"order\",\"subjectId\":\"" + ORDER_ID + "\","
                + "\"activityEventId\":\"" + EVENT_ID + "\",\"createdAt\":\"2026-09-28T06:07:00Z\",\"read\":" + read
                + ",\"readAt\":" + (read ? "\"2026-09-28T07:00:00Z\"" : "null") + ",\"unknownTomorrow\":1}";
    }

    private static String activityEventJson(String id, String category, String actorKind, String supersededBy) {
        return "{\"id\":\"" + id + "\",\"seq\":118,\"sourceService\":\"mto-users\",\"sourceEventId\":\"f0000000-0000-4000-8000-000000000001\","
                + "\"category\":\"" + category + "\",\"type\":\"users.user.created\",\"severity\":\"INFO\","
                + "\"occurredAt\":\"2026-09-28T06:07:00Z\",\"recordedAt\":\"2026-09-28T06:07:01Z\","
                + "\"actor\":{\"kind\":\"" + actorKind + "\",\"username\":\"usuarios.responsable\",\"id\":\"a0000000-0000-4000-8000-000000000042\"},"
                + "\"subject\":{\"type\":\"user\",\"id\":\"u-1\",\"label\":\"nueva.persona\"},\"correlationId\":\"corr-n7\",\"eventCount\":1,"
                + "\"payload\":{\"targetUsername\":\"nueva.persona\",\"temporaryCredential\":true,\"actions\":[\"VERIFY_EMAIL\"]},"
                + "\"supersededBy\":" + (supersededBy == null ? "null" : "\"" + supersededBy + "\"") + ",\"unknownTomorrow\":1}";
    }

    @Test
    void theInboxIsReadWithItsFiltersAndAnUnknownSeverityIsReadAsUnknown() {
        server.expect(requestTo(NOTIFICATIONS + "/inbox?unread=true&category=MAINTENANCE&from=2026-09-01T00%3A00%3A00Z&page=0&size=20"
                        + "&sort=createdAt%2Cdesc"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token-for-" + PRINCIPAL))
                .andExpect(header("X-Correlation-Id", matchesRegex(UUID_PATTERN)))
                .andRespond(withSuccess(stockPage(inboxItemJson(NOTIFICATION_ID, false, "CRITICAL") + "," + inboxItemJson(NOTIFICATION_ID_2, true, "FATAL"),
                        0, 20, 2), MediaType.APPLICATION_JSON));
        // Sin filtros no viaja ninguno: para el servicio un filtro ausente no filtra.
        server.expect(requestTo(NOTIFICATIONS + "/inbox?page=1&size=20&sort=severity%2Casc&sort=createdAt%2Cdesc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("", 1, 20, 0), MediaType.APPLICATION_JSON));

        PageResponse<InboxItemDto> page = asUser(() -> notificationClient.inbox(new InboxFilter(true, ActivityCategory.MAINTENANCE, null,
                Instant.parse("2026-09-01T00:00:00Z"), null), 0, 20, List.of("createdAt,desc")));
        PageResponse<InboxItemDto> empty = asUser(() -> notificationClient.inbox(InboxFilter.NONE, 1, 20, List.of("severity,asc")));

        assertEquals(2, page.page().totalElements());
        InboxItemDto unread = page.content().getFirst();
        assertEquals(UUID.fromString(NOTIFICATION_ID), unread.id());
        assertEquals(ActivityCategory.MAINTENANCE, unread.category());
        assertEquals(ActivitySeverity.CRITICAL, unread.severity());
        assertEquals("/mantenimiento/ordenes/" + ORDER_ID, unread.link());
        assertTrue(unread.hasLink());
        assertEquals(UUID.fromString(EVENT_ID), unread.activityEventId());
        assertFalse(unread.read());
        assertNull(unread.readAt());
        InboxItemDto read = page.content().get(1);
        assertTrue(read.read());
        assertEquals(Instant.parse("2026-09-28T07:00:00Z"), read.readAt());
        assertEquals(ActivitySeverity.UNKNOWN, read.severity(), "una gravedad nueva en el servicio no rompe la bandeja");
        assertTrue(empty.content().isEmpty());
        server.verify();
    }

    @Test
    void theUnreadCountIsCappedAndTheMarksArePostsWithoutBody() {
        server.expect(requestTo(NOTIFICATIONS + "/inbox/unread-count")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"count\":100,\"capped\":true}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(NOTIFICATIONS + "/inbox/" + NOTIFICATION_ID + "/read")).andExpect(method(HttpMethod.POST))
                .andExpect(content().string(""))
                .andRespond(withSuccess(inboxItemJson(NOTIFICATION_ID, true, "CRITICAL"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(NOTIFICATIONS + "/inbox/read-all")).andExpect(method(HttpMethod.POST))
                .andExpect(content().string(""))
                .andRespond(withSuccess("{\"allReadUntil\":\"2026-09-28T06:07:00Z\"}", MediaType.APPLICATION_JSON));
        // El JSON de error de mto-notification es el de mto-maintenance: errorCode y message, por alias.
        server.expect(requestTo(NOTIFICATIONS + "/inbox/" + NOTIFICATION_ID_2 + "/read")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_JSON).header("X-Correlation-Id", "corr-n1")
                        .body("{\"timestamp\":\"2026-09-28T06:07:00Z\",\"status\":404,\"error\":\"NOT_FOUND\","
                                + "\"message\":\"Notification " + NOTIFICATION_ID_2 + " is not addressed to config.responsable\","
                                + "\"path\":\"/api/v1/notifications/inbox/" + NOTIFICATION_ID_2 + "/read\",\"method\":\"POST\","
                                + "\"errorCode\":\"NTF-404\",\"correlationId\":\"corr-n1\",\"validationErrors\":[]}"));

        UnreadCountDto count = asUser(() -> notificationClient.unreadCount());
        InboxItemDto marked = asUser(() -> notificationClient.markRead(UUID.fromString(NOTIFICATION_ID)));
        ReadAllDto all = asUser(() -> notificationClient.markAllRead());
        NotFoundApiException notMine = assertThrows(NotFoundApiException.class,
                () -> asUser(() -> notificationClient.markRead(UUID.fromString(NOTIFICATION_ID_2))));

        assertEquals(100, count.count());
        assertTrue(count.capped(), "cien o mas, no un total");
        assertTrue(marked.read());
        assertEquals(Instant.parse("2026-09-28T06:07:00Z"), all.allReadUntil());
        assertEquals("NTF-404", notMine.getProblem().code());
        assertTrue(notMine.getProblem().detail().contains("is not addressed to"), notMine.getProblem().detail());
        assertEquals("corr-n1", notMine.getReference());
        server.verify();
    }

    @Test
    void theActivityLogIsSearchedWithEveryFilterAndTheDetailBringsThePayload() {
        server.expect(requestTo(NOTIFICATIONS + "/activity?category=USERS&type=users.user.created&actorUsername=usuarios.responsable"
                        + "&subjectType=user&subjectId=u-1&severity=INFO&sourceService=mto-users&from=2026-09-01T00%3A00%3A00Z"
                        + "&to=2026-09-30T23%3A59%3A59.999Z&includeSuperseded=true&page=0&size=50&sort=occurredAt%2Cdesc&sort=seq%2Cdesc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(activityEventJson(EVENT_ID, "USERS", "PERSON", null) + ","
                        + activityEventJson(NOTIFICATION_ID_2, "TELEMETRY", "ROBOT", EVENT_ID), 0, 50, 2), MediaType.APPLICATION_JSON));
        // includeSuperseded solo viaja cuando es verdadero: el servicio ya esconde lo fundido por defecto.
        server.expect(requestTo(NOTIFICATIONS + "/activity?page=0&size=50&sort=occurredAt%2Cdesc&sort=seq%2Cdesc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("", 0, 50, 0), MediaType.APPLICATION_JSON));
        server.expect(requestTo(NOTIFICATIONS + "/activity/" + EVENT_ID)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(activityEventJson(EVENT_ID, "USERS", "SERVICE", null), MediaType.APPLICATION_JSON));

        PageResponse<ActivityEventDto> page = asUser(() -> notificationClient.activity(new ActivityFilter(ActivityCategory.USERS,
                "users.user.created", "usuarios.responsable", "user", "u-1", ActivitySeverity.INFO, "mto-users",
                Instant.parse("2026-09-01T00:00:00Z"), Instant.parse("2026-09-30T23:59:59.999Z"), true), 0, 50, List.of("occurredAt,desc")));
        PageResponse<ActivityEventDto> visible = asUser(() -> notificationClient.activity(ActivityFilter.NONE, 0, 50,
                List.of("occurredAt,desc", "seq,desc")));
        ActivityEventDto detail = asUser(() -> notificationClient.activityEvent(UUID.fromString(EVENT_ID)));

        ActivityEventDto created = page.content().getFirst();
        assertEquals(118L, created.seq());
        assertEquals(ActivityCategory.USERS, created.category());
        assertEquals("users.user.created", created.type());
        assertEquals(ActorKind.PERSON, created.actor().kind());
        assertEquals("usuarios.responsable", created.actor().describe());
        assertEquals("user nueva.persona", created.subject().describe());
        assertEquals("corr-n7", created.correlationId());
        assertEquals(true, created.payload().get("temporaryCredential"));
        assertEquals(List.of("VERIFY_EMAIL"), created.payload().get("actions"));
        assertNull(created.supersededBy());
        ActivityEventDto superseded = page.content().get(1);
        assertEquals(ActivityCategory.UNKNOWN, superseded.category(), "una categoria nueva no rompe el registro");
        assertEquals(ActorKind.UNKNOWN, superseded.actor().kind());
        assertEquals(UUID.fromString(EVENT_ID), superseded.supersededBy());
        assertTrue(visible.content().isEmpty());
        assertEquals("usuarios.responsable (Servicio)", detail.actor().describe() + " (" + detail.actor().kind().label() + ")");
        assertEquals("nueva.persona", detail.payload().get("targetUsername"));
        server.verify();
    }

    @Test
    void theAccessesAreSearchedByUserIpTypeAndOutcome() {
        server.expect(requestTo(NOTIFICATIONS + "/access?username=config.lector&ipAddress=10.0.0.7&type=access.login.failed&outcome=FAILURE"
                        + "&page=0&size=50&sort=occurredAt%2Cdesc&sort=seq%2Cdesc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(
                        "{\"id\":\"" + EVENT_ID + "\",\"seq\":7,\"type\":\"access.login.failed\",\"severity\":\"WARNING\",\"outcome\":\"FAILURE\","
                                + "\"occurredAt\":\"2026-09-28T06:07:00Z\",\"recordedAt\":\"2026-09-28T06:07:20Z\",\"username\":\"config.lector\","
                                + "\"userId\":\"a0000000-0000-4000-8000-000000000041\",\"ipAddress\":\"10.0.0.7\",\"correlationId\":null,\"eventCount\":1,"
                                + "\"payload\":{\"error\":\"invalid_user_credentials\",\"username\":\"config.lector\"}},"
                                + "{\"id\":\"" + NOTIFICATION_ID_2 + "\",\"seq\":8,\"type\":\"access.login.streak\",\"severity\":\"CRITICAL\","
                                + "\"outcome\":\"BLOCKED\",\"occurredAt\":\"2026-09-28T06:08:00Z\",\"recordedAt\":\"2026-09-28T06:08:20Z\","
                                + "\"username\":\"config.lector\",\"userId\":null,\"ipAddress\":\"10.0.0.7\",\"correlationId\":null,\"eventCount\":3,"
                                + "\"payload\":{\"dimension\":\"username\",\"value\":\"config.lector\",\"count\":3}}", 0, 50, 2),
                        MediaType.APPLICATION_JSON));

        PageResponse<AccessEventDto> page = asUser(() -> notificationClient.access(new AccessFilter("config.lector", "10.0.0.7",
                "access.login.failed", AccessOutcome.FAILURE, null, null), 0, 50, List.of("occurredAt,desc")));

        AccessEventDto failed = page.content().getFirst();
        assertEquals(AccessOutcome.FAILURE, failed.outcome());
        assertEquals("10.0.0.7", failed.ipAddress());
        assertEquals("config.lector", failed.username());
        assertEquals("invalid_user_credentials", failed.payload().get("error"));
        AccessEventDto streak = page.content().get(1);
        assertEquals(AccessOutcome.UNKNOWN, streak.outcome(), "un resultado nuevo se lee como desconocido");
        assertEquals(3, streak.eventCount());
        assertEquals(3, streak.payload().get("count"));
        server.verify();
    }

    /** Un {@code sort} que el servicio no admite es 400 {@code REQ-400} sin errores por campo: una regla, no un formulario. */
    @Test
    void anUnknownSortIsA400OfTheNotificationServiceReadByAlias() {
        server.expect(requestTo(NOTIFICATIONS + "/activity?page=0&size=50&sort=payload%2Casc&sort=seq%2Cdesc")).andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON).header("X-Correlation-Id", "corr-n2")
                        .body("{\"timestamp\":\"2026-09-28T06:07:00Z\",\"status\":400,\"error\":\"BAD_REQUEST\","
                                + "\"message\":\"Unknown sort property 'payload'\",\"path\":\"/api/v1/notifications/activity\",\"method\":\"GET\","
                                + "\"errorCode\":\"REQ-400\",\"correlationId\":\"corr-n2\",\"validationErrors\":[]}"));

        ValidationApiException invalid = assertThrows(ValidationApiException.class,
                () -> asUser(() -> notificationClient.activity(ActivityFilter.NONE, 0, 50, List.of("payload,asc"))));

        assertEquals("REQ-400", invalid.getProblem().code());
        assertEquals("Unknown sort property 'payload'", invalid.getProblem().detail());
        assertFalse(invalid.getProblem().hasFieldErrors());
        assertEquals("corr-n2", invalid.getReference());
        server.verify();
    }

    // --- Recursos (mto-resources) -----------------------------------------------------------------

    private static final String RESOURCES = GATEWAY + "/api/resources";
    private static final String PERSON_ID = "3c4d5e6f-0000-4000-8000-000000000001";

    private static String personJson(String id, String code, String category, boolean active) {
        return "{\"id\":\"" + id + "\",\"code\":\"" + code + "\",\"employeeNumber\":\"E-1042\",\"firstName\":\"Yossi\","
                + "\"lastName\":\"Cohen\",\"fullName\":\"Yossi Cohen\",\"username\":\"equipo.jefe\",\"keycloakUserId\":null,"
                + "\"category\":\"" + category + "\",\"employer\":\"SUBCONTRACTOR\",\"company\":\"Catenarias del Norte\","
                + "\"phone\":\"+972 50 000 0000\",\"active\":" + active + ",\"version\":3,\"audit\":null}";
    }

    /**
     * Personas: la busqueda con la categoria repetida (cualquiera de ellas, en el orden del enumerado),
     * la unidad y el estado, con el id para desempatar; el alta sin lo vacio; la modificacion con lo
     * cambiado, lo vaciado a {@code null} y la version; la reactivacion; la baja con un {@code DELETE};
     * el historial. Una categoria nueva se lee como {@code UNKNOWN}.
     */
    @Test
    void peopleAreSearchedByRepeatedCategoryCreatedPatchedDeactivatedAndReactivated() {
        UUID unitId = UUID.fromString("4d5e6f70-0000-4000-8000-000000000002");
        server.expect(requestTo(RESOURCES + "/people?search=cohen&category=WORKER&category=TEAM_LEADER&unitId=" + unitId
                        + "&active=true&page=0&size=50&sort=lastName%2Casc&sort=firstName%2Casc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(personJson(PERSON_ID, "PER-000003", "TEAM_LEADER", true) + ","
                        + personJson("3c4d5e6f-0000-4000-8000-000000000002", "PER-000004", "SAFETY_OFFICER", false), 0, 50, 2),
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/people")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"firstName\":\"Yossi\",\"lastName\":\"Cohen\",\"category\":\"WORKER\",\"employer\":\"OWN\"}",
                        org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withSuccess(personJson(PERSON_ID, "PER-000003", "WORKER", true), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/people/" + PERSON_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"category\":\"SUPERVISOR\",\"phone\":null,\"version\":3}",
                        org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withSuccess(personJson(PERSON_ID, "PER-000003", "SUPERVISOR", true), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/people/" + PERSON_ID)).andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(RESOURCES + "/people/" + PERSON_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().json("{\"active\":true,\"version\":4}", org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withSuccess(personJson(PERSON_ID, "PER-000003", "SUPERVISOR", true), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/people/" + PERSON_ID + "/revisions?page=0&size=20")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(maintenanceRevision(2, "UPDATED", "HTTP", personJson(PERSON_ID, "PER-000003", "SUPERVISOR", true)),
                        0, 20, 1), MediaType.APPLICATION_JSON));

        PageResponse<PersonDto> page = asUser(() -> personClient.search(new PersonFilter(" cohen ",
                Set.of(PersonCategory.TEAM_LEADER, PersonCategory.WORKER), unitId, true), 0, 50, List.of("lastName,asc", "firstName,asc")));
        PersonDto created = asUser(() -> personClient.create(new PersonRequest("Yossi", "Cohen", PersonCategory.WORKER, null, null,
                PersonEmployer.OWN, null, null)));
        asUser(() -> personClient.update(UUID.fromString(PERSON_ID), new MergePatch<>(
                new PersonUpdateRequest(null, null, PersonCategory.SUPERVISOR, null, null, null, null, null, null), Set.of("phone"), 3L)));
        asUser(() -> {
            personClient.deactivate(UUID.fromString(PERSON_ID));
            return null;
        });
        asUser(() -> personClient.update(UUID.fromString(PERSON_ID), MergePatch.of(PersonUpdateRequest.active(true), 4L)));
        PageResponse<RevisionDto<PersonDto>> revisions = asUser(() -> personClient.revisions(UUID.fromString(PERSON_ID), 0, 20));

        PersonDto leader = page.content().getFirst();
        assertEquals("PER-000003 · Yossi Cohen", leader.label());
        assertEquals(PersonCategory.TEAM_LEADER, leader.category());
        assertEquals(PersonEmployer.SUBCONTRACTOR, leader.employer());
        assertEquals("Catenarias del Norte", leader.company());
        assertEquals(3L, leader.version());
        assertEquals(PersonCategory.UNKNOWN, page.content().get(1).category(), "una categoria nueva se lee como desconocida");
        assertFalse(page.content().get(1).isActive());
        assertEquals(PersonCategory.WORKER, created.category());
        assertEquals(PersonCategory.SUPERVISOR, revisions.content().getFirst().entity().category());
        assertEquals(List.of(PersonCategory.TEAM_LEADER, PersonCategory.SUPERVISOR, PersonCategory.CHIEF_SUPERVISOR,
                PersonCategory.CHIEF_MAINTENANCE, PersonCategory.CHIEF_CONSTRUCTION, PersonCategory.PROJECT_MANAGER), PersonCategory.atLeast(2));
        server.verify();
    }

    /** El 409 de un usuario repetido de mto-resources llega con la misma forma que los de mantenimiento. */
    @Test
    void aRepeatedUsernameIsAConflictOfTheResourcesServiceReadByAlias() {
        server.expect(requestTo(RESOURCES + "/people")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON).header("X-Correlation-Id", "corr-r1")
                        .body("{\"timestamp\":\"2026-10-16T06:07:00Z\",\"status\":409,\"error\":\"CONFLICT\","
                                + "\"message\":\"Username equipo.jefe is already in use\",\"path\":\"/api/v1/resources/people\",\"method\":\"POST\","
                                + "\"errorCode\":\"PER-409\",\"correlationId\":\"corr-r1\",\"validationErrors\":[]}"));

        ConflictApiException conflict = assertThrows(ConflictApiException.class, () -> asUser(() -> personClient.create(
                new PersonRequest("Otra", "Persona", PersonCategory.WORKER, null, "equipo.jefe", PersonEmployer.OWN, null, null))));

        assertEquals("PER-409", conflict.getProblem().code());
        assertEquals("Username equipo.jefe is already in use", conflict.getProblem().detail());
        assertEquals("corr-r1", conflict.getReference());
        server.verify();
    }

    private static final String UNIT_TEAM_ID = "5e6f7081-0000-4000-8000-000000000001";
    private static final String SUPERVISION_ID = "5e6f7081-0000-4000-8000-000000000002";
    private static final String LINEMAN_A = "3c4d5e6f-0000-4000-8000-00000000000a";
    private static final String LINEMAN_B = "3c4d5e6f-0000-4000-8000-00000000000b";

    private static String personSummary(String id, String code, String name, String category) {
        return "{\"id\":\"" + id + "\",\"code\":\"" + code + "\",\"fullName\":\"" + name + "\",\"username\":null,\"category\":\"" + category + "\"}";
    }

    private static String teamJson(int linemen, boolean active) {
        StringBuilder members = new StringBuilder();
        for (int i = 0; i < linemen; i++) {
            members.append(i == 0 ? "" : ",").append("{\"id\":\"6f708192-0000-4000-8000-00000000000").append(i)
                    .append("\",\"person\":").append(personSummary("3c4d5e6f-0000-4000-8000-00000000001" + i, "PER-00001" + i,
                            "Lineman " + i, "WORKER")).append(",\"joinedOn\":\"2026-10-01\",\"leftOn\":null}");
        }
        return "{\"id\":\"" + UNIT_TEAM_ID + "\",\"code\":\"A\",\"name\":\"Equipo A\",\"kind\":\"TEAM\",\"discipline\":\"MAINTENANCE\","
                + "\"parent\":{\"id\":\"" + SUPERVISION_ID + "\",\"code\":\"SUP-N\",\"name\":\"Supervision norte\",\"kind\":\"SUPERVISION\"},"
                + "\"head\":" + personSummary(PERSON_ID, "PER-000003", "Yossi Cohen", "TEAM_LEADER") + ",\"executionPackageIds\":[6,4,5],"
                + "\"defaultVehicle\":{\"id\":\"7a8b9c0d-0000-4000-8000-000000000001\",\"code\":\"DR-01\",\"name\":\"Dresina 1\","
                + "\"mobility\":\"RAIL_ONLY\",\"category\":\"CATENARY_TOWER_CAR\"},\"members\":[" + members + "],\"linemen\":" + linemen
                + ",\"complete\":" + (linemen >= 2) + ",\"supervisor\":" + personSummary("3c4d5e6f-0000-4000-8000-000000000020", "PER-000020",
                "Dana Levi", "SUPERVISOR") + ",\"chiefSupervisor\":null,\"active\":" + active + ",\"version\":7,\"audit\":null}";
    }

    /**
     * El organigrama: el arbol con las inactivas, una unidad nivel desconocido leido como {@code UNKNOWN},
     * un equipo con sus linemen, su supervisor y su vehiculo; el alta de un equipo completo sin lo vacio;
     * la modificacion con los EP como conjunto y el jefe vaciado; las hijas por codigo con el id para
     * desempatar; la baja; los linemen enteros, uno que entra y uno que sale, cada uno con su fecha; la
     * reactivacion de un equipo con sus linemen.
     */
    @Test
    void theOrganizationIsReadAsATreeAndATeamChangesItsLinemenWithoutLeavingTheRule() {
        server.expect(requestTo(RESOURCES + "/units/tree?includeInactive=true")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"id\":\"5e6f7081-0000-4000-8000-000000000009\",\"code\":\"PRJ\",\"name\":\"Proyecto\",\"kind\":\"PROJECT\","
                        + "\"discipline\":null,\"head\":null,\"executionPackageIds\":[],\"linemen\":null,\"active\":true,\"children\":["
                        + "{\"id\":\"" + SUPERVISION_ID + "\",\"code\":\"SUP-N\",\"name\":\"Supervision norte\",\"kind\":\"SUPERVISION\","
                        + "\"discipline\":\"MAINTENANCE\",\"head\":null,\"executionPackageIds\":[4],\"linemen\":null,\"active\":true,\"children\":["
                        + "{\"id\":\"" + UNIT_TEAM_ID + "\",\"code\":\"A\",\"name\":\"Equipo A\",\"kind\":\"TEAM\",\"discipline\":\"MAINTENANCE\","
                        + "\"head\":" + personSummary(PERSON_ID, "PER-000003", "Yossi Cohen", "TEAM_LEADER") + ",\"executionPackageIds\":[4,5],"
                        + "\"linemen\":4,\"active\":false,\"children\":[]}]},"
                        + "{\"id\":\"5e6f7081-0000-4000-8000-000000000008\",\"code\":\"ZONA\",\"name\":\"Zona\",\"kind\":\"ZONE\",\"discipline\":null,"
                        + "\"head\":null,\"executionPackageIds\":null,\"linemen\":null,\"active\":true,\"children\":null}]}]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/units/" + UNIT_TEAM_ID)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(teamJson(2, true), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/units")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"code\":\"B\",\"name\":\"Equipo B\",\"kind\":\"TEAM\",\"discipline\":\"MAINTENANCE\","
                        + "\"parentId\":\"" + SUPERVISION_ID + "\",\"headPersonId\":\"" + PERSON_ID + "\",\"executionPackageIds\":[9,11],"
                        + "\"memberPersonIds\":[\"" + LINEMAN_A + "\",\"" + LINEMAN_B + "\"],\"joinedOn\":\"2026-10-16\"}",
                        org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(teamJson(2, true)));
        server.expect(requestTo(RESOURCES + "/units")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"code\":\"SUP-S\",\"name\":\"Supervision sur\",\"kind\":\"SUPERVISION\",\"discipline\":\"MAINTENANCE\","
                        + "\"parentId\":\"" + SUPERVISION_ID + "\"}", org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(teamJson(2, true)));
        server.expect(requestTo(RESOURCES + "/units/" + SUPERVISION_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"executionPackageIds\":[4,6],\"headPersonId\":null,\"version\":2}",
                        org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withSuccess(teamJson(2, true), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/units?parentId=" + SUPERVISION_ID + "&page=0&size=200&sort=code%2Casc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET)).andRespond(withSuccess(stockPage(teamJson(4, true), 0, 200, 1), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/units/" + UNIT_TEAM_ID + "/members")).andExpect(method(HttpMethod.PUT))
                .andExpect(content().json("{\"memberPersonIds\":[\"" + LINEMAN_A + "\",\"" + LINEMAN_B + "\"],\"effectiveOn\":\"2026-10-20\"}",
                        org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withSuccess(teamJson(2, true), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/units/" + UNIT_TEAM_ID + "/members")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"personId\":\"" + LINEMAN_A + "\"}", org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withSuccess(teamJson(3, true), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/units/" + UNIT_TEAM_ID + "/members/" + LINEMAN_A + "/leave")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"leftOn\":\"2026-10-21\"}", org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withSuccess(teamJson(2, true), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/units/" + UNIT_TEAM_ID + "/members?includeFormer=true")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"id\":\"6f708192-0000-4000-8000-0000000000aa\",\"person\":"
                        + personSummary(LINEMAN_A, "PER-00000A", "Avi Mizrahi", "WORKER") + ",\"joinedOn\":\"2026-10-01\",\"leftOn\":\"2026-10-21\"}]",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/units/" + UNIT_TEAM_ID)).andExpect(method(HttpMethod.DELETE)).andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(RESOURCES + "/units/" + UNIT_TEAM_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().json("{\"active\":true,\"memberPersonIds\":[\"" + LINEMAN_A + "\",\"" + LINEMAN_B + "\"],\"version\":8}",
                        org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withSuccess(teamJson(2, true), MediaType.APPLICATION_JSON));

        List<OrganizationTreeNodeDto> tree = asUser(() -> organizationClient.tree(true));
        OrganizationUnitDto team = asUser(() -> organizationClient.findById(UUID.fromString(UNIT_TEAM_ID)));
        UUID supervision = UUID.fromString(SUPERVISION_ID);
        List<UUID> linemen = List.of(UUID.fromString(LINEMAN_A), UUID.fromString(LINEMAN_B));
        asUser(() -> organizationClient.create(new OrganizationUnitRequest("B", "Equipo B", OrganizationUnitKind.TEAM, WorkDiscipline.MAINTENANCE,
                supervision, UUID.fromString(PERSON_ID), new java.util.TreeSet<>(Set.of(9L, 11L)), null, linemen, java.time.LocalDate.of(2026, 10, 16), null)));
        asUser(() -> organizationClient.create(new OrganizationUnitRequest("SUP-S", "Supervision sur", OrganizationUnitKind.SUPERVISION,
                WorkDiscipline.MAINTENANCE, supervision, null, Set.of(), null, List.of(), null, null)));
        asUser(() -> organizationClient.update(supervision, new MergePatch<>(new OrganizationUnitUpdateRequest(null, null, null,
                new java.util.TreeSet<>(Set.of(6L, 4L)), null, null, null, null, null), Set.of("headPersonId"), 2L)));
        PageResponse<OrganizationUnitDto> children = asUser(() -> organizationClient.children(supervision, 0, 200));
        asUser(() -> organizationClient.replaceMembers(team.id(), new TeamMembersRequest(linemen, java.time.LocalDate.of(2026, 10, 20))));
        asUser(() -> organizationClient.addMember(team.id(), new TeamMemberRequest(linemen.getFirst(), null)));
        asUser(() -> organizationClient.leave(team.id(), linemen.getFirst(), new TeamMemberLeaveRequest(java.time.LocalDate.of(2026, 10, 21))));
        List<TeamMemberDto> former = asUser(() -> organizationClient.members(team.id(), true));
        asUser(() -> {
            organizationClient.deactivate(team.id());
            return null;
        });
        asUser(() -> organizationClient.update(team.id(), MergePatch.of(OrganizationUnitUpdateRequest.reactivateTeam(linemen, null), 8L)));

        OrganizationTreeNodeDto project = tree.getFirst();
        assertEquals(OrganizationUnitKind.PROJECT, project.kind());
        assertEquals(List.of("SUP-N", "ZONA"), project.children().stream().map(OrganizationTreeNodeDto::code).toList());
        assertEquals(OrganizationUnitKind.UNKNOWN, project.children().get(1).kind(), "un nivel nuevo se lee como desconocido");
        assertTrue(project.children().get(1).children().isEmpty());
        OrganizationTreeNodeDto teamNode = project.children().getFirst().children().getFirst();
        assertEquals(4, teamNode.linemen());
        assertFalse(teamNode.isActive());
        assertEquals(Set.of(4L, 5L), teamNode.executionPackageIds());
        assertTrue(team.isTeam());
        assertEquals("A · Equipo A", team.label());
        assertEquals("SUP-N", team.parent().code());
        assertEquals("PER-000003 · Yossi Cohen", team.head().label());
        assertEquals("Dana Levi", team.supervisor().fullName());
        assertEquals("DR-01", team.defaultVehicle().code());
        assertEquals(2, team.currentMembers().size());
        assertEquals(7L, team.version());
        assertEquals(4, children.content().getFirst().linemen());
        assertFalse(former.getFirst().isCurrent());
        assertEquals(java.time.LocalDate.of(2026, 10, 21), former.getFirst().leftOn());
        server.verify();
    }

    /** Las reglas copiadas del servicio para no ofrecer lo que va a fallar: de quien cuelga cada nivel y quien lo dirige. */
    @Test
    void eachLevelHangsFromAHigherOneAndIsLedByItsCategories() {
        assertTrue(OrganizationUnitKind.TEAM.canHangFrom(OrganizationUnitKind.SUPERVISION));
        assertTrue(OrganizationUnitKind.TEAM.canHangFrom(OrganizationUnitKind.DEPARTMENT), "se admite saltar niveles");
        assertFalse(OrganizationUnitKind.TEAM.canHangFrom(OrganizationUnitKind.TEAM));
        assertFalse(OrganizationUnitKind.SUPERVISION.canHangFrom(OrganizationUnitKind.SUPERVISION));
        assertFalse(OrganizationUnitKind.PROJECT.canHangFrom(OrganizationUnitKind.PROJECT), "un proyecto no cuelga de nada");
        assertFalse(OrganizationUnitKind.TEAM.canHangFrom(OrganizationUnitKind.UNKNOWN));
        assertEquals(List.of(PersonCategory.CHIEF_MAINTENANCE, PersonCategory.PROJECT_MANAGER),
                OrganizationUnitKind.DEPARTMENT.headCategories(WorkDiscipline.MAINTENANCE));
        assertEquals(List.of(PersonCategory.CHIEF_CONSTRUCTION, PersonCategory.PROJECT_MANAGER),
                OrganizationUnitKind.DEPARTMENT.headCategories(WorkDiscipline.CONSTRUCTION));
        assertEquals(PersonCategory.atLeast(2), OrganizationUnitKind.TEAM.headCategories(WorkDiscipline.MAINTENANCE));
        assertEquals(List.of(PersonCategory.PROJECT_MANAGER), OrganizationUnitKind.PROJECT.headCategories(null));
        assertEquals(List.of(), OrganizationUnitKind.UNKNOWN.headCategories(null));
        assertEquals(List.of(PersonCategory.WORKER, PersonCategory.TEAM_LEADER), OrganizationUnitKind.LINEMAN_CATEGORIES);
    }

    private static final String VEHICLE_TYPE_ID = "7b8c9d0e-0000-4000-8000-000000000001";
    private static final String PARKING_SITE_ID = "8c9d0e1f-0000-4000-8000-000000000001";

    private static String vehicleTypeJson(String category, String capabilities) {
        return "{\"id\":\"" + VEHICLE_TYPE_ID + "\",\"code\":\"UNIMOG-RR\",\"name\":\"Unimog bivial\",\"manufacturer\":\"Mercedes-Benz\","
                + "\"model\":\"U423\",\"mobility\":\"ROAD_RAIL\",\"category\":\"" + category + "\",\"selfPropelled\":true,\"portable\":false,"
                + "\"lengthM\":6.20,\"seats\":3,\"trackGaugeMm\":1435,\"railGearType\":\"RAIL_WHEEL_DRIVE\",\"onTrackingMinutes\":10,"
                + "\"needsPreparedAccess\":false,\"maxSpeedRoadKmh\":90,\"requiredLicence\":\"C\",\"capabilities\":" + capabilities + ","
                + "\"craneCapacityT\":5.00,\"towingCapacityT\":40.00,\"active\":true,\"version\":4,\"audit\":null}";
    }

    /**
     * Los modelos: la busqueda con sus filtros y el id para desempatar; el alta sin lo vacio (las
     * capacidades en orden); la modificacion con lo cambiado, lo vaciado y la version; retirar. Una
     * categoria nueva se lee como UNKNOWN y una capacidad nueva vuelve tal cual, como texto.
     */
    @Test
    void vehicleModelsAreSearchedCreatedPatchedAndRetiredAndAnUnknownCapabilitySurvives() {
        server.expect(requestTo(RESOURCES + "/vehicle-types?search=unimog&mobility=ROAD_RAIL&category=ROAD_RAIL_TRUCK&capability=CRANE&active=true"
                        + "&page=0&size=50&sort=code%2Casc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(vehicleTypeJson("ROAD_RAIL_TRUCK", "[\"TOWING\",\"CRANE\",\"LASER_SCANNER\"]") + ","
                        + vehicleTypeJson("HOVERCRAFT", "[]"), 0, 50, 2), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/vehicle-types")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"code\":\"VAN-1\",\"name\":\"Furgoneta\",\"mobility\":\"ROAD_ONLY\",\"category\":\"VAN\","
                        + "\"selfPropelled\":true,\"portable\":false,\"seats\":3,\"capabilities\":[\"CREW_CABIN\",\"EARTHING\"]}",
                        org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(vehicleTypeJson("ROAD_RAIL_TRUCK", "[]")));
        server.expect(requestTo(RESOURCES + "/vehicle-types/" + VEHICLE_TYPE_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"capabilities\":[\"LASER_SCANNER\",\"TOWING\"],\"craneCapacityT\":null,\"version\":4}",
                        org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withSuccess(vehicleTypeJson("ROAD_RAIL_TRUCK", "[]"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/vehicle-types/" + VEHICLE_TYPE_ID)).andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        PageResponse<VehicleTypeDto> page = asUser(() -> vehicleTypeClient.search(new VehicleTypeFilter(" unimog ", VehicleMobility.ROAD_RAIL,
                VehicleCategory.ROAD_RAIL_TRUCK, "CRANE", true), 0, 50, List.of("code,asc")));
        asUser(() -> vehicleTypeClient.create(new VehicleTypeRequest("VAN-1", "Furgoneta", null, null, VehicleMobility.ROAD_ONLY,
                VehicleCategory.VAN, true, false, null, null, null, null, null, null, null, 3, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, new java.util.TreeSet<>(Set.of("EARTHING", "CREW_CABIN")), null, null, null, null, null,
                null, null, null)));
        VehicleTypeDto unimog = page.content().getFirst();
        asUser(() -> vehicleTypeClient.update(unimog.id(), new MergePatch<>(new VehicleTypeUpdateRequest(null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                null, new java.util.TreeSet<>(Set.of("TOWING", "LASER_SCANNER")), null, null, null, null, null, null, null, null, null),
                Set.of("craneCapacityT"), 4L)));
        asUser(() -> {
            vehicleTypeClient.deactivate(unimog.id());
            return null;
        });

        assertEquals("UNIMOG-RR · Unimog bivial", unimog.label());
        assertEquals(VehicleMobility.ROAD_RAIL, unimog.mobility());
        assertEquals(RailGearType.RAIL_WHEEL_DRIVE, unimog.railGearType());
        assertEquals(DrivingLicence.C, unimog.requiredLicence());
        assertEquals(new java.math.BigDecimal("5.00"), unimog.craneCapacityT());
        assertEquals(Set.of("CRANE", "LASER_SCANNER", "TOWING"), unimog.capabilities(), "una capacidad nueva se queda como texto");
        assertEquals("LASER_SCANNER", VehicleCapability.labelOf("LASER_SCANNER"));
        assertEquals("Grua", VehicleCapability.labelOf("CRANE"));
        assertEquals(VehicleCategory.UNKNOWN, page.content().get(1).category(), "una categoria nueva se lee como desconocida");
        assertTrue(VehicleMobility.ROAD_RAIL.runsOnTrack() && VehicleMobility.ROAD_RAIL.runsOnRoad());
        assertFalse(VehicleMobility.RAIL_ONLY.runsOnRoad());
        assertFalse(VehicleMobility.ROAD_ONLY.runsOnTrack());
        assertEquals(List.of(VehicleCategory.VAN, VehicleCategory.PICKUP, VehicleCategory.CREW_BUS, VehicleCategory.CRANE_TRUCK,
                VehicleCategory.TRUCK, VehicleCategory.LOW_LOADER, VehicleCategory.CAR), VehicleCategory.of(VehicleMobility.ROAD_ONLY));
        server.verify();
    }

    /** Los sitios de aparcamiento: la busqueda con sus filtros, el alta sin lo vacio, la modificacion y retirar. */
    @Test
    void parkingSitesAreSearchedCreatedPatchedAndRetired() {
        String site = "{\"id\":\"" + PARKING_SITE_ID + "\",\"code\":\"APT-RSH\",\"name\":\"Apartadero de Rishpon\",\"kind\":\"SIDING\","
                + "\"executionPackageId\":4,\"stationId\":null,\"trackId\":12,\"kp\":12.300,\"railAccess\":true,\"roadAccess\":false,"
                + "\"address\":null,\"latitude\":32.200000,\"longitude\":34.820000,\"notes\":null,\"active\":true,\"version\":2,\"audit\":null}";
        server.expect(requestTo(RESOURCES + "/parking-sites?kind=SIDING&executionPackageId=4&active=true&page=0&size=50&sort=code%2Casc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET)).andRespond(withSuccess(stockPage(site, 0, 50, 1), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/parking-sites")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"code\":\"APT-RSH\",\"name\":\"Apartadero de Rishpon\",\"kind\":\"SIDING\",\"trackId\":12,"
                        + "\"kp\":12.300,\"railAccess\":true,\"roadAccess\":false}", org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(site));
        server.expect(requestTo(RESOURCES + "/parking-sites/" + PARKING_SITE_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().json("{\"roadAccess\":true,\"latitude\":null,\"longitude\":null,\"version\":2}",
                        org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withSuccess(site, MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/parking-sites/" + PARKING_SITE_ID)).andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        PageResponse<ParkingSiteDto> page = asUser(() -> parkingSiteClient.search(new ParkingSiteFilter(" ", ParkingSiteKind.SIDING, 4L, null, null,
                null, true), 0, 50, List.of("code,asc")));
        asUser(() -> parkingSiteClient.create(new ParkingSiteRequest("APT-RSH", "Apartadero de Rishpon", ParkingSiteKind.SIDING, null, null, 12L,
                new java.math.BigDecimal("12.300"), true, false, null, null, null, null)));
        asUser(() -> parkingSiteClient.update(UUID.fromString(PARKING_SITE_ID), new MergePatch<>(new ParkingSiteUpdateRequest(null, null, null,
                null, null, null, null, true, null, null, null, null, null), Set.of("latitude", "longitude"), 2L)));
        asUser(() -> {
            parkingSiteClient.deactivate(UUID.fromString(PARKING_SITE_ID));
            return null;
        });

        ParkingSiteDto rishpon = page.content().getFirst();
        assertEquals("APT-RSH · Apartadero de Rishpon", rishpon.label());
        assertEquals(ParkingSiteKind.SIDING, rishpon.kind());
        assertEquals(12L, rishpon.trackId());
        assertEquals(new java.math.BigDecimal("12.300"), rishpon.kp());
        server.verify();
    }

    private static final String VEHICLE_ID = "9d0e1f20-0000-4000-8000-000000000001";
    private static final String CARRIER_ID = "9d0e1f20-0000-4000-8000-000000000002";
    private static final String LOCATION_SHIFT_ID = "a0b1c2d3-0000-4000-8000-000000000001";

    private static String locationJson(String kind, String extra) {
        return "{\"id\":\"b1c2d3e4-0000-4000-8000-000000000001\",\"kind\":\"" + kind + "\",\"parkingSite\":{\"id\":\"" + PARKING_SITE_ID
                + "\",\"code\":\"APT-RSH\",\"name\":\"Apartadero\",\"kind\":\"SIDING\"},\"executionPackageId\":4,\"trackId\":12,\"kp\":12.300,"
                + "\"latitude\":null,\"longitude\":null,\"accessPoint\":null,\"trackAccessPoint\":null,\"description\":null,\"carrier\":null,"
                + "\"attachment\":null,"
                + "\"source\":\"SHIFT\",\"sourceReference\":\"mto-maintenance:shift:" + LOCATION_SHIFT_ID + "\",\"observedAt\":\"2026-10-16T03:40:00Z\","
                + "\"recordedAt\":\"2026-10-16T03:40:02Z\",\"recordedBy\":\"service-account-mto-maintenance-svc\"" + extra + "}";
    }

    private static String vehicleJson(String position) {
        return "{\"id\":\"" + VEHICLE_ID + "\",\"code\":\"DR-01\",\"name\":\"Dresina 1\",\"type\":{\"id\":\"" + VEHICLE_TYPE_ID + "\","
                + "\"code\":\"DIC-30\",\"name\":\"Plasser DIC-30\",\"mobility\":\"RAIL_ONLY\",\"category\":\"CATENARY_TOWER_CAR\","
                + "\"selfPropelled\":true,\"seats\":6,\"railGearType\":null,\"transportModeAuthorised\":true,\"capabilities\":[\"PANTOGRAPH\"]},"
                + "\"registrationPlate\":null,\"railVehicleNumber\":\"99 80 9427 001-1\",\"serialNumber\":null,\"manufactureYear\":2019,"
                + "\"owner\":\"OWN\",\"ownerCompany\":null,\"operationalStatus\":\"LIMITED\",\"statusReason\":\"Plataforma en revision\","
                + "\"available\":true,\"odometerKm\":null,\"engineHours\":1234.5,\"notes\":null,\"position\":" + position + ",\"active\":true,"
                + "\"version\":6,\"audit\":null}";
    }

    /**
     * Los vehiculos: la busqueda con sus filtros, el alta sin lo vacio, la modificacion, retirar, el
     * historial, registrar donde esta (sin lo vacio y con la hora en ISO), sus ubicaciones entre dos
     * instantes y el tablero por via y kp. Un turno firma su ubicacion con su id; un tipo de ubicacion
     * nuevo se lee como desconocido.
     */
    @Test
    void vehiclesAreSearchedWrittenLocatedAndShownOnTheBoard() {
        server.expect(requestTo(RESOURCES + "/vehicles?search=dr&mobility=RAIL_ONLY&status=LIMITED&available=true&active=true"
                        + "&page=0&size=50&sort=code%2Casc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(vehicleJson(locationJson("PARKED", "")), 0, 50, 1), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/vehicles")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"code\":\"DR-02\",\"typeId\":\"" + VEHICLE_TYPE_ID + "\",\"railVehicleNumber\":\"99 80 9427 002-9\","
                        + "\"owner\":\"OWN\",\"operationalStatus\":\"OPERATIONAL\"}", org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(vehicleJson("null")));
        server.expect(requestTo(RESOURCES + "/vehicles/" + VEHICLE_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().json("{\"operationalStatus\":\"OPERATIONAL\",\"statusReason\":null,\"version\":6}",
                        org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withSuccess(vehicleJson("null"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/vehicles/" + VEHICLE_ID)).andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(RESOURCES + "/vehicles/" + VEHICLE_ID + "/locations")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"kind\":\"ATTACHED\",\"carrierVehicleId\":\"" + CARRIER_ID + "\",\"attachment\":\"TOWED\","
                        + "\"observedAt\":\"2026-10-16T03:40:00Z\"}", org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(locationJson("ATTACHED",
                        ",\"extra\":1").replace("\"carrier\":null", "\"carrier\":{\"id\":\"" + CARRIER_ID + "\",\"code\":\"DR-02\",\"name\":null,"
                        + "\"mobility\":\"RAIL_ONLY\",\"category\":\"TRACK_MAINTENANCE_CAR\"}").replace("\"attachment\":null", "\"attachment\":\"TOWED\"")));
        server.expect(requestTo(RESOURCES + "/vehicles/" + VEHICLE_ID + "/locations?from=2026-10-01T00%3A00%3A00Z&to=2026-10-17T00%3A00%3A00Z"
                        + "&page=0&size=20"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(locationJson("TELEPORTED", ""), 0, 20, 1), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/vehicles/positions?trackId=12&page=0&size=50&sort=trackId%2Casc&sort=kp%2Casc&sort=vehicleId%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("{\"vehicle\":{\"id\":\"" + VEHICLE_ID + "\",\"code\":\"DR-01\",\"name\":\"Dresina 1\","
                        + "\"mobility\":\"RAIL_ONLY\",\"category\":\"CATENARY_TOWER_CAR\"},\"operationalStatus\":\"OPERATIONAL\",\"available\":true,"
                        + "\"position\":" + locationJson("ATTACHED", "") + ",\"effective\":" + locationJson("ON_TRACK", "") + "}", 0, 50, 1),
                        MediaType.APPLICATION_JSON));

        PageResponse<VehicleDto> page = asUser(() -> vehicleClient.search(new VehicleFilter(" dr ", null, VehicleMobility.RAIL_ONLY, null,
                VehicleOperationalStatus.LIMITED, true, true), 0, 50, List.of("code,asc")));
        asUser(() -> vehicleClient.create(new VehicleRequest("DR-02", null, UUID.fromString(VEHICLE_TYPE_ID), null, "99 80 9427 002-9", null, null,
                VehicleOwner.OWN, null, VehicleOperationalStatus.OPERATIONAL, null, null, null, null, null)));
        asUser(() -> vehicleClient.update(UUID.fromString(VEHICLE_ID), new MergePatch<>(new VehicleUpdateRequest(null, null, null, null, null, null,
                null, null, VehicleOperationalStatus.OPERATIONAL, null, null, null, null, null, null), Set.of("statusReason"), 6L)));
        asUser(() -> {
            vehicleClient.deactivate(UUID.fromString(VEHICLE_ID));
            return null;
        });
        VehicleLocationDto towed = asUser(() -> vehicleClient.recordLocation(UUID.fromString(VEHICLE_ID), new VehicleLocationRequest(
                VehicleLocationKind.ATTACHED, null, null, null, null, null, null, null, null, null, UUID.fromString(CARRIER_ID), VehicleAttachment.TOWED,
                java.time.Instant.parse("2026-10-16T03:40:00Z"))));
        PageResponse<VehicleLocationDto> history = asUser(() -> vehicleClient.locations(UUID.fromString(VEHICLE_ID),
                java.time.Instant.parse("2026-10-01T00:00:00Z"), java.time.Instant.parse("2026-10-17T00:00:00Z"), 0, 20));
        PageResponse<FleetPositionDto> board = asUser(() -> vehicleClient.positions(null, 12L, null, 0, 50, VehicleClient.BY_TRACK_AND_KP));

        VehicleDto dresina = page.content().getFirst();
        assertEquals("DR-01 · Dresina 1", dresina.label());
        assertEquals(VehicleMobility.RAIL_ONLY, dresina.mobility());
        assertTrue(dresina.type().transportModeAuthorised());
        assertEquals(VehicleOperationalStatus.LIMITED, dresina.operationalStatus());
        assertEquals(new java.math.BigDecimal("1234.5"), dresina.engineHours());
        assertEquals("APT-RSH", dresina.position().parkingSite().code());
        assertEquals(UUID.fromString(LOCATION_SHIFT_ID), dresina.position().shiftId(), "la ubicacion que deja un turno lo nombra");
        assertEquals(VehicleLocationSource.SHIFT, dresina.position().source());
        assertEquals("DR-02", towed.carrier().code());
        assertEquals(VehicleAttachment.TOWED, towed.attachment());
        assertEquals(VehicleLocationKind.UNKNOWN, history.content().getFirst().kind(), "un tipo nuevo se lee como desconocido");
        assertEquals(VehicleLocationKind.ON_TRACK, board.content().getFirst().where().kind(), "uno remolcado esta donde su portador");
        assertEquals(List.of(VehicleLocationKind.PARKED, VehicleLocationKind.ON_TRACK, VehicleLocationKind.IN_WORKSHOP, VehicleLocationKind.ATTACHED,
                VehicleLocationKind.UNKNOWN), VehicleLocationKind.recordable(VehicleMobility.RAIL_ONLY));
        assertFalse(VehicleLocationKind.recordable(VehicleMobility.ROAD_ONLY).contains(VehicleLocationKind.ON_TRACK));
        server.verify();
    }

    // --- Recursos: los puntos de acceso a la via (fase 4, bloque D) ---------------------------------------

    /**
     * mto-resources V9: los puntos de acceso de una via son una lista entera, sin paginar, de lo que ha
     * recibido de mto-configuration (una clase nueva se lee como desconocida y lo que no se usa se ignora; si
     * llegara una pagina, se lee su {@code content}). Registrar donde esta un vehiculo lleva el elegido como
     * {@code accessPointId}, y la ubicacion lo dice en {@code trackAccessPoint {id, name, kind}}, con el texto
     * libre en {@code accessPoint}, como siempre: se ensena el nombre del maestro ({@code #id} sin el) y, sin
     * el, el texto. Uno que no conoce es el 404 TAP-404.
     */
    @Test
    void theAccessPointsOfATrackComeFromResourcesAndALocationNamesTheOneItUsed() {
        AccessPointClient accessPoints = GatewayClientConfiguration.proxyFactory(restClient).createClient(AccessPointClient.class);
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String locations = RESOURCES + "/vehicles/" + VEHICLE_ID + "/locations";
        server.expect(requestTo(RESOURCES + "/track-access-points?trackId=12&enabled=true"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [{"id":77,"name":"Acceso km 110+176","trackId":12,"executionPackageId":4,"stationId":7,"kp":110176.000,
                          "kind":"PREPARED_ACCESS","side":"LEFT","roadRailAccess":true,"maxAxleLoadT":12.500,"maxGrossWeightT":40.000,
                          "latitude":31.669342,"longitude":34.574119,"enabled":true},
                         {"id":78,"name":"Embarcadero","trackId":12,"kp":null,"kind":"FERRY_RAMP","side":"BOTH","roadRailAccess":false,
                          "maxAxleLoadT":null,"maxGrossWeightT":null,"enabled":true}]
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/track-access-points?trackId=13&enabled=true"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("{\"id\":80,\"name\":\"Base Lod\",\"trackId\":13,\"kp\":5.000,\"kind\":\"DEPOT\","
                        + "\"roadRailAccess\":true,\"enabled\":true}", 0, 50, 1), MediaType.APPLICATION_JSON));
        server.expect(requestTo(locations)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"kind\":\"ON_TRACK\",\"trackId\":12,\"kp\":10.5,\"accessPointId\":77}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(locationJson("ON_TRACK", "")
                        .replace("\"trackAccessPoint\":null",
                                "\"trackAccessPoint\":{\"id\":77,\"name\":\"Acceso km 110+176\",\"kind\":\"PREPARED_ACCESS\"}")));
        server.expect(requestTo(locations)).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":404,\"error\":\"NOT_FOUND\",\"message\":\"Track access point 99 not found\","
                                + "\"errorCode\":\"TAP-404\",\"correlationId\":\"corr-tap\",\"validationErrors\":[]}"));
        server.expect(requestTo(locations + "?page=0&size=20")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(String.join(",",
                        locationJson("ON_TRACK", "").replace("\"accessPoint\":null", "\"accessPoint\":\"LC-31\""),
                        locationJson("ON_TRACK", "").replace("\"trackAccessPoint\":null", "\"trackAccessPoint\":{\"id\":77,\"name\":\"Acceso km 110+176\","
                                + "\"kind\":\"DEPOT\"}").replace("\"accessPoint\":null", "\"accessPoint\":\"Camino de la base\""),
                        locationJson("PARKED", "").replace("\"trackAccessPoint\":null", "\"trackAccessPoint\":{\"id\":81,\"name\":null,\"kind\":null}"),
                        locationJson("PARKED", "")), 0, 20, 4), MediaType.APPLICATION_JSON));

        List<AccessPointDto> offered = asUser(() -> accessPoints.enabledOnTrack(12L));
        List<AccessPointDto> paged = asUser(() -> accessPoints.enabledOnTrack(13L));
        UUID vehicle = UUID.fromString(VEHICLE_ID);
        VehicleLocationDto recorded = asUser(() -> vehicleClient.recordLocation(vehicle, new VehicleLocationRequest(VehicleLocationKind.ON_TRACK, null,
                null, 12L, new java.math.BigDecimal("10.5"), null, null, 77L, null, null, null, null, null)));
        NotFoundApiException unknown = assertThrows(NotFoundApiException.class, () -> asUser(() -> vehicleClient.recordLocation(vehicle,
                new VehicleLocationRequest(VehicleLocationKind.ON_TRACK, null, null, 12L, null, null, null, 99L, null, null, null, null, null))));
        PageResponse<VehicleLocationDto> history = asUser(() -> vehicleClient.locations(vehicle, null, null, 0, 20));

        assertEquals(2, offered.size());
        assertEquals("Acceso km 110+176 · Acceso preparado · kp 110176.000", offered.getFirst().label());
        assertEquals(Boolean.TRUE, offered.getFirst().roadRailAccess());
        assertEquals(new java.math.BigDecimal("40.000"), offered.getFirst().maxGrossWeightT());
        assertEquals(AccessPointKind.UNKNOWN, offered.get(1).kind(), "una clase nueva se lee como desconocida");
        assertEquals("Embarcadero · Desconocido · sin biviales", offered.get(1).label());
        assertEquals(List.of("Base Lod · Base o cochera · kp 5.000"), paged.stream().map(AccessPointDto::label).toList(), "una pagina, por su content");
        assertEquals("Acceso km 110+176", recorded.accessPointLabel());
        assertEquals(77L, recorded.trackAccessPoint().id());
        assertEquals(AccessPointKind.PREPARED_ACCESS, recorded.trackAccessPoint().kind());
        assertEquals("TAP-404", unknown.getProblem().code());
        assertEquals("LC-31", history.content().getFirst().accessPointLabel(), "el texto libre");
        assertNull(history.content().getFirst().trackAccessPoint());
        assertEquals("Acceso km 110+176", history.content().get(1).accessPointLabel(), "el del maestro manda sobre el texto");
        assertEquals("Camino de la base", history.content().get(1).accessPoint());
        assertEquals(AccessPointKind.DEPOT, history.content().get(1).trackAccessPoint().kind());
        assertEquals("#81", history.content().get(2).accessPointLabel(), "sin nombre, su id");
        assertNull(history.content().get(3).accessPointLabel(), "sin punto de acceso");
        server.verify();
    }

    // --- Recursos: cualificaciones, documentos e instrumentos (fase 4, bloque C) -------------------------

    private static final String QUALIFICATION_TYPE_ID = "6a7b8c9d-0000-4000-8000-000000000001";
    private static final String QUALIFICATION_ID = "6a7b8c9d-0000-4000-8000-0000000000a1";
    private static final String DOCUMENT_ID = "6a7b8c9d-0000-4000-8000-0000000000d1";
    private static final String INSTRUMENT_ID = "6a7b8c9d-0000-4000-8000-0000000000e1";

    private static String qualificationTypeJson(String id, String code, String kind, String licence) {
        return "{\"id\":\"" + id + "\",\"code\":\"" + code + "\",\"name\":\"Driving licence C\",\"kind\":\"" + kind + "\",\"drivingLicence\":"
                + (licence == null ? "null" : "\"" + licence + "\"") + ",\"validityMonths\":120,\"description\":null,\"active\":true,"
                + "\"version\":2,\"audit\":null}";
    }

    /**
     * El catalogo de tipos de cualificacion: la busqueda con sus filtros y el id para desempatar, el alta
     * sin lo vacio, la modificacion con lo cambiado, lo vaciado (el permiso de uno que deja de ser un
     * permiso) y la version, y retirar con un DELETE. Una clase nueva se lee como UNKNOWN.
     */
    @Test
    void qualificationTypesAreSearchedCreatedPatchedAndRetiredAndAnUnknownKindIsRead() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String types = RESOURCES + "/qualification-types";
        server.expect(requestTo(types + "?search=lic&kind=DRIVING_LICENCE&active=true&page=0&size=50&sort=code%2Casc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(qualificationTypeJson(QUALIFICATION_TYPE_ID, "LIC-C", "DRIVING_LICENCE", "C") + ","
                        + qualificationTypeJson("6a7b8c9d-0000-4000-8000-000000000002", "MED-1", "MEDICAL", null), 0, 50, 2), MediaType.APPLICATION_JSON));
        server.expect(requestTo(types)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"code\":\"LIC-C\",\"name\":\"Driving licence C\",\"kind\":\"DRIVING_LICENCE\",\"drivingLicence\":\"C\","
                        + "\"validityMonths\":120}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
                        .body(qualificationTypeJson(QUALIFICATION_TYPE_ID, "LIC-C", "DRIVING_LICENCE", "C")));
        server.expect(requestTo(types + "/" + QUALIFICATION_TYPE_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"kind\":\"SAFETY\",\"drivingLicence\":null,\"validityMonths\":null,\"version\":2}", strict))
                .andRespond(withSuccess(qualificationTypeJson(QUALIFICATION_TYPE_ID, "LIC-C", "SAFETY", null), MediaType.APPLICATION_JSON));
        server.expect(requestTo(types + "/" + QUALIFICATION_TYPE_ID)).andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(types + "/" + QUALIFICATION_TYPE_ID)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(qualificationTypeJson(QUALIFICATION_TYPE_ID, "LIC-C", "DRIVING_LICENCE", "C"), MediaType.APPLICATION_JSON));

        UUID id = UUID.fromString(QUALIFICATION_TYPE_ID);
        PageResponse<QualificationTypeDto> page = asUser(() -> qualificationTypeClient.search(new QualificationTypeFilter(" lic ",
                QualificationKind.DRIVING_LICENCE, true), 0, 50, List.of("code,asc")));
        asUser(() -> qualificationTypeClient.create(new QualificationTypeRequest("LIC-C", "Driving licence C", QualificationKind.DRIVING_LICENCE,
                DrivingLicence.C, 120, null)));
        QualificationTypeDto patched = asUser(() -> qualificationTypeClient.update(id, new MergePatch<>(new QualificationTypeUpdateRequest(null,
                QualificationKind.SAFETY, null, null, null, null), Set.of("drivingLicence", "validityMonths"), 2L)));
        asUser(() -> {
            qualificationTypeClient.deactivate(id);
            return null;
        });
        QualificationTypeDto read = asUser(() -> qualificationTypeClient.findById(id));

        QualificationTypeDto licence = page.content().getFirst();
        assertEquals("LIC-C · Driving licence C", licence.label());
        assertEquals(DrivingLicence.C, licence.drivingLicence());
        assertEquals(120, licence.validityMonths());
        assertEquals(new QualificationTypeSummaryDto(id, "otro codigo", null, null), licence.summary(), "el resumen es el mismo por su id");
        assertEquals(QualificationKind.UNKNOWN, page.content().get(1).kind(), "una clase nueva se lee como desconocida");
        assertFalse(QualificationKind.selectable().contains(QualificationKind.UNKNOWN));
        assertEquals(QualificationKind.SAFETY, patched.kind());
        assertNull(patched.drivingLicence());
        assertTrue(read.isActive());
        server.verify();
    }

    private static String qualificationJson(String id, String typeCode, String kind, String expiresOn, boolean expired) {
        return "{\"id\":\"" + id + "\",\"personId\":\"" + PERSON_ID + "\",\"qualificationType\":{\"id\":\"" + QUALIFICATION_TYPE_ID + "\","
                + "\"code\":\"" + typeCode + "\",\"name\":\"Rail auxiliary vehicle driver\",\"kind\":\"" + kind + "\"},\"reference\":\"RD-118\","
                + "\"issuedOn\":\"2026-04-01\",\"expiresOn\":" + (expiresOn == null ? "null" : "\"" + expiresOn + "\"") + ",\"notes\":null,"
                + "\"expired\":" + expired + ",\"version\":3,\"audit\":null}";
    }

    /**
     * Las cualificaciones de una persona: la lista entera, el alta sin lo vacio y con sus fechas en ISO,
     * la modificacion (renovar es cambiar la caducidad; vaciarla es que no caduca) con la version, y
     * quitar con un DELETE. Que ya tenga ese tipo es un 409 QUA-001; la clase nueva de un tipo se lee como
     * UNKNOWN, y {@code expired} es la del servicio.
     */
    @Test
    void aPersonsQualificationsAreListedAddedRenewedAndRemoved() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String qualifications = RESOURCES + "/people/" + PERSON_ID + "/qualifications";
        server.expect(requestTo(qualifications)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[" + qualificationJson(QUALIFICATION_ID, "RAIL-DRIVER", "VEHICLE_OPERATION", "2027-03-31", false) + ","
                        + qualificationJson("6a7b8c9d-0000-4000-8000-0000000000a2", "FIRST-AID", "HEALTH", "2026-01-31", true) + "]",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(qualifications)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"qualificationTypeId\":\"" + QUALIFICATION_TYPE_ID + "\",\"reference\":\"RD-118\","
                        + "\"issuedOn\":\"2026-04-01\",\"expiresOn\":\"2027-03-31\"}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
                        .body(qualificationJson(QUALIFICATION_ID, "RAIL-DRIVER", "VEHICLE_OPERATION", "2027-03-31", false)));
        server.expect(requestTo(qualifications)).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":409,\"error\":\"CONFLICT\",\"message\":\"Person PER-000003 already has RAIL-DRIVER\","
                                + "\"errorCode\":\"QUA-001\",\"correlationId\":\"corr-q1\",\"validationErrors\":[]}"));
        server.expect(requestTo(qualifications + "/" + QUALIFICATION_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"expiresOn\":\"2028-03-31\",\"reference\":null,\"version\":3}", strict))
                .andRespond(withSuccess(qualificationJson(QUALIFICATION_ID, "RAIL-DRIVER", "VEHICLE_OPERATION", "2028-03-31", false),
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(qualifications + "/" + QUALIFICATION_ID)).andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        UUID person = UUID.fromString(PERSON_ID);
        UUID qualification = UUID.fromString(QUALIFICATION_ID);
        List<PersonQualificationDto> listed = asUser(() -> personClient.qualifications(person));
        PersonQualificationRequest request = new PersonQualificationRequest(UUID.fromString(QUALIFICATION_TYPE_ID), "RD-118",
                LocalDate.of(2026, 4, 1), LocalDate.of(2027, 3, 31), null);
        asUser(() -> personClient.addQualification(person, request));
        ConflictApiException repeated = assertThrows(ConflictApiException.class, () -> asUser(() -> personClient.addQualification(person, request)));
        PersonQualificationDto renewed = asUser(() -> personClient.updateQualification(person, qualification, new MergePatch<>(
                new PersonQualificationUpdateRequest(null, null, LocalDate.of(2028, 3, 31), null), Set.of("reference"), 3L)));
        asUser(() -> {
            personClient.removeQualification(person, qualification);
            return null;
        });

        PersonQualificationDto driver = listed.getFirst();
        assertEquals("RAIL-DRIVER · Rail auxiliary vehicle driver", driver.label());
        assertEquals(QualificationKind.VEHICLE_OPERATION, driver.qualificationType().kind());
        assertEquals(LocalDate.of(2027, 3, 31), driver.expiresOn());
        assertFalse(driver.expired());
        assertEquals(QualificationKind.UNKNOWN, listed.get(1).qualificationType().kind(), "una clase nueva se lee como desconocida");
        assertTrue(listed.get(1).expired(), "si ha caducado lo dice el servicio");
        assertEquals("QUA-001", repeated.getProblem().code());
        assertEquals(LocalDate.of(2028, 3, 31), renewed.expiresOn());
        server.verify();
    }

    private static String documentJson(String id, String kind, String reference, String expiresOn, boolean expired) {
        return "{\"id\":\"" + id + "\",\"vehicleId\":\"" + VEHICLE_ID + "\",\"kind\":\"" + kind + "\",\"reference\":\"" + reference + "\","
                + "\"issuedOn\":\"2026-02-28\",\"expiresOn\":\"" + expiresOn + "\",\"notes\":null,\"expired\":" + expired + ",\"version\":1,"
                + "\"audit\":null}";
    }

    /**
     * Los documentos de un vehiculo: la lista entera, el alta sin lo vacio, la modificacion con la version
     * (renovar es cambiar la caducidad) y quitar. Uno de otro tipo que ya tiene es un 409 VDO-409; un tipo
     * nuevo se lee como UNKNOWN.
     */
    @Test
    void aVehiclesDocumentsAreListedAddedRenewedAndRemovedAndAnUnknownKindIsRead() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String documents = RESOURCES + "/vehicles/" + VEHICLE_ID + "/documents";
        server.expect(requestTo(documents)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[" + documentJson(DOCUMENT_ID, "ROAD_INSPECTION", "ITV-2026-118", "2027-02-28", false) + ","
                        + documentJson("6a7b8c9d-0000-4000-8000-0000000000d2", "TACHOGRAPH", "TC-9", "2026-09-30", true) + "]",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(documents)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"kind\":\"INSURANCE\",\"reference\":\"POL-77\",\"expiresOn\":\"2027-01-31\"}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
                        .body(documentJson(DOCUMENT_ID, "INSURANCE", "POL-77", "2027-01-31", false)));
        server.expect(requestTo(documents)).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":409,\"error\":\"CONFLICT\",\"message\":\"Vehicle DR-01 already has INSURANCE\","
                                + "\"errorCode\":\"VDO-409\",\"correlationId\":\"corr-d1\",\"validationErrors\":[]}"));
        server.expect(requestTo(documents + "/" + DOCUMENT_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"expiresOn\":\"2028-02-29\",\"notes\":null,\"version\":1}", strict))
                .andRespond(withSuccess(documentJson(DOCUMENT_ID, "ROAD_INSPECTION", "ITV-2026-118", "2028-02-29", false), MediaType.APPLICATION_JSON));
        server.expect(requestTo(documents + "/" + DOCUMENT_ID)).andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        UUID vehicle = UUID.fromString(VEHICLE_ID);
        UUID document = UUID.fromString(DOCUMENT_ID);
        List<VehicleDocumentDto> listed = asUser(() -> vehicleClient.documents(vehicle));
        VehicleDocumentRequest insurance = new VehicleDocumentRequest(VehicleDocumentKind.INSURANCE, "POL-77", null, LocalDate.of(2027, 1, 31), null);
        asUser(() -> vehicleClient.addDocument(vehicle, insurance));
        ConflictApiException repeated = assertThrows(ConflictApiException.class, () -> asUser(() -> vehicleClient.addDocument(vehicle, insurance)));
        VehicleDocumentDto renewed = asUser(() -> vehicleClient.updateDocument(vehicle, document, new MergePatch<>(
                new VehicleDocumentUpdateRequest(null, null, LocalDate.of(2028, 2, 29), null), Set.of("notes"), 1L)));
        asUser(() -> {
            vehicleClient.removeDocument(vehicle, document);
            return null;
        });

        assertEquals(VehicleDocumentKind.ROAD_INSPECTION, listed.getFirst().kind());
        assertEquals("ITV-2026-118", listed.getFirst().reference());
        assertEquals(VehicleDocumentKind.UNKNOWN, listed.get(1).kind(), "un tipo nuevo se lee como desconocido");
        assertTrue(listed.get(1).expired());
        assertEquals("VDO-409", repeated.getProblem().code());
        assertEquals(LocalDate.of(2028, 2, 29), renewed.expiresOn());
        assertFalse(VehicleDocumentKind.selectable().contains(VehicleDocumentKind.UNKNOWN));
        server.verify();
    }

    private static String instrumentJson(String kind, String expiresOn, boolean expired) {
        return "{\"id\":\"" + INSTRUMENT_ID + "\",\"code\":\"PT-01\",\"name\":\"Pertiga 1\",\"kind\":\"" + kind + "\",\"serialNumber\":\"SN-5\","
                + "\"calibratedOn\":\"2026-03-31\",\"calibrationExpiresOn\":\"" + expiresOn + "\",\"calibrationExpired\":" + expired + ","
                + "\"notes\":null,\"active\":true,\"version\":5,\"audit\":null}";
    }

    /**
     * Los instrumentos: la busqueda con «calibracion caduca antes de» como fecha ISO y el id para
     * desempatar, el alta sin lo vacio, la modificacion con lo cambiado, lo vaciado y la version, retirar
     * y el historial. Un tipo nuevo se lee como UNKNOWN.
     */
    @Test
    void instrumentsAreSearchedByCalibrationDateCreatedPatchedRetiredAndHaveHistory() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String instruments = RESOURCES + "/instruments";
        server.expect(requestTo(instruments + "?search=pt&kind=EARTHING_POLE&active=true&calibrationExpiresBefore=2026-11-30"
                        + "&page=0&size=50&sort=code%2Casc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(instrumentJson("EARTHING_POLE", "2026-11-15", false) + "," + instrumentJson("THERMAL_CAMERA",
                        "2026-01-31", true), 0, 50, 2), MediaType.APPLICATION_JSON));
        server.expect(requestTo(instruments)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"code\":\"PT-01\",\"name\":\"Pertiga 1\",\"kind\":\"EARTHING_POLE\",\"calibratedOn\":\"2026-03-31\","
                        + "\"calibrationExpiresOn\":\"2027-03-31\"}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(instrumentJson("EARTHING_POLE", "2027-03-31", false)));
        server.expect(requestTo(instruments + "/" + INSTRUMENT_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"calibrationExpiresOn\":\"2027-11-15\",\"serialNumber\":null,\"version\":5}", strict))
                .andRespond(withSuccess(instrumentJson("EARTHING_POLE", "2027-11-15", false), MediaType.APPLICATION_JSON));
        server.expect(requestTo(instruments + "/" + INSTRUMENT_ID)).andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(instruments + "/" + INSTRUMENT_ID + "/revisions?page=0&size=20")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(maintenanceRevision(3, "UPDATED", "HTTP", instrumentJson("EARTHING_POLE", "2027-11-15", false)),
                        0, 20, 1), MediaType.APPLICATION_JSON));

        UUID id = UUID.fromString(INSTRUMENT_ID);
        PageResponse<InstrumentDto> page = asUser(() -> instrumentClient.search(new InstrumentFilter(" pt ", InstrumentKind.EARTHING_POLE, true,
                LocalDate.of(2026, 11, 30)), 0, 50, List.of("code,asc")));
        asUser(() -> instrumentClient.create(new InstrumentRequest("PT-01", "Pertiga 1", InstrumentKind.EARTHING_POLE, null, LocalDate.of(2026, 3, 31),
                LocalDate.of(2027, 3, 31), null)));
        asUser(() -> instrumentClient.update(id, new MergePatch<>(new InstrumentUpdateRequest(null, null, null, null, LocalDate.of(2027, 11, 15),
                null, null), Set.of("serialNumber"), 5L)));
        asUser(() -> {
            instrumentClient.deactivate(id);
            return null;
        });
        PageResponse<RevisionDto<InstrumentDto>> revisions = asUser(() -> instrumentClient.revisions(id, 0, 20));

        InstrumentDto pole = page.content().getFirst();
        assertEquals("PT-01 · Pertiga 1", pole.label());
        assertEquals(LocalDate.of(2026, 11, 15), pole.calibrationExpiresOn());
        assertFalse(pole.calibrationExpired());
        assertEquals(new InstrumentSummaryDto(id, "PT-01", "Pertiga 1", InstrumentKind.EARTHING_POLE, LocalDate.of(2026, 11, 15)), pole.summary());
        assertEquals(InstrumentKind.UNKNOWN, page.content().get(1).kind(), "un tipo nuevo se lee como desconocido");
        assertTrue(page.content().get(1).calibrationExpired(), "si la calibracion caduco lo dice el servicio");
        assertEquals(LocalDate.of(2027, 11, 15), revisions.content().getFirst().entity().calibrationExpiresOn());
        server.verify();
    }

    /**
     * Un modelo dice que habilitacion exige a su conductor: se lee como un resumen del tipo, viaja como su
     * id en el alta y se vacia con null en la modificacion (no exige ninguna).
     */
    @Test
    void aVehicleModelCarriesTheQualificationItsDriverNeeds() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String withDriver = vehicleTypeJson("ROAD_RAIL_TRUCK", "[]").replace("\"audit\":null}", "\"audit\":null,"
                + "\"requiredDriverQualification\":{\"id\":\"" + QUALIFICATION_TYPE_ID + "\",\"code\":\"RR-OPERATOR\","
                + "\"name\":\"Road-rail machine operator\",\"kind\":\"VEHICLE_OPERATION\"}}");
        server.expect(requestTo(RESOURCES + "/vehicle-types/" + VEHICLE_TYPE_ID)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(withDriver, MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/vehicle-types")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"code\":\"DR-9\",\"name\":\"Dresina\",\"mobility\":\"RAIL_ONLY\",\"category\":\"CATENARY_TOWER_CAR\","
                        + "\"selfPropelled\":true,\"portable\":false,\"requiredDriverQualificationTypeId\":\"" + QUALIFICATION_TYPE_ID + "\"}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(withDriver));
        server.expect(requestTo(RESOURCES + "/vehicle-types/" + VEHICLE_TYPE_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().json("{\"requiredDriverQualificationTypeId\":null,\"version\":4}", strict))
                .andRespond(withSuccess(vehicleTypeJson("ROAD_RAIL_TRUCK", "[]"), MediaType.APPLICATION_JSON));

        VehicleTypeDto read = asUser(() -> vehicleTypeClient.findById(UUID.fromString(VEHICLE_TYPE_ID)));
        asUser(() -> vehicleTypeClient.create(new VehicleTypeRequest("DR-9", "Dresina", null, null, VehicleMobility.RAIL_ONLY,
                VehicleCategory.CATENARY_TOWER_CAR, true, false, null, null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, Set.of(), null, null, null, null, null, null, null,
                UUID.fromString(QUALIFICATION_TYPE_ID))));
        VehicleTypeDto cleared = asUser(() -> vehicleTypeClient.update(UUID.fromString(VEHICLE_TYPE_ID), new MergePatch<>(
                new VehicleTypeUpdateRequest(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                        null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null),
                Set.of("requiredDriverQualificationTypeId"), 4L)));

        assertEquals("RR-OPERATOR · Road-rail machine operator", read.requiredDriverQualification().label());
        assertEquals(QualificationKind.VEHICLE_OPERATION, read.requiredDriverQualification().kind());
        assertNull(cleared.requiredDriverQualification(), "un modelo de antes, o que no exige ninguna, la lee nula");
        server.verify();
    }

    /**
     * Un turno lleva sus instrumentos de mto-resources: viajan sus ids en el alta, quitarlos todos viaja a
     * null en el merge-patch, y la respuesta (tambien la del parte) los trae por codigo con su calibracion;
     * un tipo nuevo se lee como UNKNOWN. Un instrumento que aun no ha llegado a mantenimiento es un 404
     * MSI-404.
     */
    @Test
    void aShiftCarriesItsInstrumentsAndOneNotYetInMaintenanceIsANotFound() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String shifts = MAINTENANCE + "/shifts";
        String other = "6a7b8c9d-0000-4000-8000-0000000000e2";
        String withInstruments = shiftJson("PLANNED").replace("\"audit\":null}", "\"audit\":null,\"version\":2,\"instruments\":["
                + "{\"id\":\"" + INSTRUMENT_ID + "\",\"code\":\"PT-01\",\"name\":\"Pertiga 1\",\"kind\":\"EARTHING_POLE\","
                + "\"calibrationExpiresOn\":\"2027-03-31\"},{\"id\":\"" + other + "\",\"code\":\"TC-01\",\"name\":null,\"kind\":\"THERMAL_CAMERA\","
                + "\"calibrationExpiresOn\":null}]}");
        server.expect(requestTo(shifts)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"shiftDate\":\"2026-10-05\",\"possessionType\":\"PARTIAL\",\"trackIds\":[12],"
                        + "\"instrumentIds\":[\"" + INSTRUMENT_ID + "\"]}", strict))
                .andRespond(withSuccess(withInstruments, MediaType.APPLICATION_JSON));
        server.expect(requestTo(shifts + "/" + SHIFT_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"instrumentIds\":null,\"version\":2}", strict))
                .andRespond(withSuccess(shiftJson("PLANNED"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(shifts + "/" + SHIFT_ID)).andExpect(method(HttpMethod.PATCH))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":404,\"error\":\"NOT_FOUND\",\"message\":\"Maintenance instrument " + other + " not found\","
                                + "\"errorCode\":\"MSI-404\",\"correlationId\":\"corr-i1\",\"validationErrors\":[]}"));
        server.expect(requestTo(shifts + "/" + SHIFT_ID + "/report")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"shift\":" + withInstruments + ",\"tasksCompleted\":0,\"tasksPending\":0,\"profilesReviewed\":0,"
                        + "\"defectsFound\":0,\"defectsResolved\":0,\"rows\":[],\"inspectionsRecorded\":0,\"inspections\":[]}", MediaType.APPLICATION_JSON));

        UUID id = UUID.fromString(SHIFT_ID);
        ShiftDto created = asUser(() -> shiftClient.create(new ShiftRequest(LocalDate.of(2026, 10, 5), null, null, null, PossessionType.PARTIAL,
                null, null, null, null, null, null, Set.of(12L), null, null, null, null, null, null, null, null, null,
                Set.of(UUID.fromString(INSTRUMENT_ID)))));
        ShiftUpdateRequest nothingElse = new ShiftUpdateRequest(null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null);
        ShiftDto emptied = asUser(() -> shiftClient.update(id, new MergePatch<>(nothingElse, Set.of("instrumentIds"), 2L)));
        NotFoundApiException missing = assertThrows(NotFoundApiException.class, () -> asUser(() -> shiftClient.update(id,
                new MergePatch<>(new ShiftUpdateRequest(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                        null, null, null, null, null, Set.of(UUID.fromString(other))), Set.of(), 2L))));
        ShiftReportDto report = asUser(() -> reportClient.shiftReport(id));

        assertEquals(List.of("PT-01", "TC-01"), created.instruments().stream().map(InstrumentSummaryDto::code).toList());
        assertEquals(new InstrumentSummaryDto(UUID.fromString(INSTRUMENT_ID), "PT-01", "Pertiga 1", InstrumentKind.EARTHING_POLE,
                LocalDate.of(2027, 3, 31)), created.instruments().getFirst());
        assertEquals(LocalDate.of(2027, 3, 31), created.instruments().getFirst().calibrationExpiresOn());
        assertEquals(InstrumentKind.UNKNOWN, created.instruments().get(1).kind(), "un tipo nuevo no rompe el turno");
        assertEquals("TC-01", created.instruments().get(1).label());
        assertTrue(emptied.instruments().isEmpty(), "un turno sin instrumentos, o de un servicio anterior, trae la lista vacia");
        assertEquals("MSI-404", missing.getProblem().code());
        assertEquals(2, report.shift().instruments().size(), "el parte los lleva con su turno");
        server.verify();
    }

    private static final String ABSENCE_ID = "7b8c9d0e-0000-4000-8000-0000000000a1";
    private static final String REPAIR_ID = "7b8c9d0e-0000-4000-8000-0000000000b1";

    private static String absenceJson(String id, String kind, String startsOn, String endsOn, String notes) {
        return "{\"id\":\"" + id + "\",\"personId\":\"" + PERSON_ID + "\",\"kind\":\"" + kind + "\",\"startsOn\":\"" + startsOn + "\","
                + "\"endsOn\":\"" + endsOn + "\",\"notes\":" + (notes == null ? "null" : "\"" + notes + "\"") + ",\"version\":2,\"audit\":null}";
    }

    /**
     * Las ausencias de una persona: la lista entera, el alta sin lo vacio y con sus fechas en ISO, la
     * modificacion con lo cambiado, las notas vaciadas a {@code null} y la version, y quitar con un DELETE.
     * Una que se solapa con otra suya es un 409 ABS-001; una clase nueva se lee como UNKNOWN. Los dias
     * cuentan los dos extremos.
     */
    @Test
    void aPersonsAbsencesAreListedAddedPatchedAndRemovedAndAnOverlapIsAConflict() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String absences = RESOURCES + "/people/" + PERSON_ID + "/absences";
        server.expect(requestTo(absences)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[" + absenceJson(ABSENCE_ID, "VACATION", "2026-11-02", "2026-11-06", "Verano") + ","
                        + absenceJson("7b8c9d0e-0000-4000-8000-0000000000a2", "SABBATICAL", "2026-12-01", "2026-12-31", null) + "]",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(absences)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"kind\":\"TRAINING\",\"startsOn\":\"2026-11-16\",\"endsOn\":\"2026-11-18\"}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
                        .body(absenceJson(ABSENCE_ID, "TRAINING", "2026-11-16", "2026-11-18", null)));
        server.expect(requestTo(absences)).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":409,\"error\":\"CONFLICT\",\"message\":\"PER-000003 is already absent from 2026-11-02 to 2026-11-06\","
                                + "\"errorCode\":\"ABS-001\",\"correlationId\":\"corr-a1\",\"validationErrors\":[]}"));
        server.expect(requestTo(absences + "/" + ABSENCE_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"endsOn\":\"2026-11-09\",\"notes\":null,\"version\":2}", strict))
                .andRespond(withSuccess(absenceJson(ABSENCE_ID, "VACATION", "2026-11-02", "2026-11-09", null), MediaType.APPLICATION_JSON));
        server.expect(requestTo(absences + "/" + ABSENCE_ID)).andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        UUID person = UUID.fromString(PERSON_ID);
        UUID absence = UUID.fromString(ABSENCE_ID);
        List<PersonAbsenceDto> listed = asUser(() -> personClient.absences(person));
        PersonAbsenceRequest training = new PersonAbsenceRequest(AbsenceKind.TRAINING, LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 18), null);
        asUser(() -> personClient.addAbsence(person, training));
        ConflictApiException overlap = assertThrows(ConflictApiException.class, () -> asUser(() -> personClient.addAbsence(person, training)));
        PersonAbsenceDto extended = asUser(() -> personClient.updateAbsence(person, absence, new MergePatch<>(
                new PersonAbsenceUpdateRequest(null, null, LocalDate.of(2026, 11, 9), null), Set.of("notes"), 2L)));
        asUser(() -> {
            personClient.removeAbsence(person, absence);
            return null;
        });

        assertEquals(AbsenceKind.VACATION, listed.getFirst().kind());
        assertEquals(5, listed.getFirst().days(), "del lunes al viernes, los dos incluidos");
        assertEquals("Verano", listed.getFirst().notes());
        assertEquals(AbsenceKind.UNKNOWN, listed.get(1).kind(), "una clase nueva se lee como desconocida");
        assertFalse(AbsenceKind.selectable().contains(AbsenceKind.UNKNOWN));
        assertEquals("ABS-001", overlap.getProblem().code());
        assertEquals(LocalDate.of(2026, 11, 9), extended.endsOn());
        assertNull(extended.notes());
        server.verify();
    }

    private static String repairJson(String status, String kind, boolean immobilises, String workshop, String cost) {
        return "{\"id\":\"" + REPAIR_ID + "\",\"code\":\"REP-000004\",\"vehicleId\":\"" + VEHICLE_ID + "\",\"kind\":\"" + kind + "\","
                + "\"status\":\"" + status + "\",\"immobilises\":" + immobilises + ",\"description\":\"Fuga en el circuito hidraulico\","
                + "\"workshop\":" + (workshop == null ? "null" : "\"" + workshop + "\"") + ",\"plannedFrom\":\"2026-11-03\",\"plannedTo\":\"2026-11-05\","
                + "\"openedAt\":" + ("PLANNED".equals(status) ? "null" : "\"2026-11-03T06:00:00Z\"") + ",\"closedAt\":null,\"odometerKm\":12000,"
                + "\"engineHours\":3500.5,\"cost\":" + cost + ",\"notes\":null,\"version\":1,\"audit\":null}";
    }

    /**
     * El taller de un vehiculo: la lista entera, el alta (planificada, con su inicio) sin lo vacio, la
     * modificacion con lo cambiado, lo vaciado y la version, y abrir, cerrar y cancelar como POST sin cuerpo.
     * Lo que su estado no admite es un 409 REP-001; un estado y una clase nuevos se leen como UNKNOWN, que
     * no admiten nada.
     */
    @Test
    void aVehiclesRepairsAreListedAddedPatchedAndMovedThroughTheirStatesWithoutABody() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String repairs = RESOURCES + "/vehicles/" + VEHICLE_ID + "/repairs";
        server.expect(requestTo(repairs)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[" + repairJson("PLANNED", "BREAKDOWN", true, "Taller de Lod", "null") + ","
                        + repairJson("ON_HOLD", "WARRANTY", false, null, "120.50") + "]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(repairs)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"kind\":\"BREAKDOWN\",\"status\":\"PLANNED\",\"immobilises\":true,"
                        + "\"description\":\"Fuga en el circuito hidraulico\",\"workshop\":\"Taller de Lod\",\"plannedFrom\":\"2026-11-03\","
                        + "\"plannedTo\":\"2026-11-05\",\"engineHours\":3500.5}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
                        .body(repairJson("PLANNED", "BREAKDOWN", true, "Taller de Lod", "null")));
        server.expect(requestTo(repairs + "/" + REPAIR_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"cost\":980.25,\"workshop\":null,\"version\":1}", strict))
                .andRespond(withSuccess(repairJson("PLANNED", "BREAKDOWN", true, null, "980.25"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(repairs + "/" + REPAIR_ID + "/open")).andExpect(method(HttpMethod.POST))
                .andExpect(content().string(""))
                .andRespond(withSuccess(repairJson("OPEN", "BREAKDOWN", true, null, "980.25"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(repairs + "/" + REPAIR_ID + "/close")).andExpect(method(HttpMethod.POST))
                .andExpect(content().string(""))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":409,\"error\":\"CONFLICT\",\"message\":\"Repair REP-000004 is PLANNED, not OPEN\","
                                + "\"errorCode\":\"REP-001\",\"correlationId\":\"corr-r1\",\"validationErrors\":[]}"));
        server.expect(requestTo(repairs + "/" + REPAIR_ID + "/cancel")).andExpect(method(HttpMethod.POST))
                .andExpect(content().string(""))
                .andRespond(withSuccess(repairJson("CANCELLED", "BREAKDOWN", true, null, "980.25"), MediaType.APPLICATION_JSON));

        UUID vehicle = UUID.fromString(VEHICLE_ID);
        UUID repair = UUID.fromString(REPAIR_ID);
        List<VehicleRepairDto> listed = asUser(() -> vehicleClient.repairs(vehicle));
        asUser(() -> vehicleClient.addRepair(vehicle, new VehicleRepairRequest(RepairKind.BREAKDOWN, RepairStatus.PLANNED, true,
                "Fuga en el circuito hidraulico", "Taller de Lod", LocalDate.of(2026, 11, 3), LocalDate.of(2026, 11, 5), null,
                new BigDecimal("3500.5"), null, null)));
        VehicleRepairDto patched = asUser(() -> vehicleClient.updateRepair(vehicle, repair, new MergePatch<>(new VehicleRepairUpdateRequest(null,
                null, null, null, null, null, null, null, new BigDecimal("980.25"), null), Set.of("workshop"), 1L)));
        VehicleRepairDto opened = asUser(() -> vehicleClient.openRepair(vehicle, repair));
        ConflictApiException refused = assertThrows(ConflictApiException.class, () -> asUser(() -> vehicleClient.closeRepair(vehicle, repair)));
        VehicleRepairDto cancelled = asUser(() -> vehicleClient.cancelRepair(vehicle, repair));

        VehicleRepairDto planned = listed.getFirst();
        assertEquals("REP-000004", planned.code());
        assertEquals(RepairStatus.PLANNED, planned.state());
        assertTrue(planned.isImmobilising());
        assertTrue(planned.state().canOpen() && planned.state().canCancel() && !planned.state().canClose());
        assertEquals(RepairStatus.UNKNOWN, listed.get(1).state(), "un estado nuevo se lee como desconocido");
        assertEquals(RepairKind.UNKNOWN, listed.get(1).kind(), "una clase nueva tambien");
        assertFalse(listed.get(1).state().isChangeable() || listed.get(1).state().canCancel(), "y no admite nada");
        assertEquals(0, new BigDecimal("980.25").compareTo(patched.cost()));
        assertNull(patched.workshop());
        assertEquals(RepairStatus.OPEN, opened.state());
        assertTrue(opened.state().canClose() && !opened.state().canOpen());
        assertEquals("REP-001", refused.getProblem().code());
        assertEquals(RepairStatus.CANCELLED, cancelled.state());
        assertTrue(cancelled.state().isChangeable() && !cancelled.state().datesChange() && !cancelled.state().canCancel());
        assertFalse(RepairStatus.selectable().contains(RepairStatus.UNKNOWN));
        server.verify();
    }

    /**
     * El dispositivo GPS de un vehiculo viaja en el alta y en la modificacion, y vaciarlo es {@code null}
     * en el merge-patch. Una posicion que llega por el GPS tiene su origen, {@code TELEMATICS}, que se
     * llama «GPS».
     */
    @Test
    void aVehicleCarriesItsGpsDeviceAndEmptyingItTravelsAsNull() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        server.expect(requestTo(RESOURCES + "/vehicles/" + VEHICLE_ID)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"id\":\"" + VEHICLE_ID + "\",\"code\":\"FG-01\",\"telematicsDeviceId\":\"GPS-118\",\"active\":true,"
                        + "\"version\":6}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/vehicles")).andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.telematicsDeviceId").value("GPS-119"))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"id\":\"" + VEHICLE_ID + "\",\"code\":\"FG-02\",\"telematicsDeviceId\":\"GPS-119\",\"version\":0}"));
        server.expect(requestTo(RESOURCES + "/vehicles/" + VEHICLE_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"telematicsDeviceId\":null,\"version\":6}", strict))
                .andRespond(withSuccess("{\"id\":\"" + VEHICLE_ID + "\",\"code\":\"FG-01\",\"telematicsDeviceId\":null,\"version\":7}",
                        MediaType.APPLICATION_JSON));

        VehicleDto read = asUser(() -> vehicleClient.findById(UUID.fromString(VEHICLE_ID)));
        VehicleDto created = asUser(() -> vehicleClient.create(new VehicleRequest("FG-02", null, UUID.fromString(VEHICLE_TYPE_ID), "4321-XYZ", null,
                null, null, VehicleOwner.OWN, null, VehicleOperationalStatus.OPERATIONAL, null, null, null, null, "GPS-119")));
        VehicleDto emptied = asUser(() -> vehicleClient.update(UUID.fromString(VEHICLE_ID), new MergePatch<>(new VehicleUpdateRequest(null, null,
                null, null, null, null, null, null, null, null, null, null, null, null, null), Set.of("telematicsDeviceId"), 6L)));

        assertEquals("GPS-118", read.telematicsDeviceId());
        assertEquals("GPS-119", created.telematicsDeviceId());
        assertNull(emptied.telematicsDeviceId());
        assertEquals("GPS", VehicleLocationSource.TELEMATICS.label());
        assertEquals(VehicleLocationSource.TELEMATICS, VehicleLocationSource.of("TELEMATICS"));
        server.verify();
    }

    private static String discrepancyJson(String personId, String code, String username, String category, String expected, String profiles) {
        return "{\"personId\":" + (personId == null ? "null" : "\"" + personId + "\"") + ",\"personCode\":" + (code == null ? "null" : "\"" + code + "\"")
                + ",\"fullName\":" + (code == null ? "null" : "\"Yossi Cohen\"") + ",\"username\":\"" + username + "\",\"category\":"
                + (category == null ? "null" : "\"" + category + "\"") + ",\"personActive\":" + (personId != null) + ",\"expectedProfile\":"
                + (expected == null ? "null" : "\"" + expected + "\"") + ",\"profiles\":" + profiles + "}";
    }

    /**
     * El informe de puestos y perfiles de mto-resources: sus cifras y sus cuatro listas (una que no llega se
     * lee vacia; una persona sin ficha, sin id; una categoria nueva, como desconocida). Con Keycloak caido es
     * un 503 KCK-503, que es transitorio.
     */
    @Test
    void thePositionDiscrepancyReportIsReadAndKeycloakDownIsATransientUnavailable() {
        String report = RESOURCES + "/reports/position-discrepancies";
        server.expect(requestTo(report)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"generatedAt\":\"2026-10-19T08:00:00Z\",\"peopleChecked\":42,\"usersWithPosition\":37,"
                        + "\"wrongProfile\":[" + discrepancyJson(PERSON_ID, "PER-000003", "y.cohen", "TEAM_LEADER", "mto-position-team-leader",
                        "[\"mto-position-worker\"]") + "],"
                        + "\"withoutProfile\":[" + discrepancyJson("3c4d5e6f-0000-4000-8000-000000000002", "PER-000004", "d.levi", "APPRENTICE",
                        null, "[]") + "],"
                        + "\"withoutRecord\":[" + discrepancyJson(null, null, "ext.contractor", null, null, "[\"mto-position-supervisor\"]") + "]}",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(report)).andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":503,\"error\":\"SERVICE_UNAVAILABLE\",\"message\":\"Keycloak cannot be read now\","
                                + "\"errorCode\":\"KCK-503\",\"correlationId\":\"corr-k1\",\"validationErrors\":[]}"));

        PositionDiscrepancyReportDto read = asUser(() -> resourcesReportClient.positionDiscrepancies());
        ServiceUnavailableApiException down = assertThrows(ServiceUnavailableApiException.class,
                () -> asUser(() -> resourcesReportClient.positionDiscrepancies()));

        assertEquals(java.time.Instant.parse("2026-10-19T08:00:00Z"), read.generatedAt());
        assertEquals(42, read.peopleChecked());
        assertEquals(37, read.usersWithPosition());
        PositionDiscrepancyDto wrong = read.wrongProfile().getFirst();
        assertEquals(UUID.fromString(PERSON_ID), wrong.personId());
        assertEquals("PER-000003 · Yossi Cohen", wrong.personLabel());
        assertEquals(PersonCategory.TEAM_LEADER, wrong.category());
        assertEquals(List.of("mto-position-worker"), wrong.profiles());
        assertEquals(List.of(), read.severalProfiles(), "una lista que no llega se lee vacia");
        assertEquals(PersonCategory.UNKNOWN, read.withoutProfile().getFirst().category(), "una categoria nueva no rompe el informe");
        PositionDiscrepancyDto withoutRecord = read.withoutRecord().getFirst();
        assertNull(withoutRecord.personId());
        assertEquals("", withoutRecord.personLabel());
        assertEquals("ext.contractor", withoutRecord.username());
        assertEquals("KCK-503", down.getProblem().code());
        assertEquals(503, down.getStatus().value());
        server.verify();
    }

    /**
     * El equipo que exige un tipo de tarea llega con sus nombres tal cual (uno que esta aplicacion no
     * conoce, tambien) y se cambia con un merge-patch por su codigo, con la version: el conjunto entero, o
     * {@code null} para no exigir ninguno. Una version vieja es un 409 CON-001. Uno de antes, sin la clave,
     * no exige nada.
     */
    @Test
    void aTaskTypeCarriesItsRequiredEquipmentAndIsPatchedByCodeWithItsVersion() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String type = "{\"id\":\"2b3c4d5e-0000-4000-8000-000000000020\",\"code\":\"RG-04\",\"description\":\"Revision del hilo de contacto\","
                + "\"functionalGroup\":\"OVERHEAD_CONDUCTORS\",\"standardMinutesPerUnit\":12.50,\"unit\":\"SPAN\",\"fixedMinutes\":null,"
                + "\"requiresFullPossession\":true,\"diagnostic\":false,\"active\":true,\"orderIndex\":4,";
        server.expect(requestTo(MAINTENANCE + "/task-types")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[" + type + "\"requiredEquipment\":[\"INSULATED_PLATFORM\",\"SAFETY_HARNESS\"],\"version\":3},"
                        + type.replace("RG-04", "RG-05") + "\"version\":0}]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/task-types/RG-04")).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"requiredEquipment\":[\"EARTHING\",\"SAFETY_HARNESS\"],\"version\":3}", strict))
                .andRespond(withSuccess(type + "\"requiredEquipment\":[\"EARTHING\",\"SAFETY_HARNESS\"],\"version\":4}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/task-types/RG-04")).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().json("{\"requiredEquipment\":null,\"version\":4}", strict))
                .andRespond(withSuccess(type + "\"requiredEquipment\":[],\"version\":5}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/task-types/RG-04")).andExpect(method(HttpMethod.PATCH))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":409,\"error\":\"CONFLICT\",\"message\":\"Stale version 3 of RG-04\","
                                + "\"errorCode\":\"CON-001\",\"correlationId\":\"corr-t1\",\"validationErrors\":[]}"));

        List<TaskTypeDto> types = asUser(() -> maintenanceCatalogClient.taskTypes(null, null, null));
        TaskTypeDto earthing = asUser(() -> maintenanceCatalogClient.updateTaskType("RG-04", new MergePatch<>(new TaskTypeUpdateRequest(
                new java.util.TreeSet<>(Set.of("EARTHING", "SAFETY_HARNESS"))), Set.of(), 3L)));
        TaskTypeDto none = asUser(() -> maintenanceCatalogClient.updateTaskType("RG-04", new MergePatch<>(new TaskTypeUpdateRequest(null),
                Set.of("requiredEquipment"), 4L)));
        ConflictApiException stale = assertThrows(ConflictApiException.class, () -> asUser(() -> maintenanceCatalogClient.updateTaskType("RG-04",
                new MergePatch<>(new TaskTypeUpdateRequest(null), Set.of("requiredEquipment"), 3L))));

        assertEquals(Set.of("INSULATED_PLATFORM", "SAFETY_HARNESS"), types.getFirst().requiredEquipment());
        assertEquals(3L, types.getFirst().version());
        assertEquals(Set.of(), types.get(1).requiredEquipment(), "uno de antes, sin la clave, no exige nada");
        assertEquals("Plataforma aislada", TaskEquipment.labelOf("INSULATED_PLATFORM"));
        assertEquals("SAFETY_HARNESS", TaskEquipment.labelOf("SAFETY_HARNESS"), "uno desconocido se nombra tal cual llego");
        assertEquals(Set.of("EARTHING", "SAFETY_HARNESS"), earthing.requiredEquipment());
        assertEquals(Set.of(), none.requiredEquipment());
        assertEquals("CON-001", stale.getProblem().code());
        server.verify();
    }

    /**
     * Las plantillas de inspeccion se escriben: la lista trae de cada version su {@code lockVersion} (el
     * bloqueo) y su {@code audit} (una de un servicio anterior, sin ellas, se lee y no se escribe); la
     * version siguiente es un POST con la lista entera en orden, sin {@code version}, sin {@code orderIndex}
     * y sin lo vacio, con {@code replacesVersion} solo si el tipo tenia activa; renombrar, activar y
     * desactivar son un merge-patch con {@code lockVersion}, nunca {@code version}. CON-001, TPL-404 y los
     * errores por campo con la ruta de su fila llegan tipados.
     */
    @Test
    void inspectionTemplatesAreVersionedAndPatchedWithTheirLockVersionNeverTheirVersionNumber() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String id = "0195a000-0000-7000-8000-00000000a002";
        String items = "\"items\":[{\"id\":\"2b3c4d5e-0000-4000-8000-000000000031\",\"code\":\"CONTACTS\",\"label\":\"Main contacts\","
                + "\"unit\":null,\"minValue\":null,\"maxValue\":null,\"requiresMeasure\":false,\"orderIndex\":1}]";
        String audit = "\"audit\":{\"createdAt\":\"2026-11-13T08:40:00Z\",\"updatedAt\":\"2026-11-13T09:00:00Z\","
                + "\"createdBy\":\"config.responsable\",\"updatedBy\":\"system\"}";
        String active = "{\"id\":\"" + id + "\",\"assetType\":\"DISCONNECTOR\",\"version\":2,\"name\":\"Disconnector inspection\","
                + "\"active\":true," + items + ",\"lockVersion\":4," + audit + "}";
        String before = "{\"id\":\"0195a000-0000-7000-8000-00000000a001\",\"assetType\":\"SWITCH_HEATER\",\"version\":1,\"name\":\"Old\","
                + "\"active\":false,\"items\":[]}";
        String url = MAINTENANCE + "/inspection-templates";
        server.expect(requestTo(url)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[" + active + "," + before + "]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(url)).andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"assetType\":\"DISCONNECTOR\",\"name\":\"Disconnector inspection\",\"replacesVersion\":2,"
                        + "\"items\":[{\"code\":\"CONTACTS\",\"label\":\"Main contacts\",\"requiresMeasure\":false},"
                        + "{\"code\":\"CONTINUITY\",\"label\":\"Continuity\",\"unit\":\"uOhm\",\"minValue\":-0.5,\"maxValue\":100,"
                        + "\"requiresMeasure\":true}]}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
                        .body(active.replace("\"version\":2", "\"version\":3").replace("\"lockVersion\":4", "\"lockVersion\":0")));
        server.expect(requestTo(url)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"assetType\":\"TRACK_SECTION\",\"name\":\"Tramo\","
                        + "\"items\":[{\"code\":\"T-1\",\"label\":\"Estado\",\"requiresMeasure\":false}]}", strict))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":409,\"error\":\"CONFLICT\",\"message\":\"The active template of TRACK_SECTION changed\","
                                + "\"errorCode\":\"CON-001\",\"correlationId\":\"corr-tpl\",\"validationErrors\":[]}"));
        server.expect(requestTo(url)).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":400,\"error\":\"BAD_REQUEST\",\"message\":\"Validation failed\",\"errorCode\":\"REQ-VALIDATION\","
                                + "\"validationErrors\":[{\"field\":\"items[1].code\",\"message\":\"must match\"},"
                                + "{\"field\":\"items\",\"message\":\"size must be between 1 and 100\"}]}"));
        server.expect(requestTo(url + "/" + id)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"name\":\"Seccionadores\",\"lockVersion\":4}", strict))
                .andRespond(withSuccess(active.replace("\"lockVersion\":4", "\"lockVersion\":5"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(url + "/" + id)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().json("{\"active\":false,\"lockVersion\":5}", strict))
                .andRespond(withSuccess(active.replace("\"active\":true", "\"active\":false"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(url + "/" + id)).andExpect(method(HttpMethod.PATCH))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":404,\"error\":\"NOT_FOUND\",\"message\":\"Inspection template not found\","
                                + "\"errorCode\":\"TPL-404\",\"validationErrors\":[]}"));

        List<InspectionTemplateDto> templates = asUser(() -> maintenanceCatalogClient.inspectionTemplates());
        InspectionTemplateItemRequest contacts = new InspectionTemplateItemRequest("CONTACTS", "Main contacts", null, null, null, false);
        InspectionTemplateDto created = asUser(() -> maintenanceCatalogClient.createInspectionTemplate(new InspectionTemplateRequest(
                CatenaryAssetType.DISCONNECTOR, "Disconnector inspection", List.of(contacts, new InspectionTemplateItemRequest("CONTINUITY",
                "Continuity", "uOhm", new BigDecimal("-0.5"), new BigDecimal("100"), true)), 2)));
        InspectionTemplateRequest first = new InspectionTemplateRequest(CatenaryAssetType.TRACK_SECTION, "Tramo",
                List.of(new InspectionTemplateItemRequest("T-1", "Estado", null, null, null, false)), null);
        ConflictApiException crossed = assertThrows(ConflictApiException.class,
                () -> asUser(() -> maintenanceCatalogClient.createInspectionTemplate(first)));
        ValidationApiException invalid = assertThrows(ValidationApiException.class,
                () -> asUser(() -> maintenanceCatalogClient.createInspectionTemplate(first)));
        UUID templateId = UUID.fromString(id);
        InspectionTemplateDto renamed = asUser(() -> maintenanceCatalogClient.updateInspectionTemplate(templateId,
                MergePatch.of(new InspectionTemplateUpdateRequest("Seccionadores", null, 4L), null)));
        InspectionTemplateDto deactivated = asUser(() -> maintenanceCatalogClient.updateInspectionTemplate(templateId,
                MergePatch.of(new InspectionTemplateUpdateRequest(null, false, 5L), null)));
        NotFoundApiException missing = assertThrows(NotFoundApiException.class, () -> asUser(() -> maintenanceCatalogClient
                .updateInspectionTemplate(templateId, MergePatch.of(new InspectionTemplateUpdateRequest(null, true, 5L), null))));

        InspectionTemplateDto read = templates.getFirst();
        assertEquals(2, read.version(), "el numero de la version");
        assertEquals(4L, read.lockVersion(), "el bloqueo, que es otra clave");
        assertEquals("config.responsable", read.audit().createdBy());
        assertEquals(Instant.parse("2026-11-13T08:40:00Z"), read.audit().createdAt());
        assertTrue(read.activeNow());
        assertTrue(read.writable());
        InspectionTemplateDto old = templates.get(1);
        assertNull(old.lockVersion(), "una de un servicio anterior llega sin bloqueo");
        assertNull(old.audit());
        assertEquals(CatenaryAssetType.UNKNOWN, old.assetType(), "un tipo de activo nuevo no rompe la lista");
        assertFalse(old.writable(), "sin bloqueo, o de un tipo desconocido, no se escribe");
        assertEquals(3, created.version());
        assertEquals(0L, created.lockVersion());
        assertEquals("CON-001", crossed.getProblem().code());
        assertEquals(List.of("items[1].code", "items"), invalid.getProblem().errors().stream().map(ApiFieldError::field).toList());
        assertEquals(5L, renamed.lockVersion());
        assertFalse(deactivated.activeNow());
        assertEquals("TPL-404", missing.getProblem().code());
        assertTrue(new InspectionTemplateUpdateRequest(null, null, 5L).changesNothing(), "el bloqueo solo no es un cambio");
        server.verify();
    }

    // --- El historial de un maestro y de un catalogo (mto-configuration) ------------------------------

    private static String configurationRevisions(String content, long total) {
        return "{\"content\":[" + content + "],\"page\":{\"size\":20,\"number\":0,\"totalElements\":" + total + ",\"totalPages\":1}}";
    }

    /**
     * {@code GET /{recurso}/{id}/revisions} con la forma de mto-stock y mto-maintenance: el generico se
     * resuelve contra la subinterfaz y la fila sale tipada, con sus hijos de entonces (las mensulas de
     * un perfil), el {@code versionNumber} a {@code null} y lo que la pantalla no modela ({@code userId},
     * {@code requestMethod}, {@code requestUri}) ignorado. Una via llega sin hijos, y una operacion o
     * un origen que el servicio estrene no rompen la pagina.
     */
    @Test
    void theHistoryOfAMasterComesTypedNewestFirstWithTheRowAsItWas() {
        server.expect(requestTo(GATEWAY + "/api/configuration/profiles/7/revisions?page=0&size=20")).andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token-for-" + PRINCIPAL))
                .andRespond(withSuccess(configurationRevisions("""
                        {"revision":{"revision":4217,"revisionAt":"2026-11-13T07:29:37.512Z","operation":"UPDATED","author":"config.responsable",
                                     "source":"HTTP","correlationId":"5f0c","userId":"0b9d","requestMethod":"PUT",
                                     "requestUri":"/api/v1/configuration/profiles/7"},
                         "entity":{"id":7,"profileId":"P-007","kp":"12.345","trackId":3,"span":55.000,
                                   "poleType":{"id":5,"code":"HEB"},"cantilevers":[{"id":21,"cantileverType":{"id":2,"code":"PT1"}}],
                                   "versionUser":"config.responsable","versionDate":"2026-11-13T07:29:37.5","versionNumber":null}},
                        {"revision":{"revision":4001,"revisionAt":"2026-11-02T08:01:11Z","operation":"CREATED","author":"system",
                                     "source":"SYSTEM","correlationId":null,"userId":null,"requestMethod":null,"requestUri":null},
                         "entity":null}
                        """, 2), MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/tracks/3/revisions?page=1&size=5")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(configurationRevisions("""
                        {"revision":{"revision":12,"revisionAt":"2026-11-01T08:00:00Z","operation":"MERGED","author":"config.responsable",
                                     "source":"REPLAY","correlationId":"c-1"},
                         "entity":{"id":3,"name":"VIA 1","enabled":false,"executionPackageId":100,"stationIds":[12,13],"profiles":null,
                                   "versionNumber":null}}
                        """, 6), MediaType.APPLICATION_JSON));

        PageResponse<RevisionDto<ProfileDto>> profile = asUser(() -> profileClient.revisions(7L, 0, 20));
        PageResponse<RevisionDto<TrackDto>> track = asUser(() -> trackClient.revisions(3L, 1, 5));

        RevisionDto<ProfileDto> newest = profile.content().getFirst();
        assertEquals(4217, newest.revision().revision());
        assertEquals(Instant.parse("2026-11-13T07:29:37.512Z"), newest.revision().revisionAt());
        assertEquals(RevisionOperation.UPDATED, newest.revision().operation());
        assertEquals("config.responsable", newest.revision().author());
        assertEquals("HTTP", newest.revision().source());
        assertEquals("5f0c", newest.revision().correlationId());
        assertEquals("P-007", newest.entity().getProfileId());
        assertEquals("HEB", newest.entity().getPoleType().code());
        assertEquals(1, newest.entity().getCantilevers().size(), "un perfil lleva las mensulas que tenia en esa revision");
        assertNull(newest.entity().getVersionNumber(), "la auditoria no guarda el contador del bloqueo optimista");
        assertEquals("SYSTEM", profile.content().get(1).revision().source());
        assertNull(profile.content().get(1).entity(), "una revision sin fila se lee, no rompe la pagina");
        assertEquals(2, profile.page().totalElements());

        RevisionDto<TrackDto> merged = track.content().getFirst();
        assertEquals(RevisionOperation.UNKNOWN, merged.revision().operation(), "una operacion nueva se lee como desconocida");
        assertEquals("REPLAY", merged.revision().source(), "el origen es la cadena leida");
        assertEquals(List.of(12L, 13L), merged.entity().getStationIds());
        assertNull(merged.entity().getProfiles(), "una via llega sin sus hijos, como en la lista");
        assertEquals(Boolean.FALSE, merged.entity().getEnabled());
        server.verify();
    }

    /**
     * El de un catalogo, con el recurso en la ruta. Su borrado es fisico: la revision {@code DELETED}
     * solo trae el id. Sin ninguna revision (una entrada sembrada por una migracion) es el 404
     * {@code NOT-001}, y sin {@code config-audit} el 403, los dos tipados.
     */
    @Test
    void theHistoryOfACatalogueEntryKeepsItsTypeAndItsDeletionOnlyBringsTheId() {
        server.expect(requestTo(GATEWAY + "/api/configuration/foundations/5/revisions?page=0&size=20")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(configurationRevisions("""
                        {"revision":{"revision":31,"revisionAt":"2026-11-13T09:00:00Z","operation":"DELETED","author":"config.responsable",
                                     "source":"HTTP","correlationId":"c-3","requestMethod":"DELETE"},
                         "entity":{"id":5,"code":null,"description":null,"type":null,"enabled":false,"versionNumber":null}},
                        {"revision":{"revision":30,"revisionAt":"2026-11-12T09:00:00Z","operation":"CREATED","author":"config.responsable",
                                     "source":"HTTP","correlationId":"c-2","requestMethod":"POST"},
                         "entity":{"id":5,"code":"C-1","description":"Cimentacion 1","enabled":true,"drawingNumber":"D-12",
                                   "foundationType":{"id":3,"code":"FT-A","description":"Tipo A"},"versionNumber":null}}
                        """, 2), MediaType.APPLICATION_JSON));
        server.expect(requestTo(GATEWAY + "/api/configuration/profile-statuses/1/revisions?page=0&size=20"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_PROBLEM_JSON).body("""
                        {"title":"Recurso no encontrado","status":404,"detail":"No hay revisiones de ProfileStatus 1","code":"NOT-001","traceId":"t-1"}
                        """));
        server.expect(requestTo(GATEWAY + "/api/configuration/profile-statuses/2/revisions?page=0&size=20"))
                .andRespond(withStatus(HttpStatus.FORBIDDEN).contentType(MediaType.APPLICATION_PROBLEM_JSON).body("""
                        {"title":"Acceso denegado","status":403,"detail":"Access Denied","code":"SEC-003","traceId":"t-2"}
                        """));

        PageResponse<RevisionDto<LovDto>> history = asUser(() -> lovClient.revisions("foundations", 5L, 0, 20));
        NotFoundApiException none = assertThrows(NotFoundApiException.class, () -> asUser(() -> lovClient.revisions("profile-statuses", 1L, 0, 20)));
        ForbiddenApiException denied = assertThrows(ForbiddenApiException.class, () -> asUser(() -> lovClient.revisions("profile-statuses", 2L, 0, 20)));

        LovDto deleted = history.content().getFirst().entity();
        assertEquals(RevisionOperation.DELETED, history.content().getFirst().revision().operation());
        assertEquals(5L, deleted.id());
        assertNull(deleted.code());
        assertNull(deleted.description());
        LovDto created = history.content().get(1).entity();
        assertEquals("C-1", created.code());
        assertEquals("FT-A", created.parent("foundationType").orElseThrow().code(), "el tipo de entonces viene con la entrada");
        assertNull(created.versionNumber());
        assertEquals("NOT-001", none.getProblem().code());
        assertEquals(403, denied.getStatus().value());
        server.verify();
    }

    // --- La administracion de mto-notification (notification-admin) ------------------------------------

    private static String notificationError(int status, String code, String message) {
        return "{\"timestamp\":\"2026-11-13T08:00:00Z\",\"status\":" + status + ",\"error\":\"X\",\"message\":\"" + message + "\","
                + "\"path\":\"/api/v1/notifications/admin\",\"method\":\"POST\",\"errorCode\":\"" + code + "\",\"correlationId\":\"corr-a1\","
                + "\"validationErrors\":[]}";
    }

    /** Las reglas tal como estan en el YAML del servicio, y el estado de las fuentes con lo que estrene. */
    @Test
    void theLoadedRulesAndTheStateOfTheSourcesAreReadAsTheServiceGivesThem() {
        server.expect(requestTo(NOTIFICATIONS + "/admin/rules")).andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token-for-" + PRINCIPAL))
                .andRespond(withSuccess("""
                        {"source":"classpath:notification-rules.yml","variables":{"large-burst-threshold":50,"maintenance-service-account":"svc"},
                         "rules":[
                          {"key":"maintenance-order-urgent","events":["maintenance.order.created"],"when":"payload.type == 'URGENT'",
                           "severity":"CRITICAL","audiences":["PROFILE:mto-maintenance-manager","USER:#{payload.assignedUser}"],
                           "channels":["inbox","email"],"title":"Orden urgente #{payload.code}","body":"Cuerpo","link":"/mantenimiento/ordenes/#{event.subject.id}",
                           "throttleWindow":"PT30M","throttleKey":"#{payload.code}","unknownTomorrow":1},
                          {"key":"stock-below-minimum","events":["stock.material.*"],"when":null,"severity":"GRAVE","audiences":["PROFILE:mto-warehouse-manager"],
                           "channels":null,"title":"Bajo minimo","body":null,"link":null,"throttleWindow":null,"throttleKey":null}]}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(NOTIFICATIONS + "/admin/sources")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"cursors":[
                          {"kind":"KEYCLOAK_LOGIN","lastEventTime":"2026-11-13T07:59:00Z","leaseOwner":"pod-1","leaseUntil":"2026-11-13T08:01:00Z",
                           "lastPollAt":"2026-11-13T08:00:00Z","lastSuccessAt":"2026-11-13T08:00:00Z","lastError":null},
                          {"kind":"KEYCLOAK_TOMORROW","lastEventTime":null,"leaseOwner":null,"leaseUntil":null,"lastPollAt":null,"lastSuccessAt":null,
                           "lastError":"Keycloak did not answer"}],
                         "inbox":[{"sourceService":"mto-maintenance","status":"PROCESSED","total":1204},
                                  {"sourceService":"mto-stock","status":"PARKED","total":2}],
                         "openBursts":3,
                         "deliveries":{"PENDING":1,"IN_PROGRESS":0,"SENT":40,"FAILED":2,"SKIPPED":5,"DEFERRED":7}}
                        """, MediaType.APPLICATION_JSON));

        RulesDto rules = asUser(() -> notificationClient.adminRules());
        SourceStatusDto sources = asUser(() -> notificationClient.adminSources());

        assertEquals("classpath:notification-rules.yml", rules.source());
        assertEquals(50, rules.variables().get("large-burst-threshold"));
        RuleDto urgent = rules.rules().getFirst();
        assertEquals("maintenance-order-urgent", urgent.key());
        assertEquals(List.of("maintenance.order.created"), urgent.events());
        assertEquals(ActivitySeverity.CRITICAL, urgent.severity());
        assertEquals(List.of("inbox", "email"), urgent.channels());
        assertEquals("PT30M", urgent.throttleWindow(), "la ventana del freno, como duracion ISO-8601");
        RuleDto second = rules.rules().get(1);
        assertEquals(ActivitySeverity.UNKNOWN, second.severity(), "una gravedad nueva no rompe la lista");
        assertEquals(List.of(), second.channels(), "sin canales, una lista vacia");
        assertNull(second.when());

        assertEquals(SourceCursorKind.KEYCLOAK_LOGIN, sources.cursors().getFirst().kind());
        assertEquals("pod-1", sources.cursors().getFirst().leaseOwner());
        assertEquals(Instant.parse("2026-11-13T07:59:00Z"), sources.cursors().getFirst().lastEventTime());
        assertEquals(SourceCursorKind.UNKNOWN, sources.cursors().get(1).kind());
        assertEquals("Keycloak did not answer", sources.cursors().get(1).lastError());
        assertEquals(InboxMessageStatus.PROCESSED, sources.inbox().getFirst().status());
        assertEquals(1204, sources.inbox().getFirst().total());
        assertEquals(InboxMessageStatus.UNKNOWN, sources.inbox().get(1).status());
        assertEquals(3L, sources.openBursts());
        assertEquals(7L, sources.deliveries().get("DEFERRED"), "un estado de entrega nuevo llega con su clave, sin romper el mapa");
        assertEquals(40L, sources.deliveries().get("SENT"));
        server.verify();
    }

    /**
     * Las entregas, con los filtros del servicio (lo que no viene no viaja) y el desempate por la fecha
     * de creacion, porque no deja ordenar por el id. Reintentar es un POST sin cuerpo: 404
     * {@code DLV-404} si ya no existe y 409 {@code DLV-409} si su estado no lo admite.
     */
    @Test
    void theDeliveriesAreFilteredAndSortedInTheServiceAndOnlyAFailedOrSkippedOneIsRetried() {
        String delivery = "\"notificationId\":\"" + NOTIFICATION_ID + "\",\"channel\":\"email\",\"scope\":\"RECIPIENT\",\"audienceKey\":null,"
                + "\"recipient\":\"ana@mto.local\",\"recipientUsername\":\"ana\",\"attempts\":5,\"maxAttempts\":5,\"nextAttemptAt\":null,"
                + "\"sentAt\":null,\"lastError\":\"Mail server connection failed\",\"createdAt\":\"2026-11-13T07:00:00Z\"";
        server.expect(requestTo(NOTIFICATIONS + "/admin/deliveries?status=FAILED&channel=email&notificationId=" + NOTIFICATION_ID
                        + "&page=0&size=50&sort=status%2Casc&sort=createdAt%2Cdesc")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("{\"id\":\"" + EVENT_ID + "\"," + delivery + ",\"status\":\"FAILED\"},"
                        + "{\"id\":\"" + NOTIFICATION_ID_2 + "\"," + delivery + ",\"status\":\"BOUNCED\",\"scope\":\"TEAM\"}", 0, 50, 2), MediaType.APPLICATION_JSON));
        server.expect(requestTo(NOTIFICATIONS + "/admin/deliveries?page=2&size=50&sort=createdAt%2Cdesc")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("", 2, 50, 0), MediaType.APPLICATION_JSON));
        server.expect(requestTo(NOTIFICATIONS + "/admin/deliveries/" + EVENT_ID + "/retry")).andExpect(method(HttpMethod.POST))
                .andExpect(content().string(""))
                .andRespond(withSuccess("{\"id\":\"" + EVENT_ID + "\"," + delivery + ",\"status\":\"PENDING\"}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(NOTIFICATIONS + "/admin/deliveries/" + NOTIFICATION_ID_2 + "/retry")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body(notificationError(409, "DLV-409", "Delivery is SENT and only FAILED or SKIPPED deliveries can be retried")));
        server.expect(requestTo(NOTIFICATIONS + "/admin/deliveries/" + NOTIFICATION_ID + "/retry")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_JSON)
                        .body(notificationError(404, "DLV-404", "Delivery was not found")));

        PageResponse<DeliveryDto> failed = asUser(() -> notificationClient.adminDeliveries(
                new DeliveryFilter(DeliveryStatus.FAILED, "email", UUID.fromString(NOTIFICATION_ID)), 0, 50, List.of("status,asc")));
        asUser(() -> notificationClient.adminDeliveries(DeliveryFilter.NONE, 2, 50, List.of("createdAt,desc")));
        DeliveryDto retried = asUser(() -> notificationClient.retryDelivery(UUID.fromString(EVENT_ID)));
        ConflictApiException sent = assertThrows(ConflictApiException.class,
                () -> asUser(() -> notificationClient.retryDelivery(UUID.fromString(NOTIFICATION_ID_2))));
        NotFoundApiException gone = assertThrows(NotFoundApiException.class,
                () -> asUser(() -> notificationClient.retryDelivery(UUID.fromString(NOTIFICATION_ID))));

        DeliveryDto first = failed.content().getFirst();
        assertEquals(DeliveryStatus.FAILED, first.status());
        assertTrue(first.status().canRetry());
        assertEquals(DeliveryScope.RECIPIENT, first.scope());
        assertEquals("ana@mto.local", first.recipient());
        assertEquals(5, first.attempts());
        assertEquals("Mail server connection failed", first.lastError());
        DeliveryDto unknown = failed.content().get(1);
        assertEquals(DeliveryStatus.UNKNOWN, unknown.status(), "un estado nuevo se lee como desconocido");
        assertFalse(unknown.status().canRetry(), "y lo desconocido no se reintenta");
        assertEquals(DeliveryScope.UNKNOWN, unknown.scope());
        assertTrue(DeliveryStatus.SKIPPED.canRetry());
        assertFalse(DeliveryStatus.SENT.canRetry());
        assertFalse(DeliveryStatus.PENDING.canRetry());
        assertFalse(DeliveryStatus.IN_PROGRESS.canRetry());
        assertFalse(DeliveryStatus.selectable().contains(DeliveryStatus.UNKNOWN));
        assertEquals(DeliveryStatus.PENDING, retried.status());
        assertEquals("DLV-409", sent.getProblem().code());
        assertEquals("DLV-404", gone.getProblem().code());
        server.verify();
    }

    /**
     * Las colas de mensajes muertos: cuanto guarda cada una ({@code messages: null} sin cola en el
     * broker, {@code enabled: false} con el broker apagado), mirar sin sacar (nunca el cuerpo) y
     * reprocesar, con lo que fue de cada mensaje. Sus tres errores llegan tipados con su codigo.
     */
    @Test
    void theDeadLetterQueuesAreCountedPeekedAndReprocessedAndTheirErrorsAreTyped() {
        server.expect(requestTo(NOTIFICATIONS + "/admin/dead-letters")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"enabled":true,"queues":[
                          {"source":"maintenance","queue":"mto.notification.maintenance.queue","deadLetterQueue":"mto.notification.maintenance.queue.dlq","messages":3},
                          {"source":"stock","queue":"mto.notification.stock.queue","deadLetterQueue":"mto.notification.stock.queue.dlq","messages":0},
                          {"source":"field","queue":"mto.notification.field.queue","deadLetterQueue":"mto.notification.field.queue.dlq","messages":null}]}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(NOTIFICATIONS + "/admin/dead-letters")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"enabled\":false,\"queues\":[]}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(NOTIFICATIONS + "/admin/dead-letters/maintenance?max=5")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"source":"maintenance","deadLetterQueue":"mto.notification.maintenance.queue.dlq","messages":3,"peeked":[
                          {"message":{"messageId":"m-1","sourceService":"mto-maintenance","eventType":"MAINTENANCE_ORDER_CREATED","aggregateType":"order",
                                      "aggregateId":"o-1","exchange":"mto.maintenance.exchange","routingKey":"mto.maintenance.order.created",
                                      "deathReason":"rejected","deathCount":2,"deadLetteredAt":"2026-11-13T07:00:00Z","payloadBytes":812,"problem":null},
                           "inbox":{"status":"FAILED","attempts":3,"failedAt":"2026-11-13T06:59:00Z","failureReason":"No rule engine"}},
                          {"message":{"messageId":null,"sourceService":null,"eventType":null,"aggregateType":null,"aggregateId":null,"exchange":null,
                                      "routingKey":null,"deathReason":"delivery_limit","deathCount":1,"deadLetteredAt":null,"payloadBytes":12,
                                      "problem":"The body is not an envelope"},
                           "inbox":null}]}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(NOTIFICATIONS + "/admin/dead-letters/maintenance/reprocess?max=10")).andExpect(method(HttpMethod.POST))
                .andExpect(content().string(""))
                .andRespond(withSuccess("""
                        {"source":"maintenance","deadLetterQueue":"mto.notification.maintenance.queue.dlq","requested":10,"fetched":3,"processed":1,
                         "duplicates":1,"failed":1,"remaining":1,"stoppedBy":"EMPTY","results":[
                          {"messageId":"m-1","eventType":"MAINTENANCE_ORDER_CREATED","routingKey":"mto.maintenance.order.created","outcome":"PROCESSED","reason":null},
                          {"messageId":"m-2","eventType":"MAINTENANCE_ORDER_CREATED","routingKey":"mto.maintenance.order.created","outcome":"FAILED",
                           "reason":"Source message was rejected because its signature does not match"},
                          {"messageId":"m-3","eventType":"MAINTENANCE_ORDER_CREATED","routingKey":"mto.maintenance.order.created","outcome":"REQUEUED","reason":null}]}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(NOTIFICATIONS + "/admin/dead-letters/stock/reprocess?max=100")).andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"source\":\"stock\",\"deadLetterQueue\":\"q.dlq\",\"requested\":100,\"fetched\":100,\"processed\":100,"
                        + "\"duplicates\":0,\"failed\":0,\"remaining\":null,\"stoppedBy\":\"PAUSED\",\"results\":null}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(NOTIFICATIONS + "/admin/dead-letters/nope?max=20")).andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_JSON)
                        .body(notificationError(404, "SRC-404", "Source nope was not found")));
        server.expect(requestTo(NOTIFICATIONS + "/admin/dead-letters/field/reprocess?max=20")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body(notificationError(409, "SRC-409", "The dead letter queue does not exist in the broker")));
        server.expect(requestTo(NOTIFICATIONS + "/admin/dead-letters")).andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE).contentType(MediaType.APPLICATION_JSON)
                        .body(notificationError(503, "SRC-503", "RabbitMQ did not answer")));

        DeadLetterQueuesDto queues = asUser(() -> notificationClient.deadLetterQueues());
        DeadLetterQueuesDto off = asUser(() -> notificationClient.deadLetterQueues());
        DeadLetterPeekDto peek = asUser(() -> notificationClient.peekDeadLetters("maintenance", 5));
        DeadLetterReprocessDto pass = asUser(() -> notificationClient.reprocessDeadLetters("maintenance", 10));
        DeadLetterReprocessDto paused = asUser(() -> notificationClient.reprocessDeadLetters("stock", 100));
        NotFoundApiException noSource = assertThrows(NotFoundApiException.class, () -> asUser(() -> notificationClient.peekDeadLetters("nope", 20)));
        ConflictApiException noQueue = assertThrows(ConflictApiException.class, () -> asUser(() -> notificationClient.reprocessDeadLetters("field", 20)));
        ServiceUnavailableApiException down = assertThrows(ServiceUnavailableApiException.class, () -> asUser(() -> notificationClient.deadLetterQueues()));

        assertTrue(queues.enabled());
        assertEquals(3L, queues.queues().getFirst().messages());
        assertTrue(queues.queues().getFirst().hasMessages());
        assertFalse(queues.queues().get(1).hasMessages(), "una cola vacia no tiene nada que mirar");
        assertNull(queues.queues().get(2).messages(), "el broker no tiene esa cola");
        assertFalse(queues.queues().get(2).hasMessages());
        assertFalse(off.enabled());
        assertEquals(List.of(), off.queues());

        assertEquals(3L, peek.messages());
        DeadLetterPeekDto.PeekedDto known = peek.peeked().getFirst();
        assertEquals("m-1", known.message().messageId());
        assertEquals("rejected", known.message().deathReason());
        assertEquals(2L, known.message().deathCount());
        assertEquals(812, known.message().payloadBytes());
        assertEquals(InboxMessageStatus.FAILED, known.inbox().status());
        assertEquals("No rule engine", known.inbox().failureReason());
        assertNull(peek.peeked().get(1).inbox(), "nunca llego al inbox");
        assertEquals("The body is not an envelope", peek.peeked().get(1).message().problem());

        assertEquals(10, pass.requested());
        assertEquals(3, pass.fetched());
        assertEquals(1L, pass.processed());
        assertEquals(1L, pass.duplicates());
        assertEquals(1L, pass.failed());
        assertEquals(1L, pass.remaining());
        assertEquals(ReprocessStop.EMPTY, pass.stoppedBy());
        assertEquals(ReprocessOutcome.PROCESSED, pass.results().getFirst().outcome());
        assertEquals(ReprocessOutcome.FAILED, pass.results().get(1).outcome());
        assertTrue(pass.results().get(1).reason().contains("signature"));
        assertEquals(ReprocessOutcome.UNKNOWN, pass.results().get(2).outcome(), "un resultado nuevo se lee como desconocido");
        assertEquals(ReprocessStop.UNKNOWN, paused.stoppedBy(), "y un motivo de parada nuevo tambien");
        assertEquals(List.of(), paused.results());
        assertNull(paused.remaining());

        assertEquals("SRC-404", noSource.getProblem().code());
        assertEquals("SRC-409", noQueue.getProblem().code());
        assertEquals("SRC-503", down.getProblem().code());
        server.verify();
    }

    /**
     * Los avisos manuales: el correo de prueba (202) y el aviso general (201), con lo vacio sin viajar.
     * Un 400 trae sus errores por campo; una audiencia o un canal que el servicio no conoce es el 422
     * {@code NTF-422}.
     */
    @Test
    void aTestEmailAndABroadcastAreSentWithTheirBodiesAndTheirRejectionsAreTyped() {
        String created = "{\"id\":\"" + NOTIFICATION_ID + "\",\"ruleKey\":\"manual-broadcast\",\"category\":\"SYSTEM\",\"severity\":\"WARNING\","
                + "\"title\":\"Parada programada\",\"body\":null,\"link\":null,\"subjectType\":\"broadcast\",\"subjectId\":\"t-1\",\"activityEventId\":\""
                + EVENT_ID + "\",\"audiences\":[\"CLIENT_ROLE:mto-notification-api:notification-inbox\",\"PROFILE:mto-ops\"],"
                + "\"createdAt\":\"2026-11-13T08:00:00Z\",\"createdBy\":\"config.responsable\"}";
        server.expect(requestTo(NOTIFICATIONS + "/admin/test-email")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"to\":\"ops@mto.local\"}", org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withStatus(HttpStatus.ACCEPTED).contentType(MediaType.APPLICATION_JSON).body(created.replace("manual-broadcast", "test-email")));
        server.expect(requestTo(NOTIFICATIONS + "/admin/broadcasts")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("""
                        {"title":"Parada programada","severity":"WARNING","audiences":["PROFILE:mto-ops","CLIENT_ROLE:mto-notification-api:notification-inbox"],
                         "channels":["inbox","email"]}
                        """, org.springframework.test.json.JsonCompareMode.STRICT))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.LOCATION, "http://mto-notification:8080/api/v1/notifications/admin/broadcasts/" + NOTIFICATION_ID).body(created));
        server.expect(requestTo(NOTIFICATIONS + "/admin/test-email")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":400,\"error\":\"BAD_REQUEST\",\"message\":\"Validation failed\",\"errorCode\":\"REQ-VALIDATION\","
                                + "\"correlationId\":\"corr-a2\",\"validationErrors\":[{\"field\":\"to\",\"message\":\"must be a well-formed email address\"}]}"));
        server.expect(requestTo(NOTIFICATIONS + "/admin/broadcasts")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.UNPROCESSABLE_ENTITY).contentType(MediaType.APPLICATION_JSON)
                        .body(notificationError(422, "NTF-422", "Audience 'TEAM:a' is not <KIND>:<key> with a known kind")));

        AdminNotificationDto test = asUser(() -> notificationClient.sendTestEmail(new TestEmailRequest("ops@mto.local")));
        AdminNotificationDto broadcast = asUser(() -> notificationClient.broadcast(new BroadcastRequest("Parada programada", null, null,
                ActivitySeverity.WARNING, List.of("PROFILE:mto-ops", "CLIENT_ROLE:mto-notification-api:notification-inbox"), List.of("inbox", "email"))));
        ValidationApiException badEmail = assertThrows(ValidationApiException.class,
                () -> asUser(() -> notificationClient.sendTestEmail(new TestEmailRequest("nope"))));
        ValidationApiException badAudience = assertThrows(ValidationApiException.class, () -> asUser(() -> notificationClient.broadcast(
                new BroadcastRequest("x", null, null, null, List.of("TEAM:a"), null))));

        assertEquals("test-email", test.ruleKey());
        assertEquals(UUID.fromString(NOTIFICATION_ID), broadcast.id());
        assertEquals(ActivitySeverity.WARNING, broadcast.severity());
        assertEquals(List.of("CLIENT_ROLE:mto-notification-api:notification-inbox", "PROFILE:mto-ops"), broadcast.audiences());
        assertEquals("to", badEmail.getProblem().errors().getFirst().field());
        assertEquals("must be a well-formed email address", badEmail.getProblem().errors().getFirst().message());
        assertEquals("NTF-422", badAudience.getProblem().code());
        assertFalse(badAudience.getProblem().hasFieldErrors());
        server.verify();
    }

    /** Lo que el servicio aceptaria de una audiencia escrita, con su misma regla: {@code CLASE:clave}. */
    @Test
    void anAudienceIsCheckedWithTheRuleOfTheServiceBeforeItTravels() {
        assertNull(AudienceKind.problemOf("USER:ana.perez"));
        assertNull(AudienceKind.problemOf("USER_ID:0b9d6a51-0000-4000-8000-000000000001"));
        assertNull(AudienceKind.problemOf(" profile:mto-admin "), "la clase no distingue mayusculas, como en el servicio");
        assertNull(AudienceKind.problemOf("client-role:mto-stock-api:stock-read"));
        assertEquals("«mto-admin» no es CLASE:clave", AudienceKind.problemOf("mto-admin"));
        assertEquals("«PROFILE:» no es CLASE:clave", AudienceKind.problemOf("PROFILE: "));
        assertEquals("«:x» no es CLASE:clave", AudienceKind.problemOf(":x"));
        assertEquals("«TEAM:a»: la clase es USER, USER_ID, PROFILE o CLIENT_ROLE", AudienceKind.problemOf("TEAM:a"));
        assertEquals("«CLIENT_ROLE:stock-read»: un rol de cliente es CLIENT_ROLE:cliente:rol", AudienceKind.problemOf("CLIENT_ROLE:stock-read"));
        assertEquals("Una audiencia tiene como mucho 300 caracteres", AudienceKind.problemOf("USER:" + "a".repeat(300)));
        assertEquals(List.of("inbox", "email"), Arrays.stream(BroadcastChannel.values()).map(BroadcastChannel::wire).toList());
    }

    // --- Produccion: el avance de la obra y los partes diarios (mto-production) ---------------------

    private static final String PRODUCTION = GATEWAY + "/api/production";
    private static final String REPORT_ID = "5e6f7081-0000-4000-8000-000000000001";
    private static final String PRODUCTION_TEAM_ID = "6f708192-0000-4000-8000-000000000002";
    private static final String WIRE_RUN_ID = "708192a3-0000-4000-8000-000000000003";

    private static String reportJson(String status) {
        return "{\"id\":\"" + REPORT_ID + "\",\"code\":\"PR-000042\",\"reportDate\":\"2026-12-03\",\"shift\":\"NIGHT\",\"status\":\"" + status
                + "\",\"teamId\":\"" + PRODUCTION_TEAM_ID + "\",\"teamCode\":\"C-01\",\"teamName\":\"Montaje 1\",\"executionPackageId\":4,"
                + "\"notes\":\"Sin novedad\",\"personHours\":16,\"people\":[{\"personId\":\"" + PERSON_ID + "\",\"code\":\"PER-000003\","
                + "\"fullName\":\"Yossi Cohen\",\"role\":\"LEADER\",\"hours\":8}],\"entries\":[{\"id\":\"" + WIRE_RUN_ID
                + "\",\"activityCode\":\"FOUNDATION_CONCRETE\",\"activityName\":\"Hormigonado de macizo\",\"unit\":\"UNIT\",\"quantity\":1,"
                + "\"element\":{\"id\":\"" + WIRE_RUN_ID + "\",\"type\":\"PROFILE\",\"code\":\"68-2.05\",\"trackId\":7,\"kp\":2050,\"enabled\":true}}],"
                + "\"version\":3,\"somethingNew\":true}";
    }

    /**
     * Una linea sobre un canton viaja con su tramo entre dos KP y sin metros (los pone el servicio), y la que vuelve
     * lo trae; una linea de un servicio anterior, sin esas claves, no tiene tramo.
     */
    @Test
    void aWireRunEntryTravelsWithItsStretchBetweenTwoKp() {
        UUID id = UUID.fromString(REPORT_ID);
        server.expect(requestTo(PRODUCTION + "/daily-reports/" + REPORT_ID + "/entries")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"activityCode\":\"MESSENGER_STRINGING\",\"wireRunId\":\"" + WIRE_RUN_ID + "\","
                        + "\"fromKp\":1640.5,\"toKp\":2000}", true))
                .andRespond(withSuccess("[{\"id\":\"" + REPORT_ID + "\",\"activityCode\":\"MESSENGER_STRINGING\",\"unit\":\"METRE\","
                        + "\"wireRun\":{\"id\":\"" + WIRE_RUN_ID + "\",\"code\":\"C-01\",\"trackId\":7},\"quantity\":359.5,"
                        + "\"fromKp\":1640.5,\"toKp\":2000},{\"id\":\"" + WIRE_RUN_ID + "\",\"activityCode\":\"DROPPERS\",\"quantity\":10}]",
                        MediaType.APPLICATION_JSON));

        var created = asUser(() -> dailyReportClient.addEntries(id, com.alejandro.mtobackoffice.client.dto.production.ProgressEntriesRequest
                .onWireRun("MESSENGER_STRINGING", UUID.fromString(WIRE_RUN_ID), null, " ", new BigDecimal("1640.5"), new BigDecimal("2000"))));

        assertTrue(created.getFirst().hasStretch());
        assertEquals(0, new BigDecimal("2000").compareTo(created.getFirst().toKp()));
        assertFalse(created.get(1).hasStretch());
        server.verify();
    }

    /**
     * El mapa de produccion de una via se pide a su ruta y llega ya calculado: los postes con sus partes por fase
     * (una fase nueva no rompe la lectura), los vanos (sin estado, el que no cubre ningun canton), los equipos y
     * los cantones con sus posiciones y su carril. Un estado nuevo se lee como UNKNOWN.
     */
    @Test
    void theProductionMapOfATrackIsReadAsTheServiceWorksItOut() {
        server.expect(requestTo(PRODUCTION + "/tracks/7/map")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"trackId\":7,\"executionPackageId\":4,\"ratio\":0.4,"
                        + "\"stages\":[{\"stage\":\"FOUNDATION\",\"ratio\":1,\"state\":\"DONE\"},"
                        + "{\"stage\":\"COMMISSIONING\",\"ratio\":0.1,\"state\":\"BLOCKED\"}],"
                        + "\"poles\":[{\"id\":\"" + WIRE_RUN_ID + "\",\"code\":\"68-2.05\",\"kp\":2050.000,\"enabled\":true,\"anchorage\":true,"
                        + "\"portal\":false,\"cantilevers\":1,\"state\":\"IN_PROGRESS\",\"somethingNew\":1,\"rigid\":true,\"parts\":{"
                        + "\"FOUNDATION\":{\"state\":\"DONE\",\"total\":3,\"done\":3,\"draft\":0,\"pending\":[]},"
                        + "\"POLE\":{\"state\":\"IN_PROGRESS\",\"total\":3,\"done\":1,\"draft\":1,\"pending\":[\"Vestido de poste\"]},"
                        + "\"COMMISSIONING\":{\"state\":\"PENDING\",\"total\":1,\"done\":0,\"draft\":0}},"
                        + "\"cantileverParts\":[{\"id\":\"" + REPORT_ID + "\",\"code\":\"C1\",\"enabled\":true,\"part\":{\"state\":\"DONE\","
                        + "\"total\":3,\"done\":3,\"draft\":0}},{\"id\":\"" + WIRE_RUN_ID + "\",\"code\":\"C2\",\"part\":null}]},"
                        + "{\"id\":\"" + REPORT_ID + "\",\"code\":\"68-2.10\",\"enabled\":false,\"state\":null,\"parts\":{}}],"
                        + "\"spans\":[{\"index\":0,\"lengthM\":50.000,\"state\":null,\"wireRuns\":[],\"system\":\"RIGID\"}],"
                        + "\"devices\":[{\"id\":\"" + REPORT_ID + "\",\"type\":\"SECTION_INSULATOR\",\"code\":\"SI-3\",\"kp\":2075,\"position\":0.500,"
                        + "\"poleId\":null,\"enabled\":true,\"part\":{\"state\":\"PENDING\",\"total\":1,\"done\":0,\"draft\":0,\"pending\":[\"Aisladores\"]}}],"
                        + "\"wireRuns\":[{\"id\":\"" + WIRE_RUN_ID + "\",\"code\":\"C-01\",\"startKp\":1000,\"endKp\":2100,\"lengthM\":1200.5,"
                        + "\"startPosition\":-0.500,\"endPosition\":1.000,\"lane\":2,\"enabled\":true,\"ratio\":0.5335,\"state\":\"IN_PROGRESS\","
                        + "\"activities\":[{\"code\":\"MESSENGER_STRINGING\",\"name\":\"Tendido de sustentador\",\"done\":1200.5,\"draft\":0,"
                        + "\"ratio\":1,\"state\":\"DONE\"},{\"code\":\"DROPPERS\",\"name\":\"Pendolado\",\"done\":80,\"draft\":20,"
                        + "\"ratio\":0.0666,\"state\":\"IN_PROGRESS\"}],\"segments\":[{\"fromKp\":1000,\"toKp\":2050,\"startPosition\":-0.5,"
                        + "\"endPosition\":0,\"state\":\"DONE\",\"assumed\":true},{\"fromKp\":2050,\"toKp\":2075,\"startPosition\":0,"
                        + "\"endPosition\":0.5,\"state\":\"BLOCKED\"}]},"
                        + "{\"id\":\"" + REPORT_ID + "\",\"code\":\"C-02\",\"lane\":0}]}", MediaType.APPLICATION_JSON));

        server.expect(requestTo(PRODUCTION + "/progress/tracks?executionPackageId=4&stationId=2")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"trackId\":7,\"executionPackageId\":4,\"ratio\":0.5}]", MediaType.APPLICATION_JSON));

        var map = asUser(() -> progressClient.map(7L));
        assertEquals(7L, asUser(() -> progressClient.byTrackOfStation(4L, 2L)).getFirst().trackId(), "las vias de una estacion");

        var stage = com.alejandro.mtobackoffice.client.dto.production.WorkStage.class;
        var state = com.alejandro.mtobackoffice.client.dto.production.MapState.class;
        assertEquals(Enum.valueOf(stage, "FOUNDATION"), map.stages().getFirst().stage());
        assertEquals(Enum.valueOf(stage, "UNKNOWN"), map.stages().get(1).stage(), "una fase nueva se lee como desconocida");
        assertEquals(Enum.valueOf(state, "UNKNOWN"), map.stages().get(1).state());
        var pole = map.poles().getFirst();
        assertTrue(pole.hasAnchorage());
        assertFalse(pole.hasPortal());
        assertEquals(Enum.valueOf(state, "DONE"), pole.part(Enum.valueOf(stage, "FOUNDATION")).state());
        assertEquals(List.of("Vestido de poste"), pole.part(Enum.valueOf(stage, "POLE")).pending());
        assertEquals(1, pole.part(Enum.valueOf(stage, "POLE")).draft());
        assertNull(pole.part(Enum.valueOf(stage, "CANTILEVER")), "lo que no le aplica no esta");
        assertEquals(3, pole.parts().size(), "la fase que no se conoce se lee, y no se pinta");
        assertEquals(List.of("C1", "C2"), pole.arms().stream().map(arm -> arm.code()).toList(), "una doble mensula, una a una");
        assertEquals(Enum.valueOf(state, "DONE"), pole.arms().getFirst().part().state());
        assertTrue(map.poles().get(1).arms().isEmpty(), "sin la clave, de un servicio anterior, y sin su parte: ninguna");
        assertFalse(map.poles().get(1).isEnabled());
        assertNull(map.poles().get(1).state());
        assertNull(map.spans().getFirst().state(), "un vano que no cubre ningun canton");
        assertEquals(com.alejandro.mtobackoffice.client.dto.production.WireSystem.RIGID, map.spans().getFirst().system());
        assertTrue(pole.isRigid());
        assertFalse(map.poles().get(1).isRigid(), "sin la clave, de un servicio anterior, un poste de siempre");
        assertNull(map.wireRuns().getFirst().system());
        assertEquals(0, new BigDecimal("0.5").compareTo(map.devices().getFirst().position()));
        assertNull(map.devices().getFirst().poleId());
        var run = map.wireRuns().getFirst();
        assertEquals(0, new BigDecimal("-0.5").compareTo(run.startPosition()));
        assertEquals(3, map.lanes(), "el carril mayor, mas uno");
        assertEquals(List.of("Pendolado"), run.pending());
        // Por donde va lo tendido: sus trozos como los da el servicio; sin la clave, de un servicio anterior, nulo.
        assertEquals(2, run.segments().size());
        assertTrue(run.segments().getFirst().isAssumed());
        assertEquals(0, new BigDecimal("2050").compareTo(run.segments().getFirst().toKp()));
        assertFalse(run.segments().get(1).isAssumed(), "sin la clave no se supone");
        assertEquals(Enum.valueOf(state, "UNKNOWN"), run.segments().get(1).state());
        assertNull(map.wireRuns().get(1).segments());
        server.verify();
    }

    /**
     * El avance: el resumen y las vias con su paquete solo si se elige, la tira de una via con sus celdas y sus
     * metros, y los rendimientos con las fechas en ISO. Un estado nuevo se lee como UNKNOWN.
     */
    @Test
    void theProgressIsReadByPackageByTrackAndByTeamAndWhatIsNewIsUnknown() {
        server.expect(requestTo(PRODUCTION + "/progress")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"asOf\":\"2026-12-04\",\"ratio\":0.3,\"plannedRatio\":0.4,\"status\":\"BEHIND\",\"activities\":["
                        + "{\"activityCode\":\"FOUNDATION_CONCRETE\",\"activityName\":\"Hormigonado de macizo\",\"scope\":\"PROFILE\",\"unit\":\"UNIT\","
                        + "\"total\":2,\"done\":1,\"pending\":1,\"ratio\":0.5,\"plannedRatio\":0.55,\"status\":\"LATE\",\"stage\":\"FOUNDATION\"}],"
                        + "\"stages\":[{\"stage\":\"FOUNDATION\",\"ratio\":0.5,\"plannedRatio\":0.55,\"status\":\"BEHIND\",\"activities\":1},"
                        + "{\"stage\":\"COMMISSIONING\",\"ratio\":0.1,\"activities\":1}]}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(PRODUCTION + "/progress/tracks?executionPackageId=4")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"trackId\":7,\"executionPackageId\":4,\"ratio\":0.5}]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(PRODUCTION + "/tracks/7/progress")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"trackId\":7,\"executionPackageId\":4,\"ratio\":0.5,\"activities\":["
                        + "{\"code\":\"FOUNDATION_CONCRETE\",\"name\":\"Hormigonado de macizo\",\"scope\":\"PROFILE\",\"unit\":\"UNIT\"},"
                        + "{\"code\":\"MESSENGER_STRINGING\",\"name\":\"Tendido de sustentador\",\"scope\":\"WIRE_RUN\",\"unit\":\"METRE\"}],"
                        + "\"elements\":[{\"id\":\"" + WIRE_RUN_ID + "\",\"type\":\"PROFILE\",\"code\":\"68-2.05\",\"kp\":2050,\"enabled\":true,"
                        + "\"cells\":{\"FOUNDATION_CONCRETE\":{\"state\":\"DONE\",\"reportId\":\"" + REPORT_ID + "\",\"reportCode\":\"PR-000042\","
                        + "\"reportDate\":\"2026-12-03\"}}},{\"id\":\"" + REPORT_ID + "\",\"type\":\"PROFILE\",\"code\":\"68-2.10\",\"enabled\":false,"
                        + "\"cells\":{\"FOUNDATION_CONCRETE\":{\"state\":\"REVIEWED\"}}}],"
                        + "\"wireRuns\":[{\"id\":\"" + WIRE_RUN_ID + "\",\"code\":\"C-01\",\"startKp\":1000,\"endKp\":2200.5,\"lengthM\":1200.5,"
                        + "\"enabled\":true,\"metres\":{\"MESSENGER_STRINGING\":{\"done\":640.5,\"draft\":100}}}]}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(PRODUCTION + "/progress/teams?executionPackageId=4&from=2026-12-01&to=2026-12-31")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"teamCode\":\"C-01\",\"activityName\":\"Hormigonado de macizo\",\"unit\":\"UNIT\",\"quantity\":12,"
                        + "\"days\":3,\"perDay\":4}]", MediaType.APPLICATION_JSON));

        var summary = asUser(() -> progressClient.summary(null));
        var tracks = asUser(() -> progressClient.byTrack(4L));
        var strip = asUser(() -> progressClient.track(7L));
        var teams = asUser(() -> progressClient.teams(4L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)));

        assertEquals(com.alejandro.mtobackoffice.client.dto.production.ProgressStatus.BEHIND, summary.status());
        assertEquals(com.alejandro.mtobackoffice.client.dto.production.ProgressStatus.UNKNOWN, summary.activities().getFirst().status(),
                "un estado nuevo se lee como desconocido");
        // El avance fase a fase, como lo da el servicio; una fase nueva se lee como desconocida.
        var workStage = com.alejandro.mtobackoffice.client.dto.production.WorkStage.class;
        assertEquals(Enum.valueOf(workStage, "FOUNDATION"), summary.activities().getFirst().stage());
        assertEquals(2, summary.stages().size());
        assertEquals(0, new BigDecimal("0.55").compareTo(summary.stages().getFirst().plannedRatio()));
        assertEquals(Enum.valueOf(workStage, "UNKNOWN"), summary.stages().get(1).stage());
        assertNull(summary.stages().get(1).status());
        assertEquals(1, summary.byStage().orElseThrow().size(), "solo las fases con actividades");
        assertEquals(7L, tracks.getFirst().trackId());
        var profile = com.alejandro.mtobackoffice.client.dto.production.WorkElementType.PROFILE;
        assertEquals(List.of("68-2.05", "68-2.10"), strip.elementsOf(profile).stream().map(element -> element.code()).toList());
        assertEquals(List.of("FOUNDATION_CONCRETE"), strip.activitiesOn(profile).stream().map(activity -> activity.code()).toList());
        assertEquals(List.of("MESSENGER_STRINGING"), strip.wireRunActivities().stream().map(activity -> activity.code()).toList());
        assertEquals(com.alejandro.mtobackoffice.client.dto.production.CellState.DONE,
                strip.elements().getFirst().cells().get("FOUNDATION_CONCRETE").state());
        assertEquals(com.alejandro.mtobackoffice.client.dto.production.CellState.UNKNOWN,
                strip.elements().get(1).cells().get("FOUNDATION_CONCRETE").state());
        assertFalse(strip.elements().get(1).isEnabled());
        assertEquals(new BigDecimal("640.5"), strip.wireRuns().getFirst().metres().get("MESSENGER_STRINGING").done());
        assertEquals(3L, teams.getFirst().days());
        server.verify();
    }

    /**
     * Los partes: la lista con sus filtros, el mas reciente primero y el id para desempatar; el alta sin lo
     * vacio; la modificacion como merge-patch con lo vaciado y la version; quien trabajo, entero; las lineas
     * sobre varios elementos o unos metros; y cada transicion en su ruta.
     */
    @Test
    void dailyReportsAreSearchedCreatedPatchedFilledAndMovedThroughTheirStates() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String reports = PRODUCTION + "/daily-reports";
        String one = reports + "/" + REPORT_ID;
        server.expect(requestTo(reports + "?search=PR-0&teamId=" + PRODUCTION_TEAM_ID + "&executionPackageId=4&status=SUBMITTED&shift=NIGHT"
                        + "&from=2026-12-01&to=2026-12-31&page=0&size=20&sort=reportDate%2Cdesc&sort=id%2Cdesc")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("{\"id\":\"" + REPORT_ID + "\",\"code\":\"PR-000042\",\"reportDate\":\"2026-12-03\","
                        + "\"shift\":\"NIGHT\",\"status\":\"ARCHIVED\",\"teamCode\":\"C-01\",\"teamName\":\"Montaje 1\",\"executionPackageId\":4,"
                        + "\"entries\":12,\"people\":5,\"personHours\":40}", 0, 20, 1), MediaType.APPLICATION_JSON));
        server.expect(requestTo(reports)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"reportDate\":\"2026-12-03\",\"shift\":\"DAY\",\"teamId\":\"" + PRODUCTION_TEAM_ID
                        + "\",\"executionPackageId\":4,\"incidents\":\"Lluvia\"}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(reportJson("DRAFT")));
        server.expect(requestTo(one)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"reportDate\":\"2026-12-04\",\"notes\":null,\"version\":3}", strict))
                .andRespond(withSuccess(reportJson("DRAFT"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(one + "/people")).andExpect(method(HttpMethod.PUT))
                .andExpect(content().json("{\"people\":[{\"personId\":\"" + PERSON_ID + "\",\"hours\":6.5}]}", strict))
                .andRespond(withSuccess(reportJson("DRAFT"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(one + "/entries")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"activityCode\":\"FOUNDATION_CONCRETE\",\"elementIds\":[\"" + WIRE_RUN_ID + "\"]}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
                        .body("[{\"id\":\"" + WIRE_RUN_ID + "\",\"activityCode\":\"FOUNDATION_CONCRETE\",\"warning\":\"Sin excavacion\"}]"));
        server.expect(requestTo(one + "/entries")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"activityCode\":\"MESSENGER_STRINGING\",\"wireRunId\":\"" + WIRE_RUN_ID
                        + "\",\"quantity\":640.5,\"notes\":\"Hasta el 68-2.05\"}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body("[]"));
        server.expect(requestTo(one + "/entries/" + WIRE_RUN_ID)).andExpect(method(HttpMethod.DELETE)).andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(one + "/submit")).andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(reportJson("SUBMITTED"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(one + "/reject")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"reason\":\"Faltan los macizos\"}", strict))
                .andRespond(withSuccess(reportJson("DRAFT"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(one + "/approve")).andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(reportJson("APPROVED"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(one)).andExpect(method(HttpMethod.DELETE)).andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(one + "/revisions?page=0&size=20")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(maintenanceRevision(2, "UPDATED", "HTTP", reportJson("SUBMITTED")), 0, 20, 1),
                        MediaType.APPLICATION_JSON));

        UUID id = UUID.fromString(REPORT_ID);
        UUID team = UUID.fromString(PRODUCTION_TEAM_ID);
        UUID run = UUID.fromString(WIRE_RUN_ID);
        var listed = asUser(() -> dailyReportClient.search(new com.alejandro.mtobackoffice.client.dto.production.ReportFilter(" PR-0 ", team, 4L,
                com.alejandro.mtobackoffice.client.dto.production.ReportStatus.SUBMITTED,
                com.alejandro.mtobackoffice.client.dto.production.WorkShift.NIGHT, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)),
                0, 20, List.of()));
        var created = asUser(() -> dailyReportClient.create(new com.alejandro.mtobackoffice.client.dto.production.DailyReportRequest(
                LocalDate.of(2026, 12, 3), com.alejandro.mtobackoffice.client.dto.production.WorkShift.DAY, team, 4L, null, "Lluvia")));
        asUser(() -> dailyReportClient.update(id, new MergePatch<>(new com.alejandro.mtobackoffice.client.dto.production.DailyReportUpdateRequest(
                LocalDate.of(2026, 12, 4), null, null, null), Set.of("notes"), 3L)));
        asUser(() -> dailyReportClient.replacePeople(id, new com.alejandro.mtobackoffice.client.dto.production.ReportPeopleRequest(List.of(
                new com.alejandro.mtobackoffice.client.dto.production.ReportPeopleRequest.PersonHours(UUID.fromString(PERSON_ID), new BigDecimal("6.5"))))));
        var lines = asUser(() -> dailyReportClient.addEntries(id,
                com.alejandro.mtobackoffice.client.dto.production.ProgressEntriesRequest.onElements("FOUNDATION_CONCRETE", List.of(run), " ")));
        asUser(() -> dailyReportClient.addEntries(id, com.alejandro.mtobackoffice.client.dto.production.ProgressEntriesRequest.onWireRun(
                "MESSENGER_STRINGING", run, new BigDecimal("640.5"), " Hasta el 68-2.05 ")));
        asUser(() -> {
            dailyReportClient.removeEntry(id, run);
            return null;
        });
        var submitted = asUser(() -> dailyReportClient.submit(id));
        asUser(() -> dailyReportClient.reject(id, new com.alejandro.mtobackoffice.client.dto.production.RejectRequest("Faltan los macizos")));
        var approved = asUser(() -> dailyReportClient.approve(id));
        asUser(() -> {
            dailyReportClient.delete(id);
            return null;
        });
        var revisions = asUser(() -> dailyReportClient.revisions(id, 0, 20));

        assertEquals(com.alejandro.mtobackoffice.client.dto.production.ReportStatus.UNKNOWN, listed.content().getFirst().status(),
                "un estado nuevo se lee como desconocido");
        assertEquals("C-01 · Montaje 1", listed.content().getFirst().teamLabel());
        assertTrue(created.isDraft());
        assertEquals("68-2.05", created.entries().getFirst().targetCode());
        assertEquals(7L, created.entries().getFirst().trackId());
        assertEquals("PER-000003 · Yossi Cohen", created.people().getFirst().label());
        assertEquals("Sin excavacion", lines.getFirst().warning());
        assertTrue(submitted.isSubmitted());
        assertFalse(approved.isDraft() || approved.isSubmitted());
        assertEquals("PR-000042", revisions.content().getFirst().entity().code());
        server.verify();
    }

    /**
     * El material de un parte: se apunta con los ids del almacen y sin lo vacio, se quita y se vuelve a pedir su
     * salida, que responde con la linea y como fue. El parte lo trae; uno de un servicio anterior, sin la clave,
     * es un parte sin material. Un estado nuevo se lee como UNKNOWN y no abre nada.
     */
    @Test
    void theMaterialOfAReportIsRecordedRemovedAndSyncedAndSaysHowItsOutputWent() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String one = PRODUCTION + "/daily-reports/" + REPORT_ID;
        String line = "{\"id\":\"" + WIRE_RUN_ID + "\",\"materialId\":\"" + PERSON_ID + "\",\"materialCode\":\"HA-25\",\"materialName\":\"Hormigon\","
                + "\"unitOfMeasure\":\"m3\",\"warehouseId\":\"" + PRODUCTION_TEAM_ID + "\",\"quantity\":12.500000,";
        server.expect(requestTo(one + "/materials")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"materialId\":\"" + PERSON_ID + "\",\"warehouseId\":\"" + PRODUCTION_TEAM_ID + "\",\"quantity\":12.5}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(line + "\"stockStatus\":\"PENDING\"}"));
        server.expect(requestTo(one + "/materials/" + WIRE_RUN_ID)).andExpect(method(HttpMethod.DELETE)).andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(one + "/materials/" + WIRE_RUN_ID + "/sync")).andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(line + "\"stockStatus\":\"REJECTED\",\"stockErrorCode\":\"STK-001\",\"stockError\":\"Not enough stock\"}",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(one)).andExpect(method(HttpMethod.GET)).andRespond(withSuccess("{\"id\":\"" + REPORT_ID
                + "\",\"code\":\"PR-000042\",\"status\":\"SUBMITTED\",\"materials\":[" + line + "\"stockStatus\":\"SYNCED\"}," + line
                + "\"stockStatus\":\"QUEUED\"}]}", MediaType.APPLICATION_JSON));

        UUID id = UUID.fromString(REPORT_ID);
        UUID lineId = UUID.fromString(WIRE_RUN_ID);
        var added = asUser(() -> dailyReportClient.addMaterial(id, new com.alejandro.mtobackoffice.client.dto.production.MaterialUsageRequest(
                UUID.fromString(PERSON_ID), UUID.fromString(PRODUCTION_TEAM_ID), new BigDecimal("12.5"), null)));
        asUser(() -> {
            dailyReportClient.removeMaterial(id, lineId);
            return null;
        });
        var synced = asUser(() -> dailyReportClient.syncMaterial(id, lineId));
        var report = asUser(() -> dailyReportClient.findById(id));

        assertEquals("HA-25 · Hormigon", added.materialLabel());
        assertTrue(added.isOutstanding());
        assertTrue(added.isRemovable());
        assertEquals(List.of(true, false, false, true, false), java.util.Arrays.stream(
                com.alejandro.mtobackoffice.client.dto.production.MaterialSyncStatus.values())
                .map(com.alejandro.mtobackoffice.client.dto.production.MaterialSyncStatus::isRemovable).toList(),
                "sin respuesta pudo salir: no se quita");
        assertEquals(com.alejandro.mtobackoffice.client.dto.production.MaterialSyncStatus.REJECTED, synced.stockStatus());
        assertEquals("Not enough stock", synced.stockError());
        assertTrue(report.sendsMaterials());
        assertFalse(report.materials().getFirst().isOutstanding(), "lo que ya salio no se quita ni se vuelve a pedir");
        assertEquals(com.alejandro.mtobackoffice.client.dto.production.MaterialSyncStatus.UNKNOWN, report.materials().get(1).stockStatus());
        assertFalse(report.materials().get(1).isOutstanding(), "un estado desconocido no abre nada");
        assertTrue(asUserReportWithoutMaterials().materials().isEmpty(), "un servicio anterior no manda la clave");
        server.verify();
    }

    private com.alejandro.mtobackoffice.client.dto.production.DailyReportDto asUserReportWithoutMaterials() {
        return new com.alejandro.mtobackoffice.client.dto.production.DailyReportDto(null, "PR-1", null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null);
    }

    /** Un parte repetido, un elemento ya hecho y un parte fuera del ambito llegan tipados con su codigo. */
    @Test
    void theRefusalsOfProductionAreTypedWithTheirCode() {
        String one = PRODUCTION + "/daily-reports/" + REPORT_ID;
        server.expect(requestTo(one + "/submit")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":409,\"error\":\"CONFLICT\",\"message\":\"Only a draft can be submitted\",\"errorCode\":\"RPT-001\"}"));
        server.expect(requestTo(one + "/entries")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":409,\"error\":\"CONFLICT\",\"message\":\"Already recorded in PR-000040\",\"errorCode\":\"PRG-001\"}"));
        server.expect(requestTo(one + "/approve")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.FORBIDDEN).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":403,\"error\":\"FORBIDDEN\",\"message\":\"Team C-02 is outside your scope\",\"errorCode\":\"SCP-403\"}"));

        UUID id = UUID.fromString(REPORT_ID);
        ConflictApiException state = assertThrows(ConflictApiException.class, () -> asUser(() -> dailyReportClient.submit(id)));
        ConflictApiException done = assertThrows(ConflictApiException.class, () -> asUser(() -> dailyReportClient.addEntries(id,
                com.alejandro.mtobackoffice.client.dto.production.ProgressEntriesRequest.onElements("X", List.of(id), null))));
        ForbiddenApiException scope = assertThrows(ForbiddenApiException.class, () -> asUser(() -> dailyReportClient.approve(id)));

        assertEquals("RPT-001", state.getProblem().code());
        assertEquals("PRG-001", done.getProblem().code());
        assertEquals("SCP-403", scope.getProblem().code());
        server.verify();
    }

    /**
     * Los cantones (por via y kp, con el id para desempatar; el alta sin lo vacio; la propuesta; el merge-patch)
     * y el catalogo: una actividad por su codigo, un objetivo por paquete y actividad, y los equipos y los
     * elementos de una via, de lectura.
     */
    @Test
    void aWireRunAndAnActivityTravelWithTheirCatenarySystems() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        var system = com.alejandro.mtobackoffice.client.dto.production.WireSystem.class;
        String runs = PRODUCTION + "/wire-runs";
        String rigid = "{\"id\":\"" + WIRE_RUN_ID + "\",\"code\":\"PAC-01\",\"trackId\":7,\"startKp\":1000,\"endKp\":1400,\"lengthM\":400,"
                + "\"system\":\"RIGID\",\"enabled\":true,\"version\":2}";
        server.expect(requestTo(runs + "?trackId=7&enabled=true&page=0&size=200&sort=trackId%2Casc&sort=startKp%2Casc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET)).andRespond(withSuccess(stockPage(rigid + ",{\"code\":\"C-01\",\"trackId\":7},"
                        + "{\"code\":\"X-01\",\"system\":\"MAGLEV\"}", 0, 200, 3), MediaType.APPLICATION_JSON));
        server.expect(requestTo(runs)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"code\":\"RET-01\",\"trackId\":7,\"startKp\":1000,\"endKp\":2800,\"system\":\"RETURN\"}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(rigid));
        server.expect(requestTo(runs + "/" + WIRE_RUN_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().json("{\"system\":\"TRAMWAY\",\"version\":2}", strict))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":409,\"error\":\"Conflict\",\"message\":\"The system of a wire run with progress cannot change\","
                                + "\"errorCode\":\"PRG-001\"}"));
        server.expect(requestTo(PRODUCTION + "/activities")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"code\":\"RIGID_BAR_ASSEMBLY\",\"scope\":\"WIRE_RUN\",\"applicability\":\"ALL\",\"wireSystems\":[\"RIGID\"]},"
                        + "{\"code\":\"RIGID_SUPPORT\",\"scope\":\"PROFILE\",\"applicability\":\"RIGID\",\"wireSystems\":null},"
                        + "{\"code\":\"POLE_ERECTION\",\"scope\":\"PROFILE\",\"applicability\":\"CONVENTIONAL\"}]", MediaType.APPLICATION_JSON));

        // La propuesta de una via de metro: el sistema que se pide viaja, y cada propuesto dice el suyo.
        server.expect(requestTo(runs + "/proposals?trackId=7&system=TRAMWAY")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"code\":\"C-01\",\"trackId\":7,\"startKp\":0,\"endKp\":200,\"lengthM\":200,\"startProfile\":\"R-1\","
                        + "\"endProfile\":\"R-2\",\"exists\":true,\"system\":\"RIGID\"},{\"code\":\"C-02\",\"trackId\":7,\"startKp\":210,"
                        + "\"endKp\":800,\"lengthM\":590,\"startProfile\":\"P-1\",\"endProfile\":\"P-2\",\"exists\":false,\"system\":\"TRAMWAY\"},"
                        + "{\"code\":\"C-03\",\"trackId\":7,\"startKp\":800,\"endKp\":900,\"lengthM\":100,\"exists\":false}]", MediaType.APPLICATION_JSON));

        var found = asUser(() -> wireRunClient.enabledOnTrack(7L));
        asUser(() -> wireRunClient.create(new com.alejandro.mtobackoffice.client.dto.production.WireRunRequest("RET-01", 7L, new BigDecimal("1000"),
                new BigDecimal("2800"), null, null, Enum.valueOf(system, "RETURN"))));
        var refused = assertThrows(com.alejandro.mtobackoffice.client.error.ConflictApiException.class, () -> asUser(() -> wireRunClient.update(
                UUID.fromString(WIRE_RUN_ID), MergePatch.of(new com.alejandro.mtobackoffice.client.dto.production.WireRunUpdateRequest(
                        null, null, null, null, null, null, Enum.valueOf(system, "TRAMWAY")), 2L))));
        var activities = asUser(() -> productionCatalogClient.activities());
        var proposed = asUser(() -> wireRunClient.proposals(7L, null, Enum.valueOf(system, "TRAMWAY")));
        assertEquals(Enum.valueOf(system, "RIGID"), proposed.getFirst().system());
        assertTrue(proposed.getFirst().alreadyExists());
        assertEquals(Enum.valueOf(system, "TRAMWAY"), proposed.get(1).toRequest().system());
        assertNull(proposed.get(2).system(), "un servicio anterior no lo dice");
        assertEquals(Enum.valueOf(system, "FLEXIBLE"), proposed.get(2).systemOrDefault());
        assertNull(proposed.get(2).toRequest().system(), "y el de siempre no viaja en el alta");

        assertEquals(Enum.valueOf(system, "RIGID"), found.getFirst().system());
        assertNull(found.get(1).system(), "un servicio anterior no lo dice");
        assertEquals(Enum.valueOf(system, "FLEXIBLE"), found.get(1).systemOrDefault(), "y es el de siempre");
        assertEquals(Enum.valueOf(system, "UNKNOWN"), found.get(2).system(), "un sistema nuevo se lee como desconocido");
        assertEquals("PRG-001", refused.getProblem().code());
        assertEquals(List.of(Enum.valueOf(system, "RIGID")), activities.getFirst().wireSystems());
        assertTrue(activities.getFirst().appliesTo(found.getFirst()));
        assertFalse(activities.getFirst().appliesTo(found.get(1)));
        assertTrue(activities.get(1).wireSystems().isEmpty());
        var applicability = com.alejandro.mtobackoffice.client.dto.production.WorkApplicability.class;
        assertEquals(Enum.valueOf(applicability, "RIGID"), activities.get(1).applicability());
        assertEquals(Enum.valueOf(applicability, "CONVENTIONAL"), activities.get(2).applicability());
        server.verify();
    }

    @Test
    void wireRunsActivitiesTargetsTeamsAndElementsOfProduction() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String runs = PRODUCTION + "/wire-runs";
        String runJson = "{\"id\":\"" + WIRE_RUN_ID + "\",\"code\":\"C-01\",\"trackId\":7,\"startKp\":1000,\"endKp\":2200.5,\"lengthM\":1200.5,"
                + "\"enabled\":true,\"version\":2}";
        server.expect(requestTo(runs + "?search=c-0&trackId=7&enabled=true&page=0&size=50&sort=trackId%2Casc&sort=startKp%2Casc&sort=id%2Casc"))
                .andExpect(method(HttpMethod.GET)).andRespond(withSuccess(stockPage(runJson, 0, 50, 1), MediaType.APPLICATION_JSON));
        server.expect(requestTo(runs + "/proposals?trackId=7&anchorageCode=AnMC")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"code\":\"C-02\",\"trackId\":7,\"startKp\":2200.5,\"endKp\":3400,\"lengthM\":1199.5,"
                        + "\"startProfile\":\"68-2.20\",\"endProfile\":\"68-3.40\",\"exists\":false}]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(runs)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"code\":\"C-02\",\"trackId\":7,\"startKp\":2200.5,\"endKp\":3400,\"lengthM\":1199.5}", strict))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(runJson));
        server.expect(requestTo(runs + "/" + WIRE_RUN_ID)).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"lengthM\":1215,\"enabled\":false,\"version\":2}", strict))
                .andRespond(withSuccess(runJson, MediaType.APPLICATION_JSON));
        server.expect(requestTo(runs + "/" + WIRE_RUN_ID)).andExpect(method(HttpMethod.DELETE)).andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(PRODUCTION + "/activities")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"id\":\"" + REPORT_ID + "\",\"code\":\"MESSENGER_STRINGING\",\"name\":\"Tendido de sustentador\","
                        + "\"sortOrder\":100,\"scope\":\"WIRE_RUN\",\"applicability\":\"ALL\",\"unit\":\"METRE\",\"weight\":5,\"active\":true,"
                        + "\"version\":1},{\"code\":\"NEW\",\"scope\":\"TUNNEL\",\"unit\":\"KM\"}]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(PRODUCTION + "/activities/MESSENGER_STRINGING")).andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MergePatch.MEDIA_TYPE))
                .andExpect(content().json("{\"weight\":6.5,\"version\":1}", strict))
                .andRespond(withSuccess("{\"code\":\"MESSENGER_STRINGING\",\"weight\":6.5}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(PRODUCTION + "/targets?executionPackageId=4")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"executionPackageId\":4,\"activityCode\":\"MESSENGER_STRINGING\",\"plannedStart\":\"2027-01-10\","
                        + "\"plannedEnd\":\"2027-03-31\",\"version\":2}]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(PRODUCTION + "/targets/4/MESSENGER_STRINGING")).andExpect(method(HttpMethod.PUT))
                .andExpect(content().json("{\"plannedStart\":\"2027-01-10\",\"plannedEnd\":\"2027-04-15\",\"version\":2}", strict))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(PRODUCTION + "/targets/4/MESSENGER_STRINGING")).andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(PRODUCTION + "/teams?active=true")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"id\":\"" + PRODUCTION_TEAM_ID + "\",\"code\":\"C-01\",\"name\":\"Montaje 1\",\"active\":true,"
                        + "\"executionPackageIds\":[4],\"crew\":[{\"personId\":\"" + PERSON_ID + "\",\"code\":\"PER-000003\","
                        + "\"fullName\":\"Yossi Cohen\"}]}]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(PRODUCTION + "/elements?type=PROFILE&trackId=7&executionPackageId=4&enabled=true&page=0&size=500"
                        + "&sort=trackId%2Casc&sort=orderInTrack%2Casc&sort=kp%2Casc&sort=id%2Casc")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage("{\"id\":\"" + WIRE_RUN_ID + "\",\"type\":\"PROFILE\",\"code\":\"68-2.05\",\"kp\":2050.000}", 0, 500, 1),
                        MediaType.APPLICATION_JSON));

        UUID run = UUID.fromString(WIRE_RUN_ID);
        var found = asUser(() -> wireRunClient.find(" c-0 ", 7L, true, 0, 50, List.of()));
        var proposals = asUser(() -> wireRunClient.proposals(7L, "AnMC", null));
        asUser(() -> wireRunClient.create(proposals.getFirst().toRequest()));
        asUser(() -> wireRunClient.update(run, MergePatch.of(new com.alejandro.mtobackoffice.client.dto.production.WireRunUpdateRequest(
                null, null, null, new BigDecimal("1215"), null, false), 2L)));
        asUser(() -> {
            wireRunClient.delete(run);
            return null;
        });
        var activities = asUser(() -> productionCatalogClient.activities());
        asUser(() -> productionCatalogClient.updateActivity("MESSENGER_STRINGING", MergePatch.of(
                new com.alejandro.mtobackoffice.client.dto.production.ActivityUpdateRequest(null, null, new BigDecimal("6.5"), null), 1L)));
        var targets = asUser(() -> productionCatalogClient.targets(4L));
        asUser(() -> productionCatalogClient.putTarget(4L, "MESSENGER_STRINGING", new com.alejandro.mtobackoffice.client.dto.production.TargetRequest(
                LocalDate.of(2027, 1, 10), LocalDate.of(2027, 4, 15), 2L)));
        asUser(() -> {
            productionCatalogClient.removeTarget(4L, "MESSENGER_STRINGING");
            return null;
        });
        var teams = asUser(() -> productionCatalogClient.teams(true, null));
        var elements = asUser(() -> productionCatalogClient.enabledOnTrack(com.alejandro.mtobackoffice.client.dto.production.WorkElementType.PROFILE,
                7L, 4L));

        assertTrue(found.content().getFirst().isEnabled());
        assertFalse(proposals.getFirst().alreadyExists());
        assertTrue(activities.getFirst().isMeasuredOnWireRuns());
        assertEquals(com.alejandro.mtobackoffice.client.dto.production.WorkScope.UNKNOWN, activities.get(1).scope(), "un alcance nuevo, desconocido");
        assertEquals(com.alejandro.mtobackoffice.client.dto.production.WorkUnit.UNKNOWN, activities.get(1).unit());
        assertFalse(activities.get(1).isActive(), "sin la clave no esta activa: no se ofrece al registrar");
        assertEquals(LocalDate.of(2027, 3, 31), targets.getFirst().plannedEnd());
        assertEquals("C-01 · Montaje 1", teams.getFirst().label());
        assertEquals("PER-000003 · Yossi Cohen", teams.getFirst().crew().getFirst().label());
        assertEquals("68-2.05 (kp 2050)", elements.getFirst().label());
        server.verify();
    }

    /**
     * El avance puesto a mano: como esta cada actividad en unas vias (cada una repetida, o ninguna: todo el paquete), marcar
     * y desmarcar sin lo vacio, lo marcado, deshacerlo, y los cantones propuestos dados de alta de una vez. La tira dice que
     * celdas y que metros se pusieron a mano; de un servicio anterior, sin esas claves, ninguno.
     */
    @Test
    void theProgressMarkedByHandWithItsStatusItsRequestsAndItsHistory() {
        org.springframework.test.json.JsonCompareMode strict = org.springframework.test.json.JsonCompareMode.STRICT;
        String markings = PRODUCTION + "/progress/markings";
        String element = "8192a3b4-0000-4000-8000-000000000001";
        server.expect(requestTo(markings + "/status?executionPackageId=4&trackId=7&trackId=8")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"executionPackageId\":4,\"trackIds\":[7,8],\"activities\":[{\"code\":\"POLE_ERECTION\",\"name\":\"Izado de poste\","
                        + "\"stage\":\"POLE\",\"scope\":\"PROFILE\",\"unit\":\"UNIT\",\"total\":120,\"done\":48,\"draft\":0,\"manual\":40,\"pending\":72,"
                        + "\"ratio\":0.4},{\"code\":\"NEW\",\"stage\":\"TESTING\",\"scope\":\"TUNNEL\",\"unit\":\"KM\",\"pending\":0}],"
                        + "\"tracksWithoutWireRuns\":[8]}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(markings + "/status?executionPackageId=4")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(markings)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"executionPackageId\":4,\"activityCodes\":[\"POLE_ERECTION\"]}", strict))
                .andRespond(withSuccess("{\"markingId\":\"" + REPORT_ID + "\",\"lines\":[{\"activityCode\":\"POLE_ERECTION\",\"activityName\":\"Izado de poste\","
                        + "\"unit\":\"UNIT\",\"changed\":72,\"alreadyDone\":48,\"draft\":0}]}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(markings)).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"executionPackageId\":4,\"trackIds\":[7],\"activityCodes\":[\"DROPPERS\"],\"fromKp\":17525.5,\"toKp\":18200,"
                        + "\"notes\":\"Antes de 2026\"}", strict))
                .andRespond(withSuccess("{\"markingId\":null,\"lines\":[]}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(markings + "/clear")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"executionPackageId\":4,\"trackIds\":[7],\"activityCodes\":[\"POLE_ERECTION\"],\"elementIds\":[\"" + element + "\"]}", strict))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
        String marking = "{\"id\":\"" + REPORT_ID + "\",\"executionPackageId\":4,\"trackIds\":[7],\"activities\":[{\"code\":\"POLE_ERECTION\","
                + "\"name\":\"Izado de poste\"}],\"elements\":72,\"metres\":0,\"remainingElements\":70,\"remainingMetres\":0,"
                + "\"markedAt\":\"2026-12-20T10:00:00Z\",\"markedBy\":\"produccion.responsable\"";
        server.expect(requestTo(markings + "?executionPackageId=4&page=1&size=20")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(stockPage(marking + "}", 1, 20, 21), MediaType.APPLICATION_JSON));
        server.expect(requestTo(markings + "/" + REPORT_ID + "/undo")).andExpect(method(HttpMethod.POST)).andExpect(content().string(""))
                .andRespond(withSuccess(marking + ",\"undoneAt\":\"2026-12-21T10:00:00Z\",\"undoneBy\":\"produccion.responsable\"}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(PRODUCTION + "/wire-runs/proposals")).andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"trackIds\":[7,8]}", strict))
                .andRespond(withSuccess("{\"created\":[{\"code\":\"C-01\"}],\"toReview\":[{\"code\":\"C-02\",\"trackId\":7,\"warning\":\"1600 m\"}],\"skipped\":[8]}",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(PRODUCTION + "/tracks/7/progress")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"trackId\":7,\"elements\":[{\"id\":\"" + element + "\",\"type\":\"CANTILEVER\",\"code\":\"C1\",\"parentSourceId\":31,"
                        + "\"sourceEntityId\":52,\"cells\":{\"CANTILEVER_ASSEMBLY\":{\"state\":\"DONE\",\"markingId\":\"" + REPORT_ID + "\"},"
                        + "\"CANTILEVER_ADJUSTMENT\":{\"state\":\"PENDING\"}}}],\"wireRuns\":[{\"code\":\"C-01\",\"system\":\"TRAMWAY\","
                        + "\"metres\":{\"DROPPERS\":{\"done\":80,\"draft\":0,\"manual\":30},\"OLD\":{\"done\":80,\"draft\":0}}}]}", MediaType.APPLICATION_JSON));

        var status = asUser(() -> progressMarkingClient.status(4L, List.of(7L, 8L)));
        var whole = asUser(() -> progressMarkingClient.status(4L, List.of()));
        var marked = asUser(() -> progressMarkingClient.mark(
                com.alejandro.mtobackoffice.client.dto.production.MarkingRequest.everything(4L, List.of(), List.of("POLE_ERECTION"), " ")));
        var nothing = asUser(() -> progressMarkingClient.mark(com.alejandro.mtobackoffice.client.dto.production.MarkingRequest.onWireRuns(4L, 7L,
                List.of("DROPPERS"), List.of(), new BigDecimal("17525.5"), new BigDecimal("18200"), " Antes de 2026 ")));
        var cleared = asUser(() -> progressMarkingClient.clear(com.alejandro.mtobackoffice.client.dto.production.MarkingRequest.onElements(4L, 7L,
                List.of("POLE_ERECTION"), List.of(UUID.fromString(element)), null)));
        var history = asUser(() -> progressMarkingClient.search(4L, 1, 20));
        var undone = asUser(() -> progressMarkingClient.undo(UUID.fromString(REPORT_ID)));
        var created = asUser(() -> wireRunClient.createFromProposals(
                new com.alejandro.mtobackoffice.client.dto.production.WireRunsFromProposalsRequest(List.of(7L, 8L))));
        var strip = asUser(() -> progressClient.track(7L));

        assertTrue(status.activities().getFirst().isPending());
        assertEquals(com.alejandro.mtobackoffice.client.dto.production.WorkStage.UNKNOWN, status.activities().get(1).stage(), "una fase nueva, desconocida");
        assertFalse(status.activities().get(1).isPending());
        assertEquals(List.of(8L), status.tracksWithoutWireRuns());
        assertTrue(whole.activities().isEmpty());
        assertEquals(new BigDecimal("72"), marked.lines().getFirst().changed());
        assertNull(nothing.markingId());
        assertTrue(cleared.lines().isEmpty());
        assertFalse(history.content().getFirst().isUndone());
        assertTrue(undone.isUndone());
        assertEquals(List.of("C-01", "C-02", "8"), List.of(created.created().getFirst().code(), created.toReview().getFirst().code(),
                String.valueOf(created.skipped().getFirst())));
        var cantilever = strip.elements().getFirst();
        assertEquals(31L, cantilever.parentSourceId());
        assertEquals(UUID.fromString(REPORT_ID), cantilever.cells().get("CANTILEVER_ASSEMBLY").markingId());
        assertNull(cantilever.cells().get("CANTILEVER_ADJUSTMENT").markingId());
        assertEquals(new BigDecimal("30"), strip.wireRuns().getFirst().metres().get("DROPPERS").manual());
        assertNull(strip.wireRuns().getFirst().metres().get("OLD").manual());
        server.verify();
    }

    // --- Equipos de mto-resources con sus vehiculos y sus usuarios ------------------------------------

    /**
     * Lo que mto-resources dice del usuario de una persona ({@code keycloakUserId}, {@code userEnabled}; sin las
     * claves, un servicio anterior, no esta desactivado), su 400 {@code PER-001} tipado, un equipo con sus
     * {@code vehicles} (y sin la clave, su vehiculo por defecto como unico), el alta con {@code vehicleIds} y la
     * seccion {@code withoutActiveUser} del informe, que sin la clave se queda a {@code null}.
     */
    @Test
    void resourcesSayTheUserOfAPersonTheVehiclesOfATeamAndWhoHasNoActiveUser() {
        String withUser = personJson(PERSON_ID, "PER-000003", "TEAM_LEADER", true)
                .replace("\"keycloakUserId\":null", "\"keycloakUserId\":\"0d5f1d1a-1111-4e43-9a5b-000000000001\",\"userEnabled\":false");
        server.expect(requestTo(RESOURCES + "/people/" + PERSON_ID)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(withUser, MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/people/" + PERSON_ID)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(personJson(PERSON_ID, "PER-000003", "TEAM_LEADER", true), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/people")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":400,\"error\":\"BAD_REQUEST\",\"message\":\"username: nadie is not a user of the realm\","
                                + "\"errorCode\":\"PER-001\",\"correlationId\":\"corr-u1\",\"validationErrors\":[]}"));
        String vehicles = ",\"vehicles\":[{\"id\":\"7a8b9c0d-0000-4000-8000-000000000002\",\"code\":\"BV-02\",\"name\":\"Bivial 2\",\"main\":false},"
                + "{\"id\":\"7a8b9c0d-0000-4000-8000-000000000001\",\"code\":\"DR-01\",\"name\":\"Dresina 1\",\"main\":true}],\"audit\":null}";
        server.expect(requestTo(RESOURCES + "/units/" + UNIT_TEAM_ID)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(teamJson(2, true).replace(",\"audit\":null}", vehicles), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/units/" + UNIT_TEAM_ID)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(teamJson(2, true), MediaType.APPLICATION_JSON));
        server.expect(requestTo(RESOURCES + "/units")).andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.vehicleIds[0]").value("7a8b9c0d-0000-4000-8000-000000000001"))
                .andExpect(jsonPath("$.defaultVehicleId").value("7a8b9c0d-0000-4000-8000-000000000001"))
                .andRespond(withSuccess(teamJson(2, true), MediaType.APPLICATION_JSON));
        String report = RESOURCES + "/reports/position-discrepancies";
        server.expect(requestTo(report)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"generatedAt\":\"2026-10-19T08:00:00Z\",\"peopleChecked\":42,\"usersWithPosition\":37,"
                        + "\"withoutActiveUser\":[{\"personId\":\"" + PERSON_ID + "\",\"personCode\":\"PER-000003\",\"fullName\":\"Yossi Cohen\","
                        + "\"username\":\"y.cohen\",\"category\":\"TEAM_LEADER\",\"keycloakUserId\":null,\"reason\":\"USER_NOT_FOUND\"},"
                        + "{\"personId\":\"" + PERSON_ID + "\",\"personCode\":\"PER-000004\",\"fullName\":\"Dana Levi\",\"username\":\"d.levi\","
                        + "\"category\":\"WORKER\",\"keycloakUserId\":\"k-1\",\"reason\":\"USER_DISABLED\"},"
                        + "{\"personId\":null,\"username\":\"x\",\"reason\":\"USER_LOCKED\"}]}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(report)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"generatedAt\":\"2026-10-19T08:00:00Z\",\"peopleChecked\":42,\"usersWithPosition\":37}",
                        MediaType.APPLICATION_JSON));

        UUID person = UUID.fromString(PERSON_ID);
        UUID unit = UUID.fromString(UNIT_TEAM_ID);
        UUID towerCar = UUID.fromString("7a8b9c0d-0000-4000-8000-000000000001");
        PersonDto disabled = asUser(() -> personClient.findById(person));
        PersonDto older = asUser(() -> personClient.findById(person));
        ValidationApiException unknownUser = assertThrows(ValidationApiException.class, () -> asUser(() -> personClient.create(
                new PersonRequest("Otra", "Persona", PersonCategory.WORKER, null, "nadie", PersonEmployer.OWN, null, null))));
        OrganizationUnitDto team = asUser(() -> organizationClient.findById(unit));
        OrganizationUnitDto olderTeam = asUser(() -> organizationClient.findById(unit));
        asUser(() -> organizationClient.create(new OrganizationUnitRequest("B", "Equipo B", OrganizationUnitKind.TEAM, WorkDiscipline.MAINTENANCE,
                UUID.fromString(SUPERVISION_ID), person, Set.of(), towerCar, List.of(UUID.fromString(LINEMAN_A), UUID.fromString(LINEMAN_B)), null,
                Set.of(towerCar))));
        PositionDiscrepancyReportDto read = asUser(() -> resourcesReportClient.positionDiscrepancies());
        PositionDiscrepancyReportDto olderReport = asUser(() -> resourcesReportClient.positionDiscrepancies());

        assertEquals("0d5f1d1a-1111-4e43-9a5b-000000000001", disabled.keycloakUserId());
        assertTrue(disabled.isUserDisabled());
        assertNull(older.userEnabled());
        assertFalse(older.isUserDisabled(), "sin la clave no se da por desactivado");
        assertEquals("PER-001", unknownUser.getProblem().code());
        assertFalse(unknownUser.getProblem().hasFieldErrors());
        assertTrue(team.saysVehicles());
        assertEquals(List.of("BV-02", "DR-01"), team.teamVehicles().stream().map(TeamVehicleDto::code).toList());
        assertEquals(towerCar, team.mainVehicle().id());
        assertFalse(olderTeam.saysVehicles(), "un servicio anterior no los dice");
        assertEquals(List.of("DR-01"), olderTeam.teamVehicles().stream().map(TeamVehicleDto::code).toList(), "su vehiculo por defecto, como unico");
        assertTrue(olderTeam.teamVehicles().getFirst().isMain());
        assertEquals(List.of("El usuario no existe", "Usuario desactivado", "USER_LOCKED"),
                read.withoutActiveUser().stream().map(UserDiscrepancyDto::reasonLabel).toList());
        assertEquals("PER-000003 · Yossi Cohen", read.withoutActiveUser().getFirst().personLabel());
        assertEquals(PersonCategory.TEAM_LEADER, read.withoutActiveUser().getFirst().category());
        assertNull(olderReport.withoutActiveUser(), "sin la clave la seccion no existe");
        server.verify();
    }

    /**
     * Un equipo de mantenimiento con sus {@code vehicles} (el principal primero; sin la clave, el de por defecto),
     * cual se puede dar a una orden nueva, y el 400 {@code VAL-001} de una persona que no vale, que llega sin
     * errores por campo y con el campo delante de su mensaje.
     */
    @Test
    void maintenanceTeamsCarryTheirVehiclesAndAnAssignedUserThatIsNobodyIsAValidationWithoutFields() {
        String synced = "{\"id\":\"2b3c4d5e-0000-4000-8000-000000000040\",\"code\":\"A\",\"name\":\"Equipo A\",\"active\":true,"
                + "\"executionPackageIds\":[4],\"synchronizedFromResources\":true,\"sourceEntityId\":\"5e6f7081-0000-4000-8000-000000000001\","
                + "\"leader\":{\"id\":\"3c4d5e6f-0000-4000-8000-000000000001\",\"code\":\"PER-000003\",\"fullName\":\"Yossi Cohen\","
                + "\"username\":\"equipo.jefe\",\"category\":\"TEAM_LEADER\",\"userId\":\"k-1\",\"userEnabled\":true},"
                + "\"defaultVehicleId\":\"9d0e1f20-0000-4000-8000-000000000001\"";
        server.expect(requestTo(MAINTENANCE + "/teams")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[" + synced + ",\"vehicles\":[{\"id\":\"9d0e1f20-0000-4000-8000-000000000002\",\"code\":\"BV-02\",\"main\":false},"
                        + "{\"id\":\"9d0e1f20-0000-4000-8000-000000000001\",\"code\":\"DR-01\",\"main\":true}]}," + synced + "},"
                        + "{\"id\":\"" + TEAM_ID + "\",\"code\":\"EQ-01\",\"name\":\"Brigada norte\",\"vehicle\":\"DR-2\",\"active\":true},"
                        + synced.replace("\"active\":true", "\"active\":false") + "}]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(MAINTENANCE + "/orders/" + ORDER_ID + "/assign")).andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":400,\"error\":\"Bad Request\",\"message\":\"assignedUser: nadie is not the user of an active person of "
                                + "mto-resources\",\"errorCode\":\"VAL-001\",\"validationErrors\":[]}"));

        List<TeamDto> teams = asUser(() -> maintenanceCatalogClient.teams());
        ValidationApiException nobody = assertThrows(ValidationApiException.class, () -> asUser(() -> orderClient.assign(UUID.fromString(ORDER_ID),
                new AssignOrderRequest(null, "nadie", null))));

        assertEquals(List.of("DR-01", "BV-02"), teams.getFirst().teamVehicles().stream().map(TeamVehicleRefDto::label).toList(), "el principal, primero");
        assertTrue(teams.getFirst().teamVehicles().getFirst().isMain());
        assertNull(teams.get(1).vehicles(), "un servicio anterior no los dice");
        assertEquals(List.of(UUID.fromString("9d0e1f20-0000-4000-8000-000000000001")),
                teams.get(1).teamVehicles().stream().map(TeamVehicleRefDto::id).toList(), "su vehiculo por defecto, como unico");
        assertEquals(List.of(true, true, false, false), teams.stream().map(TeamDto::assignable).toList(),
                "a una orden o a un turno nuevos, solo uno activo de mto-resources");
        assertEquals("VAL-001", nobody.getProblem().code());
        assertFalse(nobody.getProblem().hasFieldErrors());
        assertTrue(nobody.getProblem().detail().startsWith("assignedUser:"));
        server.verify();
    }

    /**
     * Los vehiculos de un parte: la lista entera con un {@code PUT} (tambien vacia, sin repetir), el parte que
     * vuelve con sus {@code vehicles} (uno sin nombre), la flota activa de mto-production, su 404 ante un servicio
     * anterior, el 409 {@code RPT-001} de un parte que ya no es borrador, y un equipo con sus {@code vehicles} y el
     * {@code userId} de su gente. Un parte y un equipo sin esas claves se leen como antes.
     */
    @Test
    void theVehiclesOfADailyReportAreReplacedWholeAndTheFleetOfProductionIsRead() {
        UUID id = UUID.fromString(REPORT_ID);
        UUID towerCar = UUID.fromString("7a8b9c0d-0000-4000-8000-000000000001");
        UUID roadRail = UUID.fromString("7a8b9c0d-0000-4000-8000-000000000002");
        String one = PRODUCTION + "/daily-reports/" + REPORT_ID;
        String withVehicles = reportJson("DRAFT").replace("\"version\":3", "\"vehicles\":[{\"vehicleId\":\"" + towerCar
                + "\",\"code\":\"DR-01\",\"name\":\"Dresina 1\"},{\"vehicleId\":\"" + roadRail + "\",\"code\":\"BV-02\",\"name\":null}],\"version\":4");
        server.expect(requestTo(one + "/vehicles")).andExpect(method(HttpMethod.PUT))
                .andExpect(content().json("{\"vehicleIds\":[\"" + towerCar + "\",\"" + roadRail + "\"]}", true))
                .andRespond(withSuccess(withVehicles, MediaType.APPLICATION_JSON));
        server.expect(requestTo(one + "/vehicles")).andExpect(method(HttpMethod.PUT))
                .andExpect(content().json("{\"vehicleIds\":[]}", true))
                .andRespond(withSuccess(reportJson("DRAFT"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(one + "/vehicles")).andExpect(method(HttpMethod.PUT))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":409,\"error\":\"CONFLICT\",\"message\":\"Only a draft changes its vehicles\",\"errorCode\":\"RPT-001\"}"));
        server.expect(requestTo(PRODUCTION + "/vehicles?active=true")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"id\":\"" + towerCar + "\",\"code\":\"DR-01\",\"name\":\"Dresina 1\",\"typeCode\":\"TOWER\","
                        + "\"typeName\":\"Dresina\",\"mobility\":\"RAIL_ONLY\",\"active\":true,\"available\":true,\"operationalStatus\":\"OPERATIONAL\","
                        + "\"somethingNew\":1},{\"id\":\"" + roadRail + "\",\"code\":\"BV-02\",\"name\":null,\"mobility\":\"HOVER\",\"active\":true}]",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(PRODUCTION + "/vehicles?active=true")).andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"status\":404,\"error\":\"NOT_FOUND\",\"message\":\"No static resource\",\"errorCode\":\"HTTP-404\"}"));
        server.expect(requestTo(PRODUCTION + "/teams?active=true")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"id\":\"" + PRODUCTION_TEAM_ID + "\",\"code\":\"C-01\",\"name\":\"Montaje 1\",\"active\":true,"
                        + "\"executionPackageIds\":[4],\"leader\":{\"personId\":\"" + PERSON_ID + "\",\"code\":\"PER-000003\",\"fullName\":\"Yossi Cohen\","
                        + "\"username\":\"y.cohen\",\"category\":\"TEAM_LEADER\",\"userId\":\"0d5f1d1a-1111-4e43-9a5b-000000000001\"},\"crew\":[],"
                        + "\"vehicles\":[{\"id\":\"" + towerCar + "\",\"code\":\"DR-01\",\"main\":true}]},"
                        + "{\"id\":\"" + PRODUCTION_TEAM_ID + "\",\"code\":\"C-02\",\"name\":\"Montaje 2\",\"active\":true,"
                        + "\"leader\":{\"personId\":\"" + PERSON_ID + "\",\"code\":\"PER-000003\",\"fullName\":\"Yossi Cohen\"}}]", MediaType.APPLICATION_JSON));

        DailyReportDto changed = asUser(() -> dailyReportClient.replaceVehicles(id, List.of(towerCar, roadRail, towerCar)));
        DailyReportDto emptied = asUser(() -> dailyReportClient.replaceVehicles(id, List.of()));
        ConflictApiException notDraft = assertThrows(ConflictApiException.class, () -> asUser(() -> dailyReportClient.replaceVehicles(id, List.of(towerCar))));
        List<FleetVehicleDto> fleet = asUser(() -> productionCatalogClient.vehicles(true));
        assertThrows(NotFoundApiException.class, () -> asUser(() -> productionCatalogClient.vehicles(true)));
        List<ProductionTeamDto> teams = asUser(() -> productionCatalogClient.teams(true, null));

        assertEquals(List.of("DR-01 · Dresina 1", "#BV-02"), changed.vehicles().stream().map(ReportVehicleDto::label).toList());
        assertEquals(roadRail, changed.vehicles().get(1).vehicleId());
        assertEquals(List.of(), emptied.vehicles(), "un parte sin la clave, de un servicio anterior, no tiene vehiculos");
        assertEquals("RPT-001", notDraft.getProblem().code());
        assertEquals(List.of("DR-01 · Dresina 1", "#BV-02"), fleet.stream().map(FleetVehicleDto::label).toList());
        assertEquals("HOVER", fleet.get(1).mobility(), "la movilidad es la cadena de mto-resources: una nueva no rompe nada");
        assertEquals(FleetVehicleDto.of(changed.vehicles().getFirst()), fleet.getFirst(), "el mismo si es el mismo id");
        assertTrue(teams.getFirst().vehicles().getFirst().isMain());
        assertEquals(UUID.fromString("0d5f1d1a-1111-4e43-9a5b-000000000001"), teams.getFirst().leader().userId());
        assertEquals(List.of(), teams.get(1).vehicles());
        assertNull(teams.get(1).leader().userId());
        server.verify();
    }
}

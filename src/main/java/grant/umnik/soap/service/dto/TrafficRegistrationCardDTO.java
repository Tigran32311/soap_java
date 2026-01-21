package grant.umnik.soap.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TrafficRegistrationCardDTO {
    private String id;

    private String dolgota;

    private String shirota;
    //Поле для внесения номера учетного пункта
    private int pointNumber;

    //Поле для внесения км учетного пункта
    private String pointKM;

    private LocalDate registrationDate;

    private LocalTime registrationStart;

    private LocalTime registrationEnd;

    private boolean visibleStatus;

    private RegionDTO region;

    private RoadDTO road;

    private String inspectorPost;

    private String inspectorFio;

    private int numberOfLanes;

    private OrganizationDTO organization;

    private int busQuantity;

    private int roadTrain20TonsQuantity;

    private int smallRoadTrainQuantity;

    private int roadTrainOver30TonsQuantity;

    private int truckOver14TonsQuantity;

    private int truckUpTo2Tons;

    private int truckUpTo6Tons;

    private int truckUpTo8Tons;

    private int truckUpTo14Tons;

    private int passengerCarQuantity;

    private int motorcyclesAndMopedsQuantity;

    private int allQuantity;
}

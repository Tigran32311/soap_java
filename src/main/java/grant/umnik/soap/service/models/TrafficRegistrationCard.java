package grant.umnik.soap.service.models;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "traffic_registration_cards")
public class TrafficRegistrationCard extends GenericEntity {

    @Column(name = "dolgota", nullable = false)
    private String dolgota;

    @Column(name = "shirota", nullable = false)
    private String shirota;

    //Поле для внесения номера учетного пункта
    @Column(name = "registration_point_number", nullable = false)
    private int pointNumber;

    //Поле для внесения км учетного пункта
    @Column(name = "registration_point_km", nullable = false)
    private String pointKM;

    @Column(name = "registration_date", nullable = false)
    private LocalDate registrationDate;

    @Column(name = "registration_start", nullable = false)
    private LocalTime registrationStart;

    @Column(name = "registration_end", nullable = false)
    private LocalTime registrationEnd;

    @Column(name = "bus_quantity", nullable = false)
    private int busQuantity;

    @Column(name = "road_train_20_tons_quantity", nullable = false)
    private int roadTrain20TonsQuantity;

    @Column(name = "small_road_train_quantity", nullable = false)
    private int smallRoadTrainQuantity;

    @Column(name = "road_train_over_30_tons_quantity", nullable = false)
    private int roadTrainOver30TonsQuantity;

    @Column(name = "truck_over_14_tons_quantity", nullable = false)
    private int truckOver14TonsQuantity;

    @Column(name = "truck_up_to_2_tons", nullable = false)
    private int truckUpTo2Tons;

    @Column(name = "truck_up_to_6_tons", nullable = false)
    private int truckUpTo6Tons;

    @Column(name = "truck_up_to_8_tons", nullable = false)
    private int truckUpTo8Tons;

    @Column(name = "truck_up_to_14_tons", nullable = false)
    private int truckUpTo14Tons;

    @Column(name = "passenger_car_quantity", nullable = false)
    private int passengerCarQuantity;

    @Column(name = "motorcycles_and_mopeds_quantity", nullable = false)
    private int motorcyclesAndMopedsQuantity;

    @Column(name = "all_quantity", nullable = false)
    private int allQuantity;

    @Column(name = "file_report_name", nullable = false)
    private String fileReportName;

    //если true, то публичный отчет, который могут смотреть все, а если false,
    // то данный отчет могут видеть только работники, связанные с организацей,
    // которая выполняла отчет
    @Column(name = "visible_status" , nullable = false)
    private boolean visibleStatus;

    @ManyToOne
    @JoinColumn(name = "executor_id", nullable = false)
    private User executor;

    @Column(name = "inspector_post")
    private String inspectorPost;

    @Column(name = "inspector_fio")
    private String inspectorFio;

    @ManyToOne
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @ManyToOne
    @JoinColumn(name = "region_id", nullable = false)
    private Region region;

    @ManyToOne
    @JoinColumn(name = "road_id", nullable = false)
    private Road road;

    @Column(name = "number_of_lanes")
    private int numberOfLanes;

    @Override
    public String toString() {
        return "TrafficRegistrationCard{" +
                "pointNumber=" + pointNumber +
                ", pointKM='" + pointKM + '\'' +
                ", registrationDate=" + registrationDate +
                ", registrationStart=" + registrationStart +
                ", registrationEnd=" + registrationEnd +
                ", busQuantity=" + busQuantity +
                ", roadTrain20TonsQuantity=" + roadTrain20TonsQuantity +
                ", smallRoadTrainQuantity=" + smallRoadTrainQuantity +
                ", roadTrainOver30TonsQuantity=" + roadTrainOver30TonsQuantity +
                ", truckOver14TonsQuantity=" + truckOver14TonsQuantity +
                ", truckUpTo2Tons=" + truckUpTo2Tons +
                ", truckUpTo6Tons=" + truckUpTo6Tons +
                ", truckUpTo8Tons=" + truckUpTo8Tons +
                ", truckUpTo14Tons=" + truckUpTo14Tons +
                ", passengerCarQuantity=" + passengerCarQuantity +
                ", motorcyclesAndMopedsQuantity=" + motorcyclesAndMopedsQuantity +
                ", allQuantity=" + allQuantity +
                ", fileReportName='" + fileReportName + '\'' +
                ", visibleStatus=" + visibleStatus +
                ", executor=" + executor.getEmail() +
                ", inspectorPost='" + inspectorPost + '\'' +
                ", inspectorFio='" + inspectorFio + '\'' +
                ", organization=" + organization.getName() +
                ", region=" + region.getName() +
                ", road=" + road.getCoordinates() +
                '}';
    }
}

package com.redhat.logistics;

import java.util.List;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.Panache;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

// TODO 2: Map this class as a Panache Active Record Entity:
// - Add @Entity and extend PanacheEntity
// - Add @ManyToOne on warehouse
// - Complete the 4 static Panache query methods below
@Entity 
public class Shipment extends  PanacheEntity{

    public String trackingCode;
    public String status;
    public String priority;
    public Double weight;

    @ManyToOne 
    public Warehouse warehouse;

    public static Optional<Shipment> findByTrackingCode(String trackingCode) {       

        // TODO 2.1: Find a single Shipment by trackingCode (Optional)
        return Shipment.find("trackingCode", trackingCode).firstResultOptional();
    }

    public static List<Shipment> findByWarehouseCountryAndMinWeight(String country, double minWeight) {
        // TODO 2.2: Multi-criteria query across association + sorting:
        // Find all Shipments where warehouse.country = country AND weight >= minWeight,
        // sorted by weight DESCENDING (Sort.by("weight").descending())
       

        return Shipment.find("warehouse.country = ?1 and weight >=?2", Sort.by("weight").descending(),country, minWeight).list();
    }

    public static List<Shipment> findPagedByStatus(String status, int pageIndex, int pageSize) {
        // TODO 2.3: Paginated query:
        // Find Shipments with the given status, sorted by id ascending, using Page.of(pageIndex, pageSize)
        return Shipment.find("status", Sort.by("id"),status).page(Page.of(pageIndex, pageSize)).list();
    }

    public static long countUrgentPending() {
        // TODO 2.4: Count Shipments where priority = "HIGH" AND status = "PENDING"

        return Shipment.count("priority = 'HIGH' and status = 'PENDING'");
    }
}

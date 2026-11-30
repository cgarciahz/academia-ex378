package com.redhat.clinic;

import java.util.List;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

// TODO 2: Map this class as a Panache Active Record Entity:
// - Add @Entity and extend PanacheEntity
// - Add @ManyToOne on department
// - Complete the 5 static Panache methods below
@Entity 
public class Patient extends PanacheEntity {

    public String recordCode;
    public String fullName;
    public Integer severity;
    public String status;

    @ManyToOne
    public Department department;

    public static Optional<Patient> findByRecordCode(String recordCode) {
        // TODO 2.1: Find a single Patient by recordCode (Optional)

        return Patient.find("recordCode", recordCode).firstResultOptional();

        //return Optional.empty();
    }

    public static List<Patient> findByDepartmentWingAndMinSeverity(String wing, int minSeverity) {
        // TODO 2.2: Multi-criteria query across association + multi-column sort:
        // Find Patients where department.wing = wing AND severity >= minSeverity,
        // sorted by severity DESCENDING, then id ASCENDING
        // Hint: Sort.by("severity").descending().and("id").ascending()
         return Patient.find("department.wing = ?1 and severity >= ?2", 
         Sort.by("severity").descending().and("id").ascending(),
         wing, minSeverity).list();


        
    }

    public static List<Patient> findPagedByStatus(String status, int pageIndex, int pageSize) {
        // TODO 2.3: Paginated query:
        // Find Patients with the given status, sorted by id ascending, using Page.of(pageIndex, pageSize)

        return Patient.find("status", Sort.by("id").ascending() ,status).page(Page.of(pageIndex, pageSize)).list();


        //return List.of();
    }

    public static long countCriticalAdmitted() {
        // TODO 2.4: Count Patients where severity >= 4 AND status = "ADMITTED"


        return Patient.count("severity >= 4 and status = 'ADMITTED'");

        //return 0L;
    }

    public static int dischargeByRecordCode(String recordCode) {
        // TODO 2.5: Bulk Panache update:
        // Update status to "DISCHARGED" where recordCode = ?1
        // Hint: return update("status = 'DISCHARGED' where recordCode = ?1", recordCode);

        Patient.update("status = 'DISCHARGED' where recordCode = ?1", recordCode);

        return 0;
    }
}

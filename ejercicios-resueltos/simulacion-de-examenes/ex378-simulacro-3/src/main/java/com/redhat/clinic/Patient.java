package com.redhat.clinic;

import java.util.List;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
public class Patient extends PanacheEntity {

    public String recordCode;
    public String fullName;
    public Integer severity;
    public String status;

    @ManyToOne
    public Department department;

    public static Optional<Patient> findByRecordCode(String recordCode) {
        return find("recordCode", recordCode).firstResultOptional();
    }

    public static List<Patient> findByDepartmentWingAndMinSeverity(String wing, int minSeverity) {
        return find("department.wing = ?1 and severity >= ?2",
                Sort.by("severity", Sort.Direction.Descending).and("id", Sort.Direction.Ascending),
                wing, minSeverity).list();
    }

    public static List<Patient> findPagedByStatus(String status, int pageIndex, int pageSize) {
        return find("status", Sort.by("id").ascending(), status)
                .page(Page.of(pageIndex, pageSize))
                .list();
    }

    public static long countCriticalAdmitted() {
        return count("severity >= 4 and status = ?1", "ADMITTED");
    }

    public static int dischargeByRecordCode(String recordCode) {
        return update("status = 'DISCHARGED' where recordCode = ?1", recordCode);
    }
}

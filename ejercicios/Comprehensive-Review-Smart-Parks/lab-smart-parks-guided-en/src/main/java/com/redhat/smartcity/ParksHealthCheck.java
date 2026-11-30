package com.redhat.smartcity;

import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;
import org.eclipse.microprofile.health.Readiness;

// TODO 7: Implement a MicroProfile Readiness HealthCheck named "Parks database is ready"
// Hint: @Readiness + implements HealthCheck, annotate call() with @Blocking and @Transactional,
// and return HealthCheckResponse.up("Parks database is ready") if Park.count() >= 0

// MIRA: Acá se usa @ApplicationScoped porque los HealthChecks (@Liveness/@Readiness)
// son consultados periódicamente por Kubernetes sin estado por usuario.
@ApplicationScoped 
@Readiness
@Liveness 
public class ParksHealthCheck implements HealthCheck {

    @Override    
    @Transactional 
    public HealthCheckResponse call() {

        if(Park.count()>0){
            return HealthCheckResponse.up("Parks database is ready");
        }else{
            return HealthCheckResponse.down("Parks database is not ready");
        }

        
        

    }    

}

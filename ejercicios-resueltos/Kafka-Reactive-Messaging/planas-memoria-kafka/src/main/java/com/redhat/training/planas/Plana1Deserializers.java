package com.redhat.training.planas;

import io.quarkus.kafka.client.serialization.ObjectMapperDeserializer;

/**
 * ============================================================================
 * PLANA 1: EL DESERIALIZADOR DE JACKSON (Repetir 3 veces para memorizar)
 * ============================================================================
 * PLANTILLA A MEMORIZAR:
 *
 *   public class NombreDeserializer extends ObjectMapperDeserializer<MiClase> {
 *       public NombreDeserializer() {
 *           super(MiClase.class);
 *       }
 *   }
 */
public class Plana1Deserializers {

    public static class Pago { public String id; public double monto; }
    public static class Ticket { public String asiento; }
    public static class Alerta { public String nivel; }

    // ------------------------------------------------------------------------
    // REPETICIÓN 1: Haz que PagoDeserializer extienda ObjectMapperDeserializer<Pago>
    // y crea su constructor llamando a super(Pago.class);
    // ------------------------------------------------------------------------
    public static class PagoDeserializer extends ObjectMapperDeserializer<Pago>{
        public PagoDeserializer(){
            super(Pago.class);
        }
    }

    // ------------------------------------------------------------------------
    // REPETICIÓN 2: Haz que AlertaDeserializer extienda ObjectMapperDeserializer<Alerta>
    // y crea su constructor llamando a super(Alerta.class);
    // ------------------------------------------------------------------------
    public static class AlertaDeserializer extends ObjectMapperDeserializer<Alerta>{
        
        public AlertaDeserializer(){
            super(Alerta.class);
        }

    }

    // ------------------------------------------------------------------------
    // REPETICIÓN 3: Haz que RegistroDeserializer extienda ObjectMapperDeserializer<RegistroEvento>
    // y crea su constructor llamando a super(RegistroEvento.class);
    // ------------------------------------------------------------------------
    public static class RegistroDeserializer extends ObjectMapperDeserializer <RegistroEvento>{

        public RegistroDeserializer(){
            super(RegistroEvento.class);
        }

    }
}

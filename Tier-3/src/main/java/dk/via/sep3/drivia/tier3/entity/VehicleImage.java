package dk.via.sep3.drivia.tier3.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Own table, so the car lists do not load every photo from the database
@Entity
@Table( name = "vehicle_image" )
public class VehicleImage{

    // Same id as the vehicle: one photo per vehicle
    @Id
    private int vehicleId;
    private byte[] data;
    private String contentType;

    // JPA needs an empty constructor
    protected VehicleImage(){
    }

    public VehicleImage( int vehicleId, byte[] data, String contentType ){
        this.vehicleId = vehicleId;
        this.data = data;
        this.contentType = contentType;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public byte[] getData() {
        return data;
    }

    public String getContentType() {
        return contentType;
    }
}

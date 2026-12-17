package dk.via.sep3.drivia.tier3.common;

import dk.via.sep3.drivia.tier3.entity.Vehicle;
import dk.via.sep3.drivia.tier3.entity.VehicleImage;
import dk.via.sep3.drivia.tier3.entity.VehicleStatus;
import dk.via.sep3.drivia.tier3.repository.VehicleImageRepository;
import dk.via.sep3.drivia.tier3.repository.VehicleRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

// Puts the test pictures into the database when Tier 3 starts.
// The pictures are in src/main/resources/car-photos/, named after the registration number (AB12345.jpg).
// Only cars without a picture get one, so nothing is overwritten.
// After init.sql (which deletes all pictures), the next start of Tier 3 loads them again.
@Component
public class CarPhotoLoader implements ApplicationRunner{

    private static final String PHOTO_FOLDER = "car-photos/";

    private final VehicleRepository vehicleRepository;
    private final VehicleImageRepository vehicleImageRepository;

    public CarPhotoLoader( VehicleRepository vehicleRepository, VehicleImageRepository vehicleImageRepository ){
        this.vehicleRepository = vehicleRepository;
        this.vehicleImageRepository = vehicleImageRepository;
    }

    @Override
    public void run( ApplicationArguments args ){
        int loaded = 0;

        for ( Vehicle vehicle : vehicleRepository.findByStatusNot(VehicleStatus.REMOVED) ){

            // The car already has a picture (loaded before, or uploaded by an employee)
            if ( vehicleImageRepository.existsById(vehicle.getId()) ){
                continue;
            }

            ClassPathResource photo = new ClassPathResource(PHOTO_FOLDER + vehicle.getRegistrationNo() + ".jpg");

            // No test picture for this car, e.g. a car an employee added later
            if ( !photo.exists() ){
                continue;
            }

            try ( InputStream input = photo.getInputStream() ){
                vehicleImageRepository.save(new VehicleImage(vehicle.getId(), input.readAllBytes(), "image/jpeg"));
                loaded++;
            } catch ( IOException e ){
                System.out.println("Could not load the picture for " + vehicle.getRegistrationNo() + ": " + e.getMessage());
            }
        }

        if ( loaded > 0 ){
            System.out.println("Loaded " + loaded + " car pictures into the database");
        }
    }
}

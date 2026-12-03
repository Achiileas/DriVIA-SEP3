
package dk.via.sep3.drivia.tier2.controller;

import dk.via.sep3.drivia.tier2.dto.request.VehicleCreateRequest;
import dk.via.sep3.drivia.tier2.dto.request.VehicleStatusRequest;
import dk.via.sep3.drivia.tier2.dto.request.VehicleUpdateRequest;
import dk.via.sep3.drivia.tier2.dto.response.VehicleResponse;
import dk.via.sep3.drivia.tier2.service.VehicleService;
import dk.via.sep3.drivia.grpc.VehicleImage;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

  private final VehicleService vehicleService;

  public VehicleController(VehicleService vehicleService) {
    this.vehicleService = vehicleService;
  }

  @GetMapping
  public ResponseEntity<List<VehicleResponse>> getAllVehicles() {
    return ResponseEntity.ok(vehicleService.getAllVehicles());
  }

  @GetMapping("/{id}")
  public ResponseEntity<VehicleResponse> getVehicleById(@PathVariable int id) {
    return ResponseEntity.ok(vehicleService.getVehicleById(id));
  }

  @GetMapping("/search")
  public ResponseEntity<List<VehicleResponse>> searchVehicles(
      @RequestParam(required = false) String model,
      @RequestParam(required = false) String category,
      @RequestParam(required = false) String gearbox,
      @RequestParam(defaultValue = "0") int locationId) {

    return ResponseEntity.ok(
        vehicleService.searchVehicles(model, category, gearbox, locationId)
    );
  }

  @GetMapping("/available")
  public ResponseEntity<List<VehicleResponse>> getAvailableVehicles(
      @RequestParam int locationId,
      @RequestParam LocalDateTime pickupDate,
      @RequestParam LocalDateTime returnDate) {

    return ResponseEntity.ok(
        vehicleService.getAvailableVehicles(locationId, pickupDate, returnDate)
    );
  }

  @PostMapping
  public ResponseEntity<VehicleResponse> addVehicle(
      @Valid @RequestBody VehicleCreateRequest request) {

    VehicleResponse vehicle = vehicleService.addVehicle(request);

    return ResponseEntity.status(HttpStatus.CREATED).body(vehicle);
  }

  @PutMapping("/{id}")
  public ResponseEntity<VehicleResponse> updateVehicle(
      @PathVariable int id,
      @Valid @RequestBody VehicleUpdateRequest request) {

    return ResponseEntity.ok(vehicleService.updateVehicle(id, request));
  }

  @PutMapping("/{id}/status")
  public ResponseEntity<VehicleResponse> updateVehicleStatus(
      @PathVariable int id,
      @Valid @RequestBody VehicleStatusRequest request) {

    return ResponseEntity.ok(
        vehicleService.updateVehicleStatus(id, request.status())
    );
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> removeVehicle(@PathVariable int id) {

    vehicleService.removeVehicle(id);

    return ResponseEntity.noContent().build();
  }

  @PostMapping("/{id}/image")
  public ResponseEntity<Void> saveImage(
          @PathVariable int id,
          @RequestParam MultipartFile file) throws IOException {

    vehicleService.saveImage(id, file.getBytes(), file.getContentType());

    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{id}/image")
  public ResponseEntity<byte[]> getImage(@PathVariable int id) {

    VehicleImage image = vehicleService.getImage(id);

    return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(image.getContentType()))
            .body(image.getData().toByteArray());
  }
}

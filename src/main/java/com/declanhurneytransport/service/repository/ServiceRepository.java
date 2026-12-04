package com.declanhurneytransport.service.repository;
import com.declanhurneytransport.service.entity.PricingModel;
import com.declanhurneytransport.service.entity.Service;
import com.declanhurneytransport.service.entity.ServiceType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface ServiceRepository extends JpaRepository<Service, UUID> {
    Optional<Service> findByCode(String code);
    boolean existsByCode(String code);
    List<Service> findByActiveTrue();
    List<Service> findByServiceType(ServiceType serviceType);
    List<Service> findByPricingModel(PricingModel pricingModel);
    List<Service> findByVehicleType_Id(UUID vehicleTypeId);
}

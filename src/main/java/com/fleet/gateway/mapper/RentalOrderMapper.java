package com.fleet.gateway.mapper;

import org.springframework.stereotype.Component;

import com.fleet.gateway.dtos.RentalOrderResponse;
import com.fleet.gateway.model.RentalOrder;

@Component
public class RentalOrderMapper {
    public RentalOrderResponse toResponse(RentalOrder order) {
        return new RentalOrderResponse(order.getOrderId(), order.getCustomerName(), order.getCustomerDateOfBirth(),
                order.getLicenseNumber(), order.getCarNumberPlate(), order.getCarBrand(), order.getCarModel(),
                order.getRegion());
    }
}

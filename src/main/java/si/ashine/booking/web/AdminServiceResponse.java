package si.ashine.booking.web;

import si.ashine.booking.domain.ServiceOffering;

public record AdminServiceResponse(
        String code,
        String nameSl,
        String nameEn,
        int durationMinutes,
        boolean active
) {

    public static AdminServiceResponse from(ServiceOffering offering) {
        return new AdminServiceResponse(
                offering.getCode(),
                offering.getNameSl(),
                offering.getNameEn(),
                offering.getDurationMinutes(),
                offering.isActive()
        );
    }
}

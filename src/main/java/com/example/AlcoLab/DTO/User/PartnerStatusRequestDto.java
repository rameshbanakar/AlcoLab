package com.example.AlcoLab.DTO.User;

import com.example.AlcoLab.Model.enums.DeliveryPartnerStatus;
import org.antlr.v4.runtime.misc.NotNull;

public record PartnerStatusRequestDto(
        @NotNull DeliveryPartnerStatus status
) {}

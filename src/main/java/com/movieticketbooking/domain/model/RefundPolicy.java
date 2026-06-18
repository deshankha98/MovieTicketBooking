package com.movieticketbooking.domain.model;

import com.movieticketbooking.domain.enums.RefundType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class RefundPolicy {

    private String refundPolicyID;
    private String name;
    private boolean active;
    private RefundType refundType;
}

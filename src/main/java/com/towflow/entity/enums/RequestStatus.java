package com.towflow.entity.enums;

import java.util.EnumSet;
import java.util.Set;

public enum RequestStatus {
    DRAFT,
    PUBLISHED,
    OFFERS_RECEIVED,
    OFFER_ACCEPTED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    /**
     * Encodes the request status state machine right on the enum, so the
     * service layer has one place to ask "is this move legal?" instead of
     * scattering if/else chains across controllers and services.
     */
    public boolean canTransitionTo(RequestStatus next) {
        return switch (this) {
            case DRAFT -> next == PUBLISHED || next == CANCELLED;
            case PUBLISHED -> next == OFFERS_RECEIVED || next == CANCELLED;
            case OFFERS_RECEIVED -> next == OFFER_ACCEPTED || next == CANCELLED || next == OFFERS_RECEIVED;
            case OFFER_ACCEPTED -> next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS -> next == COMPLETED || next == CANCELLED;
            case COMPLETED, CANCELLED -> false; // terminal states
        };
    }

    public static final Set<RequestStatus> TERMINAL = EnumSet.of(COMPLETED, CANCELLED);
}

package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BpPartStateEnum {
    INVITE_NEGOTIATE,
    BUDGET_ADJUSTMENT,
    CANCEL,
    INVITE_RE_OFFER,
    RE_OFFER,
    DEADLINE_RE_OFFER,
    OPEN_RE_OFFER_DOC,
    REVIEW_RE_OFFER_DOC,
    COMPLETE_RE_OFFER_DOC,
    VENDOR_SELECTION_COMPLETE,
    CANCEL_RE_BIDDING;

}

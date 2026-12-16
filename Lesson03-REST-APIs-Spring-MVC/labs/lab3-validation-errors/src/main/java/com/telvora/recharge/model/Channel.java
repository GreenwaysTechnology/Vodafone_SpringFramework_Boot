package com.telvora.recharge.model;

/** Where a recharge came from. Sent by the caller in the X-Channel header. */
public enum Channel {
    APP,      // MyTelvora mobile app
    WEB,      // web self-care
    USSD,     // *123# menus
    RETAIL,   // dealer POS and bulk files
    CRM       // call-centre agents
}

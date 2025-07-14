package org.hotel.booker.model;

public enum HotelStatus {
    ACTIVE,   // Отель работает и виден всем
    INACTIVE, // Отель временно не работает (например, на ремонте), не виден в поиске
    DELETED   // Отель "удален", не виден нигде, кроме админки
}

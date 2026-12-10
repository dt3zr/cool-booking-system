package com.coolbookingsystem.cbsapiservice.events;

import org.springframework.data.annotation.Id;

record Category(@Id Long id, String key, String label, int displayOrder, boolean active) {
}

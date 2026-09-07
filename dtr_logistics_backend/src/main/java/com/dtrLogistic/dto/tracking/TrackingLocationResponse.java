package com.dtrLogistic.dto.tracking;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TrackingLocationResponse {

    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime recordedAt;

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}
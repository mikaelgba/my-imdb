package catalog_service.domain.vo;

import catalog_service.domain.exception.DomainException;

public record Duration(int minutes) {

    public Duration {
        if (minutes <= 0) {
            throw new DomainException("A duração deve ser maior que zero minutos.");
        }
    }

    public static Duration ofMinutes(int minutes) {
        return new Duration(minutes);
    }

    public String formatted() {
        int hours = minutes / 60;
        int remainingMinutes = minutes % 60;
        return hours > 0 ? "%dh %02dm".formatted(hours, remainingMinutes) : "%dm".formatted(remainingMinutes);
    }
}

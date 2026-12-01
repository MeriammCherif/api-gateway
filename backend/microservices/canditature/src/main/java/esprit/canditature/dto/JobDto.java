package esprit.canditature.dto;

import java.time.LocalDate;

/** JSON recu de JOB : GET /api/jobs/{id}. */
public record JobDto(Long id, String name, String description, Boolean available,
                     LocalDate date, CategoryResponse category) {
}

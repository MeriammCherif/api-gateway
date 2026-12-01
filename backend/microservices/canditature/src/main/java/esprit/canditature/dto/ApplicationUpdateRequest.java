package esprit.canditature.dto;

import java.time.LocalDate;

/** Corps de PUT /applications/{id} : les deux champs sont facultatifs. */
public record ApplicationUpdateRequest(String motivation, LocalDate applicationDate) {
}

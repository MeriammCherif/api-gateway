package esprit.canditature.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** Corps de POST /applications. applicationDate est facultative (date du jour par defaut). */
public record CandidatureRequest(
        @NotNull(message = "candidateId is required") Long candidateId,
        @NotNull(message = "jobId is required") Long jobId,
        @NotBlank(message = "motivation is required") String motivation,
        LocalDate applicationDate) {
}

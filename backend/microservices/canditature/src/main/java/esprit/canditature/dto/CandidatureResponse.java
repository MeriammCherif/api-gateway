package esprit.canditature.dto;

import java.time.LocalDate;

/** Reponse enrichie : la candidature + le candidat (CANDIDAT) + le job (JOB). */
public record CandidatureResponse(Long id, String motivation, LocalDate applicationDate,
                                  Candidate candidate, JobDto job) {
}

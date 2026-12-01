package esprit.canditature.service;

import esprit.canditature.dto.ApplicationUpdateRequest;
import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.dto.JobDto;
import esprit.canditature.entity.Application;
import esprit.canditature.exception.BadRequestException;
import esprit.canditature.exception.ConflictException;
import esprit.canditature.exception.ResourceNotFoundException;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.ApplicationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(ApplicationRepository repository,
                              CandidatClient candidatClient,
                              JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    /** Liste : identifiants seulement (pas d'appel Feign), filtres optionnels. */
    public List<Application> search(Long candidateId, Long jobId) {
        if (candidateId != null && jobId != null) return repository.findByCandidateIdAndJobId(candidateId, jobId);
        if (candidateId != null) return repository.findByCandidateId(candidateId);
        if (jobId != null) return repository.findByJobId(jobId);
        return repository.findAll();
    }

    public Application findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application " + id + " not found"));
    }

    /** Detail : candidature + candidat + job (2 appels Feign). */
    public CandidatureResponse findDetailed(Long id) {
        Application a = findById(id);
        Candidate candidate = candidatClient.findById(a.getCandidateId());
        JobDto job = jobClient.findById(a.getJobId());
        return new CandidatureResponse(a.getId(), a.getMotivation(), a.getApplicationDate(), candidate, job);
    }

    /** Creation : regles locales d'abord (5, 4), puis regles distantes (1, 2, 3). */
    public Application create(CandidatureRequest r) {
        LocalDate date = r.applicationDate() != null ? r.applicationDate() : LocalDate.now();

        // Regle 5 : date non future -> 400
        if (date.isAfter(LocalDate.now())) {
            throw new BadRequestException("applicationDate ne peut pas etre dans le futur");
        }
        // Regle 4 : pas de double candidature -> 409
        if (repository.existsByCandidateIdAndJobId(r.candidateId(), r.jobId())) {
            throw new ConflictException("Le candidat " + r.candidateId()
                    + " a deja postule au job " + r.jobId());
        }
        // Regle 1 : le candidat existe -> sinon FeignException.NotFound (404)
        candidatClient.findById(r.candidateId());
        // Regle 2 : le job existe -> sinon FeignException.NotFound (404)
        JobDto job = jobClient.findById(r.jobId());
        // Regle 3 : le job est disponible -> sinon 409
        if (!Boolean.TRUE.equals(job.available())) {
            throw new ConflictException("Le job " + r.jobId() + " n'est plus disponible");
        }
        return repository.save(new Application(r.candidateId(), r.jobId(), r.motivation(), date));
    }

    public Application update(Long id, ApplicationUpdateRequest r) {
        Application a = findById(id);
        if (r.motivation() != null) {
            if (r.motivation().isBlank()) {
                throw new BadRequestException("motivation ne peut pas etre vide");
            }
            a.setMotivation(r.motivation());
        }
        if (r.applicationDate() != null) {
            if (r.applicationDate().isAfter(LocalDate.now())) {
                throw new BadRequestException("applicationDate ne peut pas etre dans le futur");
            }
            a.setApplicationDate(r.applicationDate());
        }
        return repository.save(a);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Application " + id + " not found");
        }
        repository.deleteById(id);
    }
}

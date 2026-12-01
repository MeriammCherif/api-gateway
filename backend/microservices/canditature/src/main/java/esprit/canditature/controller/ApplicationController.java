package esprit.canditature.controller;

import esprit.canditature.dto.ApplicationResponse;
import esprit.canditature.dto.ApplicationUpdateRequest;
import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.entity.Application;
import esprit.canditature.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/mic3/candidature/applications")
public class ApplicationController {

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
    }

    @GetMapping
    public List<ApplicationResponse> findAll(@RequestParam(required = false) Long candidateId,
                                             @RequestParam(required = false) Long jobId) {
        return service.search(candidateId, jobId).stream().map(ApplicationResponse::from).toList();
    }

    @GetMapping("/{id}")
    public CandidatureResponse findById(@PathVariable Long id) {
        return service.findDetailed(id);
    }

    @PostMapping
    public ResponseEntity<ApplicationResponse> create(@Valid @RequestBody CandidatureRequest request) {
        Application created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(ApplicationResponse.from(created));
    }

    @PutMapping("/{id}")
    public ApplicationResponse update(@PathVariable Long id, @RequestBody ApplicationUpdateRequest request) {
        return ApplicationResponse.from(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

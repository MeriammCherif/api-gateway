package esprit.canditature.feignClient;

import esprit.canditature.dto.Candidate;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// name = nom du service dans Eureka (aucune URL, aucun port)
@FeignClient(name = "CANDIDAT")
public interface CandidatClient {

    // chemin exact du controleur de candidat, prefixe /mic1 compris
    @GetMapping("/mic1/candidates/{id}")
    Candidate findById(@PathVariable("id") Long id);
}
